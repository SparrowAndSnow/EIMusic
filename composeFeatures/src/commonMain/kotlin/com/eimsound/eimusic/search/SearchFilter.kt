package com.eimsound.eimusic.search

/** Search result category shown on the search landing page. */
enum class SearchFilter(val key: String) {
    All("all"),
    Tracks("tracks"),
    Albums("albums"),
    Artists("artists"),
    Playlists("playlists");

    companion object {
        fun fromKey(key: String?): SearchFilter =
            entries.firstOrNull { it.key == key } ?: All
    }
}
