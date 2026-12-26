package com.prietomartinez.techchallenge.testing

import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.ConcurrentHashMap
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.rules.ExternalResource

/**
 * The UI tests' mock iTunes Search API, like the iOS `MockServer`: an OkHttp [MockWebServer] on the device that
 * serves the [SearchStub]s added with [stub]. Any other request gets a 404, which the app shows as an error.
 *
 * It must start before the activity, which builds Retrofit with its [baseUrl] (see `TestConfigurationModule`).
 */
class SearchServerRule : ExternalResource() {
    private val server = MockWebServer()
    private val responses = ConcurrentHashMap<Pair<String, String>, MockResponse>()

    /** Serves [stub], replacing any earlier stub for the same term and attribute. */
    fun stub(stub: SearchStub) {
        val body = stub.route.split("/").fold<String, JsonElement>(searchResponses) { json, key ->
            json.jsonObject.getValue(key)
        }
        responses[stub.attribute to stub.term] =
            MockResponse
                .Builder()
                .code(stub.statusCode)
                .addHeader("Content-Type", "application/json;charset=utf-8")
                .body(body.toString())
                .build()
    }

    override fun before() {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    // Decoded parameters: Retrofit encodes a space as %20, iOS as +.
                    val attribute = request.url.queryParameter("attribute").orEmpty()
                    val term = request.url.queryParameter("term").orEmpty()
                    return responses[attribute to term] ?: run {
                        Log.w(TAG, "Response not implemented: ${request.method} ${request.url}")
                        MockResponse.Builder().code(404).build()
                    }
                }
            }
        server.start()
        baseUrl = server.url("/").toString()
    }

    override fun after() {
        baseUrl = null
        server.close()
    }

    companion object {
        private const val TAG = "SearchServerRule"

        /** The running server's URL, which `TestConfigurationModule` provides to the app. */
        @Volatile
        var baseUrl: String? = null
            private set

        /** `SearchResponses.json`, copied from the iOS UI tests. */
        private val searchResponses: JsonElement by lazy {
            val assets = InstrumentationRegistry.getInstrumentation().context.assets
            Json.parseToJsonElement(assets.open("SearchResponses.json").bufferedReader().use { it.readText() })
        }
    }
}
