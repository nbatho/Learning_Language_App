package com.example.languagelearning.core.network

/** Preserves server order and refuses missing items or a cursor cycle. */
suspend fun <T : Any> collectPages(fetch: suspend (String?) -> Page<T>): List<T> {
    val items = mutableListOf<T>()
    val cursors = mutableSetOf<String>()
    var cursor: String? = null
    do {
        val page = fetch(cursor)
        items.addAll(page.items.requireField("items").mapRequired { it })
        cursor = page.nextCursor
        if (cursor != null && (cursor.isBlank() || !cursors.add(cursor))) throw invalidResponse("nextCursor")
    } while (cursor != null)
    return items
}
