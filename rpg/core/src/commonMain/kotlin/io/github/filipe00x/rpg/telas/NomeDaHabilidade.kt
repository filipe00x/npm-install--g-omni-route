package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.tomDasCinco
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.HabilidadeEmCurso
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * O nome da habilidade que acabou de sair, para o jogador ligar o golpe ao botão. No celular, uma faixa inclinada entra
 * pela esquerda com o ícone e o nome, nas cores do elemento: baixa na simples; na forte, mais alta, com letras de
 * letreiro e riscos de velocidade. No relógio, onde não sobra beira, o nome sobe miúdo da cabeça do herói. A luta não
 * para por causa dele.
 */
internal class NomeDaHabilidade(private val batalha: Batalha, private val tons: (Elemento) -> IntArray) {
    private val t get() = batalha.relogio - batalha.habilidades.saiuEm

    /** A habilidade que tem o nome na tela agora; a ult, quando começa, tira ele. */
    private fun agora(): HabilidadeEmCurso? = batalha.habilidades.ultima?.takeIf { t in 0f..dura(it.forte) && !batalha.ults.carregando }

    private fun dura(forte: Boolean) = if (forte) DURA_A_FORTE else DURA_A_SIMPLES

    /** A faixa do celular, com o alto em [topo]. [icone] dá o desenho do botão da simples (false) ou da forte (true). */
    fun faixa(p: Pincel, topo: Int, largura: Int, icone: (Boolean) -> Sprite) {
        val a = agora() ?: return
        val cs = tons(a.coreografia.elemento)
        val nome = a.habilidade.nome
        val fim = dura(a.forte)
        val corte = Cinema.corteQueCabe(nome, largura * 60 / 100, if (a.forte) 2 else 1)
        val texto = if (a.forte) Cinema.larguraDoLetreiro(nome, corte) else Fontes.normal.largura(nome)
        val alto = if (a.forte) Cinema.alturaDoLetreiro(corte.fator) + 13 else 16
        val medalha = if (a.forte) 12 else 9
        val w = 2 * medalha + texto + 16 + alto / 2
        val fora = (1f - Cinema.suave(Cinema.fase(t, 0f, ENTRA))) + Cinema.acelera(Cinema.fase(t, fim - SAI, fim))
        val x0 = (-(w + 12) * fora + 2f * t).roundToInt() - 3

        for (r in 0 until alto) {
            val n = (r + 0.5f) / alto * 2f - 1f
            val ate = x0 + w - r / 2
            val y = topo + r
            val id = r / 2
            for (x in maxOf(0, x0) until ate) {
                val k = (x - x0) / w.toFloat()
                // Os riscos correm para trás da ponta, cada um com a sua pressa.
                val risco = Cinema.sorte(id, 41).let { it * it } * 0.5f
                val s = (x + t * (150f + 220f * Cinema.sorte(id, 42))) / (34f + 60f * Cinema.sorte(id, 43)) + Cinema.sorte(id, 44) * 7f
                val v = 0.1f + 0.2f * (1f - n * n) + risco * (1f - (s - floor(s))) * (if (a.forte) 0.62f else 0.3f)
                val alfa = (if (k > 0.72f) 1f - (k - 0.72f) / 0.4f else 1f) * 236f
                p.ponto(x, y, Cor.comAlfa(tomDasCinco(cs, v), alfa.toInt()))
            }
        }
        beira(p, x0, topo - 1, w + 1, cs[3], if (a.forte) Paleta.BRANCO else cs[4])
        beira(p, x0, topo + alto, w - alto / 2 + 1, cs[2], cs[3])
        if (a.forte) beira(p, x0, topo + alto + 3, ((w - alto / 2) * Cinema.suave(Cinema.fase(t, 0.03f, 0.3f)) * 0.85f).roundToInt(), cs[3], cs[2])

        // A medalha com o desenho do botão.
        val mx = x0 + medalha + 5
        val my = topo + alto / 2
        p.circuloCheio(mx, my, medalha + 1, Cor.misturar(cs[0], Paleta.PRETO, 0.5f))
        p.circuloCheio(mx, my, medalha, cs[3])
        p.circuloCheio(mx, my, medalha - 1, cs[1])
        icone(a.forte).let { p.sprite(it, mx - it.largura / 2, my - it.altura / 2) }

        val xt = mx + medalha + 5
        if (a.forte) {
            Cinema.letreiro(p, nome, xt + texto / 2, topo + (alto - Cinema.alturaDoLetreiro(corte.fator)) / 2, corte, cs, Cinema.fase(t, 0.14f, 0.5f))
        } else {
            val f = Fontes.normal
            Componentes.textoComContorno(p, nome, xt, topo + (alto - f.alturaMaiuscula) / 2 - f.topoMaiuscula, Cor.misturar(cs[4], Paleta.BRANCO, 0.5f), f)
        }
        // A luz que acende a faixa quando ela chega.
        val clarao = 1f - abs(t - ENTRA) / 0.05f
        if (clarao > 0f) for (r in 0 until alto) {
            p.linhaH(maxOf(0, x0), topo + r, x0 + w - r / 2 - maxOf(0, x0), Cor.comAlfa(Paleta.BRANCO, (120 * clarao).toInt()))
        }
    }

    /** Um fio de 1 px com a ponta acesa. */
    private fun beira(p: Pincel, x0: Int, y: Int, w: Int, cor: Int, ponta: Int) {
        val de = maxOf(0, x0)
        val ate = x0 + w
        if (ate <= de) return
        p.linhaH(de, y, ate - de, cor)
        val aceso = minOf(18, ate - de)
        p.linhaH(ate - aceso, y, aceso, ponta)
    }

    /**
     * O nome em cima da cabeça do herói, no relógio: centrado em [cx], com o pé em [pe], sem passar de [de] a [ate]. Se
     * ele subir além de [teto] (a caixa do alvo), vai para baixo dos pés do herói, em [chao].
     * Devolve a caixa ocupada (x, y, largura, altura), para os números desviarem, ou null se não há nome agora.
     */
    fun naCabeca(p: Pincel, cx: Int, pe: Int, de: Int, ate: Int, teto: Int, chao: Int): IntArray? {
        val a = agora() ?: return null
        val fim = dura(a.forte)
        val resta = fim - t
        // No fim ele pisca duas vezes e some.
        if (resta < 0.16f && (resta * 25f).toInt() % 2 == 0) return null
        val cs = tons(a.coreografia.elemento)
        val f = if (a.forte && Fontes.normal.largura(a.habilidade.nome) + 4 <= ate - de) Fontes.normal else Fontes.mini
        val texto = if (f === Fontes.mini) a.habilidade.nome.uppercase() else a.habilidade.nome
        val w = f.largura(texto)
        val sobe = (4f * Cinema.suave(Cinema.fase(t, 0f, 0.16f))).roundToInt()
        val x = (cx - w / 2).coerceIn(de + 1, maxOf(de + 1, ate - w - 1))
        val y = (pe - sobe - f.alturaMaiuscula).let { if (it >= teto) it else chao + sobe }
        Componentes.textoComContorno(p, texto, x, y - f.topoMaiuscula, if (t < 0.07f) Paleta.BRANCO else Cor.misturar(cs[4], cs[3], 0.35f), f)
        return intArrayOf(x - 1, y - 2, w + 2, f.alturaMaiuscula + 4)
    }

    private companion object {
        const val ENTRA = 0.11f
        const val SAI = 0.15f
        const val DURA_A_SIMPLES = 0.85f
        const val DURA_A_FORTE = 1.15f
    }
}
