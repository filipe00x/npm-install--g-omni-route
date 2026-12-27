package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import io.github.filipe00x.rpg.mundo.TipoDeObjeto

/**
 * As sombras que as coisas do mapa fazem no chão. A luz vem do alto, à esquerda: a sombra de cada coisa cai para a
 * direita e para a frente, com a silhueta dela; a parede dos lugares fechados escurece o pé dela. Fica pronto uma vez por
 * mapa, num ponto a cada [CamadaDeLuz.CELULA] pixels, e a [CamadaDeLuz] usa.
 */
internal class SombrasDoMapa(private val mapa: MapaRegiao, passageiros: List<ObjetoNoMapa>) {
    private val w = mapa.terreno.colunas * TILE / C
    private val h = mapa.terreno.linhas * TILE / C
    private val sombra = ByteArray(w * h)

    /** A força da sombra no ponto ([x], [y]) do mapa, de 0 a 1. */
    fun em(x: Int, y: Int): Float {
        if (x < 0 || y < 0) return 0f
        val c = x / C
        val l = y / C
        return if (c >= w || l >= h) 0f else sombra[l * w + c] / 127f
    }

    init {
        if (mapa.interior) paredes() else plantas()
        // De trás para a frente: quem está na frente cobre a sombra de quem está atrás.
        for (o in (mapa.objetos + passageiros).sortedBy { it.baseY }) {
            if (o.noChao || o.tipo == TipoDeObjeto.PONTE) continue
            cobrir(o)
            if (!mapa.interior) projetar(o) else if (o.tipo != TipoDeObjeto.CERCA) projetar(o, curta = true)
        }
        borrar()
        borrar()
    }

    private fun por(x: Int, y: Int, forca: Int) {
        val c = x / C
        val l = y / C
        if (x < 0 || y < 0 || c >= w || l >= h) return
        val i = l * w + c
        if (sombra[i] < forca) sombra[i] = forca.toByte()
    }

    /** O desenho de [o] tapa a sombra que caía atrás dele. */
    private fun cobrir(o: ObjetoNoMapa) {
        val s = o.sprite
        for (y in 0 until s.altura step C) for (x in 0 until s.largura step C) {
            if (Cor.alfa(s[x, y]) != 0xFF) continue
            val c = (o.x + x) / C
            val l = (o.y + y) / C
            if (o.x + x < 0 || o.y + y < 0 || c >= w || l >= h) continue
            val i = l * w + c
            sombra[i] = (sombra[i] * 2 / 5).toByte()
        }
    }

    private fun projetar(o: ObjetoNoMapa, curta: Boolean = false) {
        val s = o.sprite
        val deitada = if (curta) DE_DENTRO else PARA_O_LADO
        val forca = if (curta) 70 else CHEIA
        if (o.larguraTiles >= 3 && o.tipo == TipoDeObjeto.CASA || o.larguraTiles >= 4) {
            // Um prédio: a planta dele arrastada pela altura das paredes.
            val alto = minOf(s.altura - o.alturaTiles * TILE / 2, 40).coerceAtLeast(18)
            val fundo = minOf(o.alturaTiles * TILE, 40)
            val x0 = o.x + 3
            val x1 = o.x + s.largura - 3
            for (k in 0..alto step 2) {
                val dx = (k * deitada).toInt()
                val dy = (k * PARA_A_FRENTE).toInt()
                for (y in o.baseY - fundo + 10 + dy until o.baseY + dy step C) {
                    // Só a faixa nova de cada passo: a da direita e a da frente.
                    for (x in maxOf(x0, x1 - 6) + dx until x1 + dx step C) por(x, y, forca)
                }
                for (x in x0 + dx until x1 + dx step C) por(x, o.baseY + dy, forca)
            }
            return
        }
        for (y in 0 until s.altura) {
            val alto = s.altura - 1 - y
            val dx = (alto * deitada).toInt()
            val dy = (alto * PARA_A_FRENTE).toInt()
            for (x in 0 until s.largura step C) if (Cor.alfa(s[x, y]) == 0xFF) por(o.x + x + dx, o.baseY - 2 + dy, forca)
        }
    }

    /** O pé das paredes: escuro embaixo da face e, mais fraco, ao lado dela. */
    private fun paredes() {
        val t = mapa.terreno
        fun parede(c: Int, l: Int) = c < 0 || l < 0 || c >= t.colunas || l >= t.linhas || t[c, l] == Solo.PAREDE
        for (l in 0 until t.linhas) for (c in 0 until t.colunas) {
            if (t[c, l] == Solo.PAREDE || t[c, l] == Solo.ABISMO) continue
            val norte = parede(c, l - 1)
            val oeste = parede(c - 1, l)
            val leste = parede(c + 1, l)
            if (!norte && !oeste && !leste) continue
            for (y in 0 until TILE step C) for (x in 0 until TILE step C) {
                var f = 0f
                if (norte) f = maxOf(f, 1f - y / 15f)
                if (oeste) f = maxOf(f, 0.85f - x / 11f)
                if (leste) f = maxOf(f, 0.5f - (TILE - 1 - x) / 11f)
                if (f > 0f) por(c * TILE + x, l * TILE + y, (f * 100).toInt())
            }
        }
    }

    /** O mato alto e as beiras altas do terreno fazem uma sombra estreita à direita. */
    private fun plantas() {
        val t = mapa.terreno
        for (l in 0 until t.linhas) for (c in 0 until t.colunas) {
            if (t[c, l] == Solo.TRIGO) continue
            if (c > 0 && t[c - 1, l] == Solo.TRIGO) for (y in 0 until TILE step C) for (x in 0 until 6 step C) por(c * TILE + x, l * TILE + y, 80 - x * 9)
            if (l > 0 && t[c, l - 1] == Solo.TRIGO) for (y in 0 until 4 step C) for (x in 0 until TILE step C) por(c * TILE + x, l * TILE + y, 80 - y * 12)
        }
    }

    /** Amacia a beira das sombras. */
    private fun borrar() {
        val antes = sombra.copyOf()
        for (l in 1 until h - 1) for (c in 1 until w - 1) {
            val i = l * w + c
            val soma = antes[i] * 4 + (antes[i - 1] + antes[i + 1] + antes[i - w] + antes[i + w]) * 2 +
                antes[i - w - 1] + antes[i - w + 1] + antes[i + w - 1] + antes[i + w + 1]
            sombra[i] = (soma / 16).toByte()
        }
    }

    companion object {
        private const val C = CamadaDeLuz.CELULA

        /** Quanto a sombra anda por pixel de altura da coisa: para a direita e para a frente. */
        const val PARA_O_LADO = 0.5f
        const val PARA_A_FRENTE = 0.17f

        /** Dentro de um prédio, a luz vem mais do alto: a sombra anda menos para o lado. */
        const val DE_DENTRO = 0.28f
        private const val CHEIA = 110
    }
}
