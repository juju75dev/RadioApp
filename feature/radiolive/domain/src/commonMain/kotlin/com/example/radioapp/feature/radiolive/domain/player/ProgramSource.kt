package com.example.radioapp.feature.radiolive.domain.player

import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram

/** Comment obtenir le programme en cours d'une radio : `success(null)` quand elle n'en a pas, un échec pour une erreur réseau. */
fun interface ProgramSource {
    suspend fun current(): Result<RadioProgram?>
}
