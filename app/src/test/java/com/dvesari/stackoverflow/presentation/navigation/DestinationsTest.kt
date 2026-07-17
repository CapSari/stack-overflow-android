package com.dvesari.stackoverflow.presentation.navigation

import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Test

/**
 * Navigation Compose automatically percent-decodes a route's string
 * arguments (`Uri.decode` semantics — `%XX` only, a literal `+` is left as
 * `+`) when it populates the destination's SavedStateHandle. `decodeQuestion`
 * must not decode a second time, and `createRoute` must encode spaces as
 * `%20` rather than `+`, or the two ends of the round trip disagree.
 */
class DestinationsTest {

    private fun question(bodyHtml: String) = Question(
        questionId = 1L,
        title = "Title",
        bodyHtml = bodyHtml,
        tags = listOf("android"),
        owner = Owner("Alice", null, 10),
        isAnswered = false,
        answerCount = 0,
        score = 0,
        viewCount = 0,
        creationDateEpochSeconds = 0L,
        link = "https://stackoverflow.com/q/1"
    )

    @Test
    fun `decodeQuestion parses raw JSON without attempting URL-decoding`() {
        // Mirrors what Navigation hands the ViewModel: already-decoded JSON
        // that may contain literal percent, plus, and slash characters.
        val questionWithTrickyChars = question(
            bodyHtml = "<p>CPU usage is at 100% and 50%+b more with a path like a/b/c</p>"
        )
        val rawJson = Json.encodeToString(questionWithTrickyChars)

        val decoded = decodeQuestion(rawJson)

        assertThat(decoded.bodyHtml).isEqualTo(questionWithTrickyChars.bodyHtml)
    }

    @Test
    fun `createRoute produces a single safe path segment with no literal slashes`() {
        val question = question(bodyHtml = "<p>a/b?c=d&e=f 100% done</p>")

        val route = Screen.Detail.createRoute(question)
        val encodedSegment = route.removePrefix("detail/")

        assertThat(encodedSegment).doesNotContain("/")
    }

    @Test
    fun `createRoute then decodeQuestion round-trips through Navigation's own decode step`() {
        val original = question(bodyHtml = "<p>50%+b of a/b, spaces & special chars</p>")

        val route = Screen.Detail.createRoute(original)
        val encodedSegment = route.removePrefix("detail/")
        val navigationDecoded = simulateNavigationUriDecode(encodedSegment)

        val result = decodeQuestion(navigationDecoded)

        assertThat(result.bodyHtml).isEqualTo(original.bodyHtml)
    }

    @Test
    fun `spaces survive as spaces, not literal plus signs`() {
        val original = question(bodyHtml = "Is it possible to display a base64 docx file in React?")

        val route = Screen.Detail.createRoute(original)
        val encodedSegment = route.removePrefix("detail/")

        assertThat(encodedSegment).doesNotContain("+")

        val navigationDecoded = simulateNavigationUriDecode(encodedSegment)
        val result = decodeQuestion(navigationDecoded)

        assertThat(result.bodyHtml).isEqualTo(original.bodyHtml)
    }

    /**
     * Mirrors Navigation Compose's route-argument decoding
     * (`android.net.Uri.decode` semantics: `%XX` only, `+` stays literal).
     * Plain `java.net.URLDecoder.decode` is not equivalent — it additionally
     * turns `+` into a space.
     */
    private fun simulateNavigationUriDecode(segment: String): String =
        java.net.URLDecoder.decode(segment.replace("+", "%2B"), "UTF-8")
}
