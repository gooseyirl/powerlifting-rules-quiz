package com.gooseco.technicalrulesquiz

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gooseco.technicalrulesquiz.data.repository.QuizRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The quiz reads shared/questions.json from the app's assets. */
@RunWith(AndroidJUnit4::class)
class QuizRepositoryTest {

    private val repository = QuizRepository(ApplicationProvider.getApplicationContext())

    @Test
    fun questionsLoadFromTheBundledFile() {
        val questions = repository.getAllQuestions()
        assertTrue("no validated questions loaded", questions.size >= 10)
        assertTrue(questions.all { it.status == "validated" })
    }

    @Test
    fun everyQuestionIsWellFormed() {
        val questions = repository.getAllQuestionsUnfiltered()
        assertEquals("question ids must be unique", questions.size, questions.map { it.id }.toSet().size)
        for (q in questions) {
            assertTrue("question ${q.id} has no text", q.question.isNotBlank())
            assertTrue("question ${q.id} needs at least 2 options", q.options.size >= 2)
            assertTrue(
                "question ${q.id} answer index ${q.correctAnswerIndex} is out of range",
                q.correctAnswerIndex in q.options.indices
            )
            assertTrue("question ${q.id} has no rule number", q.ruleReference.ruleNumber.isNotBlank())
        }
    }

    @Test
    fun randomQuizHasTheRequestedNumberOfDistinctQuestions() {
        val quiz = repository.getRandomQuestions(10)
        assertEquals(10, quiz.size)
        assertEquals(10, quiz.map { it.id }.toSet().size)
    }

    @Test
    fun everyQuestionHasOneOfTheBanksCategories() {
        val categories = repository.getCategories().map { it.id }.toSet()
        assertEquals(4, categories.size)
        for (q in repository.getAllQuestions()) {
            assertTrue("question ${q.id} category ${q.category}", q.category in categories)
        }
    }

    @Test
    fun aQuizOnlyDrawsFromTheChosenCategories() {
        val chosen = setOf("lifting-rules", "personal-equipment")
        val pool = repository.getQuestionsInCategories(chosen)
        assertTrue(pool.isNotEmpty())
        val quiz = repository.getRandomQuestions(50, chosen)
        assertEquals(pool.size.coerceAtMost(50), quiz.size)
        assertTrue(quiz.all { it.category in chosen })
    }

    @Test
    fun shuffledOptionsKeepTheRightAnswer() {
        for (q in repository.getAllQuestions()) {
            repeat(20) {
                val s = q.withShuffledOptions()
                assertEquals(q.options.toSet(), s.options.toSet())
                assertEquals("question ${q.id}", q.options[q.correctAnswerIndex], s.options[s.correctAnswerIndex])
                if (q.pinLast == true) assertEquals(q.options.last(), s.options.last())
            }
        }
    }

    @Test
    fun aQuizSpreadsTheRightAnswersOverEverySlot() {
        val slots = (1..20).flatMap { repository.getRandomQuestions(50) }.map { it.correctAnswerIndex }.toSet()
        assertEquals(setOf(0, 1, 2, 3), slots)
    }
}
