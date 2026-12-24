package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Personagem.AKARI
import io.github.filipe00x.rpg.historia.Personagem.BIZEN
import io.github.filipe00x.rpg.historia.Personagem.DIABOLUS
import io.github.filipe00x.rpg.historia.Personagem.ENSO
import io.github.filipe00x.rpg.historia.Personagem.HEROI
import io.github.filipe00x.rpg.historia.Personagem.HIDEMARO
import io.github.filipe00x.rpg.historia.Personagem.JUN
import io.github.filipe00x.rpg.historia.Personagem.KAZAN
import io.github.filipe00x.rpg.historia.Personagem.KIKU
import io.github.filipe00x.rpg.historia.Personagem.LEONEL
import io.github.filipe00x.rpg.historia.Personagem.LOURENCO
import io.github.filipe00x.rpg.historia.Personagem.MOLL
import io.github.filipe00x.rpg.historia.Personagem.NORI
import io.github.filipe00x.rpg.historia.Personagem.PIARO
import io.github.filipe00x.rpg.historia.Personagem.RAIKA
import io.github.filipe00x.rpg.historia.Personagem.TITA
import io.github.filipe00x.rpg.historia.Personagem.VO_UME
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.mundo.Lume
import io.github.filipe00x.rpg.telas.Figurantes.GALINHA
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * As marcações da Estrada Real: a Guilda e o duelo com o Kazan, o Cavaleiro da Aurora na praça, a bolsa que voa no
 * mercado, o Rei Demônio em Valcoroa, os doze selos na biblioteca e a primeira carta de casa.
 */
internal object MarcacoesDaEstrada {
    val todas: Map<String, Marcacao> by lazy {
        mapOf(
            "guilda" to marcacao {
                RAIKA em (2.2f to -0.2f)
                KAZAN em (-3.9f to -0.9f)
                AKARI em (3.6f to -0.8f)
                comeco {
                    // O Kazan nem se levanta da mesa para ver quem chegou.
                    cai(KAZAN)
                    entra(RAIKA, 4.6f, 0f, 2.6f)
                    figurante(gente(JUN), 3.4f, -2.2f)
                }
                fala(1) {
                    cai(KAZAN, false)
                    vai(KAZAN, -2.1f, -0.5f, 3f)
                    depois(1.2f) { balao(AKARI, Balao.RAIVA) }
                }
                fala(2) {
                    // Por um instante a Guilda some: ficam ele e as três covas que ele mesmo abriu.
                    memoria.ir(0.9f, 0.6f)
                    foco(-0.7f, 0f, 1.6f)
                    for ((dc, dl) in listOf(-4.3f to -0.5f, -3.6f to -1.3f, -2.9f to -2.1f)) lembranca(COVA, dc, dl, 0.9f)
                    depois(2.7f) {
                        memoria.ir(0f, 0.2f)
                        foco(0f, 0f, 5f)
                        for (e in emCena) if (e.lembranca) e.lembrar(0f, 0.2f)
                        // O cabo do machado no assoalho: é um convite.
                        pancada(-1.5f, -0.4f)
                        tranco(6f, 0.5f)
                        vibra(60)
                        pula(KAZAN, 1, 4f)
                        balao(HEROI, Balao.SUSTO)
                    }
                }
            },
            "guilda.depois" to marcacao {
                KAZAN em (2f to 0f)
                RAIKA em (-2.1f to -0.5f)
                AKARI em (3.5f to -0.7f)
                comeco {
                    cai(KAZAN)
                    poeiraDoDuelo()
                    val jun = figurante(gente(JUN), -3.2f, -0.6f)
                    depois(0.7f) { jun.pular(5, 7f) }
                }
                fala(3) {
                    depois(1.5f) {
                        cai(KAZAN, false)
                        pula(KAZAN, 1, 4f)
                    }
                    depois(2.6f) { balao(AKARI, Balao.CORACAO) }
                }
                fala(4) {
                    balao(RAIKA, Balao.RAIVA)
                    depois(1.7f) { balao(KAZAN, Balao.GOTA) }
                }
            },
            "leonel" to marcacao {
                LEONEL em (-2.2f to -0.5f)
                AKARI em (2f to 0f)
                KAZAN em (3.3f to -0.6f)
                comeco {
                    folhasCaindo(600f, PETALAS)
                    entra(LEONEL, -8f, -0.5f, 2.4f)
                    brilhoDaAurora(LEONEL)
                    // A praça inteira veio ver, e pula.
                    val povo = listOf(BIZEN to (-3.7f to -1.6f), NORI to (-4.5f to -1.2f), TITA to (-3f to -1.4f), KIKU to (2.5f to -1.7f), JUN to (3.8f to -2f))
                        .map { (quem, onde) -> figurante(gente(quem), onde.first, onde.second) }
                    depois(0.3f) { danca(*povo.toTypedArray()) }
                }
                fala(0) { balao(KAZAN, Balao.GOTA) }
                fala(1) { depois(1.8f) { balao(AKARI, Balao.RAIVA) } }
                fala(2) {
                    // Ele já deu as costas, e a praça vai atrás. A galinha também.
                    vai(LEONEL, -10f, -0.5f, 3.2f, some = true)
                    for ((i, e) in emCena.filter { it.quem == null }.withIndex()) {
                        depois(0.25f + i * 0.22f) { e.irPara(ponto(-11f, 0f).first.toFloat(), e.y, 4.2f, some = true) }
                    }
                    depois(1.3f) { passa(GALINHA, 6f, -1.1f, -11f, -1.1f, 5.5f) }
                    depois(1.9f) { balao(AKARI, Balao.PENSA) }
                }
                fala(3) { depois(1f) { balao(AKARI, Balao.GOTA) } }
            },
            "bolsa" to marcacao {
                MOLL em (-2.1f to -0.5f)
                AKARI em (2f to 0f)
                KAZAN em (3.4f to -0.6f)
                comeco { espera(MOLL) }
                fala(0) {
                    entra(MOLL, 7f, -0.25f, 9f)
                    depois(0.35f) { pula(KAZAN, 1, 6f) }
                    depois(0.5f) { pula(AKARI, 1, 6f) }
                    depois(0.74f) {
                        // O esbarrão: ninguém vê a mão.
                        pancada(0.2f, -0.7f)
                        tranco(5f, 0.4f)
                        vibra(50)
                        pula(HEROI, 1, 7f)
                        aBolsaVoa()
                    }
                }
                fala(1) {
                    balao(HEROI, Balao.RAIVA)
                    vai(HEROI, -0.9f, -0.2f, 6f)
                    depois(0.15f) { vai(MOLL, -3.3f, -0.6f, 7f) }
                }
                fala(2) {
                    semRetrato(soNoRelogio = true)
                    foco(-1f, -1.6f, 3f)
                    // Do balcão ao toldo da banca em três passos.
                    vai(MOLL, -1.5f, -1.75f, 7f)
                    ergue(MOLL, 32f, 0.4f)
                    depois(0.7f) {
                        pula(HEROI, 3, 9f)
                        olha(HEROI, Direcao.CIMA)
                    }
                    depois(1.2f) { balao(KAZAN, Balao.NOTA) }
                }
                fala(3) {
                    semRetrato(soNoRelogio = true)
                    foco(0.5f, -1.6f, 3f)
                    // Por cima da cabeça do herói, para o toldo do outro lado.
                    vai(MOLL, 1.5f, -1.75f, 9f)
                    pula(MOLL, 1, 14f)
                    anota("joga")
                    depois(0.8f) { balao(MOLL, Balao.CORACAO) }
                    depois(1.5f) { balao(HEROI, Balao.GOTA) }
                }
            },
            "rei" to marcacao {
                HIDEMARO em (-2.2f to -0.5f)
                DIABOLUS em (-2.9f to -0.5f)
                LEONEL em (-1.35f to -0.6f)
                AKARI em (1.8f to 0f)
                KAZAN em (3.4f to -1.2f)
                comeco {
                    espera(DIABOLUS)
                    espera(LEONEL)
                    entra(HIDEMARO, 7f, -0.9f, 5f)
                    oTronoNasCostas()
                    aPracaEmChamas()
                    raiosDoEclipse(9, 0.4f)
                }
                fala(0) {
                    balao(HIDEMARO, Balao.SUSTO)
                    depois(1.4f) { pula(HIDEMARO, 4, 4f) }
                    depois(1.9f) { balao(KAZAN, Balao.GOTA) }
                }
                fala(1) {
                    semRetrato(soNoRelogio = true)
                    vai(HIDEMARO, 9f, -1f, 8f, some = true)
                    foco(-1.6f, -0.9f, 2.4f)
                    noite.ir(1f, 1f)
                    oReiDesce()
                    depois(1.1f) {
                        balao(AKARI, Balao.SUSTO)
                        balao(KAZAN, Balao.SUSTO)
                        pula(HEROI, 1, 8f)
                    }
                }
                fala(2) {
                    semRetrato(soNoRelogio = true)
                    foco(-0.9f, -0.7f, 3f)
                    entra(LEONEL, 9f, -0.9f, 12f)
                    brilhoDaAurora(LEONEL)
                    // Três golpes de luz, e nenhum passa.
                    for (i in 0 until 3) depois(0.86f + i * 0.34f) {
                        corteDeLuz(-1.9f, -0.7f, i)
                        escudoEscuro()
                        tranco(4f, 0.3f)
                        vibra(35)
                    }
                }
                fala(3) {
                    semRetrato(soNoRelogio = true)
                    foco(-1.1f, -0.8f, 2.4f)
                    depois(0.3f) {
                        val rei = ator(DIABOLUS)!!
                        ondaEscura(rei.x.roundToInt(), rei.y.roundToInt(), 0.8f)
                        tranco(8f, 0.6f)
                        vibra(140)
                        arremessa(LEONEL, 3.4f, -0.1f, 0.75f, 34f, 1.5f)
                        pula(KAZAN, 1, 7f)
                        pula(AKARI, 1, 7f)
                    }
                    depois(1.3f) { osSelosEmVolta(5f) }
                }
                fala(4) {
                    // Ele vê a Marca antes de o herói levantar a mão.
                    foco(-0.6f, -0.5f, 1.8f)
                    vai(DIABOLUS, -2.6f, -0.4f, 0.7f)
                    depois(1f) {
                        marcaNaMao(600f)
                        tranco(2f, 0.5f)
                        vibra(40)
                    }
                    depois(1.7f) { balao(HEROI, Balao.SUSTO) }
                }
                fala(5) {
                    foco(-0.6f, -0.5f, 1.8f)
                    vai(DIABOLUS, -3f, -0.5f, 0.9f)
                    depois(1.2f) { balao(HEROI, Balao.DUVIDA) }
                }
                fala(6) {
                    foco(-0.5f, -0.4f, 4f)
                    balao(HEROI, Balao.RAIVA)
                    vai(HEROI, -0.6f, 0f, 6f)
                    fogo.ir(1.25f, 0.3f)
                    tranco(5f, 0.5f)
                    vibra(80)
                    depois(0.25f) { aRaivaNaMao() }
                }
                fala(7) {
                    // O tempo para, a cor vai embora, e só a luz da Senhora continua acesa: a da mão e a de quem olha.
                    semRetrato(soNoRelogio = true)
                    foco(-0.9f, -0.8f, 1.2f)
                    parado.ir(1f, 0.35f)
                    memoria.ir(1f, 0.5f)
                    depois(0.7f) { doisVagalumes(1.6f, -3.1f) { parado.valor } }
                }
                fala(8) {
                    // A lança ocupa o lugar do retrato: é ela que fala.
                    semRetrato(soNoRelogio = true)
                    foco(-1.7f, -0.9f, 2f)
                    parado.ir(0f, 0.4f)
                    memoria.ir(0f, 0.5f)
                    fogo.ir(1f, 1f)
                    vai(HEROI, 0f, 0f, 3f)
                    depois(0.5f) { aLancaDoPiaro() }
                    depois(4.6f) { oReiSobe() }
                }
            },
            "selos" to marcacao {
                LOURENCO em (2.1f to -0.5f)
                ENSO em (-2.1f to -0.5f)
                AKARI em (3.5f to -1.1f)
                KAZAN em (-3.4f to -1.1f)
                comeco { espera(ENSO) }
                fala(0) {
                    aPilhaCai()
                    depois(0.55f) { balao(LOURENCO, Balao.SUSTO) }
                }
                fala(1) {
                    semRetrato(soNoRelogio = true)
                    foco(0f, -0.8f, 2f)
                    memoria.ir(0.85f, 0.7f)
                    osDozeSelos()
                }
                fala(2) {
                    semRetrato(soNoRelogio = true)
                    foco(0f, -0.8f, 2f)
                    anota("quebram")
                    depois(0.8f) { vibra(30) }
                    depois(COROA_NO_CHAO) {
                        tranco(4f, 0.4f)
                        vibra(70)
                        balao(HEROI, Balao.SUSTO)
                    }
                }
                fala(3) {
                    anota("apaga")
                    memoria.ir(0f, 0.8f)
                    foco(0f, 0f, 2f)
                    // Quem subiu aos céus, subiu com quem?
                    depois(1.4f) { vagalumesDourados(0f, -0.4f, 56f, 7) }
                    depois(2.2f) { balao(KAZAN, Balao.PENSA) }
                }
                fala(4) { balao(LOURENCO, Balao.NOTA) }
                fala(5) {
                    entra(ENSO, -7.5f, -0.5f, 3f)
                    balao(LOURENCO, Balao.GOTA)
                    depois(1.5f) { olha(LOURENCO, Direcao.BAIXO) }
                }
                fala(6) { depois(1.8f) { balao(AKARI, Balao.PENSA) } }
            },
            "carta.primeira" to marcacao {
                PIARO em (2f to 0f)
                VO_UME em (3.3f to -0.5f)
                AKARI em (-2f to -0.5f)
                KAZAN em (-3.3f to -0.9f)
                comeco {
                    ator(PIARO)?.lembrar(0f, 0.01f)
                    ator(VO_UME)?.lembrar(0f, 0.01f)
                    aCartaChega()
                    depois(1.6f) { olha(HEROI, Direcao.CIMA) }
                }
                fala(0) {
                    memoria.ir(0.5f, 1f)
                    ator(PIARO)?.lembrar(0.95f, 1f)
                    depois(1.6f) { olha(PIARO, Direcao.DIREITA) }
                }
                fala(1) { depois(2f) { balao(HEROI, Balao.PENSA) } }
                fala(2) {
                    ator(VO_UME)?.lembrar(0.95f, 0.7f)
                    depois(0.9f) { pula(PIARO, 1, 5f) }
                    depois(1.3f) { balao(AKARI, Balao.CORACAO) }
                    depois(1.8f) { balao(HEROI, Balao.CORACAO) }
                }
            },
        )
    }

    // ---- A Guilda ---------------------------------------------------------------------------------------------

    private val COVA: Desenho = Palco.de(Construcoes.LAPIDE)

    /** A poeira que o duelo levantou no pátio e que ainda não baixou. */
    private fun Palco.poeiraDoDuelo() {
        val (x0, y0) = ponto(1f, 0f)
        efeito(CamadaDoPalco.LUZ, 7f) { p, t ->
            for (i in 0 until 26) {
                val vida = 2.6f + 3f * Cinema.sorte(i, 211)
                val k = t / vida
                if (k >= 1f) continue
                val x = x0 + ((Cinema.sorte(i, 212) - 0.5f) * (90f + 40f * k)).roundToInt()
                val y = y0 - 2 - (Cinema.sorte(i, 213) * (12f + 16f * k)).roundToInt()
                p.circuloCheio(x, y, 2 + (4f * k).toInt(), Cor.comAlfa(Cor.rgb(if (i % 3 == 0) 0xC8A870 else 0xFFF4D0), (150 * (1f - k)).toInt()))
            }
        }
    }

    // ---- O Cavaleiro da Aurora --------------------------------------------------------------------------------

    /** As estrelinhas que seguem o Leonel: ele anda dentro da própria propaganda. */
    private fun Palco.brilhoDaAurora(quem: Personagem) {
        val e = ator(quem) ?: return
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            if (!e.visivel || e.caido || e.arremessado) return@efeito
            for (i in 0 until 9) {
                val vez = t / (0.7f + 0.5f * Cinema.sorte(i, 201)) + Cinema.sorte(i, 202)
                val volta = vez.toInt()
                val f = vez - volta
                val s = i + volta * 9
                val x = e.x + (Cinema.sorte(s, 203) - 0.5f) * 32f
                val y = e.y - e.noAr() - 2f - Cinema.sorte(s, 204) * 28f
                Cinema.estrela(p, x.roundToInt(), y.roundToInt(), (sin(f * PI.toFloat()) * 2.6f).toInt(), Cinema.OURO[3])
            }
        }
    }

    /** O golpe da espada dele: uma meia-lua dourada, que desce e volta. */
    private fun Palco.corteDeLuz(dc: Float, dl: Float, vez: Int) {
        val (x, y) = ponto(dc, dl)
        val sobe = vez % 2 == 1
        efeito(CamadaDoPalco.LUZ, 0.34f) { p, t ->
            val anda = Cinema.suave(Cinema.fase(t, 0f, 0.13f))
            val some = 1f - Cinema.fase(t, 0.13f, 0.34f)
            for (i in 0 until 54) {
                val f = i / 53f
                if (f > anda) break
                val a = -1.7f + (if (sobe) 1f - f else f) * 3f
                val meia = (5.5f * sin(f * PI.toFloat()) * some).toInt()
                for (g in 0..meia) {
                    val r = 21f - g
                    p.ponto((x + 8 - cos(a) * r).roundToInt(), (y - 14 + sin(a) * r).roundToInt(), Cor.comAlfa(if (g <= meia / 2) Paleta.BRANCO else Cinema.OURO[3], (250 * some).toInt()))
                }
            }
            Cinema.faiscas(p, t, x - 8, y - 16, 14, 24f, Cinema.OURO, semente = 61 + vez)
        }
    }

    // ---- A bolsa ----------------------------------------------------------------------------------------------

    private val BOLSA: Sprite by lazy {
        Sprite.de(
            """
            ..oooo..
            .odllDo.
            ..oyyo..
            .odmmDo.
            odlmmmDo
            odmmmmDo
            oDmmmDDo
            .oooooo.
            """.trimIndent(),
            mapOf('o' to Paleta.CONTORNO, 'd' to Cor.rgb(0x8C5830), 'l' to Cor.rgb(0xD8A060), 'm' to Cor.rgb(0xB87840), 'D' to Cor.rgb(0x6C4020), 'y' to Cor.rgb(0xF8D048)),
        )
    }

    /** A bolsa do herói sai voando e cai na mão da Moll. Depois ela a joga para o alto, e pega, e joga. */
    private fun Palco.aBolsaVoa() {
        val moll = ator(MOLL) ?: return
        val (x0, y0) = ponto(0f, 0f)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            val k = Cinema.fase(t, 0f, 0.5f)
            val lado = if (moll.direcao == Direcao.DIREITA) 6f else -6f
            val joga = desde("joga").let { if (it > 0.7f) abs(sin((it - 0.7f) * 4.2f)) * 13f else 0f }
            val x = x0 + (moll.x + lado - x0) * k
            val y = (y0 - 10f) + (moll.y - moll.noAr() - 8f - (y0 - 10f)) * k - 26f * 4f * k * (1f - k) - joga
            p.sprite(BOLSA, x.roundToInt() - BOLSA.largura / 2, y.roundToInt() - BOLSA.altura / 2)
            // As moedas que escapam no caminho.
            for (i in 0 until 6) {
                val u = t - 0.06f * i
                if (u !in 0f..0.8f) continue
                val mx = x0 - 10f * i * u - 8f * u
                val my = y0 - 14f - 46f * u + 120f * u * u
                if (my < y0 + 2f) p.retangulo(mx.roundToInt(), my.roundToInt(), 2, 2, Cor.rgb(if ((u * 16f).toInt() % 2 == 0) 0xFFE070 else 0xC89028))
            }
        }
    }

    // ---- O Rei Demônio ----------------------------------------------------------------------------------------

    /** O Rei Hidemaro corre com o trono em cima dele, de ponta-cabeça, como uma tartaruga. */
    private fun Palco.oTronoNasCostas() {
        val rei = ator(HIDEMARO) ?: return
        val trono = Salas.trono(Salas.Cores.VALCOROA)
        efeito(CamadaDoPalco.MEIO, 600f, 0.3f) { p, t ->
            if (!rei.visivel) return@efeito
            val anda = if (rei.andando) sin(t * 24f) else 0f
            val lado = if (rei.direcao == Direcao.ESQUERDA) 1f else -1f
            Cinema.girado(p, trono, rei.x + 2f * lado, rei.y - rei.noAr() - 19f - abs(anda) * 2f, lado * (2.5f + anda * 0.07f), 0.66f)
        }
    }

    /** O que pegou fogo na praça: os bancos, os caixotes, os estandartes caídos. O fogo cerca a cena e deixa o meio livre. */
    private fun Palco.aPracaEmChamas() {
        val focos = listOf(
            Triple(1f, -3.8f, 17f), Triple(1.7f, -3.8f, 23f), Triple(2.4f, -3.7f, 16f), Triple(3.9f, -2.7f, 20f), Triple(4.8f, -2.2f, 27f),
            Triple(5.5f, -1.4f, 18f), Triple(-5.4f, -1.3f, 20f), Triple(-6.1f, -0.6f, 27f), Triple(-1f, -4.8f, 22f), Triple(-6f, -4.4f, 25f),
            Triple(6.2f, 1.4f, 24f), Triple(5.4f, 2.2f, 18f), Triple(-5.6f, 1.9f, 25f), Triple(-4.6f, 2.7f, 18f), Triple(1.6f, 3.7f, 21f), Triple(-1.9f, 4.2f, 26f),
        )
        for ((i, f) in focos.withIndex()) {
            val (x, y) = ponto(f.first, f.second)
            efeito(CamadaDoPalco.MEIO, 600f, f.second) { p, _ ->
                p.elipseCheia(x, y, 9, 3, Cor.comAlfa(Cor.rgb(0x180C10), 190))
                for (k in intArrayOf(0, 2, 1)) Fogo.labareda(p, x + (k - 1) * 5, y + k % 2, f.third * (if (k == 1) 1f else 0.66f) * fogo.valor, tempoDoFogo, i * 17 + k * 5)
            }
            luzes += Lume(x, y - 8, Fogo.CORES[2], 24 + f.third.toInt() / 2)
        }
    }

    /** O golpe do Leonel bate num fogo que não estava ali: um escudo de runas escuras, que some. */
    private fun Palco.escudoEscuro() {
        val rei = ator(DIABOLUS) ?: return
        val x = rei.x.roundToInt() + 15
        val y = rei.y.roundToInt() - 22
        efeito(CamadaDoPalco.LUZ, 0.32f) { p, t ->
            val some = 1f - Cinema.fase(t, 0.05f, 0.32f)
            for (k in 0..2) Cinema.anel(p, x, y, 6f + k * 1.5f, 21f + k * 2.5f, 1.4f, Cor.comAlfa(ReiDemonio.FOGO[4 - k], (240 * some).toInt()))
            Cinema.brilho(p, x.toFloat(), y.toFloat(), 22f, ReiDemonio.FOGO[3], 0.7f * some)
        }
    }

    /** A Marca responde ao grito: a luz sobe pelo braço e estala no ar. */
    private fun Palco.aRaivaNaMao() {
        efeito(CamadaDoPalco.LUZ, 1.2f) { p, t ->
            val x = heroi.x.roundToInt() - 5
            val y = heroi.y.roundToInt() - 8
            Cinema.brilho(p, x.toFloat(), y.toFloat(), 26f, Cinema.OURO[3], 0.8f * (1f - Cinema.fase(t, 0.1f, 1f)))
            Cinema.onda(p, t, 0f, 0.5f, x, y, 30f, 0.8f, 3f, Cinema.OURO[4])
            Cinema.faiscas(p, t, x, y, 26, 34f, Cinema.OURO, semente = 71, peso = -30f)
        }
    }

    /** Ele vai embora como veio: o fogo preto o cobre, e um risco sobe para o céu. */
    private fun Palco.oReiSobe() {
        val rei = ator(DIABOLUS) ?: return
        ergue(DIABOLUS, 16f, 0.9f)
        depois(1f) {
            val x = rei.x.roundToInt()
            val y = rei.y.roundToInt()
            rei.visivel = false
            anota("foi")
            tranco(6f, 0.6f)
            vibra(120)
            clarao.por(0.5f)
            clarao.ir(0f, 0.4f)
            efeito(CamadaDoPalco.LUZ, 1f) { p, t ->
                Cinema.coluna(p, x, y - 260, y, 13f * (1f - Cinema.acelera(Cinema.fase(t, 0f, 0.6f))), t, ReiDemonio.FOGO, 0.95f)
                Cinema.faiscas(p, t, x, y - 24, 34, 54f, ReiDemonio.FOGO, semente = 83, peso = -60f)
            }
            ondaEscura(x, y, 0.6f)
        }
    }

    // ---- Os doze selos ----------------------------------------------------------------------------------------

    private val LOMBADAS = listOf(0xA83838, 0x3860A8, 0x388858, 0xB88830, 0x7C489C)

    private val LIVRO: List<Sprite> by lazy {
        LOMBADAS.map { cor ->
            Sprite.de(
                """
                oooooooooo
                olccccccho
                opppppppho
                ocddddddho
                oooooooooo
                """.trimIndent(),
                mapOf('o' to Paleta.CONTORNO, 'c' to Cor.rgb(cor), 'l' to Cor.misturar(Cor.rgb(cor), Paleta.BRANCO, 0.4f), 'd' to Cor.misturar(Cor.rgb(cor), Paleta.PRETO, 0.3f), 'h' to Cor.misturar(Cor.rgb(cor), Paleta.PRETO, 0.15f), 'p' to Cor.rgb(0xF0E4C0)),
            )
        }
    }

    /** A pilha de trezentos anos balança, pensa um pouco e cai do lado do herói. */
    private fun Palco.aPilhaCai() {
        val (x0, y0) = ponto(1.05f, -0.1f)
        val cai = 0.5f
        efeito(CamadaDoPalco.MEIO, 600f, 0.1f) { p, t ->
            for (i in 0 until 9) {
                val alto = 3f + i * 4f
                val livro = LIVRO[(i * 3) % LIVRO.size]
                val u = t - cai - (8 - i) * 0.02f
                val balanca = sin(t * 13f) * i * 0.35f * Cinema.fase(t, 0f, cai)
                if (u <= 0f) {
                    p.sprite(livro, (x0 + balanca).roundToInt() - 5, (y0 - alto).roundToInt() - 2)
                    continue
                }
                // Cada livro cai para um lado, bate no chão e dá mais um pulinho.
                val rumo = (Cinema.sorte(i, 221) - 0.5f) * 58f - 6f
                val perto = (i * 5 % 9 - 4) * 1.9f
                val torto = (Cinema.sorte(i, 223) - 0.5f) * 1.5f
                val chao = alto - 2f - (Cinema.sorte(i, 222) * 4f)
                val queda = kotlin.math.sqrt(2f * chao.coerceAtLeast(1f) / 260f)
                val quique = 0.22f
                val k = (u / (queda + quique)).coerceAtMost(1f)
                val y = if (u < queda) y0 - alto + 130f * u * u else y0 - alto + chao - if (u < queda + quique) 5f * sin((u - queda) / quique * PI.toFloat()) else 0f
                val giro = torto + (1f - k) * (3 + i % 3) * PI.toFloat() * if (i % 2 == 0) 1f else -1f
                Cinema.girado(p, livro, x0 + rumo * Cinema.suave(k), y + perto * k, giro, 1f)
            }
            if (t > cai + 0.2f) poeiraDoBaque(p, x0, y0, t - cai - 0.2f)
        }
        depois(cai + 0.25f) {
            tranco(3f, 0.3f)
            vibra(30)
            pula(HEROI, 1, 6f)
        }
    }

    /** O instante, contado da profecia, em que a coroa bate no chão. */
    private const val COROA_NO_CHAO = 2.3f

    private val COROA: Sprite by lazy {
        Sprite.de(
            """
            ......o......
            .o...oho...o.
            oho..oho..oho
            .odo.omo.odo.
            .omdomhmodmo.
            .ommmmmmmmmo.
            .odrdmrmdrdo.
            .ommmmmmmmmo.
            ..ooooooooo..
            """.trimIndent(),
            mapOf('o' to Cor.rgb(0x180810), 'h' to Cor.rgb(0xF0D080), 'm' to Cor.rgb(0xB08838), 'd' to Cor.rgb(0x705020), 'r' to Cor.rgb(0xE03848)),
        )
    }

    /**
     * O que o frei desenha no ar: a coroa em cima, os quatro Arquidemônios que a seguram e, embaixo de cada um, os dois
     * Altos Demônios dele. Quando a profecia manda, os selos quebram de baixo para cima, e a coroa cai.
     */
    private fun Palco.osDozeSelos() {
        val (cx, cy) = ponto(0f, 0f)
        val topo = cy - 66
        val grandes = List(4) { cx - 48 + it * 32 to cy - 48 }
        val pequenos = List(8) { cx - 56 + (it / 2) * 32 + (it % 2) * 16 to cy - 31 }
        val brasa = ReiDemonio.FOGO
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            val apaga = desde("apaga")
            val some = if (apaga < 0f) 1f else 1f - Cinema.fase(apaga, 0f, 0.6f)
            if (some <= 0f) return@efeito
            val q = desde("quebram")
            fun tinta(cor: Int, k: Float) = Cor.comAlfa(cor, (255 * k * some).toInt())
            fun quebraPequeno(j: Int) = 0.5f + j * 0.08f
            fun quebraGrande(i: Int) = 1.2f + i * 0.12f
            val vemCoroa = Cinema.suave(Cinema.fase(t, 0.2f, 0.6f))
            // Os fios que ligam tudo, enquanto as duas pontas existem.
            for ((i, g) in grandes.withIndex()) {
                val k = Cinema.fase(t, 0.6f + i * 0.2f, 0.9f + i * 0.2f)
                if (k <= 0f || q > quebraGrande(i)) continue
                p.linha(cx, topo + 5, (cx + (g.first - cx) * k).roundToInt(), (topo + 5 + (g.second - topo - 10) * k).roundToInt(), tinta(brasa[2], 0.8f))
            }
            for ((j, s) in pequenos.withIndex()) {
                val g = grandes[j / 2]
                val k = Cinema.fase(t, 1.6f + j * 0.1f, 1.8f + j * 0.1f)
                if (k <= 0f || q > quebraPequeno(j)) continue
                p.linha(g.first, g.second + 5, (g.first + (s.first - g.first) * k).roundToInt(), (g.second + 5 + (s.second - g.second - 8) * k).roundToInt(), tinta(brasa[2], 0.7f))
            }
            fun selo(x: Int, y: Int, raio: Float, nasce: Float, quebra: Float, semente: Int) {
                if (nasce <= 0f) return
                if (q > quebra) {
                    Cinema.faiscas(p, q - quebra, x, y, if (raio > 4f) 18 else 10, if (raio > 4f) 20f else 12f, brasa, semente = semente)
                    return
                }
                val pulso = 0.75f + 0.25f * sin(t * 4f + semente)
                Cinema.brilho(p, x + 0.5f, y + 0.5f, raio * 2.2f, brasa[3], 0.6f * nasce * pulso * some)
                p.circuloCheio(x, y, (raio * nasce).toInt(), tinta(brasa[0], nasce))
                Cinema.anel(p, x, y, raio * nasce, raio * nasce, 1.2f, tinta(brasa[3], nasce))
                val b = (raio * 0.5f).toInt()
                p.linhaV(x, y - b, 2 * b + 1, tinta(brasa[4], nasce * pulso))
                p.linhaH(x - b, y, 2 * b + 1, tinta(brasa[4], nasce * pulso))
            }
            for ((i, g) in grandes.withIndex()) selo(g.first, g.second, 6f, Cinema.suave(Cinema.fase(t, 0.8f + i * 0.2f, 1.1f + i * 0.2f)), quebraGrande(i), 100 + i)
            for ((j, s) in pequenos.withIndex()) selo(s.first, s.second, 4f, Cinema.suave(Cinema.fase(t, 1.75f + j * 0.1f, 1.95f + j * 0.1f)), quebraPequeno(j), 110 + j)
            // A coroa treme quando perde o chão, cai rodando e quica na frente do herói.
            val caiEm = COROA_NO_CHAO - 0.45f
            val chaoX = cx - 22f
            val chaoY = cy - 17f
            if (q < caiEm) {
                val treme = if (q > 1.2f) sin(t * 50f) * 1.2f else 0f
                Cinema.brilho(p, cx + 0.5f, topo + 0.5f, 15f * vemCoroa, brasa[3], 0.5f * some)
                if (vemCoroa > 0f) desenharCoroa(p, cx + treme, topo + (1f - vemCoroa) * -14f, 0f, vemCoroa * some)
            } else {
                val u = q - caiEm
                val k = Cinema.fase(u, 0f, 0.45f)
                val quica = if (u > 0.45f) maxOf(0f, sin(Cinema.fase(u, 0.45f, 0.75f) * PI.toFloat())) * 7f else 0f
                desenharCoroa(p, cx + (chaoX - cx) * k, topo + (chaoY - topo) * k * k - quica, if (u < 0.75f) -Cinema.fase(u, 0f, 0.75f) * Cinema.VOLTA else 0f, some)
                if (u > 0.45f) Cinema.faiscas(p, u - 0.45f, chaoX.toInt(), chaoY.toInt(), 16, 24f, brasa, semente = 131)
            }
        }
    }

    private fun desenharCoroa(p: Pincel, x: Float, y: Float, giro: Float, forca: Float) =
        Cinema.girado(p, COROA, x, y, giro, 1f) { Cor.comAlfa(it, (255 * forca).toInt()) }

    // ---- A carta ----------------------------------------------------------------------------------------------

    private val CORES_DO_POMBO = mapOf('o' to Cor.rgb(0x38344C), 'b' to Cor.rgb(0xF4F0F4), 'c' to Cor.rgb(0xC4C0D4), 'a' to Cor.rgb(0x9C98B4), 'r' to Cor.rgb(0xE88848), 'e' to Cor.rgb(0x201C2C))

    private val POMBO: List<Sprite> by lazy {
        listOf(
            """
            ......oo......
            .....oaao.....
            .....oacao....
            ......oaco..oo
            oo.....oacoobo
            ocboooobbbbbeb
            .ocbbbbbbbbbbr
            ..ooccbbbbbbo.
            ....oocccooo..
            ......rr......
            """,
            """
            ..............
            ..............
            ............oo
            ............bo
            oo.......oobbo
            ocboooobbbbbeb
            .ocbbacbbbbbbr
            ..oocaaccbbbo.
            ...oaacoooo...
            ..oaaco.rr....
            """,
        ).map { Sprite.de(it.trimIndent(), CORES_DO_POMBO) }
    }

    private val CARTA: Sprite by lazy {
        Sprite.de(
            """
            oooooooooo
            obbbbbbbbo
            occbbbbcco
            obbcrrcbbo
            obbbrrbbbo
            obbbbbbbbo
            oooooooooo
            """.trimIndent(),
            mapOf('o' to Cor.rgb(0x584030), 'b' to Cor.rgb(0xF8ECD0), 'c' to Cor.rgb(0xC8B088), 'r' to Cor.rgb(0xC83848)),
        )
    }

    /** O pombo vem do lado de Vila Aurora, larga a carta em cima do herói e vai pousar em outro canto. */
    private fun Palco.aCartaChega() {
        val (hx, hy) = ponto(0f, 0f)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            val quadro = POMBO[(t * 9f).toInt() % 2]
            val solta = 1.9f
            val x: Float
            val y: Float
            if (t < solta + 0.3f) {
                val k = Cinema.suave(Cinema.fase(t, 0f, solta))
                x = hx - 96f * (1f - k)
                y = hy - 46f - 50f * (1f - k) * (1f - k) + sin(t * 8f) * 1.5f
            } else {
                val u = t - solta - 0.3f
                x = hx + 130f * u * (0.3f + u * 0.7f)
                y = hy - 46f - 46f * u
            }
            if (t < solta + 2.6f) p.sprite(quadro, x.roundToInt() - 7, y.roundToInt() - 5)
            // A carta: na pata, depois no ar, balançando, depois na mão.
            val u = Cinema.fase(t, solta, solta + 1.1f)
            val cx = if (t < solta) x else hx + sin(u * 10f) * 8f * (1f - u)
            val cy = if (t < solta) y + 8f else hy - 38f + 30f * u
            Cinema.girado(p, CARTA, cx, cy, if (u in 0.01f..0.99f) sin(u * 10f + 1f) * 0.5f else 0f, 1f)
            if (t > solta + 1.1f) Cinema.brilho(p, hx + 0.5f, hy - 8f, 13f, Cor.rgb(0xFFD8A0), 0.28f + 0.1f * sin(t * 2f))
        }
        luzes += Lume(hx, hy - 10, Cor.rgb(0xFFC888), 26)
    }
}
