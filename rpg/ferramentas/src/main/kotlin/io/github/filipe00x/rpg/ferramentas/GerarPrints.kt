package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Bicho
import io.github.filipe00x.rpg.arte.Casas
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Estilo
import io.github.filipe00x.rpg.arte.FigurasDosChefes
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.MarcosDosLagos
import io.github.filipe00x.rpg.arte.Monstros
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Passos
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.arte.Placa
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.arte.reduzido
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Comando
import io.github.filipe00x.rpg.combate.Dragao
import io.github.filipe00x.rpg.combate.Especializacoes
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.combate.Piloto
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.jogo.BandoNoMapa
import io.github.filipe00x.rpg.jogo.Bandos
import io.github.filipe00x.rpg.jogo.Jogo
import io.github.filipe00x.rpg.jogo.Missoes
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.mundo.ValeDoTrigo
import io.github.filipe00x.rpg.telas.Aparelho
import io.github.filipe00x.rpg.telas.Ator
import io.github.filipe00x.rpg.telas.Camera
import io.github.filipe00x.rpg.telas.CampoDaCriacao
import io.github.filipe00x.rpg.telas.EspacoDaMontagem
import io.github.filipe00x.rpg.telas.HeroiNoMapa
import io.github.filipe00x.rpg.telas.Luz
import io.github.filipe00x.rpg.telas.SecaoDaLoja
import io.github.filipe00x.rpg.telas.TelaCriacao
import io.github.filipe00x.rpg.telas.TelaDialogo
import io.github.filipe00x.rpg.telas.TelaDoChefe
import io.github.filipe00x.rpg.telas.TelaHabilidades
import io.github.filipe00x.rpg.telas.TelaLoja
import io.github.filipe00x.rpg.telas.TelaLuta
import io.github.filipe00x.rpg.telas.Toque
import io.github.filipe00x.rpg.telas.VistaDoMapa
import java.awt.BasicStroke
import java.awt.Color
import java.awt.GradientPaint
import java.awt.Image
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

private val POSICAO_HEROI = HeroiNoMapa(11, 8, Heroi.noMapa(APARENCIA))

/**
 * A fala [indice] da cena [id] da história, como ela aparece na tela, com o herói dos exemplos e o
 * retrato de quem fala. Com [ultimaPagina], mostra a última página da fala no aparelho (onde ficam as
 * escolhas).
 */
private fun fala(
    id: String, indice: Int, luz: Luz, ap: Aparelho, ultimaPagina: Boolean = false, quadro: Int = 0,
    mapa: MapaRegiao = ValeDoTrigo.mapa, heroi: HeroiNoMapa = POSICAO_HEROI,
): TelaDialogo {
    val cena = Historia.cena(id)
    fun tela(pagina: Int) = TelaDialogo.daFala(
        mapa, heroi, cena.falas[indice], APARENCIA, cena.parte.titulo,
        pagina = pagina, luz = luz, quadro = quadro,
    )
    val primeira = tela(0)
    return if (ultimaPagina) tela(primeira.paginas(ap).lastIndex) else primeira
}

/**
 * A luta de exemplo (veja [LutaDeExemplo]) parada no instante [segundos]. A tela não muda depois de
 * pronta, então cada instante é rodado uma vez só e serve para todos os aparelhos.
 */
private val lutas = HashMap<Float, TelaLuta>()

private fun luta(segundos: Float): TelaLuta = lutas.getOrPut(segundos) { LutaDeExemplo.rodar(APARENCIA, ate = segundos) }

/**
 * Uma tela de exemplo. As que só existem no relógio (como a página da habilidade na loja) não vão para o
 * celular. A da luta ([luta]) tem duas camadas, o mundo e a interface, em escalas diferentes: ela sai
 * pronta no tamanho real da tela.
 */
private class Amostra(
    val nome: String,
    val titulo: String,
    val soRelogio: Boolean = false,
    val luta: (() -> TelaLuta)? = null,
    /** Um jogo levado até uma tela de duas camadas (o mundo e a interface), como o mapa. */
    val comMundo: ((Aparelho) -> Jogo)? = null,
    val desenhar: (Pincel, Aparelho) -> Unit = { _, _ -> },
)

/**
 * A loja de exemplo: o Brom, na Forja Funda (Montes de Ferro), vende tudo no tier 4. O herói, já no
 * nível 13 e com peças do tier 3, experimenta a armadura do cavaleiro. Na aba das armas, a espada
 * longa do tier 4, com o benefício e a ult.
 */
private fun loja(
    detalhes: Boolean = false, regiao: Regiao = Regiao.MONTES_DE_FERRO,
    secao: SecaoDaLoja = SecaoDaLoja.PLACAS, grupo: Int = 1, selecionado: Int = 1, dom: Int = 0,
) = TelaLoja(
    loja = Loja(regiao),
    aparencia = APARENCIA,
    equipamento = Equipamento(
        cabeca = Vestido(Conjunto.RASTREADOR, Tier.T3), peito = Vestido(Conjunto.RASTREADOR, Tier.T3),
        pes = Vestido(Conjunto.BATEDOR, Tier.T3), capa = Vestido(Conjunto.RASTREADOR, Tier.T3),
        arma = Empunhada(Arma.ESPADA_LONGA, Tier.T3),
    ),
    nivel = 13, ouro = 2400,
    secao = secao, grupo = grupo, selecionado = selecionado,
    detalhes = detalhes, dom = dom,
)

/**
 * A montagem de exemplo, no campo de treino: o Espadachim, com a espada longa e o cavaleiro do tier
 * 4, já tem a proficiência 6. Leva o Talho e a Investida. Na aba da forte, a Guarda Alta está
 * marcada (liberada, mas fora da montagem) e o Golpe Preciso ainda tem cadeado (proficiência 10).
 */
private fun habilidades(espaco: EspacoDaMontagem = EspacoDaMontagem.FORTE, selecionado: Int = 1, detalhes: Boolean = false): TelaHabilidades {
    val tipo = TipoDeArma.ESPADA
    val cavaleiro = Vestido(Conjunto.CAVALEIRO, Tier.T4)
    return TelaHabilidades(
        aparencia = APARENCIA,
        equipamento = Equipamento(
            cabeca = cavaleiro, peito = cavaleiro, pes = cavaleiro, capa = cavaleiro,
            arma = Empunhada(Arma.ESPADA_LONGA, Tier.T4),
        ),
        proficiencia = 6,
        montagem = Montagem(Habilidades.simples(tipo)[1], Habilidades.fortes(tipo)[0]),
        espaco = espaco, selecionado = selecionado, detalhes = detalhes,
    )
}

/**
 * A apresentação de [chefe] no instante [tempo], em segundos. Sem [tempo], o fim dela, com o aviso de
 * tocar para lutar aceso.
 */
private fun apresentacao(chefe: Chefe, tempo: Float = TelaDoChefe.duracao(chefe, APARENCIA) + 0.1f) =
    TelaDoChefe(chefe, APARENCIA, tempo)

// ---- O jogo de verdade, levado até uma tela pelos toques ------------------------------------------

/**
 * A partida dos exemplos: o Caio, no vale, já Espadachim no nível 3, com a luta da primeira missão vencida
 * (falta voltar ao Seu Inaba). Em [passo], o ponto da história em que ela está; sem a [classe], ele ainda
 * tem o forcado.
 */
private fun partidaDeExemplo(passo: String = "vale", classe: Boolean = true): Partida = Partida(APARENCIA).apply {
    if (classe) {
        escolherClasse(TipoDeArma.ESPADA)
        ganharExperiencia(320)
        ouro = 145
        marcos += listOf("missao.vale.javalis.aceita", "missao.vale.javalis")
    }
    this.passo = passo
}

private const val PASSO_DO_JOGO = 1f / 30f

private fun Jogo.andar(segundos: Float) {
    var t = 0f
    while (t < segundos) {
        atualizar(PASSO_DO_JOGO)
        t += PASSO_DO_JOGO
    }
}

/** Escolhe a opção pelo texto, como o jogador faria: a coroa até ela e um toque. */
private fun Jogo.escolher(texto: String) {
    val i = opcoes.indexOf(texto)
    require(i >= 0) { "Sem a opção \"$texto\" em $nomeDoModo: $opcoes" }
    // O título, a vitória e a derrota só aceitam a escolha depois da entrada da cena.
    var espera = 0f
    quadro()
    while (espera < 5f && alvos().none { it.chave == Toque.Confirmar || it.chave is Toque.Opcao }) {
        andar(0.1f)
        espera += 0.1f
        quadro()
    }
    girar(i - marcada)
    quadro()
    if (!tocarEm(Toque.Confirmar)) tocarEm(Toque.Opcao(i))
    andar(0.2f)
}

/** Anda pelo mapa da região até o ponto [id] (a estalagem, o quadro) e entra nele. */
private fun Jogo.irPara(id: String) {
    exploracaoAgora?.bandos?.clear()
    irAoPonto(id)
    var t = 0f
    while (nomeDoModo == "mapa" && t < 20f) {
        andar(0.5f)
        t += 0.5f
    }
}

/** Toca para passar a fala do mapa até a pergunta (Aceitar ou Lutar), esperando ela aparecer. */
private fun Jogo.lerAtePergunta() {
    var t = 0f
    while (falaNoMapa == null && t < 8f) {
        andar(0.2f)
        t += 0.2f
    }
    var voltas = 0
    while (falaNoMapa != null && !perguntaNoMapa && voltas++ < 40) {
        esperarAPagina()
        if (perguntaNoMapa) break
        quadro()
        tocarEm(Toque.Confirmar)
        andar(0.15f)
    }
    check(perguntaNoMapa) { "A fala do mapa não chegou na pergunta: $falaNoMapa" }
}

/** Leva o herói ao lugar da missão [id] (já aceita) e espera a chegada até a pergunta "Lutar". */
private fun Jogo.chegarNaMissao(id: String) {
    val m = requireNotNull(Missoes.missao(id)) { "Sem a missão $id" }
    val ex = requireNotNull(exploracaoAgora) { "Fora do mapa: $nomeDoModo" }
    ex.bandos.clear()
    ex.porHeroi(m.coluna.toInt(), m.linha.toInt())
    lerAtePergunta()
}

/**
 * O herói no mapa do vale, em ([coluna], [linha]), sem bandos por perto, depois de [segundos] (a vila
 * se mexendo). [levar] faz o resto: andar, falar com alguém.
 */
private fun noMapa(ap: Aparelho, nome: String, coluna: Int, linha: Int, segundos: Float = 1.2f, levar: Jogo.() -> Unit = {}): Jogo =
    jogo(nome, ap, { partidaDeExemplo().apply { posicionar(coluna, linha) } }) {
        escolher("Continuar")
        exploracaoAgora?.bandos?.clear()
        andar(segundos)
        levar()
    }

/** O [Piloto] joga a luta; sem alvo marcado, ele persegue o monstro mais perto. */
private fun piloto(): (Batalha) -> Comando {
    val piloto = Piloto()
    return { b ->
        val c = piloto.comando(b)
        val h = b.heroi
        val alvo = c.alvo ?: b.inimigos.filter { it.vivo }.minByOrNull { (it.x - h.x) * (it.x - h.x) + (it.y - h.y) * (it.y - h.y) }
        Comando(c.dx, c.dy, c.esquivar, c.simples, c.forte, c.ult, c.peito, c.pocao, alvo)
    }
}

/** Cada jogo é levado até a tela uma vez por aparelho e serve para o print e para as folhas. */
private val jogos = HashMap<Pair<String, String>, Jogo>()

private fun jogo(nome: String, ap: Aparelho, partida: () -> Partida, levar: Jogo.() -> Unit): Jogo =
    jogos.getOrPut(nome to ap.nome) {
        Jogo(ap, partida().salvar()).apply(levar).also { it.andar(0.5f) }
    }

/** A cena da escolha da classe com o anel na arma [i], parada nela há [segundos]. */
private fun escolhaDaClasse(ap: Aparelho, i: Int, segundos: Float) = FilmeDoDespertar(ap, APARENCIA).apply {
    cena.pular()
    andar(0.5f)
    cena.irPara(i)
    andar(segundos)
}

/** O quadro do jogo, copiado para a imagem da amostra. */
private fun Pincel.doJogo(j: Jogo) = imagem(j.quadro().tela, 0, 0)

private val AMOSTRAS = listOf(
    Amostra("titulo", "Título: continuar") { p, ap -> p.doJogo(jogo("titulo", ap, { partidaDeExemplo() }) { andar(3.2f) }) },
    Amostra("criacao", "Criação do herói") { p, ap ->
        TelaCriacao(APARENCIA, CampoDaCriacao.CABELO).desenhar(p, ap)
    },
    Amostra("classe-bau", "O baú do Piaro se abre") { p, ap ->
        p.imagem(FilmeDoDespertar(ap, APARENCIA).apply { andar(2.75f) }.quadro(), 0, 0)
    },
    Amostra("classe", "O sol de armas: a classe") { p, ap -> p.imagem(escolhaDaClasse(ap, 0, 1.4f).quadro(), 0, 0) },
    Amostra("classe-mago", "Cada arma mostra a sua lenda") { p, ap -> p.imagem(escolhaDaClasse(ap, 9, 3.6f).quadro(), 0, 0) },
    Amostra("classe-despertar", "A arma escolhida desperta") { p, ap ->
        p.imagem(escolhaDaClasse(ap, 0, 1f).apply { cena.escolher(); andar(4.1f) }.quadro(), 0, 0)
    },
    Amostra("mapa", "Andando pela vila", comMundo = { ap -> noMapa(ap, "mapa", 13, 8) }),
    Amostra("mapa-fala", "A Vó Ume, na rua", comMundo = { ap ->
        noMapa(ap, "mapa-fala", 8, 6) {
            falarCom(io.github.filipe00x.rpg.historia.Personagem.VO_UME)
            var t = 0f
            while (falaNoMapa == null && t < 6f) {
                andar(0.2f)
                t += 0.2f
            }
            esperarAPagina()
        }
    }),
    Amostra("mapa-bando", "Um bando viu o herói", comMundo = { ap ->
        jogo("mapa-bando", ap, { partidaDeExemplo().apply { posicionar(20, 22) } }) {
            escolher("Continuar")
            val ex = exploracaoAgora!!
            ex.bandos.clear()
            ex.bandos += io.github.filipe00x.rpg.jogo.BandoNoMapa(
                io.github.filipe00x.rpg.jogo.Bandos.DO_VALE.first { it.id == "javalis" }, 3, 16, 21, 1,
            )
            andar(1.5f)
        }
    }),
    Amostra("estalagem", "A estalagem") { p, ap ->
        p.doJogo(jogo("estalagem", ap, { partidaDeExemplo() }) {
            escolher("Continuar")
            irPara("estalagem")
        })
    },
    Amostra("mapa-pedido", "O \"!\" do Yuto e o \"?\" de volta", comMundo = { ap -> noMapa(ap, "mapa-pedido", 12, 9) }),
    Amostra("mapa-pergunta", "O pedido do Yuto", comMundo = { ap ->
        noMapa(ap, "mapa-pergunta", 12, 8) {
            falarCom(io.github.filipe00x.rpg.historia.Personagem.YUTO)
            lerAtePergunta()
        }
    }),
    Amostra("mapa-seta", "A seta da missão seguida", comMundo = { ap ->
        jogo("mapa-seta", ap, { partidaDeExemplo().apply { posicionar(9, 9); seguida = "vale.javalis" } }) {
            escolher("Continuar")
            exploracaoAgora?.bandos?.clear()
            andar(1.2f)
        }
    }),
    Amostra("mapa-chegada", "Chegando ao lugar da missão", comMundo = { ap ->
        jogo("mapa-chegada", ap, { partidaDeExemplo().apply { marcos += "missao.vale.corvos.aceita" } }) {
            escolher("Continuar")
            chegarNaMissao("vale.corvos")
        }
    }),
    Amostra("toca", "Dentro da Toca das Brasas", comMundo = { ap ->
        jogo("toca", ap, { partidaDeExemplo().apply { levarPara(TocaDasBrasas.ID, 21, 19) } }) {
            escolher("Continuar")
            val ex = exploracaoAgora!!
            ex.bandos.clear()
            ex.bandos += BandoNoMapa(Bandos.DO_VALE.first { it.id == "fogo" }, 9, 25, 21, 1)
            andar(1.2f)
        }
    }),
    Amostra("toca-ninho", "A câmara do ninho do Fagulho", comMundo = { ap ->
        jogo("toca-ninho", ap, { partidaDeExemplo().apply { levarPara(TocaDasBrasas.ID, 15, 14) } }) {
            escolher("Continuar")
            exploracaoAgora?.bandos?.clear()
            andar(1.2f)
        }
    }),
    Amostra("toca-chegada", "O Fagulho espera na câmara", comMundo = { ap ->
        jogo("toca-chegada", ap, { partidaDeExemplo().apply { levarPara(TocaDasBrasas.ID, 15, 14) } }) {
            escolher("Continuar")
            chegarNaMissao("vale.toca")
        }
    }),
    Amostra("missoes", "Quadro de missões") { p, ap ->
        p.doJogo(jogo("missoes", ap, { partidaDeExemplo() }) {
            escolher("Continuar")
            irPara("quadro")
            girar(1)
        })
    },
    Amostra("luta", "Luta: javali tonto", luta = { luta(1.97f) }),
    Amostra("luta-emboscada", "Emboscada no trigo", luta = { luta(5.63f) }),
    Amostra("luta-fogo", "Trigo em chamas", luta = { luta(9.27f) }),
    Amostra("luta-ult", "Ult e vitória", luta = { luta(10.3f) }),
    Amostra("vitoria", "Fim da missão: o prêmio") { p, ap ->
        p.doJogo(jogo("vitoria", ap, { partidaDeExemplo().apply { marcos += "missao.vale.espantalhos.aceita" } }) {
            escolher("Continuar")
            chegarNaMissao("vale.espantalhos")
            tocarEm(Toque.Opcao(0))
            andar(1f)
            check(emLuta) { "A luta da missão não começou: $nomeDoModo" }
            autoLuta = piloto()
            var t = 0f
            while (emLuta && t < 240f) {
                andar(1f)
                t += 1f
            }
            autoLuta = null
            check(nomeDoModo == "vitoria") { "A luta do print não terminou em vitória: $nomeDoModo" }
            andar(3.2f)
        })
    },
    Amostra("dialogo", "Diálogo: a bênção") { p, ap ->
        fala("prologo.bencao", 2, Luz.FEIXE, ap, ultimaPagina = true).desenhar(p, ap)
    },
    Amostra("dialogo-piaro", "Piaro no morro") { p, ap -> fala("prologo.morro", 4, Luz.ENTARDECER, ap).desenhar(p, ap) },
    Amostra("dialogo-ume", "A despedida da avó") { p, ap -> fala("prologo.partida", 7, Luz.DIA, ap).desenhar(p, ap) },
    Amostra("dialogo-toca", "O Fagulho, vencido na toca") { p, ap ->
        fala("prologo.toca", 3, Luz.DIA, ap, mapa = TocaDasBrasas.mapa, heroi = HeroiNoMapa(15, 9, Heroi.noMapa(APARENCIA))).desenhar(p, ap)
    },
    Amostra("dialogo-diabolus", "O Rei não consegue dizer") { p, ap -> fala("ato3.diabolus", 2, Luz.NOITE, ap, quadro = 1).desenhar(p, ap) },
    Amostra("dialogo-berta", "Dona Berta no acampamento") { p, ap -> fala("acampamento.berta", 3, Luz.NOITE, ap).desenhar(p, ap) },
    Amostra("loja", "Loja da cidade") { p, ap -> loja().desenhar(p, ap) },
    Amostra("loja-habilidade", "Loja: a habilidade", soRelogio = true) { p, ap -> loja(detalhes = true).desenhar(p, ap) },
    Amostra("loja-armas", "Loja: as armas") { p, ap -> loja(secao = SecaoDaLoja.ARMAS, grupo = 0).desenhar(p, ap) },
    Amostra("loja-ult", "Loja: a ult da arma") { p, ap ->
        loja(secao = SecaoDaLoja.ARMAS, grupo = 0, detalhes = true, dom = 2).desenhar(p, ap)
    },
    Amostra("loja-simples", "Loja: a habilidade da arma") { p, ap ->
        loja(secao = SecaoDaLoja.ARMAS, grupo = 0, selecionado = 3, detalhes = true).desenhar(p, ap)
    },
    Amostra("habilidades", "Montagem para a luta") { p, ap -> habilidades().desenhar(p, ap) },
    Amostra("habilidades-ult", "A ult da arma") { p, ap -> habilidades(EspacoDaMontagem.ULT, 0).desenhar(p, ap) },
    Amostra("habilidades-detalhes", "A habilidade marcada", soRelogio = true) { p, ap -> habilidades(detalhes = true).desenhar(p, ap) },
    Amostra("chefe-silhueta", "Chefe: a silhueta sobe") { p, ap -> apresentacao(Chefe.DIABOLUS, 0.85f).desenhar(p, ap) },
    Amostra("chefe-letreiro", "Chefe: o letreiro") { p, ap -> apresentacao(Chefe.SERAPHEL, 2.4f).desenhar(p, ap) },
    Amostra("chefe-troca", "Chefe: o letreiro racha") { p, ap -> apresentacao(Chefe.LEONEL, 2.85f).desenhar(p, ap) },
    Amostra("chefe-fala", "Chefe: a provocação") { p, ap -> apresentacao(Chefe.VARION).desenhar(p, ap) },
)

private class Tela(val aparelho: Aparelho, val larguraPx: Int, val alturaPx: Int)

fun main(args: Array<String>) {
    // Só o mapa inteiro da região, para conferir o desenho: `run --args="mapa pasta"`.
    if (args.firstOrNull() == "mapa") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        // Os mapas pedidos pelo id, ou todos.
        val ids = args.drop(2).ifEmpty { Mapas.TODOS.map { it.id } }
        for (id in ids) {
            val mapa = Mapas.de(id) ?: error("Não há o mapa $id")
            val comeco = System.nanoTime()
            val chao = mapa.terreno.desenhar()
            val medido = System.nanoTime()
            chao.garantir(0, 0, chao.largura, chao.altura)
            val pintado = System.nanoTime()
            println("  chão de $id: ${mapa.terreno.colunas}×${mapa.terreno.linhas} tiles, medido em ${(medido - comeco) / 1_000_000} ms e pintado em ${(pintado - medido) / 1_000_000} ms")
            salvar(mapaInteiro(mapa), File(destino, "mapa-$id.png"))
        }
        return
    }
    // O jogo de verdade no relógio e no celular, com o herói num lugar do mapa: `run --args="ver pasta bosque:33,19 ninho:16,20"`.
    if (args.firstOrNull() == "ver") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        val soRelogio = "relogio" in args
        for (onde in args.drop(2).filter { ':' in it }) {
            val (id, lugar) = onde.split(':')
            val (c, l) = lugar.split(',').map { it.toInt() }
            val a = Amostra("ver", onde, comMundo = { ap ->
                jogo("ver $onde", ap, {
                    partidaDeExemplo("fim").apply {
                        nivel = (Mapas.regiaoDe(id) ?: error("Não há o mapa $id")).niveis.first + 5
                        levarPara(id, c, l)
                    }
                }) {
                    escolher("Continuar")
                    andar(2.5f)
                }
            })
            val nome = "$id-$c-$l.png"
            salvar(fisica(a, Tela(Aparelho.relogio(480, "Galaxy Watch8 44 mm"), 480, 480)), File(destino, "relogio-$nome"))
            if (!soRelogio) {
                val celular = Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48, nome = "Celular 1080×2400")
                salvar(fisica(a, Tela(celular, 1080, 2400)), File(destino, "celular-$nome"))
            }
        }
        return
    }
    // Só a folha com os objetos do mapa, um embaixo do outro com o nome: `run --args="objetos pasta"`.
    if (args.firstOrNull() == "objetos") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        for ((nome, quem) in listOf("natureza" to Natureza, "construcoes" to Construcoes)) {
            salvar(folhaDeObjetos(spritesDe(quem)), File(destino, "objetos-$nome.png"))
        }
        salvar(folhaDeObjetos(spritesDe(Marcos), colunas = 6, larguraMaxima = 132), File(destino, "objetos-marcos.png"))
        val dosLagos = listOf("estacas" to MarcosDosLagos.estacas(4), "piaba" to MarcosDosLagos.piaba(false), "piaba 2" to MarcosDosLagos.piaba(true)) +
            (0..2).flatMap { listOf("barraca $it" to MarcosDosLagos.barraca(it), "pote $it" to MarcosDosLagos.pote(it)) } + (0..1).map { "telhado $it" to MarcosDosLagos.telhadoAfundado(it) } +
            (0 until MarcosDosLagos.PARES).flatMap { listOf("heroi $it" to MarcosDosLagos.painel(it, false), "rei $it" to MarcosDosLagos.painel(it, true)) }
        salvar(folhaDeObjetos(spritesDe(MarcosDosLagos) + dosLagos, colunas = 6, larguraMaxima = 132), File(destino, "objetos-lagos.png"))
        // As cidades, as salas e as peças que vêm em várias cores.
        val soltas = (0..3).map { "banca $it" to Cidades.banca(it) } + (0..5).map { "mastro $it" to Cidades.mastro(it) } +
            (0..2).flatMap { listOf("muralha $it" to Cidades.muralha(it), "muralha em pe $it" to Cidades.muralhaEmPe(it)) } +
            listOf("ponte de pedra" to Cidades.ponteDePedra(6), "arcos da ponte" to Cidades.arcosDaPonte(6))
        salvar(folhaDeObjetos(spritesDe(Cidades) + soltas, colunas = 6, larguraMaxima = 176), File(destino, "objetos-cidades.png"))
        val porCastelo = Salas.Cores.entries.flatMap { c ->
            listOf(
                "coluna $c" to Salas.coluna(c), "coluna quebrada $c" to Salas.coluna(c, quebrada = true), "trono $c" to Salas.trono(c),
                "arcada $c" to Salas.arcada(c), "pano $c" to Salas.pano(c),
            )
        }
        val estantes = listOf("estante" to Salas.estante(), "estante 1" to Salas.estante(variante = 1), "estante velha" to Salas.estante(velha = true))
        val vitrais = (0..2).map { "vitral $it" to Salas.vitral(it) }
        salvar(folhaDeObjetos(spritesDe(Salas) + estantes + vitrais + porCastelo, colunas = 10, larguraMaxima = 52), File(destino, "objetos-salas.png"))
        // As casas de cada região: as pequenas, com as variantes, e a loja, a estalagem e o templo.
        val casas = Estilo.entries.flatMap { e ->
            (0..3).map { v -> "$e $v" to Casas.casa(e, variante = v) } + listOf(
                "$e loja" to Casas.casa(e, placa = Placa.LOJA),
                "$e estalagem" to Casas.casa(e, tiles = 4, placa = Placa.ESTALAGEM),
                "$e templo" to Casas.casa(e, placa = Placa.TEMPLO, variante = 2),
                "$e guilda" to Casas.casa(e, tiles = 5, placa = Placa.GUILDA, variante = 1),
            )
        }
        salvar(folhaDeObjetos(casas, colunas = 8, larguraMaxima = 88), File(destino, "objetos-casas.png"))
        return
    }
    // A cena da escolha da classe, quadro a quadro: `run --args="despertar pasta [classe de 0 a 9] [relogio] [celular] [filme]"`.
    if (args.firstOrNull() == "despertar") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        gerarODespertar(destino, APARENCIA, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    // As cenas animadas do jogo de verdade, quadro a quadro: `run --args="cena pasta titulo relogio filme"`.
    // Os chefes no tamanho do mapa, em três reduções: `run --args="miniaturas pasta"`.
    if (args.firstOrNull() == "miniaturas") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        val folha = Chefe.entries.flatMap { c -> listOf(2.4f, 2.8f, 3.2f).map { f -> "$c $f" to reduzido(FigurasDosChefes.de(c).sprite, f) } }
        salvar(folhaDeObjetos(folha, colunas = 9, larguraMaxima = 60), File(destino, "miniaturas.png"))
        return
    }
    // Os monstros, um por linha, com um desenho para cada gesto: `run --args="monstros pasta"`.
    if (args.firstOrNull() == "monstros") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        salvar(folhaDeMonstros(Monstros.TODOS), File(destino, "monstros.png"))
        return
    }
    if (args.firstOrNull() == "sequencia") {
        gerarSequencias(File(args.getOrNull(1) ?: "build/sequencias").apply { mkdirs() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "ults") {
        gerarUlts(File(args.getOrNull(1) ?: "build/ults").apply { mkdirs() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "habilidades") {
        gerarHabilidadesNaLuta(File(args.getOrNull(1) ?: "build/habilidades").apply { mkdirs() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "criaturas") {
        gerarCriaturas(File(args.getOrNull(1) ?: "build/criaturas").apply { mkdirs() }) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "gigante") {
        gerarGigantes(File(args.getOrNull(1) ?: "build/gigante").apply { mkdirs() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "poses") {
        gerarPoses(File(args.getOrNull(1) ?: "build/poses").apply { mkdirs() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "elenco") {
        gerarElenco(File(args.getOrNull(1) ?: "build/elenco").apply { mkdirs() }) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "conversas") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        gerarConversas(destino, { partidaDeExemplo() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    if (args.firstOrNull() == "cena") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        gerarCenas(destino, { partidaDeExemplo() }, args.drop(2)) { img, arquivo -> salvar(img, arquivo) }
        return
    }
    // Só algumas amostras, pelo nome, para conferir uma tela: `run --args="so pasta mapa mapa-fala"`.
    if (args.firstOrNull() == "so") {
        val destino = File(args.getOrNull(1) ?: "docs/prova-visual").apply { mkdirs() }
        val nomes = args.drop(2).toSet()
        val telas = listOf(
            "relogio-44mm" to Tela(Aparelho.relogio(480, "Galaxy Watch8 44 mm"), 480, 480),
            "celular" to Tela(Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48, nome = "Celular 1080×2400"), 1080, 2400),
            "celular-baixo" to Tela(Aparelho.celular(1080, 1920, barraDeStatusPx = 63, barraDeGestosPx = 48, nome = "Celular 1080×1920"), 1080, 1920),
        ).filter { it.first != "celular-baixo" || "baixo" in nomes }
        for (a in AMOSTRAS.filter { it.nome in nomes }) for ((prefixo, t) in telas) {
            salvar(fisica(a, t), File(destino, "$prefixo-${a.nome}.png"))
        }
        return
    }
    val pasta = File(args.firstOrNull() ?: "docs/prova-visual").apply { mkdirs() }
    val relogio44 = Tela(Aparelho.relogio(480, "Galaxy Watch8 44 mm"), 480, 480)
    val relogio40 = Tela(Aparelho.relogio(438, "Galaxy Watch8 40 mm"), 438, 438)
    val celular = Tela(
        Aparelho.celular(1080, 2400, barraDeStatusPx = 63, barraDeGestosPx = 48, nome = "Celular 1080×2400"),
        1080, 2400,
    )

    val doCelular = AMOSTRAS.filter { !it.soRelogio }

    for (a in AMOSTRAS) salvar(fisica(a, relogio44), File(pasta, "relogio-44mm-${a.nome}.png"))
    for (a in AMOSTRAS) salvar(fisica(a, relogio40), File(pasta, "relogio-40mm-${a.nome}.png"))
    for (a in doCelular) salvar(fisica(a, celular), File(pasta, "celular-${a.nome}.png"))

    salvar(folhaDosRelogios(AMOSTRAS, relogio44), File(pasta, "resumo-relogio.png"))
    salvar(folhaDosCelulares(doCelular, celular), File(pasta, "resumo-celular.png"))
    gifDaLuta(relogio44, File(pasta, "luta-relogio.gif"))
    gravarFilme(filmeDoDespertar(relogio44.aparelho, APARENCIA, porSegundo = 12, curto = true), 2, redondo = true, porSegundo = 12, File(pasta, "despertar-relogio.gif"))
    gifDoChefe(Chefe.DIABOLUS, relogio44, File(pasta, "chefe-relogio.gif"))
    gifDoChefe(Chefe.LEONEL, relogio44, File(pasta, "chefe-leonel.gif"))
    salvar(folhaDosChefes(relogio44), File(pasta, "catalogo-chefes.png"))
    salvar(catalogo("Aparência: herói e heroína", fileirasDaAparencia()), File(pasta, "catalogo-aparencia.png"))
    salvar(catalogo("Os 21 conjuntos de armadura (tier 4)", fileirasDasArmaduras()), File(pasta, "catalogo-armaduras.png"))
    salvar(catalogo("Tiers 1 a 8: a gema muda de cor e brilha no 7 e no 8", fileirasDosTiers()), File(pasta, "catalogo-tiers.png"))
    salvar(catalogo("As 70 armas: 7 por classe (tier 5)", fileirasDasArmas()), File(pasta, "catalogo-armas.png"))
    salvar(catalogo("As armas com a bênção de cada dragão (tier 5)", fileirasDasArmasDosDragoes()), File(pasta, "catalogo-armas-dos-dragoes.png"))
    salvar(catalogo("O herói no mapa muda com o equipamento", fileirasDoMapa(), escala = 6), File(pasta, "catalogo-mapa.png"))
    salvar(folhaDasLojas(celular), File(pasta, "catalogo-lojas.png"))
    salvar(catalogo("Os retratos do diálogo", fileirasDosRetratos()), File(pasta, "catalogo-retratos.png"))
    salvar(mapaInteiro(), File(pasta, "mapa-vale-do-trigo.png"))
    // Os documentos do equipamento, das habilidades, dos diálogos, dos chefes e dos dragões saem dos mesmos dados do
    // jogo, ao lado da pasta dos prints.
    val documento = File(pasta.absoluteFile.parentFile, "EQUIPAMENTO.md")
    documento.writeText(documentoDoEquipamento())
    val habilidades = File(pasta.absoluteFile.parentFile, "HABILIDADES.md")
    habilidades.writeText(documentoDasHabilidades())
    val dialogos = File(pasta.absoluteFile.parentFile, "DIALOGOS.md")
    dialogos.writeText(documentoDosDialogos())
    val chefes = File(pasta.absoluteFile.parentFile, "CHEFES.md")
    chefes.writeText(documentoDosChefes())
    val dragoes = File(pasta.absoluteFile.parentFile, "DRAGOES.md")
    dragoes.writeText(documentoDosDragoes())
    // O ícone do app sai do mesmo desenho do herói, direto nos recursos do app Android.
    gerarIcones(File(pasta.absoluteFile.parentFile.parentFile, "app/src/main/res"))
    println("Imagens geradas em ${pasta.absolutePath}")
    println("Documento do equipamento: ${documento.path}")
    println("Documento das habilidades: ${habilidades.path}")
    println("Documento dos diálogos: ${dialogos.path}")
    println("Documento dos chefes: ${chefes.path}")
    println("Documento dos dragões: ${dragoes.path}")
    for (t in listOf(relogio44, relogio40, celular)) println("  ${t.aparelho}")
}

/** A amostra no tamanho real da tela. No relógio, o que fica fora do círculo é preto (ou transparente). */
private fun fisica(amostra: Amostra, tela: Tela, foraTransparente: Boolean = false): BufferedImage {
    amostra.comMundo?.let { return doQuadro(it(tela.aparelho).quadro(), tela, foraTransparente) }
    val luta = amostra.luta ?: return ampliar(renderizar(amostra, tela), tela, foraTransparente = foraTransparente)
    return daLuta(luta(), tela, foraTransparente)
}

/** As duas camadas de um quadro do jogo (o mundo e, por cima, a interface), no tamanho real da tela. */
private fun doQuadro(q: io.github.filipe00x.rpg.jogo.Quadro, tela: Tela, foraTransparente: Boolean = false): BufferedImage {
    val ap = tela.aparelho
    val saida = BufferedImage(ap.larguraPx, ap.alturaPx, BufferedImage.TYPE_INT_ARGB)
    val linha = IntArray(ap.larguraPx)
    for (y in 0 until ap.alturaPx) {
        for (x in 0 until ap.larguraPx) linha[x] = q.cor(ap, x, y)
        saida.setRGB(0, y, ap.larguraPx, 1, linha, 0, ap.larguraPx)
    }
    if (ap.redondo) mascaraRedonda(saida, foraTransparente)
    return saida
}

/** A luta com as duas camadas juntas, no tamanho real da tela. */
private fun daLuta(luta: TelaLuta, tela: Tela, foraTransparente: Boolean = false): BufferedImage {
    val img = luta.compor(tela.aparelho)
    val saida = BufferedImage(img.largura, img.altura, BufferedImage.TYPE_INT_ARGB)
    saida.setRGB(0, 0, img.largura, img.altura, img.pixels, 0, img.largura)
    if (tela.aparelho.redondo) mascaraRedonda(saida, foraTransparente)
    return saida
}

/**
 * O GIF da luta de exemplo inteira, no relógio, a 15 quadros por segundo (um de cada dois passos da
 * simulação).
 */
private fun gifDaLuta(tela: Tela, arquivo: File) {
    val quadros = mutableListOf<IntArray>()
    var passo = 0
    LutaDeExemplo.rodar(APARENCIA) { luta ->
        if (passo++ % 2 == 0) {
            val img = daLuta(luta, tela)
            quadros += img.getRGB(0, 0, img.width, img.height, null, 0, img.width)
        }
    }
    // 15 por segundo: dois quadros de 7 centésimos e um de 6.
    val tempos = List(quadros.size) { if (it % 3 == 2) 6 else 7 }
    Gif.gravar(quadros, tela.larguraPx, tela.alturaPx, tempos, arquivo)
    println("  ${arquivo.name} (${tela.larguraPx}×${tela.alturaPx}, ${quadros.size} quadros, ${arquivo.length() / 1024} KB)")
}

/**
 * A apresentação de [chefe] inteira, no relógio, a 15 quadros por segundo, até um segundo depois do
 * aviso de tocar para lutar.
 */
private fun gifDoChefe(chefe: Chefe, tela: Tela, arquivo: File) {
    val fim = TelaDoChefe.duracao(chefe, APARENCIA) + 1.2f
    val quadros = List((fim * 15).toInt()) { i ->
        val amostra = Amostra("gif", chefe.nome) { p, ap -> apresentacao(chefe, i / 15f).desenhar(p, ap) }
        val img = ampliar(renderizar(amostra, tela), tela)
        img.getRGB(0, 0, img.width, img.height, null, 0, img.width)
    }
    val tempos = List(quadros.size) { if (it % 3 == 2) 6 else 7 }
    Gif.gravar(quadros, tela.larguraPx, tela.alturaPx, tempos, arquivo)
    println("  ${arquivo.name} (${tela.larguraPx}×${tela.alturaPx}, ${quadros.size} quadros, ${arquivo.length() / 1024} KB)")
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

/** O mapa inteiro do Vale do Trigo, em tamanho real (1 pixel do jogo por pixel), com os moradores em casa. */
private fun mapaInteiro(mapa: MapaRegiao = ValeDoTrigo.mapa): BufferedImage {
    val img = Imagem(mapa.chao.largura, mapa.chao.altura)
    val p = Pincel(img)
    val moradores = mapa.moradores.map { m ->
        val passos = Elenco.de(m.quem)?.andando() ?: Heroi.andandoNoMapa(m.aparencia, m.equipamento)
        val s = passos.frente[0]
        Ator((m.linha + 1) * TILE) {
            p.sprite(s, m.coluna * TILE + TILE / 2 - Passos.PES_X, (m.linha + 1) * TILE - 3 - Passos.PES_Y)
        }
    }
    VistaDoMapa.desenhar(p, mapa, 0, 0, img.largura, img.altura, Camera(0, 0), heroi = null, noChao = {}, atores = moradores)
    val saida = BufferedImage(img.largura, img.altura, BufferedImage.TYPE_INT_ARGB)
    saida.setRGB(0, 0, img.largura, img.altura, img.pixels, 0, img.largura)
    return saida
}

/** Todos os sprites sem parâmetros de um catálogo (como [Construcoes]), ampliados e com o nome embaixo. */
private fun spritesDe(catalogo: Any): List<Pair<String, Sprite>> = catalogo.javaClass.methods
    .filter { it.returnType == Sprite::class.java && it.parameterCount == 0 && it.name.startsWith("get") }
    .map { it.name.removePrefix("get").removeSuffix("_") to it.invoke(catalogo) as Sprite }
    .sortedWith(compareBy({ it.second.altura / 8 }, { it.first }))

private fun folhaDeObjetos(sprites: List<Pair<String, Sprite>>, colunas: Int = 9, larguraMaxima: Int = 72): BufferedImage {
    val escala = 3
    val larguraQuadro = larguraMaxima * escala
    val fileiras = sprites.chunked(colunas)
    val alturas = fileiras.map { f -> f.maxOf { it.second.altura } * escala + 44 }
    val (folha, g) = novaFolha(colunas * larguraQuadro + 20, alturas.sum() + 20)
    var y = 10
    for ((i, f) in fileiras.withIndex()) {
        for ((j, par) in f.withIndex()) {
            val (nome, s) = par
            val x = 10 + j * larguraQuadro
            g.color = Color(0x4A, 0x6A, 0x52)
            g.fillRect(x, y, larguraQuadro - 8, alturas[i] - 8)
            val quadro = BufferedImage(s.largura, s.altura, BufferedImage.TYPE_INT_ARGB)
            for (yy in 0 until s.altura) for (xx in 0 until s.largura) quadro.setRGB(xx, yy, s[xx, yy])
            g.drawImage(quadro, x + (larguraQuadro - 8 - s.largura * escala) / 2, y + alturas[i] - 36 - s.altura * escala, s.largura * escala, s.altura * escala, null)
            g.drawImage(rotulo(nome.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }, Paleta.TEXTO, 1), x + 6, y + alturas[i] - 26, null)
        }
        y += alturas[i]
    }
    return folha
}

/** Cada monstro numa linha, um quadro por gesto, em cima de um chão claro (à esquerda) e de um escuro (à direita). */
private fun folhaDeMonstros(monstros: List<Pair<String, Bicho>>, colunas: Int = 2): BufferedImage {
    val escala = 3
    val quadro = 92 * escala
    val gestos = Gesto.entries
    val fileiras = monstros.chunked(colunas)
    val alturas = fileiras.map { f -> f.maxOf { (_, b) -> gestos.maxOf { g -> b[g].pesY } } * escala + 40 }
    val (folha, g) = novaFolha(colunas * (gestos.size * quadro + 16) + 20, alturas.sum() + 20)
    var y = 10
    for ((i, f) in fileiras.withIndex()) {
        for ((j, par) in f.withIndex()) {
            val (nome, bicho) = par
            val x0 = 10 + j * (gestos.size * quadro + 16)
            for ((k, gesto) in gestos.withIndex()) {
                val x = x0 + k * quadro
                g.color = if (k % 2 == 0) Color(0x5E, 0x9A, 0x52) else Color(0x46, 0x5E, 0x4A)
                g.fillRect(x, y, quadro - 4, alturas[i] - 6)
                val fig = bicho[gesto]
                val s = fig.sprite
                val img = BufferedImage(s.largura, s.altura, BufferedImage.TYPE_INT_ARGB)
                for (yy in 0 until s.altura) for (xx in 0 until s.largura) img.setRGB(xx, yy, s[xx, yy])
                g.drawImage(img, x + quadro / 2 - fig.pesX * escala, y + alturas[i] - 34 - fig.pesY * escala, s.largura * escala, s.altura * escala, null)
                g.drawImage(rotulo(if (k == 0) nome else gesto.name.lowercase(), Paleta.TEXTO, 1), x + 6, y + alturas[i] - 24, null)
            }
        }
        y += alturas[i]
    }
    return folha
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

/** As telas do relógio de 44 mm em tamanho real, com uma moldura de relógio. */
private fun folhaDosRelogios(telas: List<Amostra>, tela: Tela): BufferedImage {
    val d = tela.larguraPx
    val aro = 26
    val vao = 48
    val largura = vao + telas.size * (d + 2 * aro + vao)
    val altura = 150 + d + 2 * aro + 90
    val (folha, g) = novaFolha(largura, altura)
    g.drawImage(rotulo("Relógio: ${tela.aparelho.nome}, ${tela.larguraPx} px", Paleta.TEXTO, 3), vao, 40, null)
    for ((i, amostra) in telas.withIndex()) {
        val x = vao + i * (d + 2 * aro + vao)
        val y = 150
        // Aro do relógio: anel escuro com um brilho fino.
        g.paint = GradientPaint(x.toFloat(), y.toFloat(), Color(0x4A, 0x4F, 0x5A), (x + d).toFloat(), (y + d).toFloat(), Color(0x1C, 0x1F, 0x26))
        g.fill(Ellipse2D.Double(x.toDouble(), y.toDouble(), (d + 2 * aro).toDouble(), (d + 2 * aro).toDouble()))
        g.color = Color(0x0A, 0x0B, 0x0E)
        g.fill(Ellipse2D.Double(x + aro - 6.0, y + aro - 6.0, d + 12.0, d + 12.0))
        g.drawImage(fisica(amostra, tela, foraTransparente = true), x + aro, y + aro, null)
        g.stroke = BasicStroke(1.5f)
        g.color = Color(0x6A, 0x70, 0x7C)
        g.draw(Ellipse2D.Double(x + 1.0, y + 1.0, d + 2.0 * aro - 2, d + 2.0 * aro - 2))
        val r = rotulo(amostra.titulo, Paleta.DESTAQUE, 3)
        g.drawImage(r, x + aro + d / 2 - r.width / 2, y + d + 2 * aro + 22, null)
    }
    g.dispose()
    return folha
}

/** O aro de um relógio de [d] pixels de tela, com o canto de cima à esquerda em ([x], [y]). */
private fun aroDoRelogio(g: java.awt.Graphics2D, x: Int, y: Int, d: Int, aro: Int) {
    g.paint = GradientPaint(x.toFloat(), y.toFloat(), Color(0x4A, 0x4F, 0x5A), (x + d).toFloat(), (y + d).toFloat(), Color(0x1C, 0x1F, 0x26))
    g.fill(Ellipse2D.Double(x.toDouble(), y.toDouble(), (d + 2 * aro).toDouble(), (d + 2 * aro).toDouble()))
    g.color = Color(0x0A, 0x0B, 0x0E)
    g.fill(Ellipse2D.Double(x + aro - 4.0, y + aro - 4.0, d + 8.0, d + 8.0))
    g.stroke = BasicStroke(1.5f)
    g.color = Color(0x6A, 0x70, 0x7C)
    g.draw(Ellipse2D.Double(x + 1.0, y + 1.0, d + 2.0 * aro - 2, d + 2.0 * aro - 2))
}

/**
 * Os chefes no relógio de 44 mm, no instante do letreiro, em 4 colunas, com o dobro da resolução lógica
 * (a imagem do relógio de verdade tem o triplo). Quem troca de letreiro aparece já com o de demônio.
 */
private fun folhaDosChefes(tela: Tela): BufferedImage {
    val escala = 2
    val d = tela.aparelho.largura * escala
    val aro = 14
    val vao = 36
    val colunas = 4
    val passoX = d + 2 * aro + vao
    val passoY = d + 2 * aro + 64
    val fileiras = (Chefe.entries.size + colunas - 1) / colunas
    val topo = 110
    val (folha, g) = novaFolha(vao + colunas * passoX, topo + fileiras * passoY + 10)
    g.drawImage(rotulo("Os ${Chefe.entries.size} chefes: o letreiro da apresentação, no relógio de 44 mm", Paleta.TEXTO, 3), vao, 36, null)
    for ((i, c) in Chefe.entries.withIndex()) {
        val x = vao + (i % colunas) * passoX
        val y = topo + (i / colunas) * passoY
        aroDoRelogio(g, x, y, d, aro)
        val tempo = if (c.antes != null) TelaDoChefe.QUEBRA + 0.9f else 2.4f
        val amostra = Amostra(c.name, c.nome) { p, ap -> apresentacao(c, tempo).desenhar(p, ap) }
        g.drawImage(ampliar(renderizar(amostra, tela), tela, escala, foraTransparente = true), x + aro, y + aro, null)
        val r = rotulo("${c.nome}, ${c.nomeDoPosto}", Paleta.DESTAQUE, 2)
        g.drawImage(r, x + aro + d / 2 - r.width / 2, y + d + 2 * aro + 14, null)
    }
    g.dispose()
    return folha
}

/** As telas do celular, com o dobro da resolução lógica, dentro de uma moldura de celular. */
private fun folhaDosCelulares(telas: List<Amostra>, tela: Tela): BufferedImage {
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
    for ((i, amostra) in telas.withIndex()) {
        val x = vao + i * (lt + 2 * borda + vao)
        val y = 110
        g.color = Color(0x2A, 0x2E, 0x36)
        g.fill(RoundRectangle2D.Double(x.toDouble(), y.toDouble(), lt + 2.0 * borda, at + 2.0 * borda, 70.0, 70.0))
        g.color = Color(0x0A, 0x0B, 0x0E)
        g.fill(RoundRectangle2D.Double(x + 6.0, y + 6.0, lt + 2.0 * borda - 12, at + 2.0 * borda - 12, 60.0, 60.0))
        val clipAntes = g.clip
        g.clip(RoundRectangle2D.Double(x + borda.toDouble(), y + borda.toDouble(), lt.toDouble(), at.toDouble(), 44.0, 44.0))
        g.drawImage(reduzida(amostra, tela, escala), x + borda, y + borda, null)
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

/**
 * A amostra com [escala] vezes a resolução lógica. A da luta, que já sai no tamanho real (com o mundo em
 * pixels menores), é reduzida pela média.
 */
private fun reduzida(amostra: Amostra, tela: Tela, escala: Int): BufferedImage {
    if (amostra.luta == null && amostra.comMundo == null) return ampliar(renderizar(amostra, tela), tela, escala)
    val ap = tela.aparelho
    val grande = fisica(amostra, tela)
    val saida = BufferedImage(ap.largura * escala, ap.altura * escala, BufferedImage.TYPE_INT_ARGB)
    val g = saida.createGraphics()
    g.drawImage(grande.getScaledInstance(saida.width, saida.height, Image.SCALE_AREA_AVERAGING), 0, 0, null)
    g.dispose()
    return saida
}

// ---- Catálogo de aparência e equipamento ------------------------------------------------

/** Um quadro do catálogo: o desenho, o nome e uma linha de detalhe. */
private class Quadro(val sprite: Sprite, val nome: String, val detalhe: String = "", val fundoProprio: Boolean = false)

private class Fileira(val titulo: String, val quadros: List<Quadro>)

/** Sprite ampliado [k] vezes, sem suavizar. */
private fun ampliado(s: Sprite, k: Int): BufferedImage {
    val saida = BufferedImage(s.largura * k, s.altura * k, BufferedImage.TYPE_INT_ARGB)
    for (y in 0 until saida.height) for (x in 0 until saida.width) saida.setRGB(x, y, s[x / k, y / k])
    return saida
}

private fun fileirasDaAparencia(): List<Fileira> {
    val combinacoes = listOf(
        TomDePele.CLARA to CorDoCabelo.LOIRO, TomDePele.ROSADA to CorDoCabelo.RUIVO,
        TomDePele.DOURADA to CorDoCabelo.CASTANHO, TomDePele.MORENA to CorDoCabelo.PRETO,
        TomDePele.BRONZE to CorDoCabelo.GRISALHO, TomDePele.ESCURA to CorDoCabelo.AZUL_NOITE,
        TomDePele.CLARA to CorDoCabelo.VERMELHO, TomDePele.MORENA to CorDoCabelo.VERDE_MUSGO,
    )
    val cores = listOf(CorDoCabelo.CASTANHO, CorDoCabelo.PRETO, CorDoCabelo.LOIRO, CorDoCabelo.RUIVO, CorDoCabelo.AZUL_NOITE, CorDoCabelo.GRISALHO)
    val peles = listOf(TomDePele.DOURADA, TomDePele.MORENA, TomDePele.CLARA, TomDePele.ESCURA, TomDePele.ROSADA, TomDePele.BRONZE)
    fun penteados(genero: Genero) = Penteado.entries.mapIndexed { i, pt ->
        Quadro(Heroi.grande(Aparencia(pele = peles[i], cabelo = cores[i], genero = genero, penteado = pt)), pt.nome, genero.nome)
    }
    val heroina = { pt: Penteado, cabelo: CorDoCabelo -> Aparencia(genero = Genero.HEROINA, penteado = pt, cabelo = cabelo) }
    return listOf(
        Fileira("Penteados do herói", penteados(Genero.HEROI)),
        Fileira("Penteados da heroína (cílios, boca e queixo mais finos)", penteados(Genero.HEROINA)),
        Fileira(
            "Roupas iniciais (sem armadura)",
            RoupaInicial.entries.map { Quadro(Heroi.grande(Aparencia(roupa = it)), it.nome, it.descricao) } +
                RoupaInicial.entries.map {
                    Quadro(Heroi.grande(Aparencia(roupa = it, genero = Genero.HEROINA, penteado = Penteado.LONGO)), it.nome, "Heroína")
                },
        ),
        Fileira(
            "Cores de pele e de cabelo",
            combinacoes.map { (pele, cabelo) ->
                Quadro(Heroi.grande(Aparencia(pele = pele, cabelo = cabelo)), "Pele ${pele.nome.lowercase()}", "Cabelo ${cabelo.nome.lowercase()}")
            },
        ),
        Fileira(
            "A heroína equipada: o penteado aparece embaixo dos chapéus",
            listOf(
                Quadro(Heroi.grande(heroina(Penteado.TRANCA, CorDoCabelo.LOIRO), Equipamento.completo(Conjunto.VANGUARDA, Tier.T2, Arma.ESPADA_DA_VANGUARDA)), "Vanguarda", "Trança"),
                Quadro(Heroi.grande(heroina(Penteado.LONGO, CorDoCabelo.PRETO), Equipamento.completo(Conjunto.CORSARIO, Tier.T4, Arma.RAPIEIRA_DO_CORSARIO)), "Corsário", "Longo"),
                Quadro(Heroi.grande(heroina(Penteado.RABO, CorDoCabelo.RUIVO), Equipamento.completo(Conjunto.VIAJANTE, Tier.T3, Arma.CAJADO_DOS_ELEMENTOS)), "Viajante Arcano", "Rabo de cavalo"),
                Quadro(Heroi.grande(heroina(Penteado.CHANEL, CorDoCabelo.AZUL_NOITE), Equipamento.completo(Conjunto.ARQUIMAGO, Tier.T6, Arma.GRIMORIO_DO_ECLIPSE)), "Arquimago Estelar", "Chanel"),
                Quadro(Heroi.grande(heroina(Penteado.COQUE, CorDoCabelo.CASTANHO), Equipamento.completo(Conjunto.MONGE, Tier.T5, Arma.BORDAO_DO_PEREGRINO)), "Monge Peregrino", "Coque"),
                Quadro(Heroi.grande(heroina(Penteado.LONGO, CorDoCabelo.GRISALHO), Equipamento.completo(Conjunto.BATEDOR, Tier.T3, Arma.ARCO_ELFICO)), "Batedor", "Longo"),
            ),
        ),
        Fileira(
            "Luta no terreno, mapa e diálogo",
            listOf(
                Quadro(Heroi.naLuta(APARENCIA, LutaDeExemplo.EQUIPAMENTO).sprite, "Herói na luta", "Em guarda"),
                Quadro(Heroi.naLuta(APARENCIA, LutaDeExemplo.EQUIPAMENTO, golpe = true).sprite, "Golpeando", "A arma na frente"),
                Quadro(Heroi.noMapa(APARENCIA, Equipamento(arma = Empunhada(Arma.ESPADA_LONGA))), "Herói no mapa", "Espada nas costas"),
                Quadro(Personagens.JAVALI.sprite, "Javali", "Investe em linha"),
                Quadro(Personagens.ESPANTALHO.sprite, "Espantalho", "Dorme no trigo"),
                Quadro(Personagens.CORVO.sprite, "Corvo", "Mergulha"),
                Quadro(Personagens.DIABRETE, "Diabrete", "Bola de fogo"),
                Quadro(Personagens.RETRATO_DEUSA, "Paimon", "Retrato do diálogo", fundoProprio = true),
            ),
        ),
    )
}

/** Os retratos das caixas de diálogo, cada um com o fundo do seu lugar. */
private fun fileirasDosRetratos(): List<Fileira> {
    fun r(quem: Personagem, detalhe: String) = Quadro(Retratos.de(quem)!!, quem.nome, detalhe, fundoProprio = true)
    return listOf(
        Fileira(
            "O mestre e os Quatro Fiéis",
            listOf(
                r(Personagem.PIARO, "O mestre"), r(Personagem.AKARI, "A fé"), r(Personagem.KAZAN, "A justiça"),
                r(Personagem.BERTA, "A generosidade"), r(Personagem.MOLL, "A prudência"),
            ),
        ),
        Fileira(
            "Vila Aurora e Valcoroa",
            listOf(
                r(Personagem.VO_UME, "A avó"), r(Personagem.YUTO, "O irmão"), r(Personagem.LOURENCO, "O cronista"),
                r(Personagem.LEONEL, "O rival"),
            ),
        ),
        Fileira(
            "A Deusa, o Rei e o herói que ele foi",
            listOf(
                r(Personagem.PAIMON, "A Senhora da Aurora"), r(Personagem.DIABOLUS, "O Rei Demônio"), r(Personagem.JULIUS, "A alma"),
            ),
        ),
    )
}

/** Uma arma de cada conjunto, para as fileiras de armaduras. */
private val ARMA_DO_CONJUNTO = mapOf(
    Conjunto.VANGUARDA to Arma.ESPADA_DA_VANGUARDA, Conjunto.CAVALEIRO to Arma.MARTELO_E_ESCUDO_PIPA,
    Conjunto.LUNAR to Arma.GLAIVE_LUNAR, Conjunto.SOLAR to Arma.MALHO_E_ESCUDO_DO_SOL,
    Conjunto.DRAGONARIO to Arma.LANCA_DRAGAO, Conjunto.BOSQUE to Arma.MACHADO_DO_BOSQUE,
    Conjunto.OBSIDIANA to Arma.LAMINA_DE_OBSIDIANA, Conjunto.BATEDOR to Arma.ARCO_DE_CACA,
    Conjunto.RASTREADOR to Arma.BESTA_DE_CACA, Conjunto.LOBO to Arma.ADAGAS_GEMEAS, Conjunto.SERPE to Arma.ARCO_DOS_RAIOS,
    Conjunto.CACADOR to Arma.BESTA_MANDIBULA, Conjunto.CORSARIO to Arma.RAPIEIRA_DO_CORSARIO,
    Conjunto.NOMADE to Arma.JAMBIYAS_DO_DESERTO, Conjunto.ALQUIMISTA to Arma.LIVRO_DE_FIVELAS,
    Conjunto.VIAJANTE to Arma.CAJADO_DOS_ELEMENTOS, Conjunto.SABIO to Arma.CAJADO_DA_LUA,
    Conjunto.ORACULO to Arma.CETRO_DA_ESTRELA, Conjunto.ARQUIMAGO to Arma.CAJADO_DO_SOL,
    Conjunto.CREPUSCULO to Arma.GRIMORIO_DO_CORVO, Conjunto.MONGE to Arma.BORDAO_DO_PEREGRINO,
)

private fun fileirasDasArmaduras(): List<Fileira> {
    val base = Aparencia()
    val porLinha = LinhaDeArmadura.entries.map { linha ->
        Fileira(
            linha.nome,
            Conjunto.entries.filter { it.linha == linha }.map { c ->
                Quadro(Heroi.grande(base, Equipamento.completo(c, Tier.T4, ARMA_DO_CONJUNTO.getValue(c))), c.nome, c.nomeDoPeito)
            },
        )
    }
    val misturas = Fileira(
        "As peças se misturam: cada uma pode ser de um conjunto e de um tier",
        listOf(
            Quadro(
                Heroi.grande(
                    Aparencia(roupa = RoupaInicial.ANDARILHO),
                    Equipamento(cabeca = Vestido(Conjunto.RASTREADOR, Tier.T3), pes = Vestido(Conjunto.CAVALEIRO, Tier.T2), arma = Empunhada(Arma.ADAGAS_GEMEAS, Tier.T2)),
                ),
                "Mistura", "Capuz, botas e adagas",
            ),
            Quadro(
                Heroi.grande(
                    base,
                    Equipamento(cabeca = Vestido(Conjunto.SABIO, Tier.T5), capa = Vestido(Conjunto.CAVALEIRO, Tier.T4), arma = Empunhada(Arma.GRIMORIO_DO_OLHO, Tier.T5)),
                ),
                "Mistura", "Chapéu, capa e grimório",
            ),
            Quadro(
                Heroi.grande(
                    Aparencia(cabelo = CorDoCabelo.LOIRO),
                    Equipamento(peito = Vestido(Conjunto.LOBO, Tier.T3), capa = Vestido(Conjunto.SOLAR, Tier.T6), arma = Empunhada(Arma.MACHADO_DO_SOL, Tier.T6)),
                ),
                "Mistura", "Pele de lobo e manto solar",
            ),
            Quadro(
                Heroi.grande(
                    Aparencia(genero = Genero.HEROINA, penteado = Penteado.TRANCA, cabelo = CorDoCabelo.RUIVO),
                    Equipamento(
                        cabeca = Vestido(Conjunto.CORSARIO, Tier.T5), peito = Vestido(Conjunto.SERPE, Tier.T4),
                        pes = Vestido(Conjunto.NOMADE, Tier.T3), capa = Vestido(Conjunto.CREPUSCULO, Tier.T7),
                        arma = Empunhada(Arma.BESTA_DE_MAO_DO_CORSARIO, Tier.T5),
                    ),
                ),
                "Mistura", "Quatro conjuntos",
            ),
            Quadro(
                Heroi.grande(
                    base,
                    Equipamento(
                        cabeca = Vestido(Conjunto.OBSIDIANA, Tier.T8), peito = Vestido(Conjunto.DRAGONARIO, Tier.T8),
                        pes = Vestido(Conjunto.OBSIDIANA, Tier.T8), capa = Vestido(Conjunto.DRAGONARIO, Tier.T8),
                        arma = Empunhada(Arma.PRESA_DE_DRAGAO, Tier.T8),
                    ),
                ),
                "Mistura", "Obsidiana e dragão, T8",
            ),
        ),
    )
    return porLinha + misturas
}

private fun fileirasDosTiers(): List<Fileira> {
    val base = Aparencia()
    fun tiers(c: Conjunto, arma: Arma, aparencia: Aparencia = base) = Tier.entries.map { t ->
        Quadro(Heroi.grande(aparencia, Equipamento.completo(c, t, arma)), t.nome, t.gema)
    }
    return listOf(
        Fileira("Guarda Lunar com glaive lunar", tiers(Conjunto.LUNAR, Arma.GLAIVE_LUNAR)),
        Fileira("Serpe Alada com arco dos raios", tiers(Conjunto.SERPE, Arma.ARCO_DOS_RAIOS, Aparencia(genero = Genero.HEROINA, penteado = Penteado.RABO))),
        Fileira("Oráculo Celeste com cetro da estrela", tiers(Conjunto.ORACULO, Arma.CETRO_DA_ESTRELA)),
    )
}

private fun fileirasDasArmas(): List<Fileira> {
    val base = Aparencia()
    return TipoDeArma.entries.map { tipo ->
        Fileira(
            "${tipo.classe}: ${tipo.nome.lowercase()}",
            Arma.entries.filter { it.tipo == tipo && it.temTier }.map { a ->
                Quadro(Heroi.grande(base, Equipamento(arma = Empunhada(a, Tier.T5))), a.nome)
            },
        )
    } + Fileira("A arma do camponês (sem tier)", listOf(Quadro(Heroi.grande(base, Equipamento(arma = Empunhada(Arma.FORCADO))), Arma.FORCADO.nome)))
}

/**
 * A arma de cada classe sem a bênção e com a de cada dragão: a mesma arma, com as cores, as escamas e o
 * elemento do dragão.
 */
private fun fileirasDasArmasDosDragoes(): List<Fileira> {
    val base = Aparencia()
    return TipoDeArma.entries.map { tipo ->
        val a = ARMA_COM_O_DRAGAO.getValue(tipo)
        Fileira(
            "${tipo.classe}: ${a.nome.lowercase()}",
            listOf(Quadro(Heroi.grande(base, Equipamento(arma = Empunhada(a, Tier.T5))), a.nome, "Sem a bênção")) +
                Dragao.entries.map { d ->
                    val arma = Empunhada(a, Tier.T5, d.arma)
                    Quadro(Heroi.grande(base, Equipamento(arma = arma)), Especializacoes.de(tipo, d).nome, "Com ${d.nome}")
                },
        )
    }
}

/** A arma que mostra cada classe no catálogo das armas com o dragão. */
private val ARMA_COM_O_DRAGAO = mapOf(
    TipoDeArma.ESPADA to Arma.ESPADA_LONGA,
    TipoDeArma.LANCA to Arma.LANCA_DE_GUERRA,
    TipoDeArma.MACHADO to Arma.MACHADO_DE_BATALHA,
    TipoDeArma.MARTELO to Arma.MARTELO_E_ESCUDO_PIPA,
    TipoDeArma.ARCO to Arma.ARCO_RECURVO,
    TipoDeArma.BESTA to Arma.BESTA_DE_CACA,
    TipoDeArma.ADAGAS to Arma.ADAGAS_GEMEAS,
    TipoDeArma.CAJADO to Arma.CAJADO_DOS_ELEMENTOS,
    TipoDeArma.CETRO to Arma.CETRO_DA_ESTRELA,
    TipoDeArma.GRIMORIO to Arma.GRIMORIO_DO_OLHO,
)

/** O herói pequeno do mapa: os 21 conjuntos, os penteados, as roupas iniciais e as armas por tipo. */
private fun fileirasDoMapa(): List<Fileira> {
    val penteados = Penteado.entries
    val cabelos = listOf(CorDoCabelo.CASTANHO, CorDoCabelo.PRETO, CorDoCabelo.LOIRO, CorDoCabelo.RUIVO, CorDoCabelo.GRISALHO)
    val porLinha = LinhaDeArmadura.entries.map { linha ->
        Fileira(
            linha.nome,
            Conjunto.entries.filter { it.linha == linha }.mapIndexed { i, c ->
                val heroina = (c.ordinal % 2 == 1)
                val ap = Aparencia(
                    genero = if (heroina) Genero.HEROINA else Genero.HEROI,
                    penteado = penteados[(c.ordinal * 2 + 1) % penteados.size],
                    cabelo = cabelos[i % cabelos.size],
                )
                Quadro(Heroi.noMapa(ap, Equipamento.completo(c, Tier.T4, ARMA_DO_CONJUNTO.getValue(c))), c.nome)
            },
        )
    }
    val aparencia = Fileira(
        "Penteados e roupas iniciais",
        penteados.map { pt ->
            Quadro(Heroi.noMapa(Aparencia(genero = Genero.HEROINA, penteado = pt, cabelo = CorDoCabelo.RUIVO)), pt.nome, "Heroína")
        } + RoupaInicial.entries.map { Quadro(Heroi.noMapa(Aparencia(roupa = it)), it.nome, "Roupa inicial") },
    )
    val armas = Fileira(
        "Uma arma de cada tipo nas costas",
        TipoDeArma.entries.map { tipo ->
            val a = Arma.entries.first { it.tipo == tipo && it.temTier }
            Quadro(Heroi.noMapa(Aparencia(pele = TomDePele.MORENA), Equipamento(cabeca = Vestido(Conjunto.BATEDOR), peito = Vestido(Conjunto.RASTREADOR), arma = Empunhada(a))), tipo.nome)
        },
    )
    return porLinha + aparencia + armas
}

/** A loja de cada cidade, como aparece no alto da tela do celular, para comparar as dez. */
private fun folhaDasLojas(tela: Tela): BufferedImage {
    val ap = tela.aparelho
    val escala = 2
    val colunas = 5
    val larguraCena = ap.largura * escala
    val alturaCena = ap.alturaDaCenaNoCelular * escala
    val vao = 32
    val margem = 40
    val escalaTexto = 2
    val linhaTexto = (Fontes.normal.entrelinha + 1) * escalaTexto
    val topo = 110
    val alturaFileira = alturaCena + 12 + 2 * linhaTexto + 28
    val fileiras = (Regiao.COM_CIDADE.size + colunas - 1) / colunas
    val largura = 2 * margem + colunas * larguraCena + (colunas - 1) * vao
    val (folha, g) = novaFolha(largura, topo + fileiras * alturaFileira + margem)
    g.drawImage(rotulo("A loja de cada cidade", Paleta.TEXTO, 3), margem, 36, null)
    for ((i, r) in Regiao.COM_CIDADE.withIndex()) {
        val x = margem + (i % colunas) * (larguraCena + vao)
        val y = topo + (i / colunas) * alturaFileira
        val img = Imagem(ap.largura, ap.altura)
        img.preencher(Paleta.PRETO)
        loja(regiao = r).desenhar(Pincel(img), ap)
        val cena = BufferedImage(larguraCena, alturaCena, BufferedImage.TYPE_INT_ARGB)
        for (yy in 0 until alturaCena) {
            for (xx in 0 until larguraCena) cena.setRGB(xx, yy, img[xx / escala, ap.margemTopo + yy / escala])
        }
        g.drawImage(cena, x, y, null)
        val l = Loja(r)
        g.drawImage(rotulo("${r.nome}: ${r.cidade}", Paleta.DESTAQUE, escalaTexto), x, y + alturaCena + 12, null)
        g.drawImage(rotulo("${l.vendedor}, ${l.oficio} (${l.tier.nome})", Paleta.TEXTO_APAGADO, escalaTexto), x, y + alturaCena + 12 + linhaTexto, null)
    }
    g.dispose()
    return folha
}

/** Uma folha de catálogo: um título e fileiras de quadros com o desenho, o nome e um detalhe. */
private fun catalogo(titulo: String, fileiras: List<Fileira>, escala: Int = 3): BufferedImage {
    val k = 3
    val larguraQuadro = Heroi.LARGURA * k + 16
    val alturaQuadro = Heroi.ALTURA * k + 16
    val vao = 16
    val margem = 40
    val escalaTexto = 2
    val linhaTexto = (Fontes.normal.entrelinha + 1) * escalaTexto
    val maisLarga = fileiras.maxOf { it.quadros.size }
    val largura = 2 * margem + maisLarga * larguraQuadro + (maisLarga - 1) * vao
    val larguraTexto = larguraQuadro / escalaTexto
    fun linhas(q: Quadro) = Fontes.normal.quebrar(q.nome, larguraTexto).size + Fontes.normal.quebrar(q.detalhe, larguraTexto).size
    // Cada fileira tem a altura do quadro com mais linhas de texto.
    val alturas = fileiras.map { f -> linhaTexto + 10 + alturaQuadro + 8 + f.quadros.maxOf { linhas(it) } * linhaTexto + 24 }
    val topo = 110
    val (folha, g) = novaFolha(largura, topo + alturas.sum() + margem)
    g.drawImage(rotulo(titulo, Paleta.TEXTO, 3), margem, 36, null)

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
            val img = ampliado(q.sprite, escala)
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
