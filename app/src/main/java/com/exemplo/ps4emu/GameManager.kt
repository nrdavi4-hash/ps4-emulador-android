package com.exemplo.ps4emu

class GameManager {

private val games = mutableListOf<Game>()

init {
    games.add(
        Game(
            name = "Jogo de exemplo",
            path = "",
            format = "PKG"
        )
    )
}

fun addGame(game: Game) {
    games.add(game)
}

fun getGames(): List<Game> {
    return games.toList()
}

fun removeGame(game: Game) {
    games.remove(game)
}

fun clearGames() {
    games.clear()
}

}
