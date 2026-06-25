package com.thecourt.game.data.repository

data class VerdictResult(
    val score: Int,
    val correct: Boolean,
    val judgmentText: String,
    val newspaperArticle: String
)
