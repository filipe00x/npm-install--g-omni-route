package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/** O que a casa é: a placa pendurada ao lado da porta mostra. */
enum class Placa { NENHUMA, LOJA, ESTALAGEM, TEMPLO, GUILDA, POCOES }

/** O jeito de construir de cada região: o material das paredes, o telhado, a porta e os enfeites. */
enum class Estilo {
    /** Troncos, palha com musgo e porta redonda: a Aldeia do Musgo. */
    MUSGO,

    /** Pedra embaixo, reboco em cima e telha: Valcoroa, a capital. */
    CAPITAL,

    /** Tábuas sobre estacas e telhado de junco: Brumal. */
    PALAFITA,

    /** Pedra grossa com ferro, telhado de rocha: Forja Funda. */
    ANAO,

    /** Cal branca, madeira azul e janela de escotilha: Porto Gaivota. */
    PORTO,

    /** Barro, telhado reto e toldo listrado: o Oásis Dourado. */
    BARRO,

    /** Troncos escuros e neve no telhado: Vila Geada. */
    NEVE,

    /** Mármore, telhado curvo e ponta dourada: o Refúgio de Aeloria. */
    ELFO,

    /** Pedra escura, ameias e estandarte: o Forte da Cinza. */
    FORTE,
}

/**
 * As casas das cidades das regiões 2 a 10. Todas ocupam 3 tiles de fundo e de 3 a 5 de largura, com a porta no
 * tile do meio (`tiles / 2`), a base na última linha e a luz vindo do alto à esquerda, como as do Vale.
 */
object Casas {
    private val prontas = mutableMapOf<List<Any>, Sprite>()

    /** A casa do [estilo], com [tiles] tiles de largura. A [variante] muda as cores e os enfeites. */
    fun casa(estilo: Estilo, tiles: Int = 3, placa: Placa = Placa.NENHUMA, variante: Int = 0): Sprite =
        prontas.getOrPut(listOf(estilo, tiles, placa, variante)) { desenhar(estilo, tiles, placa, variante) }

    // ---- As cores ---------------------------------------------------------------------------------------

    private fun rampa(vararg c: Int) = c.map { Cor.rgb(it) }

    private val TRONCO = rampa(0x33211A, 0x563824, 0x7C5534, 0xA0764A)
    private val TRONCO_FRIO = rampa(0x261C20, 0x43312E, 0x634A3E, 0x866752)
    private val TABUA_CINZA = rampa(0x2E2C30, 0x4C4848, 0x6E6862, 0x928A7E)
    private val PALHA_VELHA = rampa(0x4A3A1C, 0x755C2C, 0x9E8042, 0xC4A560)
    private val JUNCO = rampa(0x38342A, 0x5C5440, 0x827658, 0xA69A76)
    private val MUSGO = rampa(0x1E3E24, 0x336030, 0x538A3E, 0x7FB656)
    private val PEDRA = listOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3)
    private val PEDRA_FERRO = rampa(0x2A2830, 0x48454E, 0x6A6670, 0x918C94)
    private val PEDRA_ESCURA = rampa(0x1C181E, 0x342E36, 0x504852, 0x726874)
    private val CAL = rampa(0x8C98A4, 0xC4CCD2, 0xE8ECEC, 0xFFFFFF)
    private val BARRO = rampa(0x7C5230, 0xB07E4C, 0xD8AA70, 0xF2D09A)
    private val MARMORE = rampa(0x8A86A4, 0xB8B4CC, 0xDEDCEA, 0xF8F6FC)
    private val FERRO = rampa(0x26262E, 0x44464F, 0x6C6F7A, 0xA0A4AE)
    private val NEVE = rampa(0x7C98C0, 0xB4CCE6, 0xE2EEF8, 0xFFFFFF)
    private val BRASA = Construcoes.BRASA
    private val TELHAS = listOf(
        listOf(Paleta.TELHA0, Paleta.TELHA1, Paleta.TELHA2, Paleta.TELHA3),
        listOf(Paleta.ARDOSIA0, Paleta.ARDOSIA1, Paleta.ARDOSIA2, Paleta.ARDOSIA3),
        rampa(0x1C3A34, 0x2E5E50, 0x468870, 0x6CB494),
        rampa(0x5A3A14, 0x8E5E20, 0xC08834, 0xE4B45A),
    )
    private val TELHA_ELFICA = listOf(
        rampa(0x3A2C62, 0x5C4A92, 0x8470BE, 0xB4A2E0),
        rampa(0x1C4656, 0x2E6C7C, 0x4C98A2, 0x82C6C8),
        rampa(0x5C2C54, 0x8C4A7C, 0xB870A2, 0xDEA2C6),
    )
    private val TOLDOS = listOf(
        Cor.rgb(0xC03A34) to Cor.rgb(0xF4E8D0), Cor.rgb(0x2E62A8) to Cor.rgb(0xF0EEE0),
        Cor.rgb(0x7A3A8C) to Cor.rgb(0xF0C860), Cor.rgb(0x2E8A6A) to Cor.rgb(0xF4EACC),
    )

    // ---- As paredes ---------------------------------------------------------------------------------------

    /** Troncos deitados, com as pontas redondas nas quinas. */
    private fun troncos(p: Pincel, x: Int, y: Int, w: Int, h: Int, cores: List<Int>) {
        for (yy in 0 until h) {
            val f = yy % 5
            val cor = when (f) {
                0 -> cores[3]
                1, 2 -> cores[2]
                3 -> cores[1]
                else -> cores[0]
            }
            p.linhaH(x, y + yy, w, cor)
            if (f in 1..2) for (xx in 0 until w) if (ruido(xx + x, yy / 5, 61) % 9 == 0) p.ponto(x + xx, y + yy, cores[1])
        }
        for (yy in 0 until h step 5) for (lado in listOf(x - 1, x + w - 3)) {
            p.retangulo(lado, y + yy, 4, 4, cores[2])
            p.ponto(lado, y + yy, cores[3])
            p.retangulo(lado + 1, y + yy + 1, 2, 2, cores[3])
            p.linhaH(lado, y + yy + 3, 4, cores[0])
        }
    }

    /** Blocos de pedra em fileiras desencontradas. */
    private fun blocos(p: Pincel, x: Int, y: Int, w: Int, h: Int, cores: List<Int>, bw: Int = 6, bh: Int = 4) {
        p.retangulo(x, y, w, h, cores[0])
        var fila = 0
        var yy = y
        while (yy < y + h) {
            var xx = x - (if (fila % 2 == 0) 0 else bw / 2)
            while (xx < x + w) {
                val a = maxOf(xx, x)
                val b = minOf(xx + bw - 1, x + w)
                val c = minOf(yy + bh - 1, y + h)
                val tom = if (ruido(xx, yy, 43) % 4 == 0) cores[1] else cores[2]
                if (b > a && c > yy) {
                    p.retangulo(a, yy, b - a, c - yy, tom)
                    p.linhaH(a, yy, b - a, if (tom == cores[1]) cores[2] else cores[3])
                }
                xx += bw
            }
            yy += bh
            fila++
        }
    }

    /** Tábuas em pé. */
    private fun tabuas(p: Pincel, x: Int, y: Int, w: Int, h: Int, cores: List<Int>) {
        for (xx in 0 until w) {
            val tom = if (ruido(xx / 5, 2, 47) % 3 == 0) cores[1] else cores[2]
            p.linhaV(x + xx, y, h, if (xx % 5 == 4) cores[0] else if (xx % 5 == 0) cores[3] else tom)
        }
        for (k in 0 until w / 5) {
            p.ponto(x + k * 5 + 2, y + 2, cores[0])
            p.ponto(x + k * 5 + 2, y + h - 3, cores[0])
        }
    }

    /** Reboco liso, com a sombra do lado direito e manchas. */
    private fun reboco(p: Pincel, x: Int, y: Int, w: Int, h: Int, cores: List<Int>) {
        for (yy in 0 until h) for (xx in 0 until w) {
            val r = ruidoF((x + xx) / 3, (y + yy) / 2, 71)
            val sombra = ((xx - (w - 11)) / 14f).coerceIn(0f, 1f)
            p.ponto(x + xx, y + yy, if (yy == 0) cores[1] else Cor.misturar(cores[2], cores[1], if (r > 0.93f) 0.7f else sombra))
        }
        p.linhaV(x, y, h, cores[3])
    }

    // ---- Os telhados ------------------------------------------------------------------------------------------

    /** Palha (ou junco) de fios compridos, com a barra desfiada. */
    private fun palha(p: Pincel, topo: Int, base: Int, x0: Float, x1: Float, b0: Float, b1: Float, cores: List<Int>, musgo: Float = 0f) {
        val meio = (b0 + b1) / 2
        p.poligono(listOf(x0 to topo.toFloat(), x1 to topo.toFloat(), b1 to base.toFloat(), b0 to base.toFloat())) { x, y ->
            val fio = ruidoF(x, (y - topo) / 7, 83)
            val camada = (y - topo) % 8
            val verde = musgo > 0f && ruidoF(x / 4, y / 3, 89) < musgo
            val r = if (verde) MUSGO else cores
            when {
                camada == 7 -> r[1]
                fio < 0.22f -> r[1]
                fio > 0.8f || camada == 0 -> r[3]
                else -> Cor.misturar(r[2], r[1], ((x - meio) / (b1 - b0)).coerceIn(0f, 0.5f) * 1.1f)
            }
        }
        for (x in b0.roundToInt() until b1.roundToInt()) {
            val desce = ruido(x, 5, 97) % 4
            for (k in 0 until desce) p.ponto(x, base + k, if (k == desce - 1) cores[1] else cores[2])
        }
        // A cumeeira amarrada.
        p.linhaH(x0.roundToInt(), topo, (x1 - x0).roundToInt(), cores[3])
        p.linhaH(x0.roundToInt(), topo + 1, (x1 - x0).roundToInt(), cores[1])
        for (x in x0.roundToInt() + 3 until x1.roundToInt() step 7) p.linhaV(x, topo, 4, cores[0])
    }

    /** O telhado curvo dos elfos, que abre como uma pétala. */
    private fun curvo(p: Pincel, topo: Int, base: Int, meio: Float, larguraTopo: Float, larguraBase: Float, cores: List<Int>) {
        for (y in topo until base) {
            val f = (y - topo) / (base - topo - 1f)
            val meia = (larguraTopo + (larguraBase - larguraTopo) * f * f * (1.35f - 0.35f * f)) / 2f
            val x0 = (meio - meia).roundToInt()
            val x1 = (meio + meia).roundToInt()
            val fileira = (y - topo) / 4
            for (x in x0 until x1) {
                val emenda = (x + fileira * 3) % 6 == 0
                val cor = when {
                    (y - topo) % 4 == 3 -> cores[1]
                    emenda -> cores[1]
                    x - x0 < 3 -> cores[3]
                    else -> Cor.misturar(cores[2], cores[1], ((x - meio) / (x1 - x0)).coerceIn(0f, 0.5f) * 1.3f)
                }
                p.ponto(x, y, cor)
            }
        }
        val x0 = (meio - larguraBase / 2).roundToInt()
        p.linhaH(x0, base - 1, larguraBase.roundToInt(), Paleta.OURO1)
        p.linhaH(x0, base - 2, larguraBase.roundToInt(), Paleta.OURO2)
    }

    /** A camada de neve por cima de um telhado, com a borda ondulada e os pingentes. */
    private fun neve(p: Pincel, topo: Int, base: Int, x0: Float, x1: Float, b0: Float, b1: Float) {
        for (y in topo - 2 until base) {
            val f = ((y - topo) / (base - topo).toFloat()).coerceIn(0f, 1f)
            val e = x0 + (b0 - x0) * f - 1
            val d = x1 + (b1 - x1) * f + 1
            for (x in e.roundToInt()..d.roundToInt()) {
                val limite = topo + (base - topo) * 0.62f + sin(x * 0.45f) * 2.5f + ruido(x / 3, 1, 101) % 3
                if (y > limite) continue
                val perto = limite - y
                val sombra = if (y < topo) 0f else ((x - (b0 + b1) / 2 + 6) / 16f).coerceIn(0f, 1f)
                p.ponto(x, y, if (perto < 1.5f) NEVE[1] else Cor.misturar(NEVE[3], NEVE[2], sombra))
            }
        }
        for (x in b0.roundToInt() + 2 until b1.roundToInt() - 1 step 4) {
            val c = 1 + ruido(x, 9, 103) % 4
            for (k in 0 until c) p.ponto(x, base + k, if (k == 0) NEVE[2] else NEVE[1])
        }
        p.linhaH(b0.roundToInt(), base - 1, (b1 - b0).roundToInt(), NEVE[2])
    }

    // ---- As portas, as janelas e as placas --------------------------------------------------------------------

    /** Uma janela redonda, com a luz de dentro. */
    private fun janelaRedonda(p: Pincel, cx: Int, cy: Int, r: Int, aro: List<Int>, acesa: Boolean) {
        p.circuloCheio(cx, cy, r + 1, aro[1])
        p.circuloCheio(cx, cy, r, if (acesa) Paleta.OURO2 else Paleta.AGUA2)
        p.ponto(cx - 1, cy - 1, if (acesa) Paleta.OURO3 else Paleta.AGUA4)
        p.ponto(cx - r, cy - 1, aro[3])
        p.linhaV(cx, cy - r, 2 * r + 1, aro[1])
        p.linhaH(cx - r, cy, 2 * r + 1, aro[1])
    }

    /** Uma janela comprida em arco (a dos elfos). */
    private fun janelaEmArco(p: Pincel, x: Int, y: Int, w: Int, h: Int, aro: Int, vidro: List<Int>) {
        p.retangulo(x - 1, y + 1, w + 2, h, aro)
        p.linhaH(x, y, w, aro)
        p.retangulo(x, y + 2, w, h - 2, vidro[1])
        p.linhaH(x + 1, y + 1, w - 2, vidro[1])
        p.retangulo(x, y + 2, w / 2, h / 2, vidro[2])
        p.ponto(x, y + 2, vidro[3])
        p.linhaV(x + w / 2, y + 1, h - 1, aro)
    }

    /** Uma porta de tábuas; com [arco], o alto é redondo. */
    private fun porta(p: Pincel, cx: Int, base: Int, w: Int, h: Int, cores: List<Int>, arco: Boolean, aro: Int, macaneta: Int = Paleta.OURO2) {
        val x = cx - w / 2
        val y = base - h
        p.retangulo(x - 1, y + (if (arco) 2 else 0), w + 2, h - (if (arco) 2 else 0), aro)
        if (arco) {
            p.linhaH(x, y + 1, w, aro)
            p.linhaH(x + 1, y, w - 2, aro)
        } else {
            p.linhaH(x - 1, y - 1, w + 2, aro)
        }
        for (xx in 0 until w) {
            val desce = if (arco && (xx == 0 || xx == w - 1)) 3 else if (arco && (xx == 1 || xx == w - 2)) 2 else 1
            p.linhaV(x + xx, y + desce, h - desce, if (xx % 3 == 2) cores[1] else if (xx == 0) cores[3] else cores[2])
        }
        p.ponto(x + w - 2, y + h / 2 + 1, macaneta)
    }

    /** A placa pendurada numa haste: a espada, a caneca, o sol da aurora, o escudo ou o frasco. */
    private fun placa(p: Pincel, x: Int, y: Int, qual: Placa, madeira: List<Int>) {
        if (qual == Placa.NENHUMA) return
        p.linhaH(x - 1, y, 12, madeira[0])
        p.ponto(x + 1, y + 1, madeira[0])
        p.ponto(x + 8, y + 1, madeira[0])
        p.retangulo(x, y + 2, 10, 9, madeira[3])
        p.moldura(x, y + 2, 10, 9, madeira[1])
        when (qual) {
            Placa.LOJA -> {
                p.linha(x + 3, y + 8, x + 7, y + 4, Paleta.PEDRA3)
                p.linha(x + 2, y + 6, x + 4, y + 8, Paleta.OURO1)
                p.ponto(x + 2, y + 9, madeira[0])
            }
            Placa.ESTALAGEM -> {
                p.retangulo(x + 3, y + 5, 4, 4, Paleta.OURO2)
                p.linhaH(x + 3, y + 4, 4, Paleta.PAREDE3)
                p.linhaV(x + 7, y + 6, 2, Paleta.OURO1)
            }
            Placa.TEMPLO -> {
                p.circuloCheio(x + 5, y + 6, 2, Paleta.OURO2)
                p.ponto(x + 5, y + 6, Paleta.OURO3)
                p.ponto(x + 2, y + 4, Paleta.OURO1)
                p.ponto(x + 8, y + 4, Paleta.OURO1)
            }
            Placa.GUILDA -> {
                p.retangulo(x + 3, y + 4, 5, 3, Paleta.TELHA2)
                p.linhaH(x + 3, y + 7, 5, Paleta.TELHA1)
                p.linhaH(x + 4, y + 8, 3, Paleta.TELHA1)
                p.linhaV(x + 5, y + 4, 4, Paleta.PAREDE3)
            }
            Placa.POCOES -> {
                p.ponto(x + 5, y + 4, Paleta.PAREDE3)
                p.retangulo(x + 3, y + 6, 5, 3, Paleta.FLOR_VERMELHA)
                p.linhaH(x + 4, y + 5, 3, Paleta.PAREDE3)
            }
            Placa.NENHUMA -> Unit
        }
    }

    private fun lampiao(p: Pincel, x: Int, y: Int, luz: Int = Paleta.OURO2, brilho: Int = Paleta.OURO3) {
        p.linhaH(x, y, 3, Paleta.MADEIRA0)
        p.retangulo(x, y + 1, 3, 3, luz)
        p.ponto(x + 1, y + 2, brilho)
        p.linhaH(x, y + 4, 3, Paleta.MADEIRA0)
    }

    private fun cogumelo(p: Pincel, x: Int, y: Int, chapeu: Int, claro: Int) {
        p.linhaV(x + 1, y + 2, 2, Paleta.PAREDE2)
        p.linhaH(x, y + 1, 3, chapeu)
        p.ponto(x + 1, y, chapeu)
        p.ponto(x, y + 1, claro)
    }

    // ---- As casas -----------------------------------------------------------------------------------------------

    private fun desenhar(e: Estilo, tiles: Int, qual: Placa, v: Int): Sprite {
        val w = tiles * TILE
        val h = when (e) {
            Estilo.CAPITAL, Estilo.ELFO -> 60
            Estilo.FORTE -> 58
            else -> 54
        }
        val img = Imagem(w, h)
        val p = Pincel(img)
        val portaX = (tiles / 2) * TILE + TILE / 2
        val base = h - 4
        // As janelas ficam no meio de cada tile que não é o da porta; a placa toma o lugar da que vem depois dela.
        val janelas = (0 until tiles).filter { it != tiles / 2 && (qual == Placa.NENHUMA || it != tiles / 2 + 1) }.map { it * TILE + TILE / 2 }
        when (e) {
            Estilo.MUSGO -> musgo(p, w, base, portaX, janelas, qual, v)
            Estilo.CAPITAL -> capital(p, w, base, portaX, janelas, qual, v)
            Estilo.PALAFITA -> palafita(p, w, base, portaX, janelas, qual, v)
            Estilo.ANAO -> anao(p, w, base, portaX, janelas, qual, v)
            Estilo.PORTO -> porto(p, w, base, portaX, janelas, qual, v)
            Estilo.BARRO -> barro(p, w, base, portaX, janelas, qual, v)
            Estilo.NEVE -> nevada(p, w, base, portaX, janelas, qual, v)
            Estilo.ELFO -> elfo(p, w, base, portaX, janelas, qual, v)
            Estilo.FORTE -> forte(p, w, base, portaX, janelas, qual, v)
        }
        contornar(img, Paleta.CONTORNO)
        return Sprite.de(img)
    }

    /** Onde vai a placa: na janela mais perto da porta, à direita. */
    private fun ladoDaPlaca(portaX: Int) = portaX + 8

    private fun musgo(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 22
        // A chaminé de barro, torta.
        p.retangulo(w - 14, 2, 6, 12, TRONCO_FRIO[2])
        p.linhaV(w - 14, 2, 12, TRONCO_FRIO[3])
        p.linhaH(w - 15, 2, 8, TRONCO_FRIO[1])
        troncos(p, 4, topo, w - 8, base - topo, TRONCO)
        palha(p, 6, topo + 3, 10f, w - 10f, 0f, w.toFloat(), PALHA_VELHA, musgo = 0.42f + 0.08f * (v % 3))
        for (x in janelas) janelaRedonda(p, x, topo + 11, 3, TRONCO, acesa = true)
        porta(p, portaX, base, 9, 16, listOf(TRONCO[0], MUSGO[1], MUSGO[2], MUSGO[3]).let { if (v % 2 == 0) TRONCO else it }, arco = true, aro = TRONCO[0])
        lampiao(p, portaX - 9, topo + 7, Cor.rgb(0xB8E060), Cor.rgb(0xF4FFB8))
        // Cogumelos no telhado e no pé da parede; a hera descendo do lado esquerdo.
        val chapeu = if (v % 2 == 0) Cor.rgb(0xC8443A) else Cor.rgb(0x6A7AD0)
        val claro = if (v % 2 == 0) Cor.rgb(0xF08070) else Cor.rgb(0xA8B8F8)
        cogumelo(p, 13 + v % 4 * 3, 9, chapeu, claro)
        cogumelo(p, 17 + v % 4 * 3, 12, chapeu, claro)
        cogumelo(p, 2, base, chapeu, claro)
        cogumelo(p, w - 7, base, chapeu, claro)
        for (y in topo + 3 until base - 3) if (ruido(3, y, v + 7) % 3 != 0) {
            p.ponto(4 + (sin(y * 0.8f) * 1.4f).roundToInt(), y, MUSGO[2])
            p.ponto(5 + (sin(y * 0.8f) * 1.4f).roundToInt(), y, MUSGO[1])
        }
        for (x in 2 until w - 2) if (ruido(x, 0, v + 9) % 3 != 0) p.linhaV(x, base + 1 + ruido(x, 1, 9) % 2, 2, MUSGO[1 + ruido(x, 2, 9) % 2])
        placa(p, ladoDaPlaca(portaX), topo + 4, qual, TRONCO)
    }

    private fun capital(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val meio = base - 18
        val topo = base - 32
        val telha = TELHAS[v % TELHAS.size]
        // A chaminé.
        p.retangulo(w - 15, 1, 7, 14, Paleta.PEDRA2)
        p.linhaV(w - 15, 1, 14, Paleta.PEDRA3)
        p.linhaV(w - 9, 1, 14, Paleta.PEDRA1)
        p.linhaH(w - 16, 1, 9, Paleta.PEDRA3)
        // O andar de cima, de reboco e madeira.
        reboco(p, 4, topo, w - 8, meio - topo, listOf(Paleta.PAREDE0, Paleta.PAREDE1, Paleta.PAREDE2, Paleta.PAREDE3))
        for (x in 4 until w step TILE) p.retangulo(minOf(x, w - 6), topo, 2, meio - topo, Paleta.MADEIRA1)
        p.linhaH(4, meio - 1, w - 8, Paleta.MADEIRA0)
        p.linhaH(4, meio - 2, w - 8, Paleta.MADEIRA2)
        for (t in 0 until w / TILE) Construcoes.janela(p, t * TILE + 6, topo + 5, 5, 6, acesa = t % 2 == v % 2)
        Construcoes.telhado(p, 4, topo + 2, 8f, w - 8f, 0f, w.toFloat(), telha)
        // O andar de baixo, de pedra.
        blocos(p, 3, meio, w - 6, base - meio, listOf(Paleta.PEDRA1, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3))
        for (x in janelas) {
            Construcoes.janela(p, x - 3, meio + 5, 7, 7, acesa = true)
            p.retangulo(x - 4, meio + 13, 9, 2, Paleta.MADEIRA2)
            for (k in 0 until 4) p.ponto(x - 3 + k * 2, meio + 12, if (k % 2 == 0) Paleta.FLOR_VERMELHA else Paleta.FLOR_BRANCA)
        }
        porta(p, portaX, base, 9, 14, listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3), arco = true, aro = Paleta.PEDRA0)
        Construcoes.alicerce(p, 3, base, w - 6, portaX - 5, 10)
        placa(p, ladoDaPlaca(portaX), meio - 1, qual, listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3))
    }

    private fun palafita(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val chao = base - 5
        val topo = chao - 19
        // As estacas e o escuro embaixo da casa.
        p.retangulo(4, chao, w - 8, base + 3 - chao, Cor.rgb(0x141C22))
        for (x in 5 until w - 4 step 9) {
            p.retangulo(x, chao, 3, base + 3 - chao, TABUA_CINZA[1])
            p.linhaV(x, chao, base + 3 - chao, TABUA_CINZA[3])
        }
        tabuas(p, 4, topo, w - 8, chao - topo, TABUA_CINZA)
        palha(p, 6, topo + 3, 9f, w - 9f, 0f, w.toFloat(), JUNCO, musgo = 0.12f)
        // O deque na frente.
        p.retangulo(2, chao - 1, w - 4, 3, TABUA_CINZA[2])
        p.linhaH(2, chao - 1, w - 4, TABUA_CINZA[3])
        for (x in 2 until w - 2 step 6) p.ponto(x, chao, TABUA_CINZA[0])
        for (x in janelas) Construcoes.janela(p, x - 3, topo + 6, 6, 6, acesa = true)
        porta(p, portaX, chao - 1, 9, 14, if (v % 2 == 0) TABUA_CINZA else TRONCO, arco = false, aro = TABUA_CINZA[0])
        // A escadinha da porta.
        for (k in 0 until 3) p.linhaH(portaX - 4, chao + 2 + k * 2, 9, if (k == 0) TABUA_CINZA[3] else TABUA_CINZA[2])
        lampiao(p, portaX - 9, topo + 4)
        // A rede de pesca secando, com as boias.
        val rx = if (v % 2 == 0) 5 else w - 13
        for (yy in 0 until 9) for (xx in 0 until 8) if ((xx + yy) % 3 == 0 || (xx - yy).mod(3) == 0) p.ponto(rx + xx, chao - 11 + yy, Cor.rgb(0xB8AE90))
        p.ponto(rx + 1, chao - 2, Paleta.TELHA3)
        p.ponto(rx + 6, chao - 3, Paleta.TELHA3)
        placa(p, ladoDaPlaca(portaX), topo + 3, qual, TABUA_CINZA)
    }

    private fun anao(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 24
        // A chaminé grossa, com a boca em brasa.
        val cx = if (v % 2 == 0) 6 else w - 16
        blocos(p, cx, 1, 10, 18, PEDRA_FERRO, 5, 4)
        p.linhaH(cx - 1, 1, 12, PEDRA_FERRO[3])
        p.linhaH(cx + 1, 2, 8, BRASA[1])
        // O telhado: a rocha da montanha, em arco.
        for (y in 6 until topo + 5) {
            val f = (y - 6) / (topo - 2f)
            val meia = w / 2f * kotlin.math.sqrt((f * (2f - f)).coerceIn(0f, 1f)).coerceAtLeast(0.45f)
            val x0 = (w / 2f - meia).roundToInt()
            val x1 = (w / 2f + meia).roundToInt()
            for (x in x0 until x1) {
                val r = ruidoF(x / 3, y / 2, 131)
                val luz = 0.72f - (x - x0) / (x1 - x0 + 1f) * 0.42f - f * 0.2f + (r - 0.5f) * 0.35f
                p.ponto(x, y, tomDaRampa(PEDRA_FERRO, luz))
            }
        }
        // A viga de ferro com rebites.
        blocos(p, 2, topo + 4, w - 4, base - topo - 4, PEDRA_FERRO, 8, 5)
        p.retangulo(1, topo + 2, w - 2, 4, FERRO[1])
        p.linhaH(1, topo + 2, w - 2, FERRO[3])
        p.linhaH(1, topo + 5, w - 2, FERRO[0])
        for (x in 4 until w - 2 step 6) p.ponto(x, topo + 4, FERRO[3])
        for (x in janelas) {
            p.circuloCheio(x, topo + 13, 4, FERRO[1])
            p.circuloCheio(x, topo + 13, 3, BRASA[1])
            p.circuloCheio(x, topo + 13, 2, BRASA[2])
            p.ponto(x - 1, topo + 12, BRASA[3])
            p.linhaV(x, topo + 10, 7, FERRO[1])
        }
        // A porta de ferro, em arco.
        porta(p, portaX, base, 11, 17, FERRO, arco = true, aro = PEDRA_FERRO[0], macaneta = BRASA[2])
        p.linhaH(portaX - 5, base - 11, 11, Paleta.OURO1)
        p.linhaH(portaX - 5, base - 5, 11, Paleta.OURO1)
        p.retangulo(2, base, w - 4, 3, PEDRA_FERRO[1])
        p.linhaH(2, base, w - 4, PEDRA_FERRO[2])
        p.retangulo(portaX - 7, base, 14, 3, PEDRA_FERRO[3])
        placa(p, ladoDaPlaca(portaX), topo + 6, qual, FERRO)
    }

    private fun porto(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 24
        val azul = TELHAS[1]
        val telha = if (v % 3 == 1) TELHAS[0] else azul
        reboco(p, 4, topo, w - 8, base - topo, CAL)
        // As ripas azuis do rodapé e das quinas.
        p.retangulo(4, base - 5, w - 8, 5, azul[2])
        p.linhaH(4, base - 5, w - 8, azul[3])
        for (x in 8 until w - 4 step 5) p.linhaV(x, base - 4, 4, azul[1])
        p.retangulo(4, topo, 2, base - topo, azul[2])
        p.retangulo(w - 6, topo, 2, base - topo, azul[1])
        Construcoes.telhado(p, 7, topo + 2, 9f, w - 9f, 0f, w.toFloat(), telha)
        for (x in janelas) janelaRedonda(p, x, topo + 9, 3, azul, acesa = v % 2 == 0)
        porta(p, portaX, base, 9, 15, azul, arco = false, aro = CAL[0])
        // A boia na parede, ou a âncora em cima da porta.
        if (qual == Placa.NENHUMA) {
            val bx = janelas.first()
            p.circuloCheio(bx, base - 8, 3, CAL[3])
            for ((dx, dy) in listOf(0 to -3, 0 to 3, -3 to 0, 3 to 0)) p.ponto(bx + dx, base - 8 + dy, Paleta.FLOR_VERMELHA)
            p.circuloCheio(bx, base - 8, 1, azul[1])
        }
        p.linhaV(portaX, topo + 3, 5, FERRO[2])
        p.linhaH(portaX - 2, topo + 7, 5, FERRO[2])
        p.linhaH(portaX - 1, topo + 4, 3, FERRO[3])
        // Um barril e um caixote no canto.
        p.esfera(w - 8f, base - 1f, 3.5f, 4.5f, TRONCO)
        p.linhaH(w - 11, base - 2, 7, FERRO[1])
        Construcoes.alicerce(p, 4, base, w - 8, portaX - 5, 10)
        placa(p, ladoDaPlaca(portaX), topo + 4, qual, listOf(azul[0], azul[1], CAL[1], CAL[2]))
    }

    private fun barro(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 32
        reboco(p, 2, topo, w - 4, base - topo + 2, BARRO)
        // Os tijolos aparecendo onde o barro caiu.
        for ((tx, ty) in listOf(5 to 13, w - 14 to 20)) for (k in 0 until 3) {
            p.linhaH(tx + k, topo + ty + k * 2, 6, BARRO[1])
            p.ponto(tx + k + 3, topo + ty + k * 2 + 1, BARRO[0])
        }
        // Uma cúpula pequena nas casas largas, ou no templo.
        if (w > 48 || qual == Placa.TEMPLO) {
            p.esfera(w / 2f, topo - 6f, 10f, 10f, listOf(Paleta.OURO0, Paleta.OURO1, Paleta.OURO2, Paleta.OURO3))
            p.linhaV(w / 2, topo - 19, 5, Paleta.OURO2)
            p.retangulo(2, topo + 2, w - 4, 8, BARRO[2])
        }
        // O parapeito com os dentes, e as vigas de madeira saindo da parede.
        p.retangulo(1, topo - 3, w - 2, 5, BARRO[2])
        p.linhaH(1, topo - 3, w - 2, BARRO[3])
        p.linhaH(1, topo + 2, w - 2, BARRO[0])
        for (x in 1 until w - 3 step 8) {
            p.retangulo(x, topo - 7, 5, 4, BARRO[2])
            p.linhaH(x + 1, topo - 8, 3, BARRO[3])
            p.linhaV(x, topo - 7, 4, BARRO[3])
        }
        for (x in 7 until w - 5 step 11) {
            p.retangulo(x, topo + 5, 3, 3, Paleta.MADEIRA1)
            p.ponto(x, topo + 5, Paleta.MADEIRA3)
        }
        for (x in janelas) {
            // Janela em arco, com a treliça.
            p.retangulo(x - 3, topo + 14, 7, 8, BARRO[0])
            p.linhaH(x - 2, topo + 13, 5, BARRO[0])
            p.retangulo(x - 2, topo + 14, 5, 7, Cor.rgb(0x2A2030))
            for (yy in 0 until 7) for (xx in 0 until 5) if ((xx + yy) % 2 == 0) p.ponto(x - 2 + xx, topo + 14 + yy, Paleta.MADEIRA2)
        }
        // A porta: um arco escuro com a cortina de contas.
        p.retangulo(portaX - 5, base - 15, 11, 15, BARRO[0])
        p.linhaH(portaX - 4, base - 16, 9, BARRO[0])
        p.retangulo(portaX - 4, base - 14, 9, 14, Cor.rgb(0x2A1C1C))
        val (listra, clara) = TOLDOS[v % TOLDOS.size]
        for (xx in 0 until 9 step 2) p.linhaV(portaX - 4 + xx, base - 14, 9 - abs(xx - 4), listra)
        // O toldo listrado, com a barra recortada.
        for (yy in 0 until 6) for (xx in -8 - yy / 2..8 + yy / 2) {
            p.ponto(portaX + xx, base - 21 + yy, if (((xx + 20) / 3) % 2 == 0) listra else clara)
        }
        for (xx in -10..10) if (((xx + 20) % 3) != 0) p.ponto(portaX + xx, base - 15, if (((xx + 20) / 3) % 2 == 0) listra else clara)
        p.linhaH(portaX - 8, base - 22, 17, Paleta.MADEIRA1)
        // Um vaso ao lado.
        p.esfera(6f, base - 1f, 3.2f, 4f, rampa(0x5A2A1C, 0x92462C, 0xC0683E, 0xE49A68))
        p.linhaH(4, base - 5, 4, Cor.rgb(0x5A2A1C))
        p.linhaH(2, base + 2, w - 4, BARRO[0])
        placa(p, ladoDaPlaca(portaX) + 3, topo + 9, qual, listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3))
    }

    private fun nevada(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 21
        p.retangulo(w - 15, 3, 7, 12, PEDRA[1])
        p.linhaV(w - 15, 3, 12, PEDRA[2])
        p.retangulo(w - 16, 1, 9, 3, NEVE[3])
        troncos(p, 4, topo, w - 8, base - topo, TRONCO_FRIO)
        Construcoes.telhado(p, 6, topo + 3, 11f, w - 11f, 0f, w.toFloat(), TRONCO_FRIO)
        neve(p, 6, topo + 3, 11f, w - 11f, 0f, w.toFloat())
        for (x in janelas) {
            Construcoes.janela(p, x - 3, topo + 7, 6, 6, acesa = true)
            p.linhaH(x - 4, topo + 13, 8, NEVE[3])
        }
        porta(p, portaX, base, 9, 15, if (v % 2 == 0) TELHAS[0] else TELHAS[1], arco = false, aro = TRONCO_FRIO[0])
        // A lenha empilhada, com neve em cima, e a neve no pé da parede.
        val lx = if (v % 2 == 0) 2 else w - 14
        for (fila in 0 until 2) for (k in 0 until 3) {
            p.circuloCheio(lx + 2 + k * 4, base - 1 - fila * 4, 2, TRONCO[2])
            p.ponto(lx + 2 + k * 4, base - 1 - fila * 4, TRONCO[3])
        }
        p.linhaH(lx, base - 7, 12, NEVE[3])
        for (x in 2 until w - 2) if (abs(x - portaX) > 6) {
            val c = 1 + ruido(x / 2, 3, 107) % 3
            p.linhaV(x, base + 3 - c, c, if (x % 3 == 0) NEVE[2] else NEVE[3])
        }
        p.retangulo(portaX - 6, base, 12, 3, PEDRA[2])
        lampiao(p, portaX - 9, topo + 5)
        placa(p, ladoDaPlaca(portaX), topo + 4, qual, TRONCO)
    }

    private fun elfo(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 27
        val telha = TELHA_ELFICA[v % TELHA_ELFICA.size]
        // A parede de mármore, com as colunas finas.
        reboco(p, 5, topo, w - 10, base - topo, MARMORE)
        for (x in 5 until w - 4 step TILE) {
            val cx = minOf(x, w - 8)
            p.retangulo(cx, topo, 3, base - topo, MARMORE[3])
            p.linhaV(cx + 2, topo, base - topo, MARMORE[1])
            p.linhaH(cx - 1, base - 1, 5, MARMORE[1])
            p.linhaH(cx - 1, topo + 3, 5, Paleta.OURO2)
        }
        curvo(p, 9, topo + 3, w / 2f, 5f, w.toFloat(), telha)
        // A ponta dourada, com a pedra azul.
        p.linhaV(w / 2, 2, 8, Paleta.OURO2)
        p.linhaV(w / 2 - 1, 5, 5, Paleta.OURO1)
        p.ponto(w / 2, 1, Paleta.AGUA4)
        p.circuloCheio(w / 2, 4, 1, Paleta.AGUA3)
        for (x in janelas) janelaEmArco(p, x - 2, topo + 7, 5, 13, MARMORE[0], listOf(Paleta.AGUA1, Paleta.AGUA2, Paleta.AGUA3, Paleta.AGUA4))
        porta(p, portaX, base, 9, 17, listOf(telha[0], telha[1], telha[2], telha[3]), arco = true, aro = Paleta.OURO1)
        // A trepadeira de flores lilases.
        val lado = if (v % 2 == 0) 4 else w - 9
        for (y in topo + 4 until base - 2) {
            val dx = (sin(y * 0.55f) * 2f).roundToInt()
            p.ponto(lado + 2 + dx, y, Paleta.FOLHA2)
            if (y % 3 == 0) p.ponto(lado + 1 + dx, y, Paleta.FOLHA3)
            if (y % 5 == 0) {
                p.ponto(lado + 3 + dx, y, Cor.rgb(0xC89AE8))
                p.ponto(lado + 4 + dx, y, Cor.rgb(0xE8CCF8))
            }
        }
        p.retangulo(4, base, w - 8, 3, MARMORE[1])
        p.linhaH(4, base, w - 8, MARMORE[3])
        p.retangulo(portaX - 7, base, 14, 3, MARMORE[2])
        placa(p, ladoDaPlaca(portaX), topo + 5, qual, listOf(MARMORE[0], Paleta.OURO1, MARMORE[2], MARMORE[3]))
    }

    private fun forte(p: Pincel, w: Int, base: Int, portaX: Int, janelas: List<Int>, qual: Placa, v: Int) {
        val topo = base - 38
        blocos(p, 3, topo, w - 6, base - topo, PEDRA_ESCURA, 7, 5)
        // As ameias, com pontas de ferro.
        for (x in 2 until w - 4 step 8) {
            p.retangulo(x, topo - 6, 5, 7, PEDRA_ESCURA[2])
            p.linhaH(x, topo - 6, 5, PEDRA_ESCURA[3])
            p.linhaV(x + 4, topo - 5, 6, PEDRA_ESCURA[1])
            p.linhaV(x + 2, topo - 9, 3, FERRO[2])
        }
        p.retangulo(2, topo + 1, w - 4, 2, PEDRA_ESCURA[1])
        p.linhaH(2, topo + 1, w - 4, PEDRA_ESCURA[3])
        // As cintas de ferro.
        for (y in listOf(topo + 14, base - 4)) {
            p.linhaH(3, y, w - 6, FERRO[1])
            for (x in 6 until w - 4 step 7) p.ponto(x, y, FERRO[3])
        }
        // As seteiras, com a luz do fogo de dentro.
        for (x in janelas) {
            p.retangulo(x - 1, topo + 19, 3, 9, PEDRA_ESCURA[0])
            p.linhaV(x, topo + 20, 7, BRASA[1])
            p.ponto(x, topo + 23, BRASA[2])
        }
        // O estandarte sobre a porta.
        val pano = if (v % 2 == 0) TELHAS[0] else TELHAS[1]
        p.linhaH(portaX - 6, topo + 5, 13, FERRO[2])
        for (yy in 0 until 13) for (xx in -5..5) {
            if (yy > 9 && abs(xx) < (yy - 9) * 2) continue
            p.ponto(portaX + xx, topo + 6 + yy, if (abs(xx) == 5) pano[1] else if (xx < 0) pano[3] else pano[2])
        }
        p.circuloCheio(portaX, topo + 11, 2, Paleta.OURO1)
        p.ponto(portaX - 1, topo + 10, Paleta.OURO3)
        // O portão de ferro.
        porta(p, portaX, base, 11, 15, FERRO, arco = true, aro = PEDRA_ESCURA[0], macaneta = Paleta.OURO1)
        for (x in -4..4 step 2) p.linhaV(portaX + x, base - 12, 12, FERRO[0])
        p.linhaH(portaX - 5, base - 8, 11, FERRO[2])
        p.retangulo(3, base, w - 6, 3, PEDRA_ESCURA[1])
        p.linhaH(3, base, w - 6, PEDRA_ESCURA[2])
        placa(p, ladoDaPlaca(portaX), topo + 16, qual, FERRO)
    }
}
