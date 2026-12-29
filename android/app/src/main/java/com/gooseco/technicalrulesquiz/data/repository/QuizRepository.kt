package com.gooseco.technicalrulesquiz.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.gooseco.technicalrulesquiz.data.model.QuizCategory
import com.gooseco.technicalrulesquiz.data.model.QuizQuestion
import java.io.IOException

class QuizRepository(private val context: Context) {

    private var cachedQuestions: List<QuizQuestion>? = null
    private var cachedCategories: List<QuizCategory> = emptyList()

    /**
     * Load all questions from the JSON asset file
     */
    private fun loadQuestionsFromJson(): List<QuizQuestion> {
        cachedQuestions?.let { return it }

        return try {
            val jsonString = context.assets.open("questions.json").bufferedReader().use { it.readText() }
            val gson = Gson()
            val questionData = gson.fromJson(jsonString, QuestionData::class.java)
            val questions = questionData?.questions ?: emptyList()
            cachedCategories = questionData?.categories ?: emptyList()
            cachedQuestions = questions
            questions
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Get all validated questions (status == "validated")
     * These are the questions that appear in the app quiz
     */
    fun getAllQuestions(): List<QuizQuestion> {
        return loadQuestionsFromJson().filter { it.status == "validated" }
    }

    /** The question bank's categories that have validated questions, in file order. */
    fun getCategories(): List<QuizCategory> {
        val questions = getAllQuestions()
        return cachedCategories.filter { c -> questions.any { it.category == c.id } }
    }

    /** Validated questions in any of [categoryIds]; null means every category. */
    fun getQuestionsInCategories(categoryIds: Set<String>?): List<QuizQuestion> {
        val questions = getAllQuestions()
        return if (categoryIds == null) questions else questions.filter { it.category in categoryIds }
    }

    /**
     * Get random validated questions for a quiz session, from [categoryIds]
     * only when given, each with its options shuffled. A pool smaller than
     * [count] gives a shorter quiz.
     */
    fun getRandomQuestions(count: Int, categoryIds: Set<String>? = null): List<QuizQuestion> {
        return getQuestionsInCategories(categoryIds).shuffled().take(count).map { it.withShuffledOptions() }
    }

    /**
     * Get validated questions filtered by section
     */
    fun getQuestionsBySection(section: String): List<QuizQuestion> {
        return getAllQuestions().filter { it.ruleReference.section == section }
    }

    /**
     * Get all questions regardless of status (for debugging/admin purposes)
     */
    fun getAllQuestionsUnfiltered(): List<QuizQuestion> {
        return loadQuestionsFromJson()
    }

    /**
     * Get questions by status
     */
    fun getQuestionsByStatus(status: String): List<QuizQuestion> {
        return loadQuestionsFromJson().filter { it.status == status }
    }

    /**
     * Get count of questions by status
     */
    fun getQuestionCountByStatus(): Map<String, Int> {
        val questions = loadQuestionsFromJson()
        return questions.groupBy { it.status }.mapValues { it.value.size }
    }

    /**
     * Clear the cache to reload questions from JSON
     */
    fun clearCache() {
        cachedQuestions = null
    }

    /**
     * Data class to match the JSON structure
     */
    private data class QuestionData(
        @SerializedName("version") val version: String,
        @SerializedName("lastUpdated") val lastUpdated: String,
        @SerializedName("categories") val categories: List<QuizCategory>?,
        @SerializedName("questions") val questions: List<QuizQuestion>
    )
}
