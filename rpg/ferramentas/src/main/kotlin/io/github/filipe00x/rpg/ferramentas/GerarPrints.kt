package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.Aviso
import io.github.filipe00x.rpg.telas.BotaoDeHabilidade
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.CenaDaArena
import io.github.filipe00x.rpg.telas.Ficha
import io.github.filipe00x.rpg.telas.HeroiNoMapa
import io.github.filipe00x.rpg.telas.MonstroNaArena
import io.github.filipe00x.rpg.telas.NumeroDeDano
import io.github.filipe00x.rpg.telas.Projetil
import io.github.filipe00x.rpg.telas.TelaArena
import io.github.filipe00x.rpg.telas.TelaCriacao
import io.github.filipe00x.rpg.telas.TelaDialogo
import io.github.filipe00x.rpg.telas.TelaMapa
import java.awt.BasicStroke
import java.awt.Color
import java.awt.GradientPaint
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/*
 * Gera as imagens da "prova de visual": as telas de exemplo no tamanho real do relógio
 * e do celular, duas folhas de resumo e o catálogo de aparência e equipamento.
 * Rode com: gradle :ferramentas:run
 */

/** O herói dos exemplos, como se o jogador tivesse acabado de criá-lo. */
private val APARENCIA = Aparencia("Caio", TomDePele.MORENA, CorDoCabelo.RUIVO, RoupaInicial.LENHADOR)

private val HEROI = Ficha(
    APARENCIA.nome, nivel = 3, vida = 34, vidaMax = 40, magia = 12, magiaMax = 15,
    experiencia = 45, experienciaProxima = 80,
)
private val POSICAO_HEROI = HeroiNoMapa(11, 8, Heroi.noMapa(APARENCIA))

private const val FALA_DA_DEUSA =
    "Camponês do Vale do Trigo... ouça a minha voz. O Rei Demônio despertou, e os demônios " +
        "dele já chegaram à sua vila. Aceite a minha bênção e lute!"

/** A luta de exemplo: o herói golpeia um diabrete, outro joga uma bola de fogo e o terceiro marca o chão. */
private fun cenaDaArena(): CenaDaArena {
    fun diabrete(x: Int, y: Int, vida: Int) = MonstroNaArena(
        "Diabrete", 2, Personagens.DIABRETE, Personagens.PES_DIABRETE_X, Personagens.PES_DIABRETE_Y, x, y, vida, 22,
    )
    return CenaDaArena(
        chao = ValeDoTrigo.arena,
        heroi = Heroi.naArena(APARENCIA),
        // O herói golpeia o alvo, à direita; um diabrete atrás dele chega perto e o da
        // esquerda atira uma bola de fogo. O aviso vermelho embaixo do herói é a magia que vem.
        heroiX = 133, heroiY = 178,
        monstros = listOf(diabrete(163, 166, 9), diabrete(101, 158, 22), diabrete(129, 147, 16)),
        alvo = 0,
        avisos = listOf(Aviso.Circulo(135, 182, 21, 12, carga = 0.6f)),
        projeteis = listOf(Projetil(120f, 149f, 28f, 34f)),
        danos = listOf(NumeroDeDano(178, 128, "12")),
        golpeando = true,
        focoX = 136, focoY = 150,
    )
}

private val ARENA = TelaArena(
    cena = cenaDaArena(),
    ficha = HEROI,
    classe = "Espadachim",
    habilidades = listOf(
        BotaoDeHabilidade("Corte Duplo", Interface.CORTE_DUPLO, recarga = 4),
        BotaoDeHabilidade("Guarda Alta", Interface.GUARDA_ALTA, recarga = 12, falta = 6.2f),
        BotaoDeHabilidade("Investida", Interface.INVESTIDA, recarga = 8),
    ),
    esquiva = BotaoDeHabilidade("Esquiva", Interface.ESQUIVA, recarga = 3),
    pocoes = 3,
)

private class Amostra(val nome: String, val titulo: String, val desenhar: (Pincel, Aparelho) -> Unit)

private val AMOSTRAS = listOf(
    Amostra("criacao", "Criação do herói") { p, ap ->
        TelaCriacao(APARENCIA, CampoDaCriacao.CABELO).desenhar(p, ap)
    },
    Amostra("mapa", "Mapa da região") { p, ap ->
        TelaMapa(ValeDoTrigo.mapa, POSICAO_HEROI, HEROI, selecionado = 1).desenhar(p, ap)
    },
    Amostra("arena", "Batalha na arena") { p, ap -> ARENA.desenhar(p, ap) },
    Amostra("dialogo", "Diálogo") { p, ap ->
        TelaDialogo(ValeDoTrigo.mapa, POSICAO_HEROI, "Deusa", Personagens.RETRATO_DEUSA, FALA_DA_DEUSA, "Prólogo")
            .desenhar(p, ap)
    },
)

private class Tela(val aparelho: Aparelho, val larguraPx: Int, val alturaPx: Int)

fun main(args: Array<String>) {
    val pasta = File(args.firstOrNull() ?: "docs/prova-visual").apply { mkdirs() }
    val relogio44 = Tela(Aparelho.relogio(480, "Galaxy Watch8 44 mm"), 480, 480)
    val relogio40 = Tela(Aparelho.relogio(438, "Galaxy Watch8 40 mm"), 438, 438)
    val celular = Tela(
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48, nome = "Celular 1080×2400"),
        1080, 2400,
    )

    val relogios = AMOSTRAS.map { a -> a to renderizar(a, relogio44) }
    val celulares = AMOSTRAS.map { a -> a to renderizar(a, celular) }

    for ((a, img) in relogios) salvar(ampliar(img, relogio44), File(pasta, "relogio-44mm-${a.nome}.png"))
    for (a in AMOSTRAS) salvar(ampliar(renderizar(a, relogio40), relogio40), File(pasta, "relogio-40mm-${a.nome}.png"))
    for ((a, img) in celulares) salvar(ampliar(img, celular), File(pasta, "celular-${a.nome}.png"))

    salvar(folhaDosRelogios(relogios, relogio44), File(pasta, "resumo-relogio.png"))
    salvar(folhaDosCelulares(celulares, celular), File(pasta, "resumo-celular.png"))
    salvar(catalogo(), File(pasta, "catalogo-aparencia-e-equipamento.png"))
    println("Imagens geradas em ${pasta.absolutePath}")
    for (t in listOf(relogio44, relogio40, celular)) println("  ${t.aparelho}")
}

/** Desenha a amostra na resolução lógica do aparelho. */
private fun renderizar(amostra: Amostra, tela: Tela): Imagem {
    val ap = tela.aparelho
    val img = Imagem(ap.largura, ap.altura)
    img.preencher(Paleta.PRETO)
    amostra.desenhar(Pincel(img), ap)
    return img
}

/**
 * Amplia sem suavizar, como o aparelho vai fazer, centralizando a sobra. No relógio,
 * tudo fora do círculo fica preto (com a borda suavizada só para a imagem ficar bonita).
 */
private fun ampliar(img: Imagem, tela: Tela, escala: Int = tela.aparelho.escala, foraTransparente: Boolean = false): BufferedImage {
    val larguraPx = if (escala == tela.aparelho.escala) tela.larguraPx else img.largura * escala
    val alturaPx = if (escala == tela.aparelho.escala) tela.alturaPx else img.altura * escala
    val saida = BufferedImage(larguraPx, alturaPx, BufferedImage.TYPE_INT_ARGB)
    val sobraX = (larguraPx - img.largura * escala) / 2
    val sobraY = (alturaPx - img.altura * escala) / 2
    val linha = IntArray(larguraPx)
    for (y in 0 until alturaPx) {
        val ly = (y - sobraY) / escala
        for (x in 0 until larguraPx) {
            val lx = (x - sobraX) / escala
            linha[x] = if (x < sobraX || y < sobraY || lx >= img.largura || ly >= img.altura) {
                Paleta.PRETO
            } else {
                img[lx, ly] or (0xFF shl 24)
            }
        }
        saida.setRGB(0, y, larguraPx, 1, linha, 0, larguraPx)
    }
    if (tela.aparelho.redondo) mascaraRedonda(saida, foraTransparente)
    return saida
}

/** Apaga o que fica fora do círculo: pinta de preto ou deixa transparente. */
private fun mascaraRedonda(img: BufferedImage, foraTransparente: Boolean) {
    val r = img.width / 2.0
    val sub = 4
    for (y in 0 until img.height) {
        for (x in 0 until img.width) {
            var dentro = 0
            for (sy in 0 until sub) {
                for (sx in 0 until sub) {
                    val px = x + (sx + 0.5) / sub - r
                    val py = y + (sy + 0.5) / sub - r
                    if (px * px + py * py <= r * r) dentro++
                }
            }
            if (dentro == sub * sub) continue
            val t = 1f - dentro / (sub * sub).toFloat()
            val cor = img.getRGB(x, y)
            img.setRGB(
                x, y,
                if (foraTransparente) Cor.comAlfa(cor, (255 * (1f - t)).toInt()) else Cor.misturar(cor, Paleta.PRETO, t),
            )
        }
    }
}

private fun salvar(img: BufferedImage, arquivo: File) {
    ImageIO.write(img, "png", arquivo)
    println("  ${arquivo.name} (${img.width}×${img.height})")
}

/** Texto com a fonte do jogo, ampliado. */
private fun rotulo(texto: String, cor: Int, escala: Int): BufferedImage {
    val fonte = Fontes.normal
    val img = Imagem(fonte.largura(texto) + 2, fonte.altura + 1)
    Pincel(img).texto(texto, 0, 0, cor, sombra = Paleta.PRETO)
    val saida = BufferedImage(img.largura * escala, img.altura * escala, BufferedImage.TYPE_INT_ARGB)
    for (y in 0 until saida.height) for (x in 0 until saida.width) saida.setRGB(x, y, img[x / escala, y / escala])
    return saida
}

private val FUNDO = Color(0x14, 0x17, 0x1E)

private fun novaFolha(largura: Int, altura: Int): Pair<BufferedImage, java.awt.Graphics2D> {
    val folha = BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB)
    val g = folha.createGraphics()
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    g.color = FUNDO
    g.fillRect(0, 0, largura, altura)
    return folha to g
}

/** As três telas do relógio de 44 mm em tamanho real, com uma moldura de relógio. */
private fun folhaDosRelogios(telas: List<Pair<Amostra, Imagem>>, tela: Tela): BufferedImage {
    val d = tela.larguraPx
    val aro = 26
    val vao = 48
    val largura = vao + telas.size * (d + 2 * aro + vao)
    val altura = 150 + d + 2 * aro + 90
    val (folha, g) = novaFolha(largura, altura)
    g.drawImage(rotulo("Relógio: ${tela.aparelho.nome}, ${tela.larguraPx} px", Paleta.TEXTO, 3), vao, 40, null)
    for ((i, par) in telas.withIndex()) {
        val (amostra, img) = par
        val x = vao + i * (d + 2 * aro + vao)
        val y = 150
        // Aro do relógio: anel escuro com um brilho fino.
        g.paint = GradientPaint(x.toFloat(), y.toFloat(), Color(0x4A, 0x4F, 0x5A), (x + d).toFloat(), (y + d).toFloat(), Color(0x1C, 0x1F, 0x26))
        g.fill(Ellipse2D.Double(x.toDouble(), y.toDouble(), (d + 2 * aro).toDouble(), (d + 2 * aro).toDouble()))
        g.color = Color(0x0A, 0x0B, 0x0E)
        g.fill(Ellipse2D.Double(x + aro - 6.0, y + aro - 6.0, d + 12.0, d + 12.0))
        g.drawImage(ampliar(img, tela, foraTransparente = true), x + aro, y + aro, null)
        g.stroke = BasicStroke(1.5f)
        g.color = Color(0x6A, 0x70, 0x7C)
        g.draw(Ellipse2D.Double(x + 1.0, y + 1.0, d + 2.0 * aro - 2, d + 2.0 * aro - 2))
        val r = rotulo(amostra.titulo, Paleta.DESTAQUE, 3)
        g.drawImage(r, x + aro + d / 2 - r.width / 2, y + d + 2 * aro + 22, null)
    }
    g.dispose()
    return folha
}

/** As três telas do celular, com o dobro da resolução lógica, dentro de uma moldura de celular. */
private fun folhaDosCelulares(telas: List<Pair<Amostra, Imagem>>, tela: Tela): BufferedImage {
    val escala = 2
    val ap = tela.aparelho
    val lt = ap.largura * escala
    val at = ap.altura * escala
    val borda = 14
    val vao = 48
    val largura = vao + telas.size * (lt + 2 * borda + vao)
    val altura = 120 + at + 2 * borda + 80
    val (folha, g) = novaFolha(largura, altura)
    g.drawImage(rotulo("Celular: ${tela.larguraPx}×${tela.alturaPx} px (imagem reduzida)", Paleta.TEXTO, 2), vao, 36, null)
    for ((i, par) in telas.withIndex()) {
        val (amostra, img) = par
        val x = vao + i * (lt + 2 * borda + vao)
        val y = 110
        g.color = Color(0x2A, 0x2E, 0x36)
        g.fill(RoundRectangle2D.Double(x.toDouble(), y.toDouble(), lt + 2.0 * borda, at + 2.0 * borda, 70.0, 70.0))
        g.color = Color(0x0A, 0x0B, 0x0E)
        g.fill(RoundRectangle2D.Double(x + 6.0, y + 6.0, lt + 2.0 * borda - 12, at + 2.0 * borda - 12, 60.0, 60.0))
        val clipAntes = g.clip
        g.clip(RoundRectangle2D.Double(x + borda.toDouble(), y + borda.toDouble(), lt.toDouble(), at.toDouble(), 44.0, 44.0))
        g.drawImage(ampliar(img, tela, escala), x + borda, y + borda, null)
        g.clip = clipAntes
        // Câmera frontal no meio da barra de status.
        g.color = Color(0x05, 0x05, 0x07)
        g.fill(Ellipse2D.Double(x + borda + lt / 2.0 - 7, y + borda + 6.0, 14.0, 14.0))
        val r = rotulo(amostra.titulo, Paleta.DESTAQUE, 2)
        g.drawImage(r, x + borda + lt / 2 - r.width / 2, y + at + 2 * borda + 20, null)
    }
    g.dispose()
    return folha
}

// ---- Catálogo de aparência e equipamento ------------------------------------------------

/** Um quadro do catálogo: o desenho, o nome e uma linha de detalhe. */
private class Quadro(val sprite: Sprite, val nome: String, val detalhe: String = "", val fundoProprio: Boolean = false)

private class Fileira(val titulo: String, val quadros: List<Quadro>)

private val ROMANOS = listOf("I", "II", "III", "IV", "V")

/** Sprite ampliado [k] vezes, sem suavizar. */
private fun ampliado(s: Sprite, k: Int): BufferedImage {
    val saida = BufferedImage(s.largura * k, s.altura * k, BufferedImage.TYPE_INT_ARGB)
    for (y in 0 until saida.height) for (x in 0 until saida.width) saida.setRGB(x, y, s[x / k, y / k])
    return saida
}

private fun fileirasDoCatalogo(): List<Fileira> {
    val base = Aparencia()
    fun conjunto(c: Conjunto, arma: Arma) = (1..5).map { n ->
        Quadro(Heroi.grande(base, Equipamento.completo(c, n, arma)), "Nível ${ROMANOS[n - 1]}", c.linha.materiais[n - 1])
    }
    val combinacoes = listOf(
        TomDePele.CLARA to CorDoCabelo.LOIRO, TomDePele.ROSADA to CorDoCabelo.RUIVO,
        TomDePele.DOURADA to CorDoCabelo.CASTANHO, TomDePele.MORENA to CorDoCabelo.PRETO,
        TomDePele.BRONZE to CorDoCabelo.GRISALHO, TomDePele.ESCURA to CorDoCabelo.AZUL_NOITE,
        TomDePele.CLARA to CorDoCabelo.VERMELHO, TomDePele.MORENA to CorDoCabelo.VERDE_MUSGO,
    )
    return listOf(
        Fileira(
            "Roupas iniciais (o herói sem armadura)",
            RoupaInicial.entries.map { Quadro(Heroi.grande(Aparencia(roupa = it)), it.nome, it.descricao) },
        ),
        Fileira(
            "Cores de pele e de cabelo",
            combinacoes.map { (pele, cabelo) ->
                Quadro(Heroi.grande(Aparencia(pele = pele, cabelo = cabelo)), "Pele ${pele.nome.lowercase()}", "Cabelo ${cabelo.nome.lowercase()}")
            },
        ),
        Fileira(
            "Conjuntos completos e peças misturadas",
            listOf(
                Quadro(Heroi.grande(base, Equipamento.completo(Conjunto.CAVALEIRO, 2, Arma.ESPADA)), "Cavaleiro", "Placas, com espada"),
                Quadro(Heroi.grande(base, Equipamento.completo(Conjunto.RASTREADOR, 2, Arma.ARCO)), "Rastreador", "Couro, com arco"),
                Quadro(Heroi.grande(base, Equipamento.completo(Conjunto.SABIO, 3, Arma.CAJADO)), "Sábio", "Tecido, com cajado"),
                Quadro(
                    Heroi.grande(
                        Aparencia(roupa = RoupaInicial.ANDARILHO),
                        Equipamento(cabeca = Vestido(Conjunto.RASTREADOR, 3), pes = Vestido(Conjunto.CAVALEIRO, 2), arma = Arma.ADAGAS),
                    ),
                    "Mistura", "Capuz, botas e adagas",
                ),
                Quadro(
                    Heroi.grande(base, Equipamento(cabeca = Vestido(Conjunto.SABIO, 5), capa = Vestido(Conjunto.CAVALEIRO, 4), arma = Arma.GRIMORIO)),
                    "Mistura", "Chapéu, capa e grimório",
                ),
                Quadro(
                    Heroi.grande(
                        Aparencia(cabelo = CorDoCabelo.LOIRO),
                        Equipamento(peito = Vestido(Conjunto.CAVALEIRO, 3), capa = Vestido(Conjunto.RASTREADOR, 5), arma = Arma.MACHADO),
                    ),
                    "Mistura", "Peitoral, capa e machado",
                ),
            ),
        ),
        Fileira("Placas: os 5 níveis de material (Cavaleiro)", conjunto(Conjunto.CAVALEIRO, Arma.ESPADA)),
        Fileira("Couro: os 5 níveis de material (Rastreador)", conjunto(Conjunto.RASTREADOR, Arma.ARCO)),
        Fileira("Tecido: os 5 níveis de material (Sábio)", conjunto(Conjunto.SABIO, Arma.CAJADO)),
        Fileira("As 11 armas: a arma define a classe", Arma.entries.map { Quadro(Heroi.grande(base, Equipamento(arma = it)), it.nome, it.classe) }),
        Fileira(
            "Arena, mapa e diálogo",
            listOf(
                Quadro(Heroi.naArena(APARENCIA), "Herói na arena", "Visto de lado"),
                Quadro(Heroi.noMapa(APARENCIA), "Herói no mapa", "Espada nas costas"),
                Quadro(Personagens.DIABRETE, "Diabrete", "Monstro da arena"),
                Quadro(Personagens.RETRATO_DEUSA, "Deusa", "Retrato do diálogo", fundoProprio = true),
            ),
        ),
    )
}

/** Folha com as roupas iniciais, as cores, os conjuntos, os níveis de material e as armas. */
private fun catalogo(): BufferedImage {
    val k = 3
    val larguraQuadro = Heroi.LARGURA * k + 16
    val alturaQuadro = Heroi.ALTURA * k + 16
    val vao = 16
    val margem = 40
    val escalaTexto = 2
    val linhaTexto = (Fontes.normal.entrelinha + 1) * escalaTexto
    val fileiras = fileirasDoCatalogo()
    val maisLarga = fileiras.maxOf { it.quadros.size }
    val largura = 2 * margem + maisLarga * larguraQuadro + (maisLarga - 1) * vao
    val larguraTexto = larguraQuadro / escalaTexto
    fun linhas(q: Quadro) = Fontes.normal.quebrar(q.nome, larguraTexto).size + Fontes.normal.quebrar(q.detalhe, larguraTexto).size
    // Cada fileira tem a altura do quadro com mais linhas de texto.
    val alturas = fileiras.map { f -> linhaTexto + 10 + alturaQuadro + 8 + f.quadros.maxOf { linhas(it) } * linhaTexto + 24 }
    val topo = 110
    val (folha, g) = novaFolha(largura, topo + alturas.sum() + margem)
    g.drawImage(rotulo("Aparência e equipamento: prova de visual", Paleta.TEXTO, 3), margem, 36, null)

    val fundoQuadro = Color(0x34, 0x78, 0x40)
    val bordaQuadro = Color(0x24, 0x52, 0x2C)
    for ((i, f) in fileiras.withIndex()) {
        var y = topo + alturas.take(i).sum()
        g.drawImage(rotulo(f.titulo, Paleta.DESTAQUE, escalaTexto), margem, y, null)
        y += linhaTexto + 10
        for ((j, q) in f.quadros.withIndex()) {
            val x = margem + j * (larguraQuadro + vao)
            g.color = bordaQuadro
            g.fill(RoundRectangle2D.Double(x.toDouble(), y.toDouble(), larguraQuadro.toDouble(), alturaQuadro.toDouble(), 18.0, 18.0))
            g.color = fundoQuadro
            g.fill(RoundRectangle2D.Double(x + 3.0, y + 3.0, larguraQuadro - 6.0, alturaQuadro - 6.0, 14.0, 14.0))
            val img = ampliado(q.sprite, k)
            val ix = x + (larguraQuadro - img.width) / 2
            val iy = if (q.fundoProprio) y + (alturaQuadro - img.height) / 2 else y + alturaQuadro - 8 - img.height
            g.drawImage(img, ix, iy, null)
            var ly = y + alturaQuadro + 8
            for (linha in Fontes.normal.quebrar(q.nome, larguraTexto)) {
                val r = rotulo(linha, Paleta.TEXTO, escalaTexto)
                g.drawImage(r, x + (larguraQuadro - r.width) / 2, ly, null)
                ly += linhaTexto
            }
            for (linha in Fontes.normal.quebrar(q.detalhe, larguraTexto)) {
                val r = rotulo(linha, Paleta.TEXTO_APAGADO, escalaTexto)
                g.drawImage(r, x + (larguraQuadro - r.width) / 2, ly, null)
                ly += linhaTexto
            }
        }
    }
    g.dispose()
    return folha
}
