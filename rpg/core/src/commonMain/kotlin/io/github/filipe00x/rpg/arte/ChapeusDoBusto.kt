package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.arte.Busto.Companion.CX
import io.github.filipe00x.rpg.arte.Busto.Companion.L
import io.github.filipe00x.rpg.arte.Busto.Companion.OURO
import io.github.filipe00x.rpg.arte.Busto.Companion.tom
import io.github.filipe00x.rpg.gfx.Cor
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/** A peça da cabeça de cada conjunto vista de frente, no busto do herói. A pedra da testa é a gema do tier. */
internal fun Busto.chapeuDoConjunto(v: Vestido) = Chapeus(this, v.tier.rampa).desenhar(v.conjunto)

private class Chapeus(private val b: Busto, private val gema: IntArray) {

    fun desenhar(c: Conjunto) = when (c) {
        Conjunto.VANGUARDA -> {
            // A cota de malha em volta do rosto e o chapéu de guerra, de aba larga.
            for (y in 10..30) for (x in 0 until L) {
                val dx = abs(x + 0.5f - CX)
                val dentro = if (y < 27) 5.9f else 0f
                if (dx in dentro..8.7f - (y - 24).coerceAtLeast(0) * 0.2f) b.p(x, y, tom(ACO, (if ((x + y) % 2 == 0) 0.62f else 0.18f) - (x - 20) / 40f))
            }
            casco(ACO, cy = 8.4f, rx = 8.2f, ry = 6.6f, ate = 11.6f)
            for (y in 2..9) b.p(20, y, ACO[if (y < 5) 3 else 2])
            aba(ACO, 11.6f, 13.4f, 2.3f)
            pedra(8)
        }
        Conjunto.CAVALEIRO -> {
            // O penacho nasce no alto e cai para trás.
            forma(-2.4f to 6f, -2f to -1f, 4f to -2f, 10f to 1f, 14f to 8f, 14.6f to 19f, 11.6f to 17f, 9.6f to 9f, 5f to 5f) { x, y -> tom(VERMELHO, 0.75f - (x - 18) / 30f - (y - 2) / 40f + (if ((x + y * 2) % 4 == 0) -0.3f else 0f)) }
            casco(ACO)
            for (y in 3..11) b.p(20, y, ACO[3])
            lados(ACO, 25, OURO)
            faixa(OURO, 12, 13, 8.8f)
            pedra(12)
        }
        Conjunto.LUNAR -> {
            casco(PRATA)
            lados(PRATA, 26, null)
            // A viseira desce em ponta entre os olhos.
            forma(-9f to 10.4f, 9f to 10.4f, 8.6f to 13.4f, 0f to 16.4f, -8.6f to 13.4f) { x, y -> if (y < 11) PRATA[3] else tom(PRATA, 0.72f - (x - 20) / 24f - (y - 12) * 0.1f) }
            // O crescente no alto.
            for (y in 0..7) for (x in 11..28) {
                val dx = x + 0.5f - CX
                if (hypot(dx, y + 0.5f - 0.6f) < 6.4f && hypot(dx, y + 0.5f + 2.2f) > 6.2f) b.p(x, y, tom(NEVE, 0.8f - dx / 16f))
            }
            pedra(8)
        }
        Conjunto.SOLAR -> {
            // Os raios da coroa.
            for ((dx, y, meia) in listOf(Triple(0f, -1.4f, 1.5f), Triple(5.4f, 0f, 1.4f), Triple(9.8f, 3.4f, 1.4f))) {
                forma(dx * 0.62f - meia to 7f, dx to y, dx * 0.62f + meia to 7f, espelho = true) { x, _ -> OURO[if (x < 20) 3 else 2] }
            }
            casco(OURO, ry = 7.4f, cy = 11f)
            lados(OURO, 27, null, fecha = 1.6f)
            faixa(CLARO, 12, 12, 8.8f)
            // O nasal protege o meio do rosto.
            for (y in 13..20) for (x in 19..20) b.p(x, y, OURO[if (x == 19) 3 else 1])
            pedra(9)
        }
        Conjunto.DRAGONARIO -> {
            forma(6.4f to 7f, 11f to 5f, 15.6f to -1f, 17.6f to 0f, 14.6f to 8f, 8f to 11f, espelho = true) { x, y -> tom(OSSO, 0.8f - (y - 0) / 14f - (if ((x + y) % 4 == 0) 0.25f else 0f)) }
            casco(OSSO, cy = 8.8f, rx = 9f, ry = 7.6f, ate = 12.4f)
            // As órbitas vazias e os dentes de cima, que mordem a testa.
            for (lado in intArrayOf(-1, 1)) bola(CX + lado * 4.6f, 7.4f, 2.2f, 1.8f) { _, _, nx, ny -> if (hypot(nx, ny) > 0.62f) 0x3A2A20 else 0x140C10 }
            for (x in 18..21) b.p(x, 10, if (x % 2 == 0) 0x3A2A20 else OSSO[1])
            for (x in 11..28) {
                val dente = (x - 11) % 3
                b.p(x, 12, OSSO[if (dente == 2) 0 else 3])
                if (dente != 2) b.p(x, 13, OSSO[2])
                if (dente == 0) b.p(x, 14, OSSO[3])
            }
            lados(ESCAMA, 24, null)
        }
        Conjunto.BOSQUE -> {
            // A galhada, com três pontas de cada lado.
            for (lado in intArrayOf(-1, 1)) for ((dx, y) in GALHADA) {
                val x = if (lado < 0) (CX - 1 - dx).toInt() else (CX + dx).toInt()
                b.p(x, y, OSSO[if (lado < 0) 3 else 2])
                b.p(x, y + 1, OSSO[1])
            }
            casco(BRONZE)
            for (y in 3..11) b.p(20, y, BRONZE[3])
            lados(BRONZE, 24, null)
            // As folhas da testa.
            for (lado in intArrayOf(-1, 1)) for (k in 0..2) bola(CX + lado * (3f + k * 2.6f), 12f - k * 0.5f, 1.9f, 1.3f) { _, _, nx, ny -> tom(FOLHA, 0.7f - nx * 0.3f - ny * 0.4f) }
            pedra(11)
        }
        Conjunto.OBSIDIANA -> {
            forma(5f to 6f, 7.4f to -1.6f, 9f to -2f, 9.4f to 7f, espelho = true) { x, y -> if (y < 1) OSSO[2] else tom(OBSIDIANA, 0.9f - (x - 20) / 40f) }
            casco(OBSIDIANA)
            lados(OBSIDIANA, 27, null, fecha = 1.8f)
            faixa(OBSIDIANA, 12, 14, 8.8f)
            // A brasa nas rachaduras.
            for ((x, y) in listOf(14 to 7, 15 to 8, 15 to 9, 16 to 10, 25 to 5, 25 to 6, 24 to 7, 25 to 8, 12 to 18, 12 to 19, 13 to 20, 27 to 20, 26 to 21, 26 to 22)) b.p(x, y, if ((x + y) % 2 == 0) 0xFF9A3C else 0xD8501C)
            for (x in 13..26) b.fig[x, 15] = Cor.misturar(b.fig[x, 15], Paleta.PRETO, 0.4f)
            pedra(11)
        }
        Conjunto.BATEDOR -> {
            // A pena, atrás do pano, e a bandana amarrada do lado.
            forma(6f to 9f, 8f to 0f, 12f to -2f, 12.4f to 2f, 9f to 10f) { x, y -> if (y < 1) 0x6A4A34 else if (x - 20 == 9) 0xC8B8A0 else 0xF8F0E4 }
            casco(BANDANA, cy = 10.2f, rx = 8.6f, ry = 7.4f, ate = 13f)
            for ((x, y) in listOf(14 to 7, 17 to 5, 21 to 6, 25 to 8, 15 to 10, 23 to 10)) b.p(x, y, 0xF8E0A8)
            faixa(BANDANA, 12, 13, 8.6f, 0.2f)
            forma(8f to 11.6f, 13f to 12f, 15f to 17f, 11f to 15f, 9f to 14f) { x, _ -> BANDANA[if (x < 31) 2 else 1] }
            forma(8f to 12f, 11f to 15f, 11f to 21f, 9f to 17f) { _, _ -> BANDANA[1] }
        }
        Conjunto.RASTREADOR -> {
            capuz(VERDE, null) { x, y -> 0.1f * sin(x * 0.8f + y * 0.5f) }
            mascara(COURO, 21)
        }
        Conjunto.LOBO -> {
            // As orelhas e o focinho do lobo em cima da testa.
            forma(4.4f to 6f, 8f to -2f, 11f to 7f, espelho = true) { x, y -> if (abs(x + 0.5f - CX) in 6.8f..8.6f && y > 1) 0xB88C90 else tom(LOBO, 0.7f - (x - 20) / 40f) }
            capuz(LOBO, null) { x, y -> if ((x * 5 + y * 3) % 4 == 0) -0.26f else 0.1f }
            forma(-6f to 5f, 6f to 5f, 5f to 9f, 2.4f to 14f, -2.4f to 14f, -5f to 9f) { x, y -> tom(LOBO, 0.62f - (x - 20) / 22f + (if ((x * 3 + y * 5) % 5 == 0) -0.2f else 0.06f)) }
            for (x in intArrayOf(16, 23)) { b.p(x, 8, 0xF0B838); b.p(if (x < 20) x - 1 else x + 1, 7, 0x16141C); b.p(x, 7, 0x16141C) }
            for (x in 18..21) for (y in 12..13) if (y == 12 || x in 19..20) b.p(x, y, 0x16141C)
            for (x in intArrayOf(17, 22)) b.p(x, 14, 0xF8F4E8)
        }
        Conjunto.SERPE -> {
            // A crista de membrana.
            for ((dx, y) in listOf(0f to -1.6f, 4.6f to 0f, 8.6f to 3.4f)) forma(dx * 0.7f - 2f to 7f, dx to y, dx * 0.7f + 2f to 7f, espelho = true) { x, _ -> if ((x + y.toInt()) % 3 == 0) 0x6A50A0 else 0xA088D8 }
            casco(SERPE, cy = 10.6f)
            for (y in 4..12) for (x in 11..28) if (b.tem(x, y) && (x + (y / 2 % 2) * 2) % 4 == 0 && y % 2 == 0) b.p(x, y, SERPE[1])
            lados(SERPE, 21, OURO)
            faixa(OURO, 12, 12, 8.6f)
            pedra(9)
        }
        Conjunto.CACADOR -> {
            forma(5f to 4f, 9f to -2f, 14f to -2f, 10.6f to 1.6f, 8.8f to 7f, espelho = true) { x, y -> tom(OSSO, 0.85f - (y + 2) / 16f - (if ((x + y) % 4 == 0) 0.25f else 0f)) }
            capuz(CACADOR, ESCAMA) { x, y -> if ((x + y * 2) % 5 == 0) 0.16f else 0f }
        }
        Conjunto.CORSARIO -> {
            forma(-17f to 8f, -9f to 5f, -6f to 1.2f, 6f to 1.2f, 9f to 5f, 17f to 8f, 10f to 13f, 0f to 11.2f, -10f to 13f) { x, y ->
                if (y + 1f > 11.4f - abs(x + 0.5f - CX) * 0.08f || y < 2) tom(OURO, 0.7f - (x - 20) / 30f) else tom(PRETO, 0.6f - (x - 20) / 40f - (y - 5) / 16f)
            }
            forma(7f to 7f, 10f to -1f, 17f to -2f, 15.6f to 3f, 9f to 8f) { x, y -> tom(VERMELHO, if ((x + y) % 3 == 0) 0.4f else 0.85f) }
            pedra(5)
        }
        Conjunto.NOMADE -> {
            bola(CX, 9.4f, 9.6f, 7f) { x, y, nx, ny -> tom(AREIA, 0.62f - nx * 0.26f - ny * 0.24f + 0.26f * sin((x - 20) * 0.55f + (y - 9) * 1.15f)) }
            lados(AREIA, 25, null)
            mascara(TURQUESA, 21)
            pedra(9)
        }
        Conjunto.ALQUIMISTA -> {
            for (y in -1..10) for (x in 0 until L) if (abs(x + 0.5f - CX) < 6.8f + (3 - y).coerceAtLeast(0) * 0.25f) b.p(x, y, tom(PRETO, 0.66f - (x - 20) / 13f))
            aba(PRETO, 11.4f, 12.6f, 2.1f)
            // Os óculos, presos na fita da cartola.
            for (y in 6..8) for (x in 13..26) b.p(x, y, COURO[if (y == 6) 3 else 2])
            for (lado in intArrayOf(-1, 1)) bola(CX + lado * 3.6f, 7.4f, 3f, 2.7f) { _, _, nx, ny -> if (hypot(nx, ny) > 0.7f) OURO[if (ny < 0) 3 else 1] else if (nx < -0.1f && ny < 0f) 0xE8FFFF else 0x58C0C8 }
        }
        Conjunto.VIAJANTE -> {
            forma(6f to 9f, 9f to -1f, 13f to -2f, 12f to 3f, 9f to 10f) { x, y -> tom(VERMELHO, if ((x + y) % 3 == 0) 0.45f else 0.9f) }
            casco(COURO, cy = 8f, rx = 7.4f, ry = 6.2f, ate = 11f)
            for (y in 9..10) for (x in 13..26) b.p(x, y, if (y == 9) 0x3A64B0 else 0x24407C)
            aba(COURO, 11.8f, 15.6f, 2.8f)
            pedra(8)
        }
        Conjunto.SABIO -> {
            // O bico do chapéu dobra para o lado.
            forma(-7.6f to 11f, -5f to 5f, -1f to 0f, 5f to -3f, 12f to 0f, 6.6f to 2f, 5f to 5f, 7.6f to 11f) { x, y -> tom(ROXO, 0.66f - (x - 20) / 18f - (if ((x + y * 2) % 7 == 0) 0.2f else 0f)) }
            b.p(32, 0, OURO[3]); b.p(31, 1, OURO[2])
            for (y in 9..10) for (x in 12..27) b.p(x, y, OURO[if (y == 9) 3 else 1])
            aba(ROXO, 11.8f, 14.8f, 2.6f)
            pedra(8)
        }
        Conjunto.ORACULO -> {
            capuz(CEU, null) { x, y -> 0.16f * sin(x * 0.9f - y * 0.3f) }
            for (x in 13..26) b.p(x, (12.6f + abs(x + 0.5f - CX) * 0.16f).toInt(), tom(OURO, 0.9f - (x - 20) / 18f))
            pedra(12)
        }
        Conjunto.ARQUIMAGO -> {
            // A coroa de prata, com uma estrela em cada ponta.
            for (x in 12..27) for (y in 5..10) {
                val dente = when ((x - 12) % 5) { 2 -> 5; 1, 3 -> 7; else -> 8 }
                if (y >= dente) b.p(x, y, tom(PRATA, 0.85f - (x - 20) / 22f - (y - 7) / 14f))
            }
            for (x in intArrayOf(14, 19, 24)) {
                b.p(x, 2, 0xFFFFFF); b.p(x, 3, 0xF8FCFF); b.p(x - 1, 3, 0x9CC8F0); b.p(x + 1, 3, 0x9CC8F0); b.p(x, 4, 0x9CC8F0)
            }
            for (x in 12..27) b.p(x, 10, PRATA[1])
            pedra(8)
        }
        Conjunto.CREPUSCULO -> {
            capuz(PRETO, null) { x, y -> if ((x + (y / 2 % 2) * 2) % 4 == 0) -0.24f else if (y % 2 == 0) 0.14f else 0f }
            // A máscara de corvo, levantada para a testa.
            forma(-5f to 6.6f, 5f to 6.6f, 5.4f to 10f, 1.6f to 11.4f, 0f to 16f, -1.6f to 11.4f, -5.4f to 10f) { x, y -> tom(OSSO, 0.9f - (x - 20) / 16f - (y - 8) * 0.05f) }
            for (lado in intArrayOf(-1, 1)) bola(CX + lado * 3f, 8.8f, 1.5f, 1.2f) { _, _, _, _ -> 0x18121C }
        }
        Conjunto.MONGE -> {
            // O chapéu de palha em cone, trançado em gomos, com o cordão vermelho.
            for (lado in intArrayOf(-1, 1)) for (y in 13..27) b.p((CX + lado * (7.4f - (y - 13) * 0.24f) - 0.5f).toInt(), y, VERMELHO[if (lado < 0) 2 else 1])
            for (y in 0..14) for (x in 0 until L) {
                val dx = x + 0.5f - CX
                val meia = (y + 1f) * 1.42f
                val barra = 13.6f - (dx * dx) / 190f
                if (abs(dx) > meia || y + 0.5f > barra) continue
                val gomo = dx / meia.coerceAtLeast(1f) * 4f
                b.p(x, y, if (y + 1.5f > barra) PALHA[0] else tom(PALHA, 0.72f - dx / 34f + (if (abs(gomo % 1f) < 0.24f) -0.26f else 0f) + (if ((y + abs(dx).toInt() / 3) % 3 == 0) -0.14f else 0f)))
            }
        }
    }

    // ---- As formas ------------------------------------------------------------------------------------------

    /** Uma elipse cheia; a cor recebe a posição dentro dela, de −1 a 1 (null não pinta). */
    private inline fun bola(cx: Float, cy: Float, rx: Float, ry: Float, cor: (x: Int, y: Int, nx: Float, ny: Float) -> Int?) {
        for (y in (cy - ry).toInt() - 1..(cy + ry).toInt() + 1) for (x in (cx - rx).toInt() - 1..(cx + rx).toInt() + 1) {
            val nx = (x + 0.5f - cx) / rx
            val ny = (y + 0.5f - cy) / ry
            if (nx * nx + ny * ny > 1f) continue
            val c = cor(x, y, nx, ny)
            if (c != null) b.p(x, y, c)
        }
    }

    /** Um polígono com as colunas contadas do meio do rosto; com [espelho], também do outro lado. */
    private fun forma(vararg pontos: Pair<Float, Float>, espelho: Boolean = false, cor: (x: Int, y: Int) -> Int) {
        b.figura.poligono(pontos.map { (dx, y) -> CX + dx to y }) { x, y -> Cor.rgb(cor(x, y)) }
        if (espelho) b.figura.poligono(pontos.map { (dx, y) -> CX - dx to y }) { x, y -> Cor.rgb(cor(x, y)) }
    }

    /** O casco liso, com a luz do alto à esquerda, até a linha [ate]. */
    private fun casco(r: IntArray, cy: Float = 10.8f, rx: Float = 8.8f, ry: Float = 8.6f, ate: Float = 13f) =
        bola(CX, cy, rx, ry) { _, y, nx, ny -> if (y + 0.5f > ate) null else tom(r, 0.64f - nx * 0.36f - ny * 0.32f) }

    /** A faixa da testa, da linha [y0] à [y1]. */
    private fun faixa(r: IntArray, y0: Int, y1: Int, meia: Float, clareia: Float = 0f) {
        for (y in y0..y1) for (x in 0 until L) {
            val dx = x + 0.5f - CX
            if (abs(dx) <= meia) b.p(x, y, tom(r, 0.74f + clareia - dx / 20f - (y - y0) * 0.2f))
        }
    }

    /** O que desce dos dois lados do rosto até a linha [ate], com um [friso] na beira; [fecha] aperta a abertura embaixo. */
    private fun lados(r: IntArray, ate: Int, friso: IntArray?, fecha: Float = 0f) {
        for (y in 12..ate) for (x in 0 until L) {
            val dx = abs(x + 0.5f - CX)
            val k = (y - 12) / (ate - 12f)
            val dentro = 5.8f - fecha * k * k
            val fora = 8.8f - 2.4f * k * k
            if (dx !in dentro..fora) continue
            b.p(x, y, if (friso != null && dx < dentro + 1f) tom(friso, 0.7f - (x - 20) / 26f) else tom(r, 0.56f - (x - 20) / 24f - k * 0.2f))
        }
    }

    /** O capuz em volta do rosto, que deixa a testa na sombra. */
    private fun capuz(r: IntArray, borda: IntArray?, textura: (x: Int, y: Int) -> Float) {
        for (y in 2..30) for (x in 0 until L) {
            val nx = (x + 0.5f - CX) / 10.6f
            val ny = (y + 0.5f - 17f) / 13.6f
            val ix = (x + 0.5f - CX) / 7.4f
            val iy = (y + 0.5f - 20f) / 9.2f
            val dentro = ix * ix + iy * iy
            if (dentro <= 1f) {
                if (y < 15) b.fig[x, y] = Cor.misturar(if (b.tem(x, y)) b.fig[x, y] else Cor.rgb(r[0]), Paleta.PRETO, 0.42f)
            } else if (nx * nx + ny * ny <= 1f) {
                b.p(x, y, if (borda != null && dentro < 1.36f) tom(borda, 0.7f - nx * 0.4f) else tom(r, 0.62f - nx * 0.3f - ny * 0.24f + textura(x, y) - if (dentro < 1.5f) 0.22f else 0f))
            }
        }
    }

    /** O pano que cobre o nariz e a boca, da linha [de] para baixo. */
    private fun mascara(r: IntArray, de: Int) {
        for (y in de..29) for (x in 0 until L) {
            val (nx, ny) = b.naFace(x, y) ?: continue
            b.p(x, y, tom(r, 0.62f - nx * 0.4f - (ny - 0.2f) * 0.3f + 0.14f * sin(x * 0.9f + y * 1.3f) + if (y == de) 0.2f else 0f))
        }
    }

    private fun aba(r: IntArray, cy: Float, meia: Float, grossa: Float) =
        bola(CX, cy, meia, grossa) { _, _, nx, ny -> tom(r, 0.66f - nx * 0.24f - ny * 0.4f) }

    /** A gema do tier, no engaste de ouro, com o canto claro no alto à esquerda. */
    private fun pedra(y: Int) {
        for ((x, yy) in listOf(18 to y, 18 to y + 1, 21 to y, 21 to y + 1, 19 to y - 1, 20 to y - 1, 19 to y + 2, 20 to y + 2)) b.p(x, yy, OURO[if (yy <= y) 2 else 1])
        b.p(19, y, gema[3]); b.p(20, y, gema[2]); b.p(19, y + 1, gema[2]); b.p(20, y + 1, gema[1])
    }

    private companion object {
        val ACO = intArrayOf(0x343C50, 0x64728A, 0x9AAAC0, 0xDCE8F4)
        val PRATA = intArrayOf(0x3C4674, 0x7484B0, 0xB0C0E0, 0xF2F8FF)
        val NEVE = intArrayOf(0x9CA8C8, 0xD0DCF0, 0xF4FAFF, 0xFFFFFF)
        val CLARO = intArrayOf(0xB8861C, 0xF0C434, 0xFFEC9C, 0xFFFBE0)
        val OSSO = intArrayOf(0x5E4E3A, 0xA08E68, 0xD6C89E, 0xF8F0D4)
        val ESCAMA = intArrayOf(0x3A0E12, 0x6A1C1E, 0x9C342C, 0xCC5A40)
        val BRONZE = intArrayOf(0x42240F, 0x764620, 0xA87038, 0xDCA860)
        val FOLHA = intArrayOf(0x1E3A18, 0x386828, 0x5C9A3C, 0x9CD060)
        val OBSIDIANA = intArrayOf(0x0C0A14, 0x1C182A, 0x322C48, 0x605888)
        val BANDANA = intArrayOf(0x58200E, 0x92381A, 0xC65A2C, 0xF08C54)
        val VERDE = intArrayOf(0x12281A, 0x224428, 0x386A40, 0x5C9858)
        val LOBO = intArrayOf(0x30323A, 0x565A64, 0x868C98, 0xCCD2DA)
        val SERPE = intArrayOf(0x0C3436, 0x1A5E5C, 0x2C9086, 0x68CCB4)
        val CACADOR = intArrayOf(0x18161E, 0x302C38, 0x4C4656, 0x787084)
        val PRETO = intArrayOf(0x0E0C14, 0x201C2A, 0x383246, 0x5E5672)
        val AREIA = intArrayOf(0x7A6440, 0xB09A68, 0xDCCB98, 0xF8F0CC)
        val TURQUESA = intArrayOf(0x124848, 0x1E7470, 0x34A49A, 0x74D4C4)
        val COURO = intArrayOf(0x2A1A0E, 0x50321C, 0x7C5430, 0xAE8048)
        val ROXO = intArrayOf(0x261042, 0x462272, 0x703AA8, 0xA670DC)
        val CEU = intArrayOf(0x4474A4, 0x7CB0D8, 0xB2DAF2, 0xF2FCFF)
        val PALHA = intArrayOf(0x7A5418, 0xB4842C, 0xE0B84C, 0xF8E08C)
        val VERMELHO = intArrayOf(0x5C1014, 0x941C20, 0xCC3430, 0xF27058)

        /** Um lado da galhada: a coluna a partir do meio do rosto e a linha de cada ponto. */
        val GALHADA = listOf(
            5 to 4, 6 to 3, 7 to 3, 8 to 2, 9 to 2, 10 to 1, 11 to 1, 12 to 0, 13 to 0, 14 to 0, 15 to 0,
            9 to 1, 9 to 0, 12 to 2, 13 to 3, 14 to 3, 15 to 4, 7 to 2, 7 to 1, 6 to 0,
        )
    }
}
