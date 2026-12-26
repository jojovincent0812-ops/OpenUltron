package com.ultron.phone

import java.net.URI

/**
 * The one reviewed list of AI chat hosts the phone may send a key to.
 *
 * Traced from every caller (frontend/src/lib/brain.ts routes):
 * - free: NVIDIA, OpenRouter, Google (Gemini OpenAI-compatible endpoint)
 * - paid, only when the user switches one on: Claude, OpenAI
 * - api.z.ai: kept from both previous native lists; the "other"/PC-configured
 *   route can point there, and the frontend sends it through the native path.
 *
 * A URL is allowed only over HTTPS, to exactly one of these hosts (no port,
 * no user-info), on a path ending in /chat/completions. Callers keep
 * redirects disabled, so a key is never forwarded somewhere else.
 * Browser key-setup pages and the model download are not chat calls and
 * are not governed by this list.
 */
object CloudHosts {
    val HOSTS = setOf(
        "integrate.api.nvidia.com",
        "openrouter.ai",
        "generativelanguage.googleapis.com",
        "api.anthropic.com",
        "api.openai.com",
        "api.z.ai",
    )

    fun isAllowedChatUrl(raw: String): Boolean {
        val uri = try {
            URI(raw)
        } catch (_: Exception) {
            return false
        }
        return uri.scheme == "https" &&
            uri.authority in HOSTS &&
            uri.path?.endsWith("/chat/completions") == true
    }
}
