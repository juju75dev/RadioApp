package com.example.radioapp.core.player

interface MediaLibraryProvider {
    val id: String

    suspend fun title(): String
    suspend fun items(): Result<List<PlayableMedia>>
}
data class MediaFolder(val id: String, val title: String)

class MediaLibrary(private val providers: List<MediaLibraryProvider>) {
    private val loaded = mutableMapOf<String, List<PlayableMedia>>()

    suspend fun folders(): List<MediaFolder> = providers.map { MediaFolder(it.id, it.title()) }

    suspend fun folder(folderId: String): MediaFolder? =
        providers.firstOrNull { it.id == folderId }?.let { MediaFolder(it.id, it.title()) }

    suspend fun items(folderId: String): Result<List<PlayableMedia>> {
        val provider = providers.firstOrNull { it.id == folderId }
            ?: return Result.failure(NoSuchElementException("Dossier inconnu : $folderId"))
        return provider.items().onSuccess { loaded[folderId] = it }
    }

    suspend fun find(mediaId: String): PlayableMedia? {
        loaded.values.firstNotNullOfOrNull { items -> items.firstOrNull { it.id == mediaId } }?.let { return it }
        return providers
            .filter { it.id !in loaded }
            .firstNotNullOfOrNull { provider ->
                items(provider.id).getOrNull()?.firstOrNull { it.id == mediaId }
            }
    }
}
