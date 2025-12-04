package com.example.project2app.net

data class HexRequest(val hex: String)

data class HexResponse(
    val result: ColorResult
)

data class ColorResult(
    val colorSeason: String,
    val seasons_dict: Map<String, String>? = emptyMap(),
    val compatibility: String? = null
)