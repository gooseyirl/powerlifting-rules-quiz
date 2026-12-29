package com.gooseco.technicalrulesquiz.data.model

import com.google.gson.annotations.SerializedName

/** A topic the player can include or leave out: a group of rulebook sections. */
data class QuizCategory(
    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("sections")
    val sections: List<String> = emptyList()
)
