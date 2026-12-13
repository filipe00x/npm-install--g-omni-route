package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Personagem

/**
 * Os retratos 40×40 das caixas de diálogo, cada um com o fundo do lugar onde o personagem mais
 * aparece. Os desenhos ficam em [DesenhosDePersonagens], gerados por ferramentas/arte/retratos.py.
 * Quem não tem retrato (o herói, a Crônica e os personagens de poucas falas) fala só com o nome.
 */
object Retratos {
    /** O retrato de [quem], ou null se ele fala sem retrato. */
    fun de(quem: Personagem): Sprite? = when (quem) {
        Personagem.PAIMON -> Personagens.RETRATO_DEUSA
        Personagem.PIARO -> DesenhosDePersonagens.RETRATO_PIARO.sprite
        Personagem.AKARI -> DesenhosDePersonagens.RETRATO_CLARA.sprite
        Personagem.KAZAN -> DesenhosDePersonagens.RETRATO_DARIO.sprite
        Personagem.MOLL -> DesenhosDePersonagens.RETRATO_BIA.sprite
        Personagem.BERTA -> DesenhosDePersonagens.RETRATO_FARTURA.sprite
        Personagem.VO_UME -> DesenhosDePersonagens.RETRATO_VO_CIDA.sprite
        Personagem.DIABOLUS -> DesenhosDePersonagens.RETRATO_DIABOLUS.sprite
        Personagem.LOURENCO -> DesenhosDePersonagens.RETRATO_ANSELMO.sprite
        Personagem.JULIUS -> DesenhosDePersonagens.RETRATO_ELIAN.sprite
        Personagem.YUTO -> DesenhosDePersonagens.RETRATO_TITO.sprite
        Personagem.ROLANDO -> DesenhosDePersonagens.RETRATO_AURELIO.sprite
        else -> null
    }

    /** Os personagens que têm retrato, na ordem do elenco. */
    val comRetrato: List<Personagem> get() = Personagem.entries.filter { de(it) != null }

    const val LADO = 40
}
