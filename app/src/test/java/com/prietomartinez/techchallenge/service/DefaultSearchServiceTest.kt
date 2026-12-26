package com.prietomartinez.techchallenge.service

import com.prietomartinez.techchallenge.di.ConfigurationModule
import com.prietomartinez.techchallenge.di.NetworkModule
import com.prietomartinez.techchallenge.service.model.SearchResponse
import com.prietomartinez.techchallenge.testing.Fixtures
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Before
import org.junit.Test

class DefaultSearchServiceTest {
    private val server = MockWebServer()
    private val canceledCalls = mutableListOf<Call>()
    private lateinit var service: DefaultSearchService

    @Before
    fun setUp() {
        server.start()
        val client =
            OkHttpClient
                .Builder()
                .eventListener(
                    object : EventListener() {
                        override fun canceled(call: Call) {
                            synchronized(canceledCalls) { canceledCalls += call }
                        }
                    },
                ).build()
        // The real Retrofit and Json configuration, pointed at the mock server.
        val retrofit =
            NetworkModule.provideRetrofit(
                baseUrl = server.url("/").toString(),
                client = client,
                json = NetworkModule.provideJson(),
            )
        service = DefaultSearchService(NetworkModule.provideSearchApi(retrofit))
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `search requests the search endpoint`() = runTest {
        server.enqueue(response(200, Fixtures.read("Beatles_artistTerm")))

        search("The Beatles")

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/search", request.url.encodedPath)
        assertEquals(
            mapOf(
                "term" to "The Beatles",
                "media" to "musicVideo",
                "entity" to "musicVideo",
                "attribute" to "artistTerm",
                "limit" to "200",
            ),
            request.url.queryParameterNames.associateWith { request.url.queryParameter(it) },
        )
        // Retrofit encodes spaces as %20, where the iOS app sends "+": the API accepts both.
        assertTrue(request.url.encodedQuery!!.startsWith("term=The%20Beatles&"))
    }

    @Test
    fun `search decodes the response`() = runTest {
        server.enqueue(response(200, Fixtures.read("Beatles_artistTerm")))

        val response = search("Beatles")

        assertEquals(24, response.resultCount)
        assertEquals(24, response.results.size)
        assertEquals("The Beatles", response.results.first().artistName)
    }

    @Test
    fun `search ignores unknown keys and accepts a missing preview URL`() = runTest {
        server.enqueue(
            response(
                200,
                """
                {
                  "resultCount": 1,
                  "results": [{
                    "wrapperType": "track",
                    "artistId": 136975,
                    "artistName": "The Beatles",
                    "artworkUrl100": "https://example.com/artwork.jpg",
                    "country": "USA",
                    "primaryGenreName": "Rock",
                    "releaseDate": "2013-03-29T07:00:00Z",
                    "trackId": 1440857781,
                    "trackName": "Lady Madonna"
                  }]
                }
                """.trimIndent(),
            ),
        )

        val result = search("Beatles").results.single()

        assertEquals("Lady Madonna", result.trackName)
        assertNull(result.previewUrl)
    }

    @Test
    fun `search throws on an unexpected status code`() = runTest {
        server.enqueue(response(400, "{}"))

        val error = assertFailsWith<SearchServiceException.UnexpectedStatusCode> { search("Beatles") }

        assertEquals(400, error.statusCode)
    }

    @Test
    fun `search throws a parsing error on an invalid body`() = runTest {
        server.enqueue(response(200, "not json"))

        assertFailsWith<SearchServiceException.ParsingError> { search("Beatles") }
    }

    @Test
    fun `search rethrows network errors`() = runTest {
        server.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())

        // Not wrapped: SearchServiceException isn't an IOException.
        assertFailsWith<IOException> { search("Beatles") }
    }

    @Test
    fun `cancelling a search cancels its request and is not an error`() = runTest {
        server.enqueue(
            response(200, Fixtures.read("Beatles_artistTerm")).newBuilder().onResponseStart(SocketEffect.Stall).build(),
        )
        var response: SearchResponse? = null
        // Runs until the request is sent and the coroutine suspends.
        val job = launch(start = CoroutineStart.UNDISPATCHED) { response = search("Beatles") }
        assertNotNull(server.takeRequest(5, TimeUnit.SECONDS), "The request should reach the server")

        job.cancel()
        job.join()

        assertTrue(job.isCancelled)
        assertNull(response)
        assertEquals(1, synchronized(canceledCalls) { canceledCalls.size }, "The HTTP call should be cancelled")
    }

    @Test
    fun `an invalid base URL fails when Retrofit is built`() {
        // iOS throws `invalidURL` from every search. With Retrofit built by Hilt, a bad base URL fails
        // once, when the app starts.
        assertFailsWith<IllegalArgumentException> {
            NetworkModule.provideRetrofit("http://host:port", OkHttpClient(), NetworkModule.provideJson())
        }
    }

    @Test
    fun `the configured base URL is valid`() {
        val retrofit =
            NetworkModule.provideRetrofit(
                ConfigurationModule.provideBaseUrl(),
                OkHttpClient(),
                NetworkModule.provideJson(),
            )

        assertEquals("https://itunes.apple.com/", retrofit.baseUrl().toString())
    }

    private suspend fun search(term: String): SearchResponse = service.search(
        term = term,
        media = "musicVideo",
        entity = "musicVideo",
        attribute = "artistTerm",
        limit = 200,
    )

    private fun response(code: Int, body: String): MockResponse = MockResponse.Builder().code(code).body(body).build()
}
