package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.FigurasDosChefes
import io.github.filipe00x.rpg.arte.Figurino
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.MarcosDosLagos
import io.github.filipe00x.rpg.arte.Monstros
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.contornar
import io.github.filipe00x.rpg.arte.reduzido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Personagem.AKARI
import io.github.filipe00x.rpg.historia.Personagem.BERTA
import io.github.filipe00x.rpg.historia.Personagem.GORO
import io.github.filipe00x.rpg.historia.Personagem.HEROI
import io.github.filipe00x.rpg.historia.Personagem.KAZAN
import io.github.filipe00x.rpg.historia.Personagem.KOJI
import io.github.filipe00x.rpg.historia.Personagem.NAGI
import io.github.filipe00x.rpg.historia.Personagem.SABA
import io.github.filipe00x.rpg.historia.Personagem.SUMI
import io.github.filipe00x.rpg.historia.Personagem.TSUMUGI
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.mundo.CasaDaTsumugi
import io.github.filipe00x.rpg.mundo.Lume
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * As marcações dos Lagos de Névoa: a sopa da Dona Berta e o pão que ela nunca esqueceu, a Tapeçaria das Eras painel por
 * painel, e as duas noites depois da Bruxa, a da ceia e a do píer.
 */
internal object MarcacoesDosLagos {
    val todas: Map<String, Marcacao> by lazy {
        mapOf(
            "panela" to marcacao {
                BERTA em (-2.1f to -0.5f)
                AKARI em (2.1f to -0.5f)
                KAZAN em (3.2f to -0.8f)
                comeco {
                    aPanelaFerve()
                    // O campo inteiro veio comer: cada um no seu canto do deque.
                    val fila = listOf(GORO to (-3.7f to -1f), SUMI to (4.6f to 0.1f), SABA to (-4.7f to 0.9f), NAGI to (4.3f to 1.7f))
                        .map { (quem, onde) -> figurante(gente(quem), onde.first, onde.second).also { it.olharPara(origemX, origemY) } }
                    depois(0.2f) { balao(AKARI, Balao.NOTA) }
                    // Ela não serve: arremessa.
                    for ((i, e) in fila.withIndex()) aTigelaVoa(e, 0.5f + i * 0.35f)
                }
                fala(0) {
                    pula(BERTA, 2, 5f)
                    ator(AKARI)?.let { aTigelaVoa(it, 0.7f) }
                    ator(KAZAN)?.let { aTigelaVoa(it, 1.2f) }
                    depois(2.1f) { balao(KAZAN, Balao.CORACAO) }
                }
                fala(1) {
                    olha(BERTA, Direcao.DIREITA)
                    depois(0.9f) { balao(HEROI, Balao.GOTA) }
                    // "Senta. Come.": a do herói é maior, e chega com o peso dela.
                    ator(HEROI)?.let { aTigelaVoa(it, 1.5f, grande = true) }
                    depois(1.5f + VOO_DA_TIGELA) {
                        cai(HEROI)
                        tranco(3f, 0.3f)
                        vibra(35)
                    }
                }
                fala(2) {
                    semRetrato(soNoRelogio = true)
                    oPaoDoCozinheiro()
                }
                fala(3) {
                    semRetrato(soNoRelogio = true)
                    anota("adeus")
                    depois(1.6f) { memoria.ir(0f, 1.2f) }
                    depois(2.2f) { balao(BERTA, Balao.CORACAO) }
                }
                fala(4) {
                    memoria.ir(0f, 0.4f)
                    cai(HEROI, caido = false)
                    aFrigideira()
                    depois(1.3f) { balao(HEROI, Balao.SUSTO) }
                }
                fala(5) {
                    pula(AKARI, 3, 5f)
                    balao(AKARI, Balao.NOTA)
                }
                fala(6) {
                    olha(KAZAN, Direcao.BAIXO)
                    depois(1.6f) { balao(AKARI, Balao.GOTA) }
                    depois(2.6f) { todosPulam(2, 4f) }
                }
            },
            "tapecaria" to marcacao {
                TSUMUGI em (2.1f to -0.5f)
                AKARI em (-2.1f to -0.4f)
                KAZAN em (-3.4f to -0.9f)
                BERTA em (3.5f to -0.9f)
                comeco {
                    // A câmera abre no primeiro herói, corre a parede inteira e só então acha quem chegou.
                    corta(-6.5f, ALTO_DA_PAREDE)
                    foco(0f, 0f, 1.1f)
                    aTapecariaAcende()
                }
                fala(0) {
                    vai(TSUMUGI, 1.5f, -0.3f, 2f)
                    depois(1f) { balao(TSUMUGI, Balao.NOTA) }
                }
                fala(1) {
                    semRetrato(soNoRelogio = true)
                    memoria.ir(0.7f, 1f)
                    anota("passeio")
                    vai(TSUMUGI, 0.4f, PE_DA_PAREDE, 4.6f)
                    vai(HEROI, -1.1f, PE_DA_PAREDE, 4.6f)
                    acompanha(TSUMUGI, -0.4f, 5.4f)
                    // A mão dela corre a parede: ela conhece cada painel pelo ponto.
                    depois(0.8f) { vai(TSUMUGI, 5.2f, PE_DA_PAREDE, 1.9f) }
                    depois(1.1f) { vai(HEROI, 3.6f, PE_DA_PAREDE, 1.9f) }
                }
                fala(2) {
                    semRetrato(soNoRelogio = true)
                    vai(TSUMUGI, 5.2f, PE_DA_PAREDE, 6f)
                    vai(HEROI, 3.6f, PE_DA_PAREDE, 6f)
                    foco(3f, ALTO_DA_PAREDE, 3f)
                    anota("cores")
                    depois(0.1f) { olha(HEROI, Direcao.CIMA) }
                    depois(1.9f) {
                        anota("olhos")
                        vibra(45)
                        balao(HEROI, Balao.SUSTO)
                    }
                }
                fala(3) {
                    semRetrato(soNoRelogio = true)
                    foco(4.6f, ALTO_DA_PAREDE, 2f)
                    anota("fim")
                    memoria.ir(0.25f, 1.2f)
                    depois(0.6f) { balao(TSUMUGI, Balao.GOTA) }
                    // Tem mais alguém olhando para a tapeçaria.
                    depois(1.6f) { doisVagalumes(6.9f, -4.6f) }
                }
            },
            "fogueira.berta" to marcacao {
                BERTA em (-2.1f to -0.5f)
                KAZAN em (2.1f to -0.5f)
                AKARI em (3.5f to -1f)
                comeco {
                    aPanelaFerve()
                    asLanternasSobem()
                    val povo = listOf(GORO to (-3.8f to -1f), SUMI to (4.5f to 0.2f), NAGI to (-4.6f to 1f), SABA to (4.2f to 1.8f))
                        .map { (quem, onde) -> figurante(gente(quem), onde.first, onde.second) }
                    danca(povo[0], povo[1])
                    danca(povo[2], povo[3])
                    aPiabaCorre()
                }
                fala(0) { osTemperos() }
                fala(1) {
                    semRetrato(soNoRelogio = true)
                    memoria.ir(0.5f, 1f)
                    // O cozinheiro do outro herói, do lado da panela. E, na fumaça, o que ele virou.
                    val koji = lembranca(gente(KOJI), 0.2f, -1.3f, 0.8f)
                    koji.olharPara(ponto(-3f, -1.3f).first.toFloat(), koji.y)
                    depois(0.9f) { koji.pular(1, 3f) }
                    depois(1.7f) {
                        oVultoNaFumaca()
                        koji.lembrar(0f, 1.4f)
                        balao(KAZAN, Balao.DUVIDA)
                    }
                    depois(4.6f) { memoria.ir(0f, 0.8f) }
                }
                fala(2) {
                    memoria.ir(0f, 0.4f)
                    pula(KAZAN, 2, 5f)
                    balao(KAZAN, Balao.RAIVA)
                }
                fala(3) {
                    // A concha não perdoa.
                    depois(0.9f) {
                        pancada(2.1f, -1.9f)
                        tranco(3f, 0.3f)
                        vibra(40)
                        cai(KAZAN)
                    }
                    depois(1.7f) {
                        balao(AKARI, Balao.NOTA)
                        todosPulam(3, 5f)
                    }
                }
            },
            "fogueira.kazan" to marcacao {
                KAZAN em (1.05f to 0f)
                comeco {
                    cai(KAZAN)
                    cai(HEROI)
                    oLuarNaAgua()
                    luzes += ponto(1.2f, -0.6f).let { (x, y) -> Lume(x, y, Cor.rgb(0xF8B860), 46) }
                }
                // Quem conta fica no canto: o meio da tela é do lago, onde a lembrança aparece.
                fala(0) {
                    semRetrato(soNoRelogio = true)
                    foco(LADO_DO_LAGO, 0f, 2f)
                    olha(KAZAN, Direcao.ESQUERDA)
                    aFamiliaDoKazan()
                }
                fala(1) {
                    semRetrato(soNoRelogio = true)
                    foco(LADO_DO_LAGO, 0f, 2f)
                    olha(KAZAN, Direcao.BAIXO)
                    osMortosLevantam()
                }
                fala(2) {
                    semRetrato(soNoRelogio = true)
                    foco(LADO_DO_LAGO, 0f, 2f)
                    memoria.ir(0f, 0.6f)
                    anota("amanhece")
                    cai(KAZAN, caido = false)
                    balao(KAZAN, Balao.RAIVA)
                    // O peixe do Seu Saba existe. Quem se vira já não vê.
                    depois(1.5f) { oPeixeDesteTamanho() }
                    depois(2.9f) {
                        olha(HEROI, Direcao.ESQUERDA)
                        olha(KAZAN, Direcao.ESQUERDA)
                        balao(HEROI, Balao.SUSTO)
                        balao(KAZAN, Balao.DUVIDA)
                    }
                }
            },
        )
    }

    // ---- A Panela Feliz ---------------------------------------------------------------------------------------

    private val VAPOR = Cor.rgb(0xF4F0E8)

    /** O vapor que sobe de uma panela ou de uma tigela em ([x], [y]). */
    private fun vapor(p: Pincel, x: Int, y: Int, t: Float, semente: Int, largura: Float, alto: Float, rolos: Int, cor: Int = VAPOR, forca: Float = 1f) {
        for (i in 0 until rolos) {
            val f = (t * 0.45f + i.toFloat() / rolos + semente * 0.23f) % 1f
            val px = x + ((Cinema.sorte(i + semente * 7, 231) - 0.5f) * largura + sin(f * 5f + i * 2f + semente) * 0.12f * alto).roundToInt()
            val py = y - (f * alto).roundToInt()
            p.circuloCheio(px, py, 1 + (f * alto * 0.12f).toInt(), Cor.comAlfa(cor, (130 * forca * sin(f * PI.toFloat())).toInt()))
        }
    }

    /** A boca da panela da carroça, em pixels do mapa. */
    private fun Palco.bocaDaPanela(): Pair<Int, Int> {
        val carroca = mapa.objetos.first { it.sprite === MarcosDosLagos.PANELA_FELIZ }
        return carroca.x + 15 to carroca.y + 43
    }

    private fun Palco.aPanelaFerve() {
        val (x, y) = bocaDaPanela()
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            vapor(p, x, y, t, 1, 16f, 34f, 9)
            // As bolhas que estouram na beira.
            for (i in 0 until 4) {
                val f = (t * 1.3f + i * 0.37f) % 1f
                if (f < 0.7f) p.ponto(x - 6 + i * 4, y - (f * 3f).toInt(), Cor.comAlfa(Cor.rgb(0xF8D8A0), 230))
            }
        }
    }

    private const val VOO_DA_TIGELA = 0.55f

    private val TIGELA: Sprite by lazy {
        Sprite.de(
            """
            .ooooooo.
            osslsssso
            odssssddo
            .odmmddo.
            ..ooooo..
            """.trimIndent(),
            mapOf('o' to Paleta.CONTORNO, 's' to Cor.rgb(0xE8A048), 'l' to Cor.rgb(0xFFE0A0), 'd' to Cor.rgb(0x7C4828), 'm' to Cor.rgb(0xB07040)),
        )
    }

    private val TIGELONA: Sprite by lazy {
        Sprite.de(
            """
            ..ooooooooo..
            .osslsssssso.
            osslssgssssso
            oddsssssssddo
            oddddddddddmo
            .odddddddmmo.
            ..oddddmmmo..
            ...ooooooo...
            """.trimIndent(),
            mapOf(
                'o' to Paleta.CONTORNO, 's' to Cor.rgb(0xE8A048), 'l' to Cor.rgb(0xFFE0A0), 'g' to Cor.rgb(0x68A040),
                'd' to Cor.rgb(0x7C4828), 'm' to Cor.rgb(0xB07040),
            ),
        )
    }

    /** Uma tigela sai da panela, faz um arco e para na mão de [quem], que come a noite inteira. */
    private fun Palco.aTigelaVoa(quem: EmCena, espera: Float, grande: Boolean = false) {
        depois(espera) {
            val (x0, y0) = bocaDaPanela()
            val s = if (grande) TIGELONA else TIGELA
            val semente = quem.x.toInt()
            efeito(CamadaDoPalco.MEIO, 600f, (quem.y - origemY) / TILE + 0.35f) { p, t ->
                val k = Cinema.fase(t, 0f, VOO_DA_TIGELA)
                val lado = if (quem.direcao == Direcao.ESQUERDA) -5f else 5f
                // De tempos em tempos, a tigela vai à boca.
                val come = t > 1.1f && !grande && (t * 0.7f + semente * 0.37f) % 1.6f < 0.4f
                val fimX = quem.x + if (grande) 0f else lado
                val fimY = quem.y - quem.noAr() - (if (grande) 5f else 8f) - (if (come) 4f else 0f)
                val x = x0 + (fimX - x0) * k
                val y = y0 + (fimY - y0) * k - 26f * 4f * k * (1f - k)
                p.sprite(s, x.roundToInt() - s.largura / 2, y.roundToInt() - s.altura / 2)
                if (k >= 1f) vapor(p, x.roundToInt(), y.roundToInt() - 3, t, semente, if (grande) 8f else 4f, if (grande) 18f else 11f, if (grande) 5 else 3)
                // Um pingo ou outro fica no caminho.
                for (i in 0 until 4) {
                    val u = t - 0.1f * i
                    if (u !in 0f..0.5f || k >= 1f) continue
                    p.ponto((x - (fimX - x0) * 0.1f * i).roundToInt(), (y + 40f * u * u).roundToInt() + 2, Cor.rgb(0xE8A048))
                }
            }
        }
        depois(espera + VOO_DA_TIGELA) { if (!quem.caido) quem.pular(1, 2f) }
    }

    private val PAO: Sprite by lazy {
        Sprite.de(
            """
            ...ooooo...
            .oolllmmoo.
            ollmlmlmmdo
            olmmmmmmddo
            .ooddddddo.
            ...ooooo...
            """.trimIndent(),
            mapOf('o' to Cor.rgb(0x5C3014), 'l' to Cor.rgb(0xFFE0A0), 'm' to Cor.rgb(0xE8A850), 'd' to Cor.rgb(0xB87030)),
        )
    }

    /**
     * A menina meio-ogra, sentada no caminho. Quem passa não olha. O grandão, que ainda se chamava Koji, para, se abaixa
     * e dá o pão dele: a única coisa na lembrança que tem cor.
     */
    private fun Palco.oPaoDoCozinheiro() {
        memoria.ir(1f, 0.7f)
        val menina = lembranca(
            Palco.de(Figurino(Aparencia("", TomDePele.BRONZE, CorDoCabelo.CASTANHO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.RABO), crianca = true), null),
            0.3f, -1.4f, 0.6f,
        )
        menina.direcao = Direcao.BAIXO
        val passa1 = Palco.de(Figurino(Aparencia("", TomDePele.CLARA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR, Genero.HEROI, Penteado.ESPETADO)), null)
        val passa2 = Palco.de(Figurino(Aparencia("", TomDePele.ROSADA, CorDoCabelo.LOIRO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.COQUE)), null)
        depois(0.3f) { passa(passa1, 4.6f, -1.5f, -4.6f, -1.5f, 5f).lembrar(0.75f, 0.2f) }
        depois(0.9f) { passa(passa2, -4.6f, -1.3f, 4.6f, -1.3f, 5f).lembrar(0.75f, 0.2f) }
        depois(1.7f) {
            val koji = passa(gente(KOJI), 4.4f, -1.4f, 1.6f, -1.4f, 3.4f, some = false)
            koji.lembrar(0.95f, 0.3f)
            depois(1f) {
                koji.olharPara(menina.x, menina.y)
                menina.olharPara(koji.x, koji.y)
                koji.pular(1, 2f)
            }
            efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
                val adeus = desde("adeus")
                val some = if (adeus < 0f) 0f else Cinema.fase(adeus, 1.4f, 2.4f)
                val k = Cinema.suave(Cinema.fase(t, 1.3f, 1.9f))
                val x = koji.x - 8f + (menina.x + 2f - koji.x + 8f) * k
                val y = menina.y - 8f - 5f * sin(k * PI.toFloat())
                if (t < 0.9f || some >= 1f) return@efeito
                Cinema.brilho(p, x, y, 13f + 2f * sin(t * 4f), Cor.rgb(0xF8A848), 0.7f * (1f - some))
                if (some < 0.7f) p.sprite(PAO, x.roundToInt() - PAO.largura / 2, y.roundToInt() - PAO.altura / 2)
                // O calor do pão que ele acabou de tirar do forno.
                vapor(p, x.roundToInt(), y.roundToInt() - 3, t, 5, 5f, 14f, 4, forca = 1f - some)
            }
            depois(2.6f) { menina.pular(2, 3f) }
            esperaOAdeus(koji, menina)
        }
    }

    /** Quando a Dona Berta acaba de contar, ele segue viagem, e a menina olha até ele sumir. */
    private fun Palco.esperaOAdeus(koji: EmCena, menina: EmCena) {
        if (desde("adeus") < 0f) {
            depois(0.1f) { esperaOAdeus(koji, menina) }
            return
        }
        koji.irPara(ponto(5f, -1.4f).first.toFloat(), koji.y, 2.4f, some = true)
        koji.lembrar(0f, 1.6f)
        depois(1.2f) { menina.lembrar(0f, 1.2f) }
    }

    private val FRIGIDEIRA: Sprite by lazy {
        val img = Imagem(17, 26)
        val p = Pincel(img)
        p.circuloCheio(8, 8, 7, Cor.rgb(0x30343C))
        p.circuloCheio(8, 8, 5, Cor.rgb(0x4C525C))
        p.circuloCheio(7, 7, 3, Cor.rgb(0x646C78))
        p.ponto(5, 5, Cor.rgb(0xC8D4DC))
        p.ponto(6, 4, Cor.rgb(0xC8D4DC))
        p.retangulo(7, 15, 3, 9, Cor.rgb(0x7C4828))
        p.linhaV(7, 15, 9, Cor.rgb(0xB07040))
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** A frigideira de ferro, que é do tamanho de um escudo: ela ergue e bate duas vezes com a concha. */
    private fun Palco.aFrigideira() {
        val berta = ator(BERTA) ?: return
        efeito(CamadaDoPalco.LUZ, 3f) { p, t ->
            val sobe = Cinema.mola(Cinema.fase(t, 0.2f, 0.5f)) * (1f - Cinema.fase(t, 2.6f, 2.9f))
            if (sobe <= 0.02f) return@efeito
            val x = berta.x.roundToInt()
            val y = (berta.y - berta.noAr()).roundToInt() - 16 - (12f * sobe).roundToInt()
            val treme = listOf(0.8f, 1.2f).sumOf { b -> if (t in b..b + 0.3f) (sin((t - b) * 60f) * 2.4f * (1f - (t - b) / 0.3f)).toDouble() else 0.0 }.toFloat()
            Cinema.girado(p, FRIGIDEIRA, x + treme, y.toFloat(), treme * 0.05f, 1f)
            for (b in floatArrayOf(0.8f, 1.2f)) {
                Cinema.onda(p, t, b, 0.5f, x, y - 5, 26f, 0.8f, 2f, Cor.rgb(0xF8F0D8))
                if (t >= b) Cinema.faiscas(p, t - b, x, y - 5, 9, 20f, FAISCAS_DE_FERRO, semente = (b * 10).toInt())
            }
        }
        for (b in floatArrayOf(0.8f, 1.2f)) depois(b) {
            tranco(2.5f, 0.25f)
            vibra(30)
        }
    }

    private val FAISCAS_DE_FERRO = intArrayOf(Cor.rgb(0x7C4828), Cor.rgb(0xC87830), Cor.rgb(0xF0A848), Cor.rgb(0xF8D890), Cor.rgb(0xFFF8E8))

    // ---- A Tapeçaria das Eras ---------------------------------------------------------------------------------

    /** Onde fica quem anda rente à parede, e para onde a câmera olha enquanto isso, em tiles a partir do tapete. */
    private const val PE_DA_PAREDE = -2.9f
    private const val ALTO_DA_PAREDE = -2.75f

    /** O alto dos painéis na parede, em pixels do mapa. */
    private const val TOPO_DOS_PAINEIS = 4 * TILE - 46

    /** A câmera anda junto com [quem] por [segundos], [dc] tiles para o lado. */
    private fun Palco.acompanha(quem: Personagem, dc: Float, segundos: Float) {
        val e = ator(quem) ?: return
        if (segundos <= 0f || desde("cores") >= 0f) return
        foco((e.x - origemX) / TILE + dc, ALTO_DA_PAREDE, 4f)
        depois(0.08f) { acompanha(quem, dc, segundos - 0.08f) }
    }

    /**
     * A tapeçaria acende por onde a mão da Tsumugi passa, com um fio vermelho que corre de painel em painel. Quando o
     * herói repara nas cores, elas escorrem de cada herói para o rei do lado, e os reis abrem os olhos.
     */
    private fun Palco.aTapecariaAcende() {
        val tsumugi = ator(TSUMUGI) ?: return
        val pares = MarcosDosLagos.PARES
        val aceso = FloatArray(pares * 2)
        var fio = 0f
        val primeiro = CasaDaTsumugi.PRIMEIRO_PAINEL * TILE
        val ultimo = CasaDaTsumugi.PAINEL_QUE_FALTA * TILE
        efeito(CamadaDoPalco.LUZ, 600f) { p, _ ->
            val passeio = desde("passeio")
            if (passeio < 0f) return@efeito
            val cores = desde("cores")
            val olhos = desde("olhos")
            val fim = desde("fim")
            val apaga = if (fim < 0f) 1f else 1f - Cinema.fase(fim, 0.2f, 1.6f)
            // Os que ficaram para trás acendem sozinhos, um depois do outro, como quem lembra.
            fio = maxOf(fio, tsumugi.x + 6f - primeiro).coerceAtMost((ultimo - primeiro).toFloat())
            for (i in aceso.indices) if (primeiro + i * TILE + 8 < primeiro + fio) aceso[i] = maxOf(aceso[i], Cinema.fase(passeio, 0.1f * i, 0.1f * i + 0.5f))
            for (i in aceso.indices) {
                val rei = i % 2 == 1
                val era = MarcosDosLagos.corDaEra(i / 2)
                val x = primeiro + i * TILE
                // Primeiro a cor corre; depois os dois batem juntos, como um coração só.
                val correu = Cinema.fase(cores, 0.2f + 0.12f * (i / 2), 0.7f + 0.12f * (i / 2))
                val pulso = if (cores < 0f || (rei && correu < 1f)) 0f else (0.28f + 0.22f * sin(cores * 6f)) * apaga
                painelAceso(p, MarcosDosLagos.painel(i / 2, rei), x, aceso[i] * apaga, pulso, era)
                if (!rei && correu > 0f && correu < 1f) for (g in 0 until 7) {
                    val k = (correu * 1.5f - g * 0.07f).coerceIn(0f, 1f)
                    if (k <= 0f || k >= 1f) continue
                    val gx = x + 8f + 16f * k
                    val gy = TOPO_DOS_PAINEIS + 25f - 9f * sin(k * PI.toFloat()) + (g % 3 - 1) * 2f
                    p.retangulo(gx.roundToInt(), gy.roundToInt(), 2, 2, era)
                }
                if (rei && olhos >= 0f) {
                    val abre = Cinema.fase(olhos, 0.05f * (pares - i / 2), 0.05f * (pares - i / 2) + 0.15f) * apaga
                    for (ox in intArrayOf(6, 9)) {
                        Cinema.brilho(p, x + ox + 0.5f, TOPO_DOS_PAINEIS + 19.5f, 4f, Cor.rgb(0xF02818), 0.9f * abre)
                        if (abre > 0.4f) p.ponto(x + ox, TOPO_DOS_PAINEIS + 19, Cor.rgb(0xFFD0B0))
                    }
                }
            }
            // O fio vermelho, que passa por todos os peitos e agora procura o próximo.
            val ate = primeiro + fio.roundToInt()
            for (x in primeiro + 8 until ate) p.ponto(x, TOPO_DOS_PAINEIS + 25 + (sin(x * 0.22f + passeio * 2.4f) * 1.4f).roundToInt(), Cor.comAlfa(FIO, (235 * maxOf(apaga, 0.45f)).toInt()))
            if (fim >= 0f) {
                // A ponta solta balança em frente do painel vazio, sem encostar.
                val k = Cinema.fase(fim, 0.4f, 1.4f)
                for (j in 0 until (15 * k).toInt()) {
                    val a = sin(fim * 2.2f) * 0.35f
                    p.ponto((ate + 3 + sin(a) * j + sin(j * 0.6f + fim * 3f)).roundToInt(), TOPO_DOS_PAINEIS + 25 + (cos(a) * j).roundToInt(), FIO)
                }
            }
        }
    }

    private val FIO = Cor.rgb(0xE83838)

    /** Um painel que brilha por cima do escuro da sala, com a cor do par dele quando [pulso] bate. */
    private fun painelAceso(p: Pincel, s: Sprite, x: Int, forca: Float, pulso: Float, era: Int) {
        if (forca <= 0.02f) return
        val a = (255 * forca).toInt()
        for (sy in 0 until s.altura) for (sx in 0 until s.largura) {
            val c = s[sx, sy]
            if (Cor.alfa(c) == 0) continue
            p.ponto(x + sx, TOPO_DOS_PAINEIS + sy, Cor.comAlfa(if (pulso > 0f) Cor.misturar(c, era, pulso) else c, a))
        }
    }

    // ---- A ceia -----------------------------------------------------------------------------------------------

    /** As lanternas de papel que o povo solta no lago pelos que voltaram dos potes: sobem devagar, tortas de vento. */
    private fun Palco.asLanternasSobem() {
        val (x0, y0) = ponto(0f, 0f)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            for (i in 0 until 26) {
                val vida = 11f + 6f * Cinema.sorte(i, 241)
                val f = (t / vida + Cinema.sorte(i, 242)) % 1f
                val longe = Cinema.sorte(i, 243)
                val x = x0 + ((Cinema.sorte(i, 244) - 0.5f) * 250f + sin(t * 0.7f + i * 1.9f) * 5f + f * 14f).roundToInt()
                val y = y0 + 34 - (f * (150f + 40f * longe)).roundToInt()
                val a = Cinema.fase(f, 0f, 0.12f) * (1f - Cinema.fase(f, 0.8f, 1f)) * (0.55f + 0.45f * longe)
                if (a <= 0.03f) continue
                val treme = 0.85f + 0.15f * sin(t * 7f + i * 3f)
                Cinema.brilho(p, x + 1.5f, y + 1.5f, (5f + 5f * longe) * treme, LANTERNA[1], 0.6f * a)
                val lado = if (longe > 0.5f) 3 else 2
                p.retangulo(x, y, lado, lado + 1, Cor.comAlfa(LANTERNA[2], (255 * a).toInt()))
                p.linhaH(x, y + lado, lado, Cor.comAlfa(LANTERNA[3], (255 * a).toInt()))
                p.linhaH(x, y, lado, Cor.comAlfa(LANTERNA[0], (220 * a).toInt()))
            }
        }
    }

    private val LANTERNA = intArrayOf(Cor.rgb(0xB84028), Cor.rgb(0xF08038), Cor.rgb(0xF8A858), Cor.rgb(0xFFE8B8))

    /** A Piaba dá voltas na festa, do tanto de quem ficou três dias num telhado. */
    private fun Palco.aPiabaCorre() {
        val desenho: Desenho = { p, x, y, direcao, quadro, tinta ->
            val s = MarcosDosLagos.piaba(rabo = quadro % 2 == 0)
            p.sprite(s, x - s.largura / 2, y - s.altura + 2 - quadro % 2 * 2, espelhar = direcao == Direcao.ESQUERDA, tinta = tinta)
        }
        fun volta(vai: Boolean) {
            val e = if (vai) passa(desenho, -6f, 0.25f, 6f, 0.25f, 5.4f) else passa(desenho, 6f, -1.05f, -6f, -1.05f, 5.4f)
            depois(4.4f) {
                e.visivel = false
                volta(!vai)
            }
        }
        depois(0.6f) { volta(true) }
    }

    /** Cebola, louro, paciência e uma pitada de pimenta-do-reino: cada coisa cai na panela e muda a cor do vapor. */
    private fun Palco.osTemperos() {
        val berta = ator(BERTA) ?: return
        val (px, py) = bocaDaPanela()
        // O quê, quando, a cor e a do vapor que levanta.
        val temperos = listOf(
            Triple(1.0f, Cor.rgb(0xF0E0C8), Cor.rgb(0xF8E8D0)), Triple(1.35f, Cor.rgb(0x588C38), Cor.rgb(0xA8D880)), Triple(3.0f, Cor.rgb(0x302830), Cor.rgb(0xF08038)),
        )
        efeito(CamadaDoPalco.LUZ, 6f) { p, t ->
            for ((i, tempero) in temperos.withIndex()) {
                val (quando, cor, vaporDele) = tempero
                val k = (t - quando) / 0.5f
                if (k in 0f..1f) for (j in 0 until 3) {
                    val u = (k - j * 0.08f).coerceIn(0f, 1f)
                    val x = berta.x + (px - berta.x) * u
                    val y = berta.y - 14f + (py - berta.y + 14f) * u - 22f * 4f * u * (1f - u)
                    if (i == 0) p.circuloCheio(x.roundToInt(), y.roundToInt(), if (j == 0) 2 else 0, cor) else p.retangulo(x.roundToInt() + j, y.roundToInt() - j, 2, 1, cor)
                }
                if (k > 1f) {
                    val s = t - quando - 0.5f
                    val some = 1f - Cinema.fase(s, 0.9f, 2f)
                    if (some > 0f) vapor(p, px, py - 2, t * 1.7f, i + 3, 20f, 44f * Cinema.suave(Cinema.fase(s, 0f, 0.5f)), 9, vaporDele, some)
                    if (s < 0.3f) Cinema.faiscas(p, s, px, py, 8, 16f, FAISCAS_DE_FERRO, semente = i + 50)
                }
            }
        }
        // A pimenta acha o Kazan.
        depois(3.7f) {
            balao(KAZAN, Balao.SUSTO)
            pula(KAZAN, 1, 7f)
            tranco(2f, 0.2f)
        }
    }

    private val VULTO_DO_VORAG: Sprite by lazy { reduzido(FigurasDosChefes.de(Chefe.VORAG).sprite, 2.5f) }

    /** A fumaça da panela desce em cima da lembrança e, por um instante, toma a forma do que o cozinheiro virou. */
    private fun Palco.oVultoNaFumaca() {
        val (px, py) = ponto(0.2f, -0.95f)
        val s = VULTO_DO_VORAG
        val x0 = px - s.largura / 2
        val y0 = py - s.altura + 2
        vibra(20)
        efeito(CamadaDoPalco.LUZ, 2.8f) { p, t ->
            val forca = Cinema.suave(Cinema.fase(t, 0f, 0.8f)) * (1f - Cinema.fase(t, 1.5f, 2.7f))
            for (sy in 0 until s.altura) {
                // Ele se desfaz de cima para baixo, no mesmo balanço da fumaça.
                val dx = (sin(t * 3f + sy * 0.16f) * (1.2f + 5f * Cinema.fase(t, 1.4f, 2.7f))).roundToInt()
                for (sx in 0 until s.largura) {
                    val c = s[sx, sy]
                    if (Cor.alfa(c) < 128) continue
                    if (forca < 0.9f && Cinema.limiar(sx, sy) > forca * 1.1f) continue
                    val luz = (Cor.vermelho(c) + Cor.verde(c) + Cor.azul(c)) / 765f
                    p.ponto(x0 + sx + dx, y0 + sy, Cor.comAlfa(Cor.misturar(Cor.rgb(0x2C2430), Cor.rgb(0xB8A8A0), (luz * 1.5f).coerceAtMost(1f)), (205 * forca).toInt()))
                }
            }
        }
    }

    // ---- O píer -----------------------------------------------------------------------------------------------

    /** Para onde a câmera olha no píer, em tiles a partir do herói. */
    private const val LADO_DO_LAGO = -2f

    /** A lua que se parte em riscos na água, ao lado do píer. */
    private fun Palco.oLuarNaAgua() {
        val (x0, y0) = ponto(-3f, -3.6f)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            for (i in 0 until 30) {
                val y = y0 + i * 3
                val abre = 3f + i * 0.42f
                val meia = (abre * (0.55f + 0.45f * sin(t * 1.9f + i * 1.31f))).toInt()
                val x = x0 + (sin(t * 0.9f + i * 0.8f) * (1.5f + i * 0.1f)).roundToInt()
                if (meia > 0) p.linhaH(x - meia, y, 2 * meia + 1, Cor.comAlfa(LUAR, 62 + (34 * sin(t * 2.6f + i)).toInt()))
            }
        }
    }

    private val LUAR = Cor.rgb(0xD0E8F8)

    /** A família: a mãe com o pão, o pai na cerca, e a irmã montada no cavalo de pau, com o dono dele correndo atrás. */
    private fun Palco.aFamiliaDoKazan() {
        memoria.ir(0.8f, 0.9f)
        val jeito = Elenco.de(KAZAN)!!.aparencia
        fun parente(cabelo: CorDoCabelo, roupa: RoupaInicial, genero: Genero, penteado: Penteado, crianca: Boolean = false) =
            Palco.de(Figurino(Aparencia("", jeito.pele, cabelo, roupa, genero, penteado), crianca = crianca), null)
        val mae = lembranca(parente(CorDoCabelo.PRETO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.COQUE), -1.9f, -1.5f, 0.8f)
        val pai = lembranca(parente(CorDoCabelo.GRISALHO, RoupaInicial.LAVRADOR, Genero.HEROI, Penteado.ESPETADO), -3.8f, -1.6f, 1f)
        val irma = lembranca(parente(CorDoCabelo.PRETO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.TRANCA, crianca = true), -4.2f, -0.35f, 1.2f)
        val menino = lembranca(parente(jeito.cabelo, RoupaInicial.LENHADOR, jeito.genero, jeito.penteado, crianca = true), -5.4f, -0.35f, 1.2f)
        val (cx, cy) = ponto(-4.8f, -1.6f)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            val a = Cinema.fase(t, 0f, 0.8f) * (1f - desde("mortos").let { if (it < 0f) 0f else Cinema.fase(it, 2.2f, 3f) })
            if (a <= 0.02f) return@efeito
            // A cerca que o pai conserta, e o pão da mãe.
            for (i in 0 until 3) p.retangulo(cx + i * 7, cy - 9, 2, 10, Cor.comAlfa(LUZ_DO_VULTO, (190 * a).toInt()))
            for (l in intArrayOf(-7, -3)) p.linhaH(cx - 2, cy + l, 20, Cor.comAlfa(LUZ_DO_VULTO, (150 * a).toInt()))
            Cinema.brilho(p, mae.x + 5f, mae.y - 9f, 9f, Cor.rgb(0xF8A848), 0.6f * a)
            if (a > 0.5f) p.sprite(PAO, mae.x.roundToInt() - 1, mae.y.roundToInt() - 12)
            // O cavalo de pau: um cabo de vassoura com uma cabeça.
            val lado = if (irma.direcao == Direcao.ESQUERDA) -1 else 1
            val bx = irma.x.roundToInt()
            val by = (irma.y - irma.noAr()).roundToInt() - 5
            val cor = Cor.comAlfa(Cor.rgb(0xE8C890), (240 * a).toInt())
            p.linha(bx - 7 * lado, by + 3, bx + 7 * lado, by - 2, cor)
            p.retangulo(bx + 6 * lado - (if (lado < 0) 3 else 0), by - 6, 4, 4, cor)
            p.ponto(bx + 7 * lado, by - 7, cor)
        }
        fun corrida(paraLa: Boolean) {
            if (desde("mortos") >= 0f) return
            irma.irPara(ponto(if (paraLa) -1.7f else -4.4f, 0f).first.toFloat(), irma.y, 3.4f)
            menino.irPara(ponto(if (paraLa) -2.9f else -5.6f, 0f).first.toFloat(), menino.y, 3.4f)
            depois(1f) { corrida(!paraLa) }
        }
        depois(0.5f) { corrida(true) }
        depois(1.6f) { pai.pular(3, 2f) }
    }

    private val LUZ_DO_VULTO = Cor.rgb(0xC8E0F0)

    /** Os mortos sobem da água, pretos, com os olhos acesos. O menino corre. As outras luzes se apagam. */
    private fun Palco.osMortosLevantam() {
        memoria.ir(1f, 0.4f)
        // Na ordem em que apareceram.
        val familia = emCena.filter { it.lembranca }
        if (familia.size < 4 || desde("mortos") >= 0f) return
        anota("mortos")
        val (mae, pai, irma, menino) = familia
        val morto = Monstros.PESCADOR_AFOGADO
        val lugares = listOf(-5.1f to -0.6f, -3.3f to -2.3f, -2.9f to -0.05f, -4.2f to 0.1f, -1.5f to -2.4f, -5.2f to -1.8f)
        efeito(CamadaDoPalco.LUZ, 6.5f) { p, t ->
            // Quando ele volta a falar, a água se fecha em cima deles.
            val amanhece = Cinema.fase(desde("amanhece"), 0f, 0.7f)
            for ((i, l) in lugares.withIndex()) {
                val sobe = Cinema.suave(Cinema.fase(t, 0.15f * i, 0.15f * i + 0.9f)) * (1f - maxOf(Cinema.fase(t, 4.6f, 5.8f), amanhece))
                if (sobe <= 0.02f) continue
                val (mx, my) = ponto(l.first, l.second)
                val f = morto[if ((t * 2f + i).toInt() % 2 == 0) Gesto.ARMANDO else Gesto.ANDANDO]
                val afunda = ((1f - sobe) * 30f).roundToInt()
                val esquerda = mx > pai.x
                p.recortado(mx - 30, my - 46, 60, 46) { f.desenhar(p, mx, my + afunda, esquerda, PRETO_DA_AGUA) }
                if (sobe > 0.6f) {
                    val oy = my + afunda - morto.altura + 6
                    for (ox in intArrayOf(-2, 2)) {
                        val x = mx + ox + if (esquerda) -2 else 2
                        Cinema.brilho(p, x + 0.5f, oy + 0.5f, 3.5f, OLHOS_DOS_MORTOS, 0.8f)
                        p.ponto(x, oy, Cor.rgb(0xF0FFE8))
                    }
                }
                Cinema.onda(p, t, 0.15f * i, 0.9f, mx, my, 16f, 0.35f, 1.4f, LUAR)
            }
        }
        depois(0.1f) {
            vibra(35)
            tranco(2f, 0.5f)
            menino.irPara(menino.x, menino.y, 0f)
            irma.irPara(irma.x, irma.y, 0f)
        }
        // O pai na frente, a irmã com a mãe.
        depois(0.8f) {
            pai.irPara(pai.x - 9f, pai.y + 3f, 3f)
            irma.irPara(mae.x - 8f, mae.y + 3f, 5f)
        }
        depois(1.3f) {
            val (longe, _) = ponto(6f, 0f)
            menino.irPara(longe.toFloat(), menino.y, 6.4f, some = true)
        }
        depois(2.2f) { pai.lembrar(0f, 0.5f) }
        depois(2.7f) {
            mae.lembrar(0f, 0.6f)
            irma.lembrar(0f, 0.6f)
        }
        depois(2.4f) { balao(HEROI, Balao.GOTA) }
        depois(5.2f) { memoria.ir(0.4f, 1.2f) }
    }

    private val PRETO_DA_AGUA = Cor.rgb(0x0A1218)
    private val OLHOS_DOS_MORTOS = Cor.rgb(0x78E8A0)

    private val PEIXE: Sprite by lazy {
        val img = Imagem(58, 28)
        val p = Pincel(img)
        val escuro = Cor.rgb(0x28485C)
        val dorso = Cor.rgb(0x3C6C80)
        val lado = Cor.rgb(0x68A0A8)
        val barriga = Cor.rgb(0xD8E8D0)
        for (y in 0 until 28) for (x in 0 until 58) {
            val dx = (x - 33f) / 22f
            val dy = (y - 14f) / (10f - 3f * abs(dx) * abs(dx))
            if (dx * dx + dy * dy > 1f) continue
            p.ponto(x, y, if (dy < -0.45f) escuro else if (dy < 0f) dorso else if (dy < 0.45f) lado else barriga)
            // As escamas pegam a lua.
            if (dy in -0.4f..0.5f && (x + y * 2) % 7 == 0 && x < 46) p.ponto(x, y, Cor.rgb(0xA8D8D8))
        }
        for (i in 0 until 12) {
            p.linhaV(12 - i, 14 - i, 3 + i / 2, dorso)
            p.linhaV(12 - i, 14 + i / 2, 3 + i / 2, lado)
        }
        for (i in 0 until 14) p.linhaV(26 + i, 4 - minOf(i, 13 - i) / 2 + 1, 4, escuro)
        p.circuloCheio(48, 11, 2, Cor.rgb(0xF8F0D0))
        p.ponto(48, 11, Paleta.CONTORNO)
        p.linhaH(50, 16, 4, escuro)
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** O peixe do Seu Saba, do tamanho que ele falou, salta inteiro para fora do lago e volta. */
    private fun Palco.oPeixeDesteTamanho() {
        val (x0, y0) = ponto(-5.2f, 0.4f)
        val (x1, _) = ponto(-1.9f, 0.4f)
        val dura = 1.15f
        efeito(CamadaDoPalco.LUZ, 4f) { p, t ->
            val k = t / dura
            if (k < 1f) {
                val x = x0 + (x1 - x0) * k
                val y = y0 - 52f * 4f * k * (1f - k)
                // O corpo aponta para onde vai: sobe de bico, vira no alto e mergulha.
                val angulo = -1.15f + 2.3f * k
                p.recortado(x0 - 60, y0 - 90, x1 - x0 + 120, 92) { Cinema.girado(p, PEIXE, x, y + 8f, angulo, 1f) }
                for (i in 0 until 12) {
                    val u = t - i * 0.05f
                    if (u <= 0f) continue
                    val gy = y + 6f + 60f * (i * 0.05f) * (i * 0.05f) * 4f
                    p.ponto((x - i * 3f).roundToInt(), gy.roundToInt(), LUAR)
                }
            }
            for ((quando, onde) in listOf(0f to x0, dura to x1)) {
                val s = t - quando
                if (s < 0f) continue
                for (v in 0 until 3) Cinema.onda(p, s, v * 0.22f, 1.3f, onde, y0 + 2, 30f, 0.3f, 1.6f, LUAR)
                Cinema.faiscas(p, s, onde, y0, 26, if (quando > 0f) 44f else 26f, RESPINGOS, semente = 81 + onde % 7, peso = 150f)
            }
        }
        depois(dura) {
            tranco(4f, 0.4f)
            vibra(60)
        }
    }

    private val RESPINGOS = intArrayOf(Cor.rgb(0x386078), Cor.rgb(0x68A0B8), Cor.rgb(0xA8D0E0), Cor.rgb(0xD8F0F8), Cor.rgb(0xFFFFFF))
}
