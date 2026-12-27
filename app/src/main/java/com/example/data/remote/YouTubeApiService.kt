package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface YouTubeApiService {

    @GET("search")
    suspend fun search(
        @Query("part") part: String = "snippet",
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 25,
        @Query("order") order: String = "relevance",
        @Query("regionCode") regionCode: String? = null,
        @Query("relevanceLanguage") relevanceLanguage: String? = null,
        @Query("videoCategoryId") videoCategoryId: String? = null,
        @Query("videoDuration") videoDuration: String? = null,
        @Query("videoType") videoType: String? = null,
        @Query("publishedAfter") publishedAfter: String? = null,
        @Query("pageToken") pageToken: String? = null,
        @Query("key") apiKey: String
    ): YtSearchResponse

    @GET("videos")
    suspend fun getVideos(
        @Query("part") part: String = "snippet,contentDetails,statistics",
        @Query("id") ids: String? = null,
        @Query("chart") chart: String? = null,
        @Query("regionCode") regionCode: String? = null,
        @Query("videoCategoryId") videoCategoryId: String? = null,
        @Query("maxResults") maxResults: Int? = null,
        @Query("pageToken") pageToken: String? = null,
        @Query("key") apiKey: String
    ): YtVideosResponse

    @GET("channels")
    suspend fun getChannels(
        @Query("part") part: String = "snippet,contentDetails,statistics,brandingSettings",
        @Query("id") id: String? = null,
        @Query("forHandle") forHandle: String? = null,
        @Query("forUsername") forUsername: String? = null,
        @Query("key") apiKey: String
    ): YtChannelsResponse

    @GET("playlistItems")
    suspend fun getPlaylistItems(
        @Query("part") part: String = "contentDetails",
        @Query("playlistId") playlistId: String,
        @Query("maxResults") maxResults: Int = 15,
        @Query("key") apiKey: String
    ): YtPlaylistItemsResponse
}
