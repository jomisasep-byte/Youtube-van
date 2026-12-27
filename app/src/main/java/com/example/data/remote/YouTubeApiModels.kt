package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class YtSearchResponse(
    val nextPageToken: String? = null,
    val prevPageToken: String? = null,
    val pageInfo: YtPageInfo? = null,
    val items: List<YtSearchItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YtPageInfo(
    val totalResults: Int? = null,
    val resultsPerPage: Int? = null
)

@JsonClass(generateAdapter = true)
data class YtSearchItem(
    val id: YtResourceId? = null,
    val snippet: YtSnippet? = null
)

@JsonClass(generateAdapter = true)
data class YtResourceId(
    val kind: String? = null,
    val videoId: String? = null,
    val channelId: String? = null
)

@JsonClass(generateAdapter = true)
data class YtVideosResponse(
    val nextPageToken: String? = null,
    val items: List<YtVideoDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YtVideoDto(
    val id: String? = null,
    val snippet: YtSnippet? = null,
    val contentDetails: YtVideoContentDetails? = null,
    val statistics: YtVideoStatistics? = null
)

@JsonClass(generateAdapter = true)
data class YtSnippet(
    val publishedAt: String? = null,
    val channelId: String? = null,
    val title: String? = null,
    val description: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YtThumbnails? = null,
    val tags: List<String>? = null,
    val categoryId: String? = null,
    val customUrl: String? = null,
    val country: String? = null
)

@JsonClass(generateAdapter = true)
data class YtThumbnails(
    val default: YtThumb? = null,
    val medium: YtThumb? = null,
    val high: YtThumb? = null,
    val standard: YtThumb? = null,
    val maxres: YtThumb? = null
)

@JsonClass(generateAdapter = true)
data class YtThumb(
    val url: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

@JsonClass(generateAdapter = true)
data class YtVideoContentDetails(
    val duration: String? = null
)

@JsonClass(generateAdapter = true)
data class YtVideoStatistics(
    val viewCount: String? = null,
    val likeCount: String? = null,
    val commentCount: String? = null
)

@JsonClass(generateAdapter = true)
data class YtChannelsResponse(
    val items: List<YtChannelDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YtChannelDto(
    val id: String? = null,
    val snippet: YtSnippet? = null,
    val contentDetails: YtChannelContentDetails? = null,
    val statistics: YtChannelStatistics? = null,
    val brandingSettings: YtBrandingSettings? = null
)

@JsonClass(generateAdapter = true)
data class YtChannelContentDetails(
    val relatedPlaylists: YtRelatedPlaylists? = null
)

@JsonClass(generateAdapter = true)
data class YtRelatedPlaylists(
    val uploads: String? = null
)

@JsonClass(generateAdapter = true)
data class YtChannelStatistics(
    val viewCount: String? = null,
    val subscriberCount: String? = null,
    val hiddenSubscriberCount: Boolean? = null,
    val videoCount: String? = null
)

@JsonClass(generateAdapter = true)
data class YtBrandingSettings(
    val channel: YtBrandingChannel? = null
)

@JsonClass(generateAdapter = true)
data class YtBrandingChannel(
    val keywords: String? = null,
    val country: String? = null
)

@JsonClass(generateAdapter = true)
data class YtPlaylistItemsResponse(
    val nextPageToken: String? = null,
    val items: List<YtPlaylistItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YtPlaylistItemDto(
    val contentDetails: YtPlaylistContentDetails? = null
)

@JsonClass(generateAdapter = true)
data class YtPlaylistContentDetails(
    val videoId: String? = null
)

@JsonClass(generateAdapter = true)
data class YtErrorEnvelope(
    val error: YtErrorBody? = null
)

@JsonClass(generateAdapter = true)
data class YtErrorBody(
    val code: Int? = null,
    val message: String? = null
)
