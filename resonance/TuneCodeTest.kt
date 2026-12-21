package com.music.bitchord.playback

fun main() {
    val bands = listOf(-12f, -1.25f, 0f, .5f, 1f, 2.25f, 12f)
    val code = TuneCode.encode(bands)
    check(TuneCode.parse(code)==bands)
    check(TuneCode.parse("  rp1: -12,-1.25,0,+0.5,1,2.25,12  ")==bands)
    listOf("", "RP2:1,2,3,4,5,6,7", "RP1:1,2,3,4,5,6", "RP1:1,2,3,4,5,6,7,8",
        "RP1:NaN,2,3,4,5,6,7", "RP1:1e3,2,3,4,5,6,7", "RP1:-13,0,0,0,0,0,0",
        "RP1:12.01,0,0,0,0,0,0", "RP1:1,2,3,4,5,6,7\nhttps://example.org",
        "RP1:"+"1".repeat(1000)).forEach { check(TuneCode.parse(it)==null) }
    for (n in -1200..1200) {
        val curve=List(7) { n/100f }
        check(TuneCode.parse(TuneCode.encode(curve))==curve)
    }
    println("Passed 2401 gain round trips, mixed bands and malformed codes")
}
