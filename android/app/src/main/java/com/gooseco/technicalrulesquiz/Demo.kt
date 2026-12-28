package com.gooseco.technicalrulesquiz

import com.gooseco.technicalrulesquiz.data.model.QuizQuestion
import kotlin.random.Random

/**
 * Debug builds only: `am start ... --es demo <scene>` opens a fixed screen for
 * the screenshot workflows (scenes in .github/app.env: home setup quiz result
 * review). MainActivity sets [scene] only when the app is debuggable.
 */
object Demo {
    var scene: String? = null

    /** Set once the review scene has opened, so Back from it stays on Results. */
    var reviewOpened = false

    /** The same 10 questions every time: a fixed shuffle of the question bank. */
    fun questions(all: List<QuizQuestion>): List<QuizQuestion> =
        all.sortedBy { it.id }.shuffled(Random(20261228)).take(10)

    /** The demo quiz gets questions 4 and 8 wrong, so the score is 80%. */
    fun answersWrong(index: Int) = index == 3 || index == 7
}
