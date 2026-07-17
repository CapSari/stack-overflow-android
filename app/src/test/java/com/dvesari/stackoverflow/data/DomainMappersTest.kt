package com.dvesari.stackoverflow.data

import com.dvesari.stackoverflow.data.mapper.toDomain
import com.dvesari.stackoverflow.data.remote.dto.AnswerDto
import com.dvesari.stackoverflow.data.remote.dto.OwnerDto
import com.dvesari.stackoverflow.data.remote.dto.QuestionDto
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DomainMappersTest {

    @Test
    fun `question dto maps all fields to domain`() {
        val dto = QuestionDto(
            questionId = 42L,
            title = "How to test?",
            body = "<p>body</p>",
            tags = listOf("kotlin", "testing"),
            owner = OwnerDto(displayName = "Jane", profileImage = "url", reputation = 100),
            isAnswered = true,
            answerCount = 3,
            score = 10,
            viewCount = 999,
            creationDate = 1_600_000_000L,
            link = "https://stackoverflow.com/q/42"
        )

        val domain = dto.toDomain()

        assertThat(domain.questionId).isEqualTo(42L)
        assertThat(domain.title).isEqualTo("How to test?")
        assertThat(domain.tags).containsExactly("kotlin", "testing")
        assertThat(domain.owner.displayName).isEqualTo("Jane")
        assertThat(domain.isAnswered).isTrue()
        assertThat(domain.answerCount).isEqualTo(3)
    }

    @Test
    fun `missing owner falls back to Anonymous`() {
        val dto = QuestionDto(questionId = 1L, owner = null)

        val domain = dto.toDomain()

        assertThat(domain.owner.displayName).isEqualTo("Anonymous")
        assertThat(domain.owner.reputation).isEqualTo(0)
    }

    @Test
    fun `blank owner name falls back to Anonymous`() {
        val owner = OwnerDto(displayName = "   ")

        val domain = owner.toDomain()

        assertThat(domain.displayName).isEqualTo("Anonymous")
    }

    @Test
    fun `answer dto maps all fields to domain`() {
        val dto = AnswerDto(
            answerId = 7L,
            body = "<p>answer</p>",
            owner = OwnerDto(displayName = "Bob", reputation = 50),
            isAccepted = true,
            score = 25,
            creationDate = 1_600_000_500L
        )

        val domain = dto.toDomain()

        assertThat(domain.answerId).isEqualTo(7L)
        assertThat(domain.isAccepted).isTrue()
        assertThat(domain.score).isEqualTo(25)
        assertThat(domain.owner.displayName).isEqualTo("Bob")
    }

    @Test
    fun `null body maps to empty string`() {
        val dto = QuestionDto(questionId = 1L, body = null)

        assertThat(dto.toDomain().bodyHtml).isEmpty()
    }
}
