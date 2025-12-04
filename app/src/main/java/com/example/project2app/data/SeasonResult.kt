package com.example.project2app.data

data class SeasonResult(
    val seasonName: String = "",
    val lookFor: String = "",
    val avoid: String = "",
    val palette: List<String> = emptyList()
)
