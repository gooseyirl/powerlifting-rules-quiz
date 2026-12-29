package com.gooseco.technicalrulesquiz.data.model

import com.google.gson.annotations.SerializedName
import kotlin.random.Random

data class QuizQuestion(
    @SerializedName("id")
    val id: Int,

    @SerializedName("question")
    val question: String,

    @SerializedName("options")
    val options: List<String>,

    @SerializedName("correctAnswerIndex")
    val correctAnswerIndex: Int,

    @SerializedName("ruleReference")
    val ruleReference: RuleReference,

    /** The id of the [QuizCategory] (group of rulebook sections) it belongs to. */
    @SerializedName("category")
    val category: String? = null,

    @SerializedName("explanation")
    val explanation: String? = null,

    @SerializedName("ruleQuote")
    val ruleQuote: String? = null,

    @SerializedName("status")
    val status: String = "pending",  // "pending", "validated", "review_later", "rejected"

    /** The last option ("All of the above") stays last when the options are shuffled. */
    @SerializedName("pinLast")
    val pinLast: Boolean? = null
) {
    /**
     * A copy with the options in random order and [correctAnswerIndex] moved to
     * match. questions.json mostly lists the right answer first, so a quiz must
     * never show the options in file order (the website shuffles them too).
     */
    fun withShuffledOptions(random: Random = Random.Default): QuizQuestion {
        val order = options.indices.toMutableList()
        if (pinLast == true && order.isNotEmpty()) {
            val last = order.removeAt(order.lastIndex)
            order.shuffle(random)
            order.add(last)
        } else {
            order.shuffle(random)
        }
        return copy(
            options = order.map { options[it] },
            correctAnswerIndex = order.indexOf(correctAnswerIndex)
        )
    }
}

data class RuleReference(
    @SerializedName("section")
    val section: String,

    @SerializedName("subsection")
    val subsection: String? = null,

    @SerializedName("ruleNumber")
    val ruleNumber: String,

    @SerializedName("pageNumber")
    val pageNumber: Int? = null
) {
    fun getFullReference(): String {
        val parts = mutableListOf<String>()
        parts.add("Section $section")
        subsection?.let { parts.add(it) }
        parts.add("Rule $ruleNumber")
        pageNumber?.let { parts.add("(Page $it)") }
        return parts.joinToString(" - ")
    }
}
