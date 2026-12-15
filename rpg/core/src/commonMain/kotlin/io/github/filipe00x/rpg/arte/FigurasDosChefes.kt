package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.historia.Chefe

/**
 * Os chefes de corpo inteiro, desenhados em ferramentas/arte/figuras.py na grade de [LADO]×[LADO] e
 * exportados sem o fundo para [DesenhosDosChefes]: a apresentação antes da luta desenha o fundo dela.
 */
object FigurasDosChefes {
    /** O lado da grade dos desenhos. */
    const val LADO = 128

    /** A figura de [chefe], com o deslocamento dela na grade. */
    fun de(chefe: Chefe): Peca = when (chefe) {
        Chefe.RHAZOR -> DesenhosDosChefes.RHAZOR
        Chefe.LEONEL -> DesenhosDosChefes.LEONEL
        Chefe.SKARNA -> DesenhosDosChefes.SKARNA
        Chefe.KARZOG -> DesenhosDosChefes.KARZOG
        Chefe.BULGOR -> DesenhosDosChefes.BULGOR
        Chefe.VESSA -> DesenhosDosChefes.VESSA
        Chefe.VORAG -> DesenhosDosChefes.VORAG
        Chefe.KOBRIX -> DesenhosDosChefes.KOBRIX
        Chefe.MIDRA -> DesenhosDosChefes.MIDRA
        Chefe.MAMRAK -> DesenhosDosChefes.MAMRAK
        Chefe.SERAPHEL -> DesenhosDosChefes.SERAPHEL
        Chefe.VARION -> DesenhosDosChefes.VARION
        Chefe.LUCENDRA -> DesenhosDosChefes.LUCENDRA
        Chefe.DIABOLUS -> DesenhosDosChefes.DIABOLUS
    }

    /**
     * Os olhos de [chefe] (ou o que faz as vezes deles, como o olho de luz do Varion; o Leonel tem um
     * olho azul de gente e um em brasa), na grade de [LADO]×[LADO], com x e y seguidos. São a única coisa
     * acesa na silhueta, antes do clarão.
     */
    fun olhos(chefe: Chefe): IntArray = when (chefe) {
        Chefe.RHAZOR -> DesenhosDosChefes.OLHOS_RHAZOR
        Chefe.LEONEL -> DesenhosDosChefes.OLHOS_LEONEL
        Chefe.SKARNA -> DesenhosDosChefes.OLHOS_SKARNA
        Chefe.KARZOG -> DesenhosDosChefes.OLHOS_KARZOG
        Chefe.BULGOR -> DesenhosDosChefes.OLHOS_BULGOR
        Chefe.VESSA -> DesenhosDosChefes.OLHOS_VESSA
        Chefe.VORAG -> DesenhosDosChefes.OLHOS_VORAG
        Chefe.KOBRIX -> DesenhosDosChefes.OLHOS_KOBRIX
        Chefe.MIDRA -> DesenhosDosChefes.OLHOS_MIDRA
        Chefe.MAMRAK -> DesenhosDosChefes.OLHOS_MAMRAK
        Chefe.SERAPHEL -> DesenhosDosChefes.OLHOS_SERAPHEL
        Chefe.VARION -> DesenhosDosChefes.OLHOS_VARION
        Chefe.LUCENDRA -> DesenhosDosChefes.OLHOS_LUCENDRA
        Chefe.DIABOLUS -> DesenhosDosChefes.OLHOS_DIABOLUS
    }
}
