package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Pedras
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.arte.Plantas
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Textura
import io.github.filipe00x.rpg.arte.esfera
import io.github.filipe00x.rpg.arte.limiarBayer
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.arte.tomDaRampa
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.ObjetoNoMapa
import kotlin.math.abs
import kotlin.math.sin

/** Posição do herói no mapa, em tiles, e o desenho dele (que muda com a aparência e o equipamento). */
class HeroiNoMapa(val coluna: Int, val linha: Int, val sprite: Sprite = Personagens.HEROI_MAPA) {
    /** Centro dos pés, em pixels do mapa. */
    val pesX get() = coluna * TILE + TILE / 2
    val pesY get() = (linha + 1) * TILE - 2
}

/** Algo que se mexe no mapa, desenhado na ordem de quem está mais na frente: [baseY] é a linha do chão em que pisa. */
class Ator(val baseY: Int, val desenho: () -> Unit)

/** Canto de cima à esquerda da parte do mapa que aparece. */
class Camera(val esquerda: Int, val topo: Int) {
    companion object {
        /**
         * Câmera que põe o ponto ([focoX], [focoY]) do mapa na posição ([telaX], [telaY]) da
         * área de [largura]×[altura], sem mostrar nada além das bordas do mapa.
         */
        fun focada(mapa: MapaRegiao, focoX: Int, focoY: Int, largura: Int, altura: Int, telaX: Int, telaY: Int): Camera {
            val maxX = (mapa.chao.largura - largura).coerceAtLeast(0)
            val maxY = (mapa.chao.altura - altura).coerceAtLeast(0)
            return Camera((focoX - telaX).coerceIn(0, maxX), (focoY - telaY).coerceIn(0, maxY))
        }
    }
}

/** Desenho do mapa de uma região, visto por uma [Camera]. */
object VistaDoMapa {

    /**
     * Desenha chão, objetos e herói na área ([x], [y], [largura], [altura]). Quem está mais
     * embaixo na tela é desenhado por último, para ficar na frente. [porCima] desenha em
     * coordenadas do mapa depois de tudo (marcadores, efeitos).
     */
    fun desenhar(
        p: Pincel, mapa: MapaRegiao, x: Int, y: Int, largura: Int, altura: Int,
        camera: Camera, heroi: HeroiNoMapa?, porCima: (Pincel) -> Unit = {},
    ) = desenhar(p, mapa, x, y, largura, altura, camera, heroi, noChao = {}, atores = emptyList(), porCima = porCima)

    /**
     * Como o outro [desenhar], com mais duas camadas, nas coordenadas do mapa: [noChao] vem logo
     * depois do chão (marcas, avisos, fogo rasteiro) e os [atores] entram na fila de quem está mais
     * na frente, junto com os objetos (cada um com a linha do chão em que pisa).
     */
    fun desenhar(
        p: Pincel, mapa: MapaRegiao, x: Int, y: Int, largura: Int, altura: Int,
        camera: Camera, heroi: HeroiNoMapa?, noChao: (Pincel) -> Unit, atores: List<Ator>,
        porCima: (Pincel) -> Unit = {},
        /** Troca o desenho de um objeto (o baú aberto); null mantém o dele. */
        trocar: ((ObjetoNoMapa) -> Sprite?)? = null,
        /** Os objetos que a história pôs no mapa ([io.github.filipe00x.rpg.mundo.Passageiro]). */
        passageiros: List<ObjetoNoMapa> = emptyList(),
        /** A hora, para a água e o trigal se mexerem; null desenha o chão parado. */
        tempo: Float? = null,
    ) {
        val objetos = if (passageiros.isEmpty()) mapa.objetos else mapa.objetos + passageiros
        // Só os objetos que aparecem na câmera: o mapa grande tem centenas deles.
        val x0 = camera.esquerda
        val y0 = camera.topo
        fun aparece(o: ObjetoNoMapa, s: Sprite): Boolean {
            val ox = o.coluna * TILE + (o.larguraTiles * TILE - s.largura) / 2
            val oy = o.baseY - s.altura
            return ox < x0 + largura && ox + s.largura > x0 && oy < y0 + altura && oy + s.altura > y0
        }
        fun desenhoDe(o: ObjetoNoMapa): Sprite = trocar?.invoke(o) ?: o.sprite
        p.recortado(x, y, largura, altura) {
            p.deslocado(x - camera.esquerda, y - camera.topo) {
                mapa.chao.garantir(x0, y0, x0 + largura, y0 + altura)
                p.imagem(mapa.chao.imagem, 0, 0)
                if (tempo != null) AguaViva(mapa, tempo).desenhar(p, x0, y0, x0 + largura, y0 + altura)
                for (o in objetos) {
                    if (!o.noChao) continue
                    val s = desenhoDe(o)
                    if (aparece(o, s)) p.sprite(s, o.coluna * TILE + (o.larguraTiles * TILE - s.largura) / 2, o.baseY - s.altura)
                }
                noChao(p)
                val itens = mutableListOf<Triple<Int, Int, () -> Unit>>()
                for (o in objetos) {
                    if (o.noChao) continue
                    val s = desenhoDe(o)
                    if (!aparece(o, s)) continue
                    itens += Triple(o.baseY, 0) { p.sprite(s, o.coluna * TILE + (o.larguraTiles * TILE - s.largura) / 2, o.baseY - s.altura) }
                }
                if (heroi != null) {
                    itens += Triple(heroi.pesY + 2, 1) { desenharHeroi(p, heroi) }
                }
                for (a in atores) itens += Triple(a.baseY, 1, a.desenho)
                itens.sortWith(compareBy({ it.first }, { it.second }))
                for ((_, _, desenho) in itens) desenho()
                porCima(p)
            }
        }
    }

    /**
     * Fora do mapa, a mata fechada: o chão de folhas escuras e as árvores em fileiras desencontradas. Num
     * lugar fechado (a Toca), a rocha maciça. Só desenha alguma coisa quando a câmera passa da borda do mapa.
     */
    fun mata(p: Pincel, mapa: MapaRegiao, x: Int, y: Int, largura: Int, altura: Int, camera: Camera) {
        val mapaL = mapa.chao.largura
        val mapaA = mapa.chao.altura
        val esq = camera.esquerda
        val topo = camera.topo
        if (esq >= 0 && topo >= 0 && esq + largura <= mapaL && topo + altura <= mapaA) return
        val colunas = mapaL / TILE
        val linhas = mapaA / TILE
        val c0 = esq.floorDiv(TILE) - 2
        val c1 = (esq + largura).floorDiv(TILE) + 1
        val l0 = topo.floorDiv(TILE) - 2
        val l1 = (topo + altura).floorDiv(TILE) + 1
        fun fora(c: Int, l: Int) = c < 0 || l < 0 || c >= colunas || l >= linhas
        val bioma = mapa.terreno.bioma
        if (mapa.interior) {
            // Num lugar fechado, a rocha maciça; no Altar dos Céus, o céu.
            val cor = if (bioma.textura == Textura.NUVEM) bioma.abismo[1] else bioma.topoDaParede
            p.recortado(x, y, largura, altura) {
                p.deslocado(x - esq, y - topo) {
                    for (l in l0..l1) for (c in c0..c1) if (fora(c, l)) p.retangulo(c * TILE, l * TILE, TILE, TILE, cor)
                }
            }
            return
        }
        p.recortado(x, y, largura, altura) {
            p.deslocado(x - esq, y - topo) {
                // O chão da mata, de um ladrilho pronto (desenhar ponto a ponto custaria caro no relógio).
                val chao = chaoDaMata(bioma)
                for (l in l0..l1) for (c in c0..c1) {
                    if (!fora(c, l)) continue
                    p.recortado(c * TILE, l * TILE, TILE, TILE) {
                        p.imagem(chao, (c * TILE).floorDiv(chao.largura) * chao.largura, (l * TILE).floorDiv(chao.altura) * chao.altura)
                    }
                }
                val arvore = Natureza.arvoreDe(bioma.beira.arvoredo)
                for (l in l0..l1) for (c in c0..c1) {
                    if (!fora(c, l) || (c + l).mod(2) != 0) continue
                    val dx = ruido(c, l, 5).mod(5) - 2
                    val s = Plantas.variacao(arvore, c, l)
                    p.sprite(s, c * TILE + TILE / 2 - s.largura / 2 + dx, (l + 1) * TILE - s.altura)
                }
            }
        }
    }

    /** O chão de folhas da mata de cada bioma, 64×64, que se repete. */
    private val chaosDaMata = mutableMapOf<Bioma, Imagem>()

    private fun chaoDaMata(b: Bioma): Imagem = chaosDaMata.getOrPut(b) {
        val tons = b.beira.chao
        val img = Imagem(64, 64)
        // Folhas caídas umas por cima das outras, com o escuro nos vãos.
        val folhas = Pedras(64, 5, 4, 31, .95f)
        for (yy in 0 until 64) for (xx in 0 until 64) {
            val sorte = folhas.sorte(xx, yy)
            val base = if (sorte < 0.5f) tons[0] else if (sorte < 0.88f) tons[1] else tons[2]
            img[xx, yy] = Cor.misturar(base, tons[0], if (folhas.beira(xx, yy) < 0.7f) 0.8f else 0.25f - folhas.luz(xx, yy) * 0.25f)
        }
        img
    }

    /** O herói com a sombra, em coordenadas do mapa. */
    fun desenharHeroi(p: Pincel, h: HeroiNoMapa) {
        val sombra = Cor.comAlfa(Paleta.PRETO, 70)
        p.elipseCheia(h.pesX, h.pesY, 6, 2, sombra)
        val s = h.sprite
        p.sprite(s, h.pesX - s.largura / 2, h.pesY + 1 - s.altura)
    }
}

/** Fundo das batalhas no Vale do Trigo: céu, nuvens, montanhas, árvores ao longe e o trigal. */
object CenarioBatalha {

    private val CEU = listOf(Paleta.CEU0, Paleta.CEU1, Paleta.CEU2)
    private val MONTANHA_LONGE = Cor.misturar(Paleta.CEU0, Paleta.ARDOSIA2, 0.45f)
    private val MONTANHA_LONGE_LUZ = Cor.misturar(Paleta.CEU1, Paleta.ARDOSIA3, 0.35f)
    private val COLINA = Cor.misturar(Paleta.GRAMA2, Paleta.CEU1, 0.45f)
    private val COLINA_LUZ = Cor.misturar(Paleta.GRAMA3, Paleta.CEU2, 0.4f)
    private val FOLHAGEM = listOf(Paleta.FOLHA1, Paleta.FOLHA2, Paleta.FOLHA3, Paleta.FOLHA4)

    /**
     * Desenha o fundo na área dada. [horizonte] é a altura (a partir de [y]) em que o céu
     * encontra o campo.
     */
    fun desenhar(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, horizonte: Int) {
        p.recortado(x, y, largura, altura) {
            p.deslocado(x, y) {
                ceu(p, largura, horizonte)
                nuvens(p, largura, horizonte)
                montanhas(p, largura, horizonte)
                arvoresAoLonge(p, largura, horizonte)
                campo(p, largura, altura, horizonte)
            }
        }
    }

    private fun ceu(p: Pincel, largura: Int, horizonte: Int) {
        for (yy in 0 until horizonte) {
            val v = yy.toFloat() / horizonte
            for (xx in 0 until largura) p.ponto(xx, yy, tomDaRampa(CEU, v * 1.05f))
        }
    }

    private fun nuvens(p: Pincel, largura: Int, horizonte: Int) {
        // Cada nuvem é um punhado de elipses com a base cortada reta. A camada branca fica
        // um pouco acima e à esquerda da sombreada, que aparece embaixo e à direita.
        fun nuvem(cx: Int, base: Int, t: Int) {
            val bolhas = listOf(
                intArrayOf(-2 * t, t * 6 / 5, t * 9 / 10),
                intArrayOf(-t * 3 / 5, t * 13 / 10, t * 3 / 2),
                intArrayOf(t * 9 / 10, t * 6 / 5, t * 11 / 10),
                intArrayOf(t * 11 / 5, t * 9 / 10, t * 7 / 10),
            )
            val esquerda = cx - 4 * t
            val topo = base - 3 * t
            p.recortado(esquerda, topo, 8 * t, base - topo) {
                for (b in bolhas) p.elipseCheia(cx + b[0], base, b[1], b[2], Paleta.NUVEM_SOMBRA)
            }
            p.recortado(esquerda, topo, 8 * t, base - 2 - topo) {
                for (b in bolhas) p.elipseCheia(cx + b[0] - 1, base - 2, b[1], b[2], Paleta.NUVEM)
            }
        }
        nuvem(largura * 17 / 100, horizonte * 62 / 100, 4)
        nuvem(largura * 80 / 100, horizonte * 48 / 100, 5)
        nuvem(largura * 52 / 100, horizonte * 80 / 100, 2)
    }

    private fun montanhas(p: Pincel, largura: Int, horizonte: Int) {
        // Cordilheira ao longe: soma de senos, com o lado esquerdo dos picos iluminado.
        fun altura(xx: Int) = horizonte * (0.3f + 0.1f * sin(xx * 0.08f + 1f) + 0.05f * sin(xx * 0.21f + 2f)) +
            1.5f * abs(sin(xx * 0.45f))
        for (xx in 0 until largura) {
            val topo = (horizonte - altura(xx)).toInt()
            val subindo = altura(xx + 1) > altura(xx - 1)
            for (yy in topo until horizonte) {
                val luz = subindo && yy < topo + 3 + (xx % 2)
                p.ponto(xx, yy, if (luz) MONTANHA_LONGE_LUZ else MONTANHA_LONGE)
            }
        }
        // Colinas verdes mais perto.
        for (xx in 0 until largura) {
            val h = horizonte * (0.14f + 0.06f * sin(xx * 0.045f + 4f) + 0.025f * sin(xx * 0.12f))
            val topo = (horizonte - h).toInt()
            for (yy in topo until horizonte) {
                val borda = yy < topo + 2
                p.ponto(xx, yy, if (borda) COLINA_LUZ else COLINA)
            }
        }
    }

    private fun arvoresAoLonge(p: Pincel, largura: Int, horizonte: Int) {
        var xx = -4
        var i = 0
        while (xx < largura + 6) {
            val r = 3 + ruido(i, 1, 9) % 3
            if (ruido(i, 2, 9) % 4 != 0) {
                p.esfera(xx.toFloat(), horizonte - r * 0.6f, r.toFloat(), r * 0.9f, FOLHAGEM, brilho = -0.15f)
            }
            xx += r + 2 + ruido(i, 3, 9) % 3
            i++
        }
    }

    private fun campo(p: Pincel, largura: Int, altura: Int, horizonte: Int) {
        val faixaTrigo = ((altura - horizonte) * 0.3f).toInt().coerceAtLeast(6)
        val inicioGrama = horizonte + faixaTrigo
        // Fileiras de trigo cada vez mais largas para a frente, dando a ideia de perspectiva.
        var topoFileira = horizonte
        var passo = 2
        var fileira = 0
        while (topoFileira < inicioGrama) {
            for (yy in topoFileira until minOf(topoFileira + passo, inicioGrama)) {
                val dentro = yy - topoFileira
                for (xx in 0 until largura) {
                    val coluna = (xx + fileira * 2) % 3
                    val cor = when {
                        dentro == 0 -> if (coluna == 0) Paleta.TRIGO3 else Paleta.TRIGO2
                        dentro == 1 && passo > 3 -> if (coluna == 2) Paleta.TRIGO1 else Paleta.TRIGO2
                        coluna == 2 -> Paleta.TRIGO0
                        else -> Paleta.TRIGO1
                    }
                    p.ponto(xx, yy, cor)
                }
            }
            topoFileira += passo
            passo++
            fileira++
        }
        for (yy in inicioGrama until altura) {
            val v = (yy - inicioGrama).toFloat() / (altura - inicioGrama).coerceAtLeast(1)
            for (xx in 0 until largura) {
                p.ponto(xx, yy, tomDaRampa(listOf(Paleta.GRAMA2, Paleta.GRAMA3), 0.62f - v * 0.6f))
            }
        }
        // Beirada de grama escura logo abaixo do trigal e tufos espalhados.
        for (xx in 0 until largura) {
            p.ponto(xx, inicioGrama, Paleta.GRAMA1)
            if (ruido(xx, 0, 4) % 3 == 0) p.ponto(xx, inicioGrama - 1, Paleta.GRAMA1)
        }
        for (yy in inicioGrama + 2 until altura) {
            for (xx in 0 until largura) {
                val r = ruido(xx, yy, 21) % 1000
                if (r < 14) {
                    p.ponto(xx, yy, Paleta.GRAMA1)
                    p.ponto(xx + 2, yy, Paleta.GRAMA1)
                    p.ponto(xx + 1, yy + 1, Paleta.GRAMA1)
                } else if (r < 22) {
                    p.ponto(xx, yy, Paleta.GRAMA4)
                }
            }
        }
    }

    /** Clareira de terra batida onde cada lutador pisa (centro em [cx], [cy]). */
    fun clareira(p: Pincel, cx: Int, cy: Int, rx: Int, ry: Int) {
        p.elipseCheia(cx, cy, rx + 1, ry + 1, Paleta.GRAMA1)
        for (yy in cy - ry..cy + ry) {
            for (xx in cx - rx..cx + rx) {
                val nx = (xx - cx).toFloat() / rx
                val ny = (yy - cy).toFloat() / ry
                val d = nx * nx + ny * ny
                if (d > 1f) continue
                val cor = when {
                    d > 0.72f -> if (limiarBayer(xx, yy) < 0.5f) Paleta.TERRA1 else Paleta.GRAMA2
                    ny < -0.2f && d < 0.4f -> Paleta.TERRA3
                    else -> if (ruido(xx, yy, 31) % 9 == 0) Paleta.TERRA1 else Paleta.TERRA2
                }
                p.ponto(xx, yy, cor)
            }
        }
    }
}

/** Efeitos de luz das cenas: o fim de tarde, a noite e o feixe de luz da Deusa. */
object Efeitos {

    /** Escurece a área como no fim da tarde, puxando as cores para o roxo. */
    fun entardecer(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        p.filtrar(x, y, largura, altura) { cor, _, _ ->
            val r = Cor.vermelho(cor) * 150 / 255
            val g = Cor.verde(cor) * 118 / 255
            val b = Cor.azul(cor) * 178 / 255
            Cor.rgb((r shl 16) or (g shl 8) or b)
        }
    }

    /** Escurece a área como de noite, puxando as cores para o azul do luar. */
    fun noite(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        p.filtrar(x, y, largura, altura) { cor, _, _ ->
            val r = Cor.vermelho(cor) * 64 / 255 + 6
            val g = Cor.verde(cor) * 82 / 255 + 10
            val b = Cor.azul(cor) * 132 / 255 + 30
            Cor.rgb((r shl 16) or (g shl 8) or b)
        }
    }

    /**
     * Coluna de luz dourada descendo do céu até ([cx], [baseY]), com [largura] pixels.
     * O centro é mais forte e as bordas se desfazem em pontilhado.
     */
    fun feixeDeLuz(p: Pincel, cx: Int, topo: Int, baseY: Int, largura: Int) {
        val meia = largura / 2f
        p.filtrar(cx - largura / 2 - 1, topo, largura + 3, baseY - topo + 1) { cor, px, py ->
            val d = abs(px + 0.5f - cx) / meia
            if (d >= 1f) return@filtrar cor
            val forca = (1f - d * d) * 0.85f
            if (d > 0.7f && limiarBayer(px, py) > (1f - d) / 0.3f) return@filtrar cor
            Cor.misturar(cor, if (d < 0.3f) Paleta.BRANCO else Paleta.OURO3, forca)
        }
        // Anel brilhante no chão e faíscas subindo.
        p.elipseCheia(cx, baseY, largura / 2 + 3, 3, Cor.comAlfa(Paleta.OURO3, 140))
        p.elipseCheia(cx, baseY, largura / 2 - 1, 2, Cor.comAlfa(Paleta.BRANCO, 170))
        for (k in 0 until 7) {
            val fx = cx - largura / 2 - 3 + ruido(k, 5, 77) % (largura + 6)
            val fy = topo + 6 + ruido(k, 6, 77) % (baseY - topo - 8).coerceAtLeast(1)
            faisca(p, fx, fy, if (k % 3 == 0) Paleta.BRANCO else Paleta.OURO3)
        }
    }

    /** Faísca em cruz de 3×3. */
    fun faisca(p: Pincel, x: Int, y: Int, cor: Int) {
        p.ponto(x, y, cor)
        p.ponto(x - 1, y, Cor.comAlfa(cor, 150))
        p.ponto(x + 1, y, Cor.comAlfa(cor, 150))
        p.ponto(x, y - 1, Cor.comAlfa(cor, 150))
        p.ponto(x, y + 1, Cor.comAlfa(cor, 150))
    }
}
