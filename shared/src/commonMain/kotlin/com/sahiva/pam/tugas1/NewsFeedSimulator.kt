package com.sahiva.pam.tugas1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

data class NewsItem(
    val id: Int,
    val title: String,
    val category: String,
    val summary: String?
)

sealed class FeedState {
    data object Loading : FeedState()
    data class Success(val headline: String) : FeedState()
    data class Error(val message: String) : FeedState()
}

class NewsFeedSimulator {
    private val _feedState = MutableStateFlow<FeedState>(FeedState.Loading)
    val feedState: StateFlow<FeedState> = _feedState.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val articles = listOf(
        NewsItem(1, "Kotlin Multiplatform Stabil", "Tech", "Berbagi logika bisnis dan UI lintas platform."),
        NewsItem(2, "Info Akademik ITERA", "Campus", null),
        NewsItem(3, "Coroutines dan StateFlow", "Tech", "Mengelola state reaktif secara aman.")
    )

    fun streamNews(category: String): Flow<String> = flow {
        for (article in articles) {
            delay(500)
            emit(article)
        }
    }
        .filter { it.category.equals(category, ignoreCase = true) }
        .onEach { _unreadCount.value += 1 }
        .map { article ->
            val desc = article.summary ?: "Ringkasan tidak tersedia"
            "[${article.category}] ${article.title} — $desc"
        }

    fun setLatestHeadline(text: String) {
        _feedState.value = FeedState.Success(text)
    }

    suspend fun fetchDetail(id: Int): String = withContext(Dispatchers.IO) {
        delay(1000)
        "Detail artikel #$id berhasil dimuat."
    }

    suspend fun fetchAuthor(id: Int): String = withContext(Dispatchers.IO) {
        delay(800)
        "Penulis artikel #$id: Redaksi PAM"
    }
}

fun main() = runBlocking {
    val simulator = NewsFeedSimulator()

    val stateJob = launch {
        simulator.feedState.collect { state ->
            when (state) {
                is FeedState.Loading -> println("State: Memuat feed...")
                is FeedState.Success -> println("State: ${state.headline}")
                is FeedState.Error -> println("State Error: ${state.message}")
            }
        }
    }

    simulator.streamNews("Tech").collect { berita ->
        println("Berita masuk: $berita (Unread: ${simulator.unreadCount.value})")
        simulator.setLatestHeadline(berita)
    }

    val detail = async { simulator.fetchDetail(1) }
    val author = async { simulator.fetchAuthor(1) }
    println("${detail.await()} | ${author.await()}")

    stateJob.cancel()
}