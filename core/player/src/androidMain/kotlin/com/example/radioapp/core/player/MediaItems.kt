package com.example.radioapp.core.player

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

internal fun PlayableMedia.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id)
    .setUri(url)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(subtitle)
            .setIsPlayable(true)
            .setIsBrowsable(false)
            .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
            .apply { artwork?.let { setArtworkData(it, MediaMetadata.PICTURE_TYPE_FRONT_COVER) } }
            .build(),
    )
    .build()

internal fun MediaItem.toPlayableMedia() = PlayableMedia(
    id = mediaId,
    url = localConfiguration?.uri?.toString().orEmpty(),
    title = mediaMetadata.title?.toString().orEmpty(),
    subtitle = mediaMetadata.artist?.toString(),
)

internal fun MediaFolder.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setIsPlayable(false)
            .setIsBrowsable(true)
            .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_RADIO_STATIONS)
            .build(),
    )
    .build()
