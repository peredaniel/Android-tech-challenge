package com.prietomartinez.techchallenge.testing

/** Reads the JSON fixtures in `src/test/resources`, copied from the iOS app's unit tests. */
object Fixtures {
    fun read(name: String): String = checkNotNull(javaClass.classLoader?.getResource("$name.json")) {
        "Missing fixture $name.json"
    }.readText()
}
