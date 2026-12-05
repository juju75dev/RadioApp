package com.example.radioapp.core.designsystem.token

import androidx.compose.ui.unit.dp

/** Dimensions et rythme de `PlayingIndicator` : une valeur par barre, de gauche à droite. */
object PlayingIndicatorTokens {
    val barWidth = 4.dp
    val barSpacing = 3.dp
    val height = 20.dp
    val barRadius = 2.dp

    /** Hauteur des barres à l'arrêt, en fraction de [height]. */
    val restFractions = listOf(0.4f, 0.7f, 0.5f)

    /** Les barres oscillent entre cette fraction de [height] et la hauteur maximale. */
    const val minAnimatedFraction = 0.3f

    /** Durée d'une montée ; des durées différentes évitent que les barres bougent en phase. */
    val durationsMillis = listOf(450, 600, 520)

    /** Avance donnée à chaque barre au démarrage, pour qu'elles ne partent pas toutes du même point. */
    val startOffsetsMillis = listOf(0, 200, 350)
}
