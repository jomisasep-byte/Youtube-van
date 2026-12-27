package com.example.util

import com.example.model.ChannelProfile
import com.example.model.ContentIdeaBundle
import com.example.model.KeywordInsight
import com.example.model.SeoAuditResult
import com.example.model.SeoCriterion
import com.example.model.VideoItem
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

object ShinobiAnalytics {

    private val stopWords = setOf(
        "the", "and", "for", "with", "that", "this", "from", "you", "your", "are", "was", "were",
        "how", "what", "why", "when", "who", "yang", "dan", "ini", "itu", "untuk", "dengan", "dari",
        "pada", "adalah", "bisa", "cara", "ke", "di", "akan", "atau", "dalam", "ada", "official", "video"
    )

    fun formatCompact(value: Long): String {
        val absVal = abs(value)
        return when {
            absVal >= 1_000_000_000L -> DecimalFormat("#.#").format(value / 1_000_000_000.0) + "B"
            absVal >= 1_000_000L -> DecimalFormat("#.#").format(value / 1_000_000.0) + "M"
            absVal >= 1_000L -> DecimalFormat("#.#").format(value / 1_000.0) + "K"
            else -> DecimalFormat("#,###").format(value)
        }
    }

    fun formatNumber(value: Long): String = DecimalFormat("#,###").format(value)

    fun parseIsoDurationSeconds(iso: String?): Long {
        if (iso.isNullOrBlank()) return 0L
        val regex = Regex("PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?")
        val match = regex.find(iso) ?: return 0L
        val hours = match.groupValues[1].toLongOrNull() ?: 0L
        val minutes = match.groupValues[2].toLongOrNull() ?: 0L
        val seconds = match.groupValues[3].toLongOrNull() ?: 0L
        return hours * 3600L + minutes * 60L + seconds
    }

    fun formatDuration(seconds: Long): String {
        if (seconds <= 0L) return "LIVE / --"
        val h = seconds / 3600L
        val m = (seconds % 3600L) / 60L
        val s = seconds % 60L
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%d:%02d", m, s)
    }

    fun formatPublishedDate(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = parser.parse(iso.take(19)) ?: return iso.take(10)
            SimpleDateFormat("dd MMM yyyy", Locale.US).format(parsed)
        } catch (_: Exception) {
            iso.take(10)
        }
    }

    fun computePublishedAfterIso(preset: String): String? {
        val now = System.currentTimeMillis()
        val deltaMs = when (preset) {
            "24h" -> 86_400_000L
            "7d" -> 7L * 86_400_000L
            "30d" -> 30L * 86_400_000L
            "90d" -> 90L * 86_400_000L
            "1y" -> 365L * 86_400_000L
            else -> return null
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(now - deltaMs))
    }

    fun extractVideoId(input: String): String? {
        val trimmed = input.trim()
        if (Regex("^[a-zA-Z0-9_-]{11}$").matches(trimmed)) return trimmed
        val patterns = listOf(
            Regex("[?&]v=([a-zA-Z0-9_-]{11})"),
            Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
            Regex("youtube\\.com/shorts/([a-zA-Z0-9_-]{11})"),
            Regex("youtube\\.com/embed/([a-zA-Z0-9_-]{11})"),
            Regex("youtube\\.com/live/([a-zA-Z0-9_-]{11})")
        )
        return patterns.firstNotNullOfOrNull { it.find(trimmed)?.groupValues?.getOrNull(1) }
    }

    fun estimateUploadFrequency(videos: List<VideoItem>): String {
        if (videos.size < 2) return "Insufficient data"
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val dates = videos.mapNotNull {
            runCatching { parser.parse(it.publishedAt.take(19))?.time }.getOrNull()
        }.sorted()
        if (dates.size < 2) return "Insufficient data"
        val spanDays = ((dates.last() - dates.first()) / 86_400_000.0).coerceAtLeast(1.0)
        val perWeek = ((dates.size - 1) / spanDays) * 7.0
        return when {
            perWeek >= 7.0 -> String.format(Locale.US, "%.1f videos/day", perWeek / 7.0)
            perWeek >= 1.0 -> String.format(Locale.US, "%.1f videos/week", perWeek)
            else -> String.format(Locale.US, "%.1f videos/month", perWeek * 4.3)
        }
    }

    fun extractKeywordsFromVideos(videos: List<VideoItem>, maxItems: Int = 18): List<String> {
        val counts = mutableMapOf<String, Int>()
        videos.forEach { video ->
            video.tags.forEach { tag ->
                val clean = tag.trim().lowercase(Locale.US)
                if (clean.length in 3..32) counts[clean] = (counts[clean] ?: 0) + 3
            }
            video.title.split(Regex("[^a-zA-Z0-9]+"))
                .map { it.lowercase(Locale.US) }
                .filter { it.length >= 3 && it !in stopWords }
                .forEach { word -> counts[word] = (counts[word] ?: 0) + 1 }
        }
        return counts.entries.sortedByDescending { it.value }.take(maxItems).map { it.key }
    }

    fun extractHashtags(text: String): List<String> {
        return Regex("#[a-zA-Z0-9_]+").findAll(text).map { it.value }.distinct().toList()
    }

    fun calculateSeoAudit(
        title: String,
        primaryKeyword: String,
        secondaryKeywords: List<String>,
        description: String,
        tags: List<String>,
        thumbnailWidth: Int = 0,
        thumbnailHeight: Int = 0,
        videoId: String? = null
    ): SeoAuditResult {
        val cleanTitle = title.trim()
        val cleanPrimary = primaryKeyword.trim().lowercase(Locale.US)
        val cleanDesc = description.trim()
        val lowerTitle = cleanTitle.lowercase(Locale.US)
        val lowerDesc = cleanDesc.lowercase(Locale.US)
        val hashtags = extractHashtags(cleanDesc)

        // 1. Title Strength (20 pts)
        val titleLen = cleanTitle.length
        val titleScore = when {
            titleLen in 45..70 -> 20
            titleLen in 35..80 -> 15
            titleLen in 20..95 -> 10
            titleLen > 0 -> 5
            else -> 0
        }
        val titleCriterion = SeoCriterion(
            label = "Title Length & Clarity",
            score = titleScore,
            maxScore = 20,
            status = statusFor(titleScore, 20),
            detail = "$titleLen characters (sweet spot: 45–70 chars)",
            recommendation = if (titleScore < 20) "Adjust title to 45–70 characters so it stays fully visible on mobile and desktop search." else "Strong title length for YouTube search display."
        )

        // 2. Primary Keyword Placement (20 pts)
        val primaryScore = when {
            cleanPrimary.isEmpty() -> 8
            lowerTitle.startsWith(cleanPrimary) -> 20
            lowerTitle.contains(cleanPrimary) -> 16
            cleanPrimary.split(" ").all { it.isNotBlank() && lowerTitle.contains(it) } -> 12
            else -> 4
        }
        val primaryCriterion = SeoCriterion(
            label = "Primary Keyword Alignment",
            score = primaryScore,
            maxScore = 20,
            status = statusFor(primaryScore, 20),
            detail = if (cleanPrimary.isEmpty()) "No primary keyword specified"
            else if (lowerTitle.contains(cleanPrimary)) "Found inside title"
            else "Missing exact match in title",
            recommendation = if (primaryScore < 20 && cleanPrimary.isNotEmpty())
                "Place \"$primaryKeyword\" near the beginning of your title for stronger topical relevance."
            else if (cleanPrimary.isEmpty()) "Enter a target primary keyword to audit exact placement."
            else "Primary keyword is positioned strongly at the start of the title."
        )

        // 3. Description Structure (20 pts)
        val descScore = (if (cleanDesc.length >= 250) 8 else if (cleanDesc.length >= 100) 5 else if (cleanDesc.isNotEmpty()) 2 else 0) +
            (if (cleanPrimary.isNotEmpty() && lowerDesc.take(200).contains(cleanPrimary)) 6 else 0) +
            (if (cleanDesc.contains("http") || cleanDesc.contains("\n")) 3 else 0) +
            (if (Regex("\\d{1,2}:\\d{2}").containsMatchIn(cleanDesc)) 3 else 0)
        val descCriterion = SeoCriterion(
            label = "Description Depth & Structure",
            score = descScore.coerceAtMost(20),
            maxScore = 20,
            status = statusFor(descScore, 20),
            detail = "${cleanDesc.length} chars • ${if (Regex("\\d{1,2}:\\d{2}").containsMatchIn(cleanDesc)) "Has chapters" else "No chapters"}",
            recommendation = if (descScore < 16) "Write 250+ characters, repeat the primary keyword in the first 2 lines, and add timestamps/chapters." else "Well-structured description with strong semantic context."
        )

        // 4. Tags Coverage (15 pts)
        val cleanTags = tags.map { it.trim() }.filter { it.isNotBlank() }
        val tagsTotalChars = cleanTags.sumOf { it.length }
        val tagScore = when {
            cleanTags.size >= 8 && tagsTotalChars in 120..480 -> 15
            cleanTags.size >= 5 -> 11
            cleanTags.isNotEmpty() -> 7
            else -> 0
        }
        val tagCriterion = SeoCriterion(
            label = "Tags Coverage",
            score = tagScore,
            maxScore = 15,
            status = statusFor(tagScore, 15),
            detail = "${cleanTags.size} tags ($tagsTotalChars chars)",
            recommendation = if (tagScore < 12) "Add 8–15 focused tags mixing exact primary keywords, synonyms, and niche terms." else "Healthy tag coverage without stuffing."
        )

        // 5. Hashtags & Secondary Keywords (15 pts)
        val secMatches = secondaryKeywords.count { kw ->
            val k = kw.trim().lowercase(Locale.US)
            k.isNotBlank() && (lowerTitle.contains(k) || lowerDesc.contains(k))
        }
        val secScore = (when {
            hashtags.size in 2..5 -> 8
            hashtags.size == 1 -> 5
            hashtags.size > 5 -> 4
            else -> 0
        }) + when {
            secondaryKeywords.isEmpty() -> 4
            secMatches >= 3 -> 7
            secMatches >= 1 -> 4
            else -> 1
        }
        val secCriterion = SeoCriterion(
            label = "Hashtags & Supporting Keywords",
            score = secScore.coerceAtMost(15),
            maxScore = 15,
            status = statusFor(secScore, 15),
            detail = "${hashtags.size} hashtags • $secMatches/${secondaryKeywords.size} supporting matched",
            recommendation = if (secScore < 12) "Use 2–5 relevant hashtags in the description and weave supporting keywords naturally into your copy." else "Balanced hashtag and supporting keyword coverage."
        )

        // 6. Thumbnail Readiness (10 pts)
        val thumbScore = when {
            thumbnailWidth >= 1280 -> 10
            thumbnailWidth >= 640 -> 8
            thumbnailWidth >= 480 -> 6
            thumbnailWidth > 0 -> 4
            else -> 5 // Unknown / manual audit mode
        }
        val thumbCriterion = SeoCriterion(
            label = "Thumbnail Resolution",
            score = thumbScore,
            maxScore = 10,
            status = statusFor(thumbScore, 10),
            detail = if (thumbnailWidth > 0) "${thumbnailWidth}x${thumbnailHeight}px" else "Not fetched (manual mode)",
            recommendation = if (thumbnailWidth in 1..1279) "Upload a 1280x720 (16:9) high-contrast thumbnail for crisp HD rendering across feeds." else "Ensure bold contrast, large readable focal text (max 3–4 words), and clear subject."
        )

        val criteria = listOf(titleCriterion, primaryCriterion, descCriterion, tagCriterion, secCriterion, thumbCriterion)
        val total = criteria.sumOf { it.score }.coerceIn(0, 100)
        val grade = when {
            total >= 90 -> "S-RANK"
            total >= 80 -> "A-RANK"
            total >= 65 -> "B-RANK"
            total >= 50 -> "C-RANK"
            else -> "D-RANK"
        }
        val fixes = criteria.filter { it.score < (it.maxScore * 0.85).roundToInt() }.map { it.recommendation }.ifEmpty {
            listOf("Metadata passes all computed checks. Test thumbnail CTR and retention hook in the first 15 seconds.")
        }

        return SeoAuditResult(
            targetTitle = cleanTitle.ifEmpty { "Untitled Video" },
            primaryKeyword = primaryKeyword,
            totalScore = total,
            grade = grade,
            criteria = criteria,
            topFixes = fixes,
            videoId = videoId
        )
    }

    private fun statusFor(score: Int, max: Int): String {
        val ratio = if (max > 0) score.toFloat() / max else 0f
        return when {
            ratio >= 0.85f -> "Strong"
            ratio >= 0.55f -> "Fair"
            else -> "Needs Work"
        }
    }

    fun buildKeywordInsight(query: String, videos: List<VideoItem>): KeywordInsight {
        val avgViews = if (videos.isNotEmpty()) videos.map { it.viewCount }.average().toLong() else 0L
        val sortedViews = videos.map { it.viewCount }.sorted()
        val medianViews = if (sortedViews.isNotEmpty()) sortedViews[sortedViews.size / 2] else 0L
        val avgEng = if (videos.isNotEmpty()) videos.map { it.engagementRate }.average() else 0.0

        val qLower = query.trim().lowercase(Locale.US)
        val exactMatchRatio = if (videos.isNotEmpty()) {
            videos.count { it.title.lowercase(Locale.US).contains(qLower) }.toDouble() / videos.size
        } else 0.0

        val highViewCount = videos.count { it.viewCount >= 100_000L }
        val competitionRatio = if (videos.isNotEmpty()) highViewCount.toDouble() / videos.size else 0.0
        val competition = when {
            competitionRatio >= 0.65 && exactMatchRatio >= 0.5 -> "High"
            competitionRatio >= 0.35 -> "Medium"
            else -> "Low"
        }

        val relevance = ((exactMatchRatio * 65.0) + (if (videos.isNotEmpty()) 25.0 else 0.0) + (if (avgEng >= 3.0) 10.0 else avgEng * 3.0)).roundToInt().coerceIn(0, 100)
        val opportunity = (
            (1.0 - competitionRatio) * 45.0 +
                (avgEng.coerceAtMost(8.0) / 8.0) * 30.0 +
                (if (medianViews > 5_000L) 25.0 else (medianViews / 5_000.0) * 25.0)
            ).roundToInt().coerceIn(0, 100)

        val extracted = extractKeywordsFromVideos(videos, 24)
            .filter { it != qLower && !qLower.contains(it) }

        val related = extracted.take(10)
        val variations = listOf(
            "$query tutorial",
            "$query tips",
            "$query 2026",
            "best $query",
            "$query for beginners",
            "$query guide",
            "$query breakdown",
            "$query shorts"
        )
        val longTail = extracted.take(5).map { "$query $it step by step" } + listOf(
            "how to master $query fast",
            "complete $query workflow explained",
            "$query mistakes beginners make"
        )
        val questions = listOf(
            "What is the best way to start $query?",
            "How does $query work in 2026?",
            "Why is $query trending right now?",
            "Can beginners learn $query quickly?",
            "Which $query strategy gets better retention?"
        )
        val titleIdeas = listOf(
            "$query Explained in 10 Minutes (Full Guide)",
            "7 $query Secrets Most Creators Miss",
            "I Tested $query — Here Is What Actually Worked",
            "$query for Beginners: Step-by-Step Roadmap",
            "Avoid These 5 Common $query Mistakes"
        )

        val clusters = linkedMapOf<String, List<String>>(
            "Educational / How-To" to variations.filter { it.contains("tutorial") || it.contains("guide") || it.contains("beginner") },
            "Listicle / Quick Wins" to listOf("top 5 $query", "best $query", "$query tips", "$query shorts"),
            "Deep Analysis" to related.take(4).map { "$query vs $it" }
        )

        return KeywordInsight(
            query = query,
            sampleSize = videos.size,
            avgViews = avgViews,
            medianViews = medianViews,
            avgEngagementPct = avgEng,
            competitionLevel = competition,
            opportunityScore = opportunity,
            relevanceScore = relevance,
            relatedKeywords = related,
            variations = variations,
            longTailKeywords = longTail,
            questions = questions,
            titleIdeas = titleIdeas,
            nicheClusters = clusters,
            sampleVideos = videos
        )
    }

    fun buildContentIdeas(seed: String, sampleVideos: List<VideoItem> = emptyList(), channel: ChannelProfile? = null): ContentIdeaBundle {
        val extracted = extractKeywordsFromVideos(sampleVideos, 12)
        val topTag = extracted.firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Pro Strategy"
        val channelHook = channel?.let { "Inspired by ${it.title}'s niche" } ?: "Focused on search & browse intent"
        val cleanSeed = seed.trim().ifEmpty { channel?.title ?: "YouTube Growth" }

        val titles = listOf(
            "$cleanSeed: Complete Beginner to Pro Guide",
            "5 $cleanSeed Mistakes Holding Your Views Back",
            "$cleanSeed vs $topTag — Which Works Better?",
            "My Exact $cleanSeed Workflow (Real Breakdown)",
            "Why $cleanSeed Is Growing Right Now — Analysis",
            "7 Quick $cleanSeed Tips You Can Apply Today"
        )
        val concepts = listOf(
            "Tutorial Walkthrough — Show step-by-step execution with visual callouts and clear chapters ($channelHook).",
            "Case Study Breakdown — Compare 2 real examples found during research and highlight what drove engagement.",
            "Myth vs Reality — Address common questions around $cleanSeed in a tight 6–8 minute pace.",
            "Short-Form Teaser — Turn the single strongest insight into a punchy 45-second YouTube Short pointing to the long video."
        )
        val recKeywords = (listOf(cleanSeed) + extracted.take(8)).distinct()
        val hashtags = recKeywords.take(5).map { "#" + it.replace(Regex("[^a-zA-Z0-9]"), "") }.filter { it.length > 2 }
        val descTemplate = """
            In this video, we break down $cleanSeed with practical steps, examples, and key takeaways.

            Chapters:
            0:00 Hook & Overview
            0:45 Core $cleanSeed Fundamentals
            3:00 Step-by-Step Strategy
            6:15 Mistakes to Avoid
            8:00 Final Checklist

            Topics covered: ${recKeywords.joinToString(", ")}

            ${hashtags.joinToString(" ")}
        """.trimIndent()
        val seriesPlan = listOf(
            "Part 1: Foundations of $cleanSeed (Search-focused evergreen guide)",
            "Part 2: Tools & Setup for $cleanSeed (Comparison & recommendations)",
            "Part 3: Real Case Study & Optimization ($topTag spotlight)",
            "Part 4: Viewer Q&A & Advanced $cleanSeed Tactics"
        )

        return ContentIdeaBundle(
            seedKeyword = cleanSeed,
            titleIdeas = titles,
            videoConcepts = concepts,
            descriptionTemplate = descTemplate,
            hashtags = hashtags,
            seriesPlan = seriesPlan,
            recommendedKeywords = recKeywords
        )
    }

    fun compareCompetitorSummary(channels: List<ChannelProfile>): List<String> {
        if (channels.isEmpty()) return emptyList()
        val notes = mutableListOf<String>()
        val topSub = channels.maxByOrNull { it.subscriberCount }
        val topAvg = channels.maxByOrNull { it.averageViewsRecent }
        val topUploads = channels.maxByOrNull { it.videoCount }
        topSub?.let { notes.add("Largest audience: ${it.title} (${formatCompact(it.subscriberCount)} subscribers).") }
        topAvg?.let { notes.add("Strongest average views per video: ${it.title} (~${formatCompact(it.averageViewsRecent)} views/video).") }
        topUploads?.let { notes.add("Most prolific catalog: ${it.title} (${formatNumber(it.videoCount)} public uploads).") }
        val sharedKeywords = channels.flatMap { it.keywords }.groupingBy { it.lowercase(Locale.US) }
            .eachCount().filter { it.value >= 2 }.keys.take(6)
        if (sharedKeywords.isNotEmpty()) {
            notes.add("Shared niche keywords across competitors: ${sharedKeywords.joinToString(", ")}.")
        }
        return notes
    }
}
