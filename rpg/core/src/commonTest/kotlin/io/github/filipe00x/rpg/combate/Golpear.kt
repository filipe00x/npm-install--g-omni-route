package io.github.filipe00x.rpg.combate

/**
 * Um golpe normal do herói, do começo ao contato. O golpe tem preparo (de 2 a 6 quadros, conforme a arma):
 * a luta anda até ele sair e, depois, a volta da arma é largada, para o próximo golpe poder começar logo
 * (como a esquiva faz no jogo). Devolve false se o golpe nem começou (longe, sem alvo, sem linha de tiro).
 */
internal fun Batalha.golpear(comando: Comando = Comando.NADA): Boolean {
    heroi.faltaAtaque = 0f
    passo(Batalha.PASSO, comando)
    heroi.faltaAtaque = 99f
    val g = golpeDoHeroi ?: return false
    var passos = 0
    while (!g.saiu && golpeDoHeroi === g && passos++ < 60) passo(Batalha.PASSO, comando)
    if (golpeDoHeroi === g) golpes.cancelar()
    return g.saiu
}
