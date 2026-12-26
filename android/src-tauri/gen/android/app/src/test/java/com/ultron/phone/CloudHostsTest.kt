package com.ultron.phone

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudHostsTest {
    @Test fun allowsTheReviewedChatHosts() {
        for (host in CloudHosts.HOSTS) {
            assertTrue(host, CloudHosts.isAllowedChatUrl("https://$host/v1/chat/completions"))
        }
        // Google's OpenAI-compatible base keeps the same path suffix.
        assertTrue(CloudHosts.isAllowedChatUrl("https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"))
        assertEquals(6, CloudHosts.HOSTS.size)
    }

    @Test fun rejectsEverythingElse() {
        val bad = listOf(
            "http://integrate.api.nvidia.com/v1/chat/completions", // not HTTPS
            "https://evil.example/v1/chat/completions", // unknown host
            "https://integrate.api.nvidia.com.evil.example/v1/chat/completions", // look-alike suffix
            "https://integrate.api.nvidia.com:443/v1/chat/completions", // explicit port: authority must match exactly
            "https://user@integrate.api.nvidia.com/v1/chat/completions", // user-info present
            "https://integrate.api.nvidia.com/v1/models", // not a chat path
            "https://integrate.api.nvidia.com/v1/chat/completions-extra", // path must end the URL path
            "not a url",
            "",
        )
        for (url in bad) assertFalse(url, CloudHosts.isAllowedChatUrl(url))
    }
}

class FileProviderPathsTest {
    @Test fun fileProviderSharesOnlyTheNarrowCacheFolder() {
        var dir: File? = File(System.getProperty("user.dir") ?: ".")
        var xml: File? = null
        repeat(8) {
            if (xml == null && dir != null) {
                val here = File(dir, "src/main/res/xml/file_paths.xml")
                val nested = File(dir, "app/src/main/res/xml/file_paths.xml")
                xml = when {
                    here.exists() -> here
                    nested.exists() -> nested
                    else -> null
                }
            }
            dir = dir?.parentFile
        }
        assertTrue("file_paths.xml not found from ${System.getProperty("user.dir")}", xml != null)
        val text = xml!!.readText()
        assertFalse(text, text.contains("external-path"))
        assertFalse(text, text.contains("path=\".\""))
        assertTrue(text, text.contains("<cache-path"))
        assertTrue(text, text.contains("shared_images/"))
    }
}
