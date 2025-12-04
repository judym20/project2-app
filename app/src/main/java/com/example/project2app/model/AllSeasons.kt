package com.example.project2app.model

object AllSeasons {

    val seasons: Map<String, SeasonData> = mapOf(

        // ----------------------------- SPRING -----------------------------
        "Bright Spring" to SeasonData(
            seasonName = "Bright Spring",
            palette = listOf(
                "#FF6B35", "#FFB000", "#FFE36C", "#84DCC6", "#48A9A6",
                "#4E6EE9", "#C04CFF", "#F85C9E"
            ),
            lookFor = "Fresh, warm, and lively clear colors with high brightness.",
            avoid = "Muted, dusty, or soft tones that reduce clarity."
        ),

        "True Spring" to SeasonData(
            seasonName = "True Spring",
            palette = listOf(
                "#FF8E3C", "#FFB85C", "#FFD972", "#C3E991", "#64C59D",
                "#00A5CF", "#0081A7", "#FF6EA1"
            ),
            lookFor = "Warm, vibrant colors with clear golden undertones.",
            avoid = "Cool shades or anything too muted."
        ),

        "Light Spring" to SeasonData(
            seasonName = "Light Spring",
            palette = listOf(
                "#FFB3A1", "#FFD6A5", "#FFF3B0", "#D9F8C4", "#AEE6E6",
                "#9BB1FF", "#C5A3FF", "#FBC3FF"
            ),
            lookFor = "Light, warm, delicate pastels with soft glow.",
            avoid = "Deep or heavily saturated shades."
        ),

        // ----------------------------- SUMMER -----------------------------
        "Bright Winter" to SeasonData(
            seasonName = "Bright Winter",
            palette = listOf(
                "#00C2FF", "#0099F7", "#003B99", "#A100FF", "#FF00A8",
                "#FF006E", "#00FFDA", "#E3E8FF"
            ),
            lookFor = "Icy brights, crisp jewel tones, and cool high-contrast shades.",
            avoid = "Warm, earthy, or muted tones."
        ),

        "True Winter" to SeasonData(
            seasonName = "True Winter",
            palette = listOf(
                "#0021A5", "#0047FF", "#0089FF", "#00E6F6", "#9A00F0",
                "#C6007E", "#FF0035", "#E8EAFB"
            ),
            lookFor = "Clear, cool colors with bold contrast and icy clarity.",
            avoid = "Warm undertones or murky muted colors."
        ),

        "Dark Winter" to SeasonData(
            seasonName = "Dark Winter",
            palette = listOf(
                "#340068", "#5E2BFF", "#004E89", "#008A9A", "#00916E",
                "#803E00", "#A8003B", "#EDE4F7"
            ),
            lookFor = "Deep, cool, and vivid shades that maintain intensity.",
            avoid = "Pale pastels or warm, dusty tones."
        ),

        // ----------------------------- AUTUMN -----------------------------
        "Soft Autumn" to SeasonData(
            seasonName = "Soft Autumn",
            palette = listOf(
                "#C08261", "#D9B18F", "#EED7C5", "#A7C4B5", "#729B79",
                "#7A6C5D", "#BFAF8F", "#E6C79C"
            ),
            lookFor = "Warm, muted, earthy tones with soft edges.",
            avoid = "Bright, clear colors or cool icy shades."
        ),

        "True Autumn" to SeasonData(
            seasonName = "True Autumn",
            palette = listOf(
                "#C46A00", "#D9842C", "#E7A65A", "#A56B46", "#7A441A",
                "#8C5E2B", "#A33F1F", "#E2C199"
            ),
            lookFor = "Rich golden hues, earthy warmth, and blended tones.",
            avoid = "Cool or overly bright shades."
        ),

        "Dark Autumn" to SeasonData(
            seasonName = "Dark Autumn",
            palette = listOf(
                "#5C3D2E", "#8A5A44", "#C07A55", "#B85D32", "#8F3A06",
                "#564733", "#3E2A1A", "#D9B08C"
            ),
            lookFor = "Deep, warm, intense shades with natural richness.",
            avoid = "Light pastels or cool crisp colors."
        ),

        // ----------------------------- SUMMER -----------------------------
        "Soft Summer" to SeasonData(
            seasonName = "Soft Summer",
            palette = listOf(
                "#A8A4BF", "#BFC7D9", "#C7D3DD", "#A8C3BC", "#89A8A0",
                "#7A8E9C", "#6B6A82", "#E4E6F1"
            ),
            lookFor = "Muted, cool, blended tones with soft transitions.",
            avoid = "Bright, warm, or intensely saturated shades."
        ),

        "True Summer" to SeasonData(
            seasonName = "True Summer",
            palette = listOf(
                "#7AA2E3", "#4F6FA5", "#A3C1DA", "#C7D7F1", "#CDA7D8",
                "#A97BBE", "#9ABBC8", "#EEF1FA"
            ),
            lookFor = "Cool, soft, gentle shades—think rosy, powdery, and blue-based.",
            avoid = "Warm golden tones or harsh brights."
        ),

        "Light Summer" to SeasonData(
            seasonName = "Light Summer",
            palette = listOf(
                "#D0E4FF", "#A8CFFF", "#C8C0FF", "#F6CFFF", "#FFE2F0",
                "#E1F7F5", "#BEE0D4", "#F3F6FF"
            ),
            lookFor = "Light, cool, airy pastels with a soft watercolor feel.",
            avoid = "Dark, deep, or strongly warm colors."
        )
    )
}