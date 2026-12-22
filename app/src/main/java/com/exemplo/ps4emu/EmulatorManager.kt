package com.exemplo.ps4emu

class EmulatorManager {

fun checkCompatibility(): String {
    return "Nenhum núcleo de emulação instalado."
}

fun launchGame(game: Game): String {

    if (game.path.isBlank()) {
        return "Arquivo do jogo não selecionado."
    }

    return "Não existe um núcleo de PS4 compatível configurado."
}

}
