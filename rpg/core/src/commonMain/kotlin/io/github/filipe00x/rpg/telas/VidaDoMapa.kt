package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.Incendio
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O que vive num mapa sem ninguém mandar: a água que brilha e os peixes que pulam, o vento no trigo e na copa das
 * árvores, as folhas que caem, as galinhas, o moinho, a fumaça das chaminés, o fogo das fogueiras, as brasas e as
 * borboletas. O mesmo mapa vivo serve para andar por ele e para as cenas da história. Nada aqui guarda estado: tudo sai
 * do tempo, então o mapa continua de onde estava.
 */
internal class VidaDoMapa(private val mapa: MapaRegiao) {
    /** Os tiles que aparecem na câmera (com um de folga), dentro do mapa. */
    private fun visiveis(largura: Int, altura: Int, c: Camera): Pair<IntRange, IntRange> {
        val c0 = (c.esquerda.floorDiv(TILE) - 1).coerceAtLeast(0)
        val c1 = ((c.esquerda + largura).floorDiv(TILE) + 1).coerceAtMost(mapa.terreno.colunas - 1)
        val l0 = (c.topo.floorDiv(TILE) - 1).coerceAtLeast(0)
        val l1 = ((c.topo + altura).floorDiv(TILE) + 1).coerceAtMost(mapa.terreno.linhas - 1)
        return (c0..c1) to (l0..l1)
    }

    private fun aparece(x: Float, y: Float, largura: Int, altura: Int, c: Camera, folga: Int = 40) =
        x > c.esquerda - folga && x < c.esquerda + largura + folga && y > c.topo - folga && y < c.topo + altura + folga + 30

    // ---- O vento nas árvores --------------------------------------------------------------------------------

    /** As árvores e as moitas que o vento balança e que soltam folhas (as grandes demais, como a Carvalha, não). */
    private val copas = if (mapa.interior) emptyList() else mapa.objetos.filter { !it.noChao && it.sprite.largura <= 48 && (it.tipo == TipoDeObjeto.ARVORE || it.tipo == TipoDeObjeto.ARBUSTO) }

    /**
     * O desenho da árvore ou da moita [o] agora, se o vento está passando por ela: as rajadas atravessam o mapa da
     * esquerda para a direita e empurram a copa um ou dois pixels.
     */
    fun aoVento(o: ObjetoNoMapa, t: Float): Sprite? {
        if (mapa.interior || o.noChao || o.sprite.largura > 48) return null
        if (Cidades.eMastro(o.sprite)) return tremulando(o.sprite, floor(t * 9f).toInt() + o.coluna * 3)
        if (o.tipo != TipoDeObjeto.ARVORE && o.tipo != TipoDeObjeto.ARBUSTO) return null
        val onda = sin(t * 0.85f - o.coluna * 0.21f - o.linha * 0.09f) + 0.35f * sin(t * 0.37f - o.coluna * 0.11f)
        if (onda < 0.62f) return null
        // Dentro da rajada, a copa treme.
        val treme = sin(t * 6.5f + o.coluna * 2.1f + o.linha)
        val forca = if (onda > 0.95f && treme > -0.3f) 2 else if (treme > -0.6f) 1 else 0
        return if (forca == 0) null else inclinadas.getOrPut(o.sprite) { arrayOf(inclinar(o.sprite, 1), inclinar(o.sprite, 2)) }[forca - 1]
    }

    /** As folhas que se soltam das copas à vista e descem balançando, da cor da própria árvore. */
    private fun folhas(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        for (o in copas) {
            if (o.tipo != TipoDeObjeto.ARVORE) continue
            val h = ruido(o.coluna, o.linha, 511)
            if (h.mod(3) != 0) continue
            val meio = o.coluna * TILE + o.larguraTiles * TILE / 2
            if (!aparece(meio.toFloat(), o.baseY.toFloat(), largura, altura, c, 30)) continue
            val periodo = 4.2f + h.mod(40) / 10f
            val tt = t + h.mod(97) / 9f
            val volta = floor(tt / periodo).toInt()
            val k = (tt - volta * periodo) / QUEDA_DA_FOLHA
            if (k > 1f) continue
            val r = ruido(h, volta, 13)
            val cores = coresDaCopa(o.sprite)
            val x = meio + r.mod(19) - 9 + sin(k * 9f + r) * 4f + k * 9f
            val y0 = o.baseY - o.sprite.altura * 0.6f
            val y = y0 + (o.baseY + 3f - y0) * k
            val cor = Cor.comAlfa(cores[r.mod(cores.size)], (255 * (1f - ((k - 0.8f) / 0.2f).coerceIn(0f, 1f))).toInt())
            p.ponto(x.roundToInt(), y.roundToInt(), cor)
            if (sin(k * 17f + r) > 0f) p.ponto(x.roundToInt() + 1, y.roundToInt(), cor) else p.ponto(x.roundToInt(), y.roundToInt() + 1, cor)
        }
    }

    // ---- Rente ao chão --------------------------------------------------------------------------------------

    /** O brilho da água e o vento no trigo, logo depois do chão. */
    fun noChao(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val (colunas, linhas) = visiveis(largura, altura, c)
        // Dentro da caverna não venta: a palha fica parada.
        val vento = !mapa.interior
        for (l in linhas) for (col in colunas) {
            when (mapa.terreno[col, l]) {
                Solo.AGUA -> {
                    brilhoNaAgua(p, t, col, l)
                    peixe(p, t, col, l)
                }
                Solo.TRIGO -> if (vento) ventoNoTrigo(p, t, col, l)
                else -> Unit
            }
        }
    }

    /** Um brilho que pisca na água, num lugar e numa hora diferentes em cada tile. */
    private fun brilhoNaAgua(p: Pincel, t: Float, c: Int, l: Int) {
        val h = ruido(c, l, 77)
        val periodo = 1.8f + h.mod(7) * 0.35f
        val fase = (t + h.mod(100) / 37f) % periodo
        if (fase >= 0.45f) return
        val x = c * TILE + 3 + h.mod(10)
        val y = l * TILE + 3 + (h / 10).mod(10)
        val agua = mapa.terreno.bioma.agua
        p.ponto(x, y, agua[4])
        if (fase in 0.1f..0.3f) {
            p.ponto(x - 1, y, agua[3])
            p.ponto(x + 1, y, agua[3])
            p.ponto(x, y - 1, agua[3])
            p.ponto(x, y + 1, agua[3])
        }
    }

    /** De vez em quando, no fundo, um peixe pula num arco e deixa dois anéis na água. */
    private fun peixe(p: Pincel, t: Float, c: Int, l: Int) {
        val h = ruido(c, l, 89)
        if (h.mod(7) != 0) return
        for (dl in -1..1) for (dc in -1..1) if (mapa.terreno[c + dc, l + dl] != Solo.AGUA) return
        val periodo = 6.5f + h.mod(50) / 10f
        val fase = (t + h.mod(83) / 7f) % periodo
        if (fase > 1.5f) return
        val lado = if (h % 2 == 0) 1 else -1
        val cx = c * TILE + TILE / 2
        val cy = l * TILE + TILE / 2 + 2
        val agua = mapa.terreno.bioma.agua
        fun anel(x: Int, idade: Float) {
            if (idade !in 0f..0.8f) return
            val k = idade / 0.8f
            Cinema.anel(p, x, cy, 1.5f + 6.5f * k, 0.8f + 3f * k, 1f, Cor.comAlfa(agua[4], (230 * (1f - k)).toInt()))
        }
        anel(cx - 7 * lado, fase)
        anel(cx + 7 * lado, fase - PULO_DO_PEIXE)
        val k = fase / PULO_DO_PEIXE
        if (k > 1f) return
        // Sobe de cabeça, vira no alto e desce de cabeça.
        Cinema.girado(p, if (lado > 0) PEIXE else PEIXE_ESPELHADO, cx + (k - 0.5f) * 14f * lado, cy - 1f - 15f * 4f * k * (1f - k), (k - 0.5f) * 2f * lado, 1f)
        // A água espirra onde ele sai e onde ele entra.
        val pingo = if (k < 0.45f) k / 0.45f else (k - 0.8f) / 0.45f
        if (pingo in 0f..1f) for (i in 0 until 5) {
            val px = (if (k < 0.5f) cx - 7 * lado else cx + 7 * lado) + ((i - 2) * (1.5f + 2.5f * pingo)).roundToInt()
            p.ponto(px, cy - 1 - ((5f + ruido(i, h, 3).mod(4)) * 4f * pingo * (1f - pingo)).roundToInt(), agua[4])
        }
    }

    /** O vento passando pelo trigo: uma onda de pontas claras que atravessa o campo. */
    private fun ventoNoTrigo(p: Pincel, t: Float, c: Int, l: Int) {
        for (k in 0 until 3) {
            val hx = ruido(c, l, 90 + k).mod(14) + 1
            val hy = ruido(c, l, 95 + k).mod(11) + 2
            val x = c * TILE + hx
            val onda = sin(t * 2.2f - x * 0.07f + l * 0.35f)
            if (onda < 0.6f) continue
            val y = l * TILE + hy
            val ponta = mapa.terreno.bioma.mato[3]
            p.ponto(x, y, ponta)
            p.ponto(x + 1, y - 1, ponta)
        }
    }

    // ---- Em pé ----------------------------------------------------------------------------------------------

    /** O moinho girando, as galinhas do terreiro, o fogo e a água da fonte, na fila de quem está mais na frente. */
    fun atores(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera): List<Ator> = buildList {
        val amb = mapa.ambientacao
        for ((i, f) in fogos.withIndex()) {
            if (aparece(f.x.toFloat(), f.y.toFloat(), largura, altura, c, 30)) add(Ator(f.baseY + 1) { fogo(p, t, i, f) })
        }
        for (o in fontes) {
            if (aparece(o.coluna * TILE + 32f, o.baseY.toFloat(), largura, altura, c, 60)) add(Ator(o.baseY + 1) { agua(p, t, o) })
        }
        for ((mx, my) in amb.moinhos) {
            if (!aparece(mx.toFloat(), my.toFloat(), largura, altura, c, 60)) continue
            add(
                Ator(my - Construcoes.EIXO_Y + ALTURA_DO_MOINHO) {
                    val pas = Construcoes.pas((t * 5f).toInt())
                    p.sprite(pas, mx - pas.largura / 2, my - pas.altura / 2)
                },
            )
        }
        for ((zi, z) in amb.galinhas.withIndex()) {
            val quantas = if (z.largura * z.altura >= 6) 3 else 1
            for (k in 0 until quantas) {
                val g = galinha(t, zi * 10 + k, z.coluna, z.linha, z.largura, z.altura)
                if (!aparece(g.x, g.y, largura, altura, c)) continue
                add(
                    Ator(g.y.toInt() + 1) {
                        val s = if (g.ciscando) GALINHA_CISCANDO else GALINHA
                        p.sprite(s, g.x.roundToInt() - s.largura / 2, g.y.roundToInt() - s.altura + 1, espelhar = g.esquerda)
                    },
                )
            }
        }
    }

    private class Galinha(val x: Float, val y: Float, val esquerda: Boolean, val ciscando: Boolean)

    /** Onde está a galinha [semente] agora: a cada tanto ela corre para outro ponto do terreiro e cisca. */
    private fun galinha(t: Float, semente: Int, coluna: Int, linha: Int, largura: Int, altura: Int): Galinha {
        val ciclo = 2.6f + semente.mod(5) * 0.3f
        val tt = t + semente * 0.77f
        val i = floor(tt / ciclo).toInt()
        val f = tt / ciclo - i
        fun ponto(k: Int): Pair<Float, Float> {
            val x = coluna * TILE + 3 + ruido(semente, k, 3).mod((largura * TILE - 6).coerceAtLeast(1))
            val y = linha * TILE + 6 + ruido(semente, k, 4).mod((altura * TILE - 8).coerceAtLeast(1))
            return x.toFloat() to y.toFloat()
        }
        val (x0, y0) = ponto(i - 1)
        val (x1, y1) = ponto(i)
        val anda = (f / 0.35f).coerceAtMost(1f)
        val ciscando = anda >= 1f && (tt * 3f).toInt() % 3 == 0
        return Galinha(x0 + (x1 - x0) * anda, y0 + (y1 - y0) * anda, x1 < x0, ciscando)
    }

    // ---- O fogo e a fonte -----------------------------------------------------------------------------------

    /** Um fogo do mapa: o pé da chama, em pixels, o tamanho dela e a base do que queima. */
    private class Chama(val x: Int, val y: Int, val tamanho: Float, val baseY: Int)

    private val fogos: List<Chama> = mapa.objetos.mapNotNull { o ->
        val meio = o.coluna * TILE + o.larguraTiles * TILE / 2
        when {
            o.sprite === Marcos.FOGUEIRA -> Chama(meio, o.baseY - 7, 19f, o.baseY)
            o.sprite === Construcoes.BRASEIRO -> Chama(meio, o.baseY - 5, 12f, o.baseY)
            o.sprite === Salas.LAREIRA -> Chama(meio, o.baseY - 4, 14f, o.baseY)
            else -> null
        }
    }

    /** A chama viva de uma fogueira, de um braseiro ou de uma lareira, com as fagulhas subindo. */
    private fun fogo(p: Pincel, t: Float, i: Int, f: Chama) {
        Fogo.labareda(p, f.x - (f.tamanho * 0.28f).roundToInt(), f.y, f.tamanho * 0.62f, t, i * 3 + 1)
        Fogo.labareda(p, f.x + (f.tamanho * 0.28f).roundToInt(), f.y, f.tamanho * 0.68f, t, i * 3 + 2)
        Fogo.labareda(p, f.x, f.y + 1, f.tamanho, t, i * 3)
        for (k in 0 until 4) {
            val fase = (t * 0.6f + k / 4f + i * 0.21f) % 1f
            val fx = f.x + (sin(fase * 7f + k * 2f + i) * 4f + (k - 1.5f) * 2f).roundToInt()
            p.ponto(fx, f.y - (f.tamanho * 0.7f + fase * 24f).roundToInt(), Cor.comAlfa(if (fase < 0.4f) BRASA_CLARA else BRASA, (255 * (1f - fase)).toInt()))
        }
    }

    private val fontes = mapa.objetos.filter { it.sprite === Cidades.FONTE_DO_HEROI }

    /** A água da fonte [o]: os fios que caem do pedestal na bacia, os respingos e os anéis onde eles batem. */
    private fun agua(p: Pincel, t: Float, o: ObjetoNoMapa) {
        val x0 = o.coluna * TILE + (o.larguraTiles * TILE - o.sprite.largura) / 2
        val cx = x0 + 24
        val cy = o.baseY - o.sprite.altura + 52
        for ((i, fio) in FIOS_DA_FONTE.withIndex()) {
            val (dx, dy) = fio
            // Cada fio são gotas que saem do pedestal e descem em arco.
            for (k in 0 until 6) {
                val f = (t * 1.15f + k / 6f + i * 0.17f) % 1f
                val x = cx + (dx * (0.35f + 0.65f * f)).roundToInt()
                val y = cy - 12 + ((dy + 12) * f * f - 5f * 4f * f * (1f - f) * 0.5f).roundToInt()
                p.ponto(x, y, if (k % 2 == 0) AGUA_CLARA else AGUA_MEIA)
                if (f > 0.5f) p.ponto(x, y - 1, AGUA_MEIA)
            }
            val anel = (t * 1.6f + i * 0.31f) % 1f
            Cinema.anel(p, cx + dx, cy + dy, 1f + 4f * anel, 0.5f + 1.8f * anel, 1f, Cor.comAlfa(AGUA_CLARA, (200 * (1f - anel)).toInt()))
        }
        // O sol na bacia.
        for (k in 0 until 4) {
            val s = ((t * 1.7f).toInt() * 7 + k * 13)
            val a = Cinema.sorte(k, s) * 6.28f
            p.ponto(cx + (cos(a) * 17f).roundToInt(), cy + (sin(a) * 6f).roundToInt(), Paleta.BRANCO)
        }
    }

    // ---- Por cima de tudo -----------------------------------------------------------------------------------

    /** Os [incendios] que a história acendeu: as chamas no telhado e a coluna de fumaça que se vê de longe. */
    fun incendios(p: Pincel, incendios: List<Incendio>, t: Float, largura: Int, altura: Int, c: Camera) {
        if (incendios.isEmpty()) return
        for ((i, f) in incendios.withIndex()) {
            if (!aparece(f.x.toFloat(), f.y.toFloat(), largura, altura, c, 90)) continue
            Fogo.colunaDeFumaca(p, f.x, f.y - (f.tamanho * 0.8f).roundToInt(), t, i)
            for (k in -1..1) Fogo.labareda(p, f.x + (k * f.tamanho * 0.34f).roundToInt(), f.y + abs(k), f.tamanho * (1f - 0.3f * abs(k)), t, i * 5 + k + 1)
        }
    }

    /** A fumaça das chaminés, as folhas que caem, as brasas da toca e as borboletas das flores. */
    fun porCima(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val amb = mapa.ambientacao
        folhas(p, t, largura, altura, c)
        for ((i, f) in amb.fumacas.withIndex()) {
            val (sx, sy) = f
            for (k in 0 until 4) {
                val fase = (t * 0.32f + k / 4f + i * 0.13f) % 1f
                val x = sx + (sin(fase * 5f + i) * 2.5f + fase * 7f).roundToInt()
                val y = sy - (fase * 26f).roundToInt()
                p.circuloCheio(x, y, 1 + (fase * 3f).toInt(), Cor.comAlfa(FUMACA, (140 * (1f - fase)).toInt()))
            }
        }
        for ((zi, z) in amb.brasas.withIndex()) {
            for (k in 0 until 10) {
                val s = zi * 31 + k
                val periodo = 2.4f + ruido(s, 1, 9).mod(10) * 0.15f
                val fase = ((t + ruido(s, 2, 9).mod(100) / 40f) % periodo) / periodo
                val x0 = z.coluna * TILE + ruido(s, 3, 9).mod(z.largura * TILE)
                val y0 = (z.linha + z.altura) * TILE - ruido(s, 4, 9).mod(z.altura * TILE / 2 + 1)
                val x = x0 + (sin(fase * 9f + k) * 3f).roundToInt()
                val y = y0 - (fase * 30f).roundToInt()
                val cor = when {
                    fase < 0.3f -> BRASA_CLARA
                    fase < 0.7f -> BRASA
                    else -> Cor.comAlfa(BRASA, (255 * (1f - fase) * 2.5f).toInt().coerceIn(0, 255))
                }
                p.ponto(x, y, cor)
            }
        }
        borboletas(p, t, largura, altura, c)
    }

    /** Algumas borboletas sobre os tiles de flores à vista, batendo as asas. */
    private fun borboletas(p: Pincel, t: Float, largura: Int, altura: Int, camera: Camera) {
        val (colunas, linhas) = visiveis(largura, altura, camera)
        for (l in linhas) for (c in colunas) {
            if (mapa.terreno[c, l] != Solo.FLORES) continue
            val h = ruido(c, l, 41)
            if (h.mod(7) != 0) continue
            val x = c * TILE + TILE / 2 + (sin(t * 1.3f + h) * 7f).roundToInt()
            val y = l * TILE + 2 + (cos(t * 2.1f + h) * 4f).roundToInt()
            val cor = BORBOLETAS[h.mod(BORBOLETAS.size)]
            val aberta = (t * 9f + h).toInt() % 2 == 0
            p.ponto(x, y, Paleta.PRETO)
            if (aberta) {
                p.ponto(x - 1, y - 1, cor)
                p.ponto(x + 1, y - 1, cor)
                p.ponto(x - 1, y, cor)
                p.ponto(x + 1, y, cor)
            } else {
                p.ponto(x, y - 1, cor)
            }
        }
    }

    companion object {
        /** Segundos que uma folha leva da copa ao chão, e um peixe no ar. */
        private const val QUEDA_DA_FOLHA = 2.6f
        private const val PULO_DO_PEIXE = 0.62f

        private val PEIXE: Sprite by lazy {
            Sprite.de(
                """
                ...dddd..
                d.dcccccd
                ddccccckc
                d.wwwwwww
                ...wwww..
                """.trimIndent(),
                mapOf('d' to Cor.rgb(0x34506C), 'c' to Cor.rgb(0x9CB8CC), 'w' to Cor.rgb(0xF0F8FC), 'k' to Cor.rgb(0x181824)),
            )
        }
        private val PEIXE_ESPELHADO: Sprite by lazy {
            val img = Imagem(PEIXE.largura, PEIXE.altura)
            for (y in 0 until PEIXE.altura) for (x in 0 until PEIXE.largura) img[x, y] = PEIXE[PEIXE.largura - 1 - x, y]
            Sprite.de(img)
        }

        /** Cada bandeira em [ONDAS] momentos do vento: feitas uma vez por desenho. */
        private val bandeiras = HashMap<Sprite, Array<Sprite>>()
        private const val ONDAS = 8

        /** A bandeira do mastro [s] no momento [quadro]: a onda sai do mastro e cresce até a ponta do pano. */
        private fun tremulando(s: Sprite, quadro: Int): Sprite = bandeiras.getOrPut(s) {
            Array(ONDAS) { q ->
                val img = Imagem(s.largura, s.altura)
                for (x in 0 until s.largura) {
                    val solta = ((x - 5) / 9f).coerceIn(0f, 1f)
                    val dy = if (x < 6) 0 else (sin(q * 6.2832f / ONDAS - x * 0.75f) * (0.5f + 1.3f * solta)).roundToInt()
                    for (y in 0 until s.altura) {
                        // A haste de cima e o pé do mastro ficam no lugar; só o pano balança.
                        val de = if (x < 6 || y < 7 || y > 32) y else y - dy
                        if (de in 0 until s.altura && (de >= 7 || y < 7)) img[x, y] = s[x, de]
                    }
                }
                Sprite.de(img)
            }
        }[quadro.mod(ONDAS)]

        /** Aonde cada fio da fonte cai na bacia, a partir do meio dela. */
        private val FIOS_DA_FONTE = listOf(-15 to 1, 15 to 1, -8 to 5, 8 to 5)
        private val AGUA_CLARA = Cor.rgb(0xE8F8FF)
        private val AGUA_MEIA = Cor.rgb(0x9CD0F0)

        /** Cada copa inclinada pelo vento, um e dois pixels: feitas uma vez por desenho. */
        private val inclinadas = HashMap<Sprite, Array<Sprite>>()

        /** O desenho [s] com a copa empurrada [forca] pixels para a direita; o tronco fica no lugar. */
        private fun inclinar(s: Sprite, forca: Int): Sprite {
            val img = Imagem(s.largura, s.altura)
            for (y in 0 until s.altura) {
                val f = y / s.altura.toFloat()
                val dx = if (f < 0.34f) forca else if (f < 0.62f) (forca + 1) / 2 else 0
                for (x in 0 until s.largura) {
                    val de = x - dx
                    if (de in 0 until s.largura) img[x, y] = s[de, y]
                }
            }
            return Sprite.de(img)
        }

        /** As cores das folhas de uma árvore, tiradas do desenho dela. */
        private val copasGuardadas = HashMap<Sprite, List<Int>>()

        private fun coresDaCopa(s: Sprite): List<Int> = copasGuardadas.getOrPut(s) {
            val meio = s.largura / 2
            val alto = s.altura * 2 / 5
            val vistas = mutableListOf<Int>()
            for (y in alto - 6..alto + 4 step 2) for (x in meio - 8..meio + 8 step 3) {
                val cor = s[x.coerceIn(0, s.largura - 1), y.coerceIn(0, s.altura - 1)]
                if (cor ushr 24 == 0xFF) vistas += cor
            }
            // As mais claras aparecem melhor no ar.
            vistas.distinct().sortedByDescending { Cor.vermelho(it) + Cor.verde(it) + Cor.azul(it) }.take(3).ifEmpty { listOf(Paleta.FOLHA3) }
        }

        /** Do eixo das pás até o chão do moinho, em pixels do mapa. */
        private const val ALTURA_DO_MOINHO = 64

        private val FUMACA = Cor.rgb(0xB8B4BC)
        private val BRASA = Cor.rgb(0xE8601C)
        private val BRASA_CLARA = Cor.rgb(0xFFC048)
        private val BORBOLETAS = listOf(Cor.rgb(0xF8F8F8), Cor.rgb(0xF8D848), Cor.rgb(0x88C8F8), Cor.rgb(0xF89090))

        private val CORES_DA_GALINHA = mapOf(
            'w' to Cor.rgb(0xF4F0E8), 'g' to Cor.rgb(0xC8C0B4), 'r' to Cor.rgb(0xD83828),
            'y' to Cor.rgb(0xF0A830), 'k' to Cor.rgb(0x201818), 'o' to Cor.rgb(0xD88828),
        )

        /** A galinha, virada para a direita. */
        val GALINHA: Sprite by lazy {
            Sprite.de(
                """
                ....r..
                ...wky.
                w..ww..
                wwwwg..
                .wggg..
                ..o.o..
                """.trimIndent(),
                CORES_DA_GALINHA,
            )
        }

        /** A galinha ciscando, com o bico no chão. */
        val GALINHA_CISCANDO: Sprite by lazy {
            Sprite.de(
                """
                .......
                w......
                ww.....
                wwwwr..
                .wggwky
                ..o.o..
                """.trimIndent(),
                CORES_DA_GALINHA,
            )
        }

        /** A galinha correndo, com as asas abertas. */
        val GALINHA_CORRENDO: Sprite by lazy {
            Sprite.de(
                """
                .w..r..
                .ww.wky
                w.www..
                wwwwg..
                .wggg..
                .o...o.
                """.trimIndent(),
                CORES_DA_GALINHA,
            )
        }
    }
}
