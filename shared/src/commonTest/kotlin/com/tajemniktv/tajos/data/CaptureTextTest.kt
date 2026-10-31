package com.tajemniktv.tajos.data

import kotlin.test.Test
import kotlin.test.assertEquals

class CaptureTextTest {
    @Test fun captureParsingPreservesFirstNonblankTitleAndTrimmedMultilineBody() {
        for ((raw, expected) in listOf(
            "" to ParsedCaptureText("", ""), "   " to ParsedCaptureText("", ""),
            "\n\n\t" to ParsedCaptureText("", ""),
            "Hello world" to ParsedCaptureText("Hello world", ""),
            "  Trim me  " to ParsedCaptureText("Trim me", ""),
            "Title goes here\n\nBody line 1\nBody line 2\n" to ParsedCaptureText("Title goes here", "Body line 1\nBody line 2"),
            "\n\n  \nFirst real line\nSecond line" to ParsedCaptureText("First real line", "Second line"),
            "Call the doctor\nAsk about recurring headaches\nBring last bloodwork results" to ParsedCaptureText("Call the doctor", "Ask about recurring headaches\nBring last bloodwork results"),
            "\n\n   Brain dump idea   \n\n" to ParsedCaptureText("Brain dump idea", ""),
        )) assertEquals(expected, parseCapturedText(raw), "input=${raw.replace("\n", "\\n")}")
    }
}
