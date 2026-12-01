package com.clipdeck.app.ingest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IngestProviderTest {

    @Test
    fun rootReadCommand_quotesPlainUris() {
        assertEquals(
            "content read --uri 'content://media/external/images/media/1000006864'",
            IngestProvider.rootReadCommand("content://media/external/images/media/1000006864"),
        )
        assertEquals(
            "content read --uri 'content://com.samsung.android.app.smartcapture.fileprovider/cache/capture_temp.jpg'",
            IngestProvider.rootReadCommand("content://com.samsung.android.app.smartcapture.fileprovider/cache/capture_temp.jpg"),
        )
        assertEquals("cat '/sdcard/Pictures/a.png'", IngestProvider.rootReadCommand("file:///sdcard/Pictures/a.png"))
    }

    @Test
    fun rootReadCommand_rejectsShellSyntax() {
        listOf(
            "content://x/a'; rm -rf /sdcard; '",
            "content://x/a;reboot",
            "content://x/`id`",
            "content://x/\$(id)",
            "content://x/a b",
            "content://x/a\nreboot",
            "content://x/a|sh",
            "content://x/a&reboot",
            "content://x/a>/sdcard/out",
            // Percent-encoding must not smuggle a quote past the check once decoded.
            "file:///sdcard/a%27%3Breboot%3B%27.png",
            "http://example.com/a.png",
            "",
        ).forEach { uri -> assertNull(uri, IngestProvider.rootReadCommand(uri)) }
    }
}
