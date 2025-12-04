package com.example.project2app.model

data class SeasonData(
    val seasonName: String,
    val palette: List<String>,   // hex colors like "#FFAA00"
    val lookFor: String,
    val avoid: String
)