package com.example.a21068_fathul_mrnelson_project2.model

import com.google.gson.annotations.SerializedName

data class MuseResponse(
    val results: List<MuseJob>
)

data class MuseJob(
    val id: Int,
    val name: String,
    val contents: String,
    val company: MuseCompany,
    val categories: List<MuseCategory>,
    val levels: List<MuseLevel>,
    val locations: List<MuseLocation>
)

data class MuseCompany(
    val name: String
)

data class MuseCategory(
    val name: String
)

data class MuseLevel(
    val name: String
)

data class MuseLocation(
    val name: String
)

/**
 * Regex patterns for HTML cleaning - pre-compiled for performance
 */
private val BR_REGEX = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
private val LI_CLOSE_REGEX = Regex("</li>", RegexOption.IGNORE_CASE)
private val ALL_TAGS_REGEX = Regex("<[^>]*>")

/**
 * Extension function to convert MuseJob to our app's JobEntry
 */
fun MuseJob.toJobEntry(): JobEntry {
    // Basic HTML cleaning: remove tags and fix common entities
    // Optimized by using pre-compiled regex and minimizing string allocations
    val cleanDescription = this.contents
        .let { BR_REGEX.replace(it, "\n") }
        .let { LI_CLOSE_REGEX.replace(it, "\n") }
        .let { ALL_TAGS_REGEX.replace(it, "") }
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .trim()

    return JobEntry(
        id = this.id,
        title = this.name,
        companyName = this.company.name,
        location = this.locations.firstOrNull()?.name ?: "Remote",
        pay = "Competitive", // The Muse API doesn't usually provide pay in the main list
        tag = this.categories.firstOrNull()?.name ?: "General",
        description = cleanDescription
    )
}
