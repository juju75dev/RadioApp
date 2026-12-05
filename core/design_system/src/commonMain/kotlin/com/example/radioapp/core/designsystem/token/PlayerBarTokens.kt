package com.example.radioapp.core.designsystem.token

import androidx.compose.ui.unit.dp

/** Dimensions de `PlayerBar`. */
object PlayerBarTokens {
    val minHeight = 64.dp
    val horizontalPadding = 16.dp
    val verticalPadding = 8.dp
    val cornerRadius = 16.dp
    val shadowElevation = 6.dp
    val tonalElevation = 3.dp

    /** Loader qui remplace l'icône lecture/pause pendant la mise en mémoire tampon (même taille que les icônes). */
    val loaderSize = 24.dp
    val loaderStrokeWidth = 2.dp

    /** Écart avec les bords de l'écran (gauche, droite, bas) : la barre flotte au-dessus du contenu. */
    val floatingMargin = 16.dp
}
