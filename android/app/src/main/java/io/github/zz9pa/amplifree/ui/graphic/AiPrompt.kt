package io.github.zz9pa.amplifree.ui.graphic

/** Builds the request sent to Claude to research a tone, and the address that opens Claude with it filled in. */
object AiPrompt {

    /** Longest song or artist text accepted, so the address stays a sensible length. */
    const val MAX_QUERY = 120

    fun clean(query: String): String =
        query.filter { !it.isISOControl() }.trim().take(MAX_QUERY)

    fun build(query: String): String =
        "Use a skill timbre-amplifi para criar um timbre para o Line 6 Amplifi 75 no estilo de: " +
            clean(query) + ". Se eu ainda não enviei um timbre exportado do app como molde, peça que eu envie."

    /** https://claude.ai/new with the request already typed in (the person still has to send it). */
    fun url(query: String): String =
        "https://claude.ai/new?q=" + java.net.URLEncoder.encode(build(query), "UTF-8").replace("+", "%20")
}
