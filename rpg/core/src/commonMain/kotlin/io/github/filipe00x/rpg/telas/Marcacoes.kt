package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.FigurasDosChefes
import io.github.filipe00x.rpg.arte.Figurino
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.reduzido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Personagem.AKARI
import io.github.filipe00x.rpg.historia.Personagem.AYAME
import io.github.filipe00x.rpg.historia.Personagem.FAGULHO
import io.github.filipe00x.rpg.historia.Personagem.HEROI
import io.github.filipe00x.rpg.historia.Personagem.HISA
import io.github.filipe00x.rpg.historia.Personagem.INABA
import io.github.filipe00x.rpg.historia.Personagem.KODA
import io.github.filipe00x.rpg.historia.Personagem.MIO
import io.github.filipe00x.rpg.historia.Personagem.PIARO
import io.github.filipe00x.rpg.historia.Personagem.RIKU
import io.github.filipe00x.rpg.historia.Personagem.TETSU
import io.github.filipe00x.rpg.historia.Personagem.VO_UME
import io.github.filipe00x.rpg.historia.Personagem.YUTO
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.mundo.Lume
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A marcação de cada conversa da história, pelo id do passo: onde cada um fica, quem chega correndo, quem vai embora, o
 * que passa ao fundo. As falas são as da cena (os índices começam em zero); aqui está só o que elas fazem.
 */
internal object Marcacoes {
    fun de(passo: String): Marcacao = todas[passo] ?: Marcacao.LIVRE

    val todas: Map<String, Marcacao> by lazy { PROLOGO + BOSQUE }

    // ---- O prólogo ------------------------------------------------------------------------------------------
    //
    // No relógio, a caixa de texto cobre tudo do pé do herói para baixo, a etiqueta do nome cobre o canto esquerdo
    // dela, e o retrato, o meio do alto. Por isso quem fica à esquerda fica meio tile mais acima, e ninguém fica
    // atrás do herói.

    private val PROLOGO: Map<String, Marcacao> by lazy {
        mapOf(
            "acorda" to marcacao {
                VO_UME em (2f to 0f)
                YUTO em (-2f to -0.5f)
                comeco {
                    espera(YUTO)
                    // A Rainha já fugiu de novo.
                    depois(0.7f) { passa(GALINHA, -6f, 0.5f, 6.5f, 0.5f, 5.5f) }
                }
                fala(0) { balao(HEROI, Balao.PENSA) }
                fala(1) { balao(HEROI, Balao.DUVIDA) }
                fala(2) {
                    entra(YUTO, -7f, -0.5f, 8f)
                    passa(GALINHA, -5f, -0.8f, 6.5f, -0.8f, 7f)
                    depois(1f) { balao(YUTO, Balao.GOTA) }
                }
                fala(3) { balao(VO_UME, Balao.NOTA) }
                fala(4) { olha(VO_UME, Direcao.CIMA) }
                fala(5) { pula(YUTO, 5, 6f) }
                fala(6) { balao(VO_UME, Balao.CORACAO) }
            },
            "treino" to marcacao {
                PIARO em (-2f to -0.5f)
                comeco {
                    figurante(BONECO, 3.4f, -0.1f)
                    olha(PIARO, Direcao.ESQUERDA)
                }
                fala(0) { depois(0.6f) { balao(HEROI, Balao.GOTA) } }
                fala(2) {
                    olha(HEROI, Direcao.DIREITA)
                    depois(0.5f) { balao(HEROI, Balao.PENSA) }
                }
            },
            "treino.depois" to marcacao {
                PIARO em (-2f to -0.5f)
                YUTO em (2.4f to -0.1f)
                comeco {
                    espera(YUTO)
                    figurante(BONECO, 3.8f, -0.4f)
                }
                fala(3) { depois(1.4f) { balao(HEROI, Balao.NOTA) } }
                fala(4) {
                    entra(YUTO, 7f, -0.1f, 8f)
                    depois(0.7f) { pula(YUTO, 6, 6f) }
                }
                fala(5) { depois(1.2f) { balao(YUTO, Balao.GOTA) } }
                fala(6) {
                    oBauCai()
                    depois(0.7f) { balao(YUTO, Balao.SUSTO) }
                }
                fala(7) { olha(HEROI, Direcao.ESQUERDA) }
                fala(8) { balao(PIARO, Balao.PENSA) }
            },
            "classe.depois" to marcacao {
                PIARO em (-2f to -0.5f)
                YUTO em (2.4f to -0.1f)
                comeco {
                    figurante(BONECO, 3.8f, -0.4f)
                    figurante(Palco.de(Construcoes.BAU_ABERTO), 1.05f, 0.05f)
                }
                fala(9) { depois(0.4f) { pula(YUTO, 5, 6f) } }
            },
            "javali" to marcacao {
                INABA em (2f to 0f)
                comeco {
                    espera(INABA)
                    depois(0.8f) { passa(JAVALI, 7f, -1.5f, -7f, -1.5f, 7f) }
                }
                fala(0) {
                    entra(INABA, -6.5f, -1.4f, 7.5f)
                    // O javali vem atrás dele, passa reto e volta para o trigo.
                    depois(0.35f) {
                        val j = passa(JAVALI, -8f, -1.6f, 7.5f, -1.6f, 7f, some = false)
                        depois(2.6f) { j.irPara(ponto(-3f, -1.6f).first.toFloat(), j.y, 5f) }
                        depois(5.4f) { j.pular(40, 2f) }
                    }
                    depois(1.4f) { pula(INABA, 5, 6f) }
                }
            },
            "javali.depois" to marcacao {
                INABA em (2f to 0f)
                comeco {
                    // Ao fundo, um espantalho que não anda. Na frente dos outros.
                    val e = figurante(ESPANTALHO, -3.2f, -1.3f)
                    depois(3.2f) { e.irPara(ponto(-2.6f, -1.3f).first.toFloat(), e.y, 1.2f) }
                }
                fala(2) { olha(HEROI, Direcao.DIREITA) }
                fala(3) { depois(0.8f) { balao(HEROI, Balao.PENSA) } }
            },
            "festa" to marcacao {
                AYAME em (2f to 0f)
                VO_UME em (-2f to -0.4f)
                AKARI em (3.4f to -0.1f)
                TETSU em (-3.4f to -0.5f)
                comeco {
                    espera(TETSU)
                    espera(AKARI)
                    bandeirinhas()
                    danca(figurante(gente(INABA), -0.2f, -2.5f), figurante(gente(YUTO), 1f, -2.5f))
                    // Quem veio de longe para a festa: só cabe no celular.
                    danca(figurante(gente(HISA), -5f, -0.3f), figurante(gente(KODA), 5f, 0f))
                }
                fala(1) {
                    balao(AYAME, Balao.CORACAO)
                    fogosDeArtificio()
                    depois(0.5f) { todosPulam(4) }
                }
                fala(2) { olha(VO_UME, Direcao.CIMA) }
                fala(3) {
                    entra(AKARI, 7f, -0.1f, 5f)
                    entra(TETSU, -7f, -0.5f, 6f)
                    depois(0.7f) { balao(TETSU, Balao.GOTA) }
                    depois(1.6f) { balao(AKARI, Balao.DUVIDA) }
                }
                fala(4) {
                    vai(TETSU, -8f, -0.5f, 7f, some = true)
                    balao(AKARI, Balao.NOTA)
                }
                fala(5) { olha(AKARI, Direcao.DIREITA) }
            },
            "morro" to marcacao {
                PIARO em (2f to 0f)
                YUTO em (-2f to -0.4f)
                comeco {
                    espera(YUTO)
                    olha(PIARO, Direcao.DIREITA)
                }
                fala(2) { olha(PIARO, Direcao.DIREITA) }
                fala(4) {
                    olha(PIARO, Direcao.CIMA)
                    depois(1.2f) { olha(HEROI, Direcao.CIMA) }
                }
                fala(6) { olha(PIARO, Direcao.DIREITA) }
                fala(7) {
                    entra(YUTO, -2f, 3f, 7f)
                    depois(0.5f) { pula(YUTO, 4, 6f) }
                    // A câmera desce do morro até o trigal grande. O sol se põe, e o trigo se enche de olhos dourados.
                    semRetrato(soNoRelogio = true)
                    vagalumesDourados(-4f, 16.5f, 84f, 90)
                    depois(0.8f) {
                        foco(-4f, 17f, 2.4f)
                        noite.ir(1f, 1.8f)
                    }
                }
                fala(8) {
                    foco(0f, 0f, 5f)
                    noite.ir(0.55f, 0.8f)
                    vagalumesDourados(0f, 0f, 90f, 20)
                    depois(0.5f) { balao(PIARO, Balao.SUSTO) }
                    depois(1.9f) { vai(YUTO, -2f, 4f, 7f, some = true) }
                }
            },
            "ataque" to marcacao {
                INABA em (-2f to -0.4f)
                VO_UME em (2f to 0f)
                FAGULHO em (3.1f to -1.3f)
                PIARO em (1.7f to 0f)
                comeco {
                    espera(INABA)
                    espera(VO_UME)
                    espera(FAGULHO)
                    espera(PIARO)
                    vibra(60)
                    // Começa na praça, com as casas em chamas, e corre até o herói, na ponte.
                    corta(-10f, -6.5f)
                    passa(DIABRETE, -14f, -8f, -4f, -9f, 3f, voa = true)
                    passa(DIABRETE, -7f, -5f, -13f, -6f, 2.4f, voa = true)
                    depois(1.15f) { foco(0f, 0f, 2.6f) }
                }
                fala(0) {
                    foco(0f, 0f, 6f)
                    entra(INABA, 7f, -0.4f, 7.5f)
                    depois(1.1f) { pula(INABA, 6, 7f) }
                    // O espantalho vem atrás dele. Andando.
                    depois(0.5f) { passa(ESPANTALHO, 7f, -0.2f, 3.3f, -0.2f, 2.2f, some = false).also { e -> depois(3f) { e.pular(60, 3f) } } }
                }
                fala(1) {
                    entra(VO_UME, -7f, 0f, 8f)
                    // O bicho feio leva a vassourada e voa longe.
                    val d = figurante(DIABRETE, 3.4f, -0.6f, voa = true)
                    depois(1.35f) {
                        tranco(4f, 0.3f)
                        vibra(40)
                        pula(VO_UME, 2, 6f)
                        pancada(3.2f, -0.9f)
                        val (x, y) = ponto(9f, -5f)
                        d.irPara(x.toFloat(), y.toFloat(), 14f, some = true)
                    }
                }
                fala(2) {
                    ator(FAGULHO)?.visivel = true
                    explosaoDeBrasa(3.1f, -1.3f)
                    tranco(4f, 0.5f)
                    vibra(50)
                    foco(0.9f, -0.5f, 4f)
                    passa(DIABRETE, 8f, -2.4f, -8f, -1.2f, 6f, voa = true)
                    vai(VO_UME, 1.6f, 0f, 3f)
                    depois(0.6f) { balao(VO_UME, Balao.SUSTO) }
                }
                fala(3) {
                    foco(0.4f, 0f, 5f)
                    vai(VO_UME, -8f, 0f, 7f, some = true)
                    vai(INABA, -8f, -0.4f, 7f, some = true)
                    entra(PIARO, -7f, 0f, 9f)
                    depois(0.95f) {
                        olha(PIARO, Direcao.DIREITA)
                        pula(PIARO, 1, 5f)
                        tranco(2f, 0.2f)
                    }
                }
            },
            "ataque.depois" to marcacao {
                PIARO em (-2f to -0.4f)
                YUTO em (3.2f to -0.6f)
                comeco {
                    espera(YUTO)
                    cai(PIARO)
                }
                fala(4) {
                    balao(PIARO, Balao.GOTA)
                    tranco(2f, 0.3f)
                }
                fala(5) {
                    ator(YUTO)?.visivel = true
                    cercaDeFogo(3.2f, -0.6f)
                    foco(1.4f, -0.2f, 4f)
                    pula(YUTO, 8, 5f)
                }
                fala(6) {
                    foco(0.6f, 0f, 4f)
                    pula(HEROI, 2, 5f)
                    depois(0.9f) { vai(HEROI, 1.6f, -0.2f, 3f) }
                }
            },
            "bencao" to bencao(),
            "manha" to marcacao {
                AYAME em (2f to 0f)
                PIARO em (-2f to -0.4f)
                comeco {
                    oQueSobrou()
                    espera(AYAME)
                    espera(PIARO)
                }
                fala(0) { balao(HEROI, Balao.PENSA) }
                fala(1) {
                    entra(AYAME, 6f, 0f, 6f)
                    marcaNaMao(40f)
                    depois(0.8f) {
                        pula(AYAME, 3, 5f)
                        balao(AYAME, Balao.SUSTO)
                    }
                }
                fala(2) { entra(PIARO, -6f, -0.4f, 4f) }
                fala(4) { pula(HEROI, 2, 5f) }
                fala(5) { depois(0.5f) { balao(HEROI, Balao.GOTA) } }
            },
            "toca" to marcacao {
                FAGULHO em (2f to 0f)
                comeco {
                    cai(FAGULHO)
                    ergue(FAGULHO, 0f, 0f)
                    olha(FAGULHO, Direcao.ESQUERDA)
                    fogoFraco(FAGULHO)
                }
                fala(1) { balao(FAGULHO, Balao.NOTA) }
                fala(2) { pula(HEROI, 1, 4f) }
                fala(3) { vultoSemRosto(-2.7f, -0.9f) }
                fala(4) { depois(1.2f) { balao(HEROI, Balao.DUVIDA) } }
                fala(5) {
                    desfaz(FAGULHO, 4f)
                    tranco(1.5f, 0.8f)
                }
            },
            "partida" to marcacao {
                AYAME em (-2.1f to -0.5f)
                VO_UME em (-3.4f to -0.3f)
                YUTO em (-1.05f to 0f)
                AKARI em (2f to 0f)
                PIARO em (3.3f to -0.2f)
                fala(1) {
                    balao(AKARI, Balao.SUSTO)
                    pula(AKARI, 3, 5f)
                }
                fala(2) { marcaNaMao(60f) }
                fala(3) { balao(PIARO, Balao.PENSA) }
                fala(4) { balao(HEROI, Balao.DUVIDA) }
                fala(5) { olha(PIARO, Direcao.DIREITA) }
                fala(6) {
                    muda(AYAME, -3.4f, -0.4f)
                    vai(AYAME, -3.4f, -0.4f, 2.5f)
                    vai(VO_UME, -2.1f, -0.4f, 2.5f)
                    depois(0.8f) { balao(VO_UME, Balao.CORACAO) }
                }
                fala(7) {
                    tranco(3f, 0.4f)
                    vibra(40)
                }
                fala(8) { pula(YUTO, 6, 6f) }
                fala(9) { balao(PIARO, Balao.PENSA) }
            },
        )
    }

    /** A bênção: o fogo que para no ar, o facho que se abre, a Marca que acende e o Fagulho levado pela luz. */
    private fun bencao() = marcacao {
        YUTO em (-2f to -0.5f)
        FAGULHO em (2.7f to -0.6f)
        comeco {
            espera(FAGULHO)
            cai(YUTO)
            figurante(DIABRETE, -3f, -1.9f, voa = true)
            figurante(DIABRETE, 2.6f, -1.9f, voa = true)
            figurante(DIABRETE, 4.4f, -0.4f, voa = true)
            olha(HEROI, Direcao.ESQUERDA)
        }
        fala(0) {
            // Um estalo, e o mundo para.
            depois(0.35f) {
                clarao.por(0.55f)
                clarao.ir(0f, 0.35f)
                parado.ir(1f, 0.3f)
                vibra(30)
            }
            depois(1f) { olha(HEROI, Direcao.DIREITA) }
            depois(1.7f) { olha(HEROI, Direcao.CIMA) }
        }
        fala(1) {
            // Primeiro só a voz, e a luz que desce.
            semRetrato()
            parado.por(1f)
            feixe.ir(1f, 1.4f)
            olha(HEROI, Direcao.CIMA)
            vibra(60)
        }
        fala(2) { olha(HEROI, Direcao.ESQUERDA) }
        fala(Palco.DESVIO) {
            // O silêncio dela dói.
            zanga.ir(1f, 0.1f)
            tranco(3f, 0.6f)
            vibra(80)
            balao(HEROI, Balao.SUSTO)
            depois(1.2f) { zanga.ir(0f, 0.9f) }
        }
        fala(3) {
            semRetrato(soNoRelogio = true)
            zanga.por(0f)
            feixe.por(1f)
            parado.por(1f)
            olha(HEROI, Direcao.BAIXO)
            vibra(160)
            tranco(5f, 0.9f)
            clarao.por(1f)
            clarao.ir(0f, 0.7f)
            ergue(HEROI, 14f, 1.6f)
            aBencaoDesce()
        }
        fala(4) {
            parado.ir(0f, 0.4f)
            feixe.ir(0.35f, 0.6f)
            ergue(HEROI, 0f, 0.5f)
            marcaNaMao(60f)
            ator(FAGULHO)?.visivel = true
            explosaoDeBrasa(2.7f, -0.6f)
            pula(FAGULHO, 3, 5f)
        }
        fala(5) {
            parado.por(0f)
            ergue(HEROI, 0f, 0.1f)
            olha(HEROI, Direcao.DIREITA)
            oFagulhoVoa()
            fogo.ir(0.35f, 2.5f)
        }
        fala(6) {
            feixe.ir(0f, 0.8f)
            fogo.ir(0f, 1.6f)
            ator(FAGULHO)?.visivel = false
            cai(YUTO, false)
            pula(YUTO, 7, 7f)
            depois(0.8f) { balao(YUTO, Balao.CORACAO) }
        }
        fala(7) {
            fogo.ir(0f, 0.6f)
            feixe.ir(0f, 0.3f)
            foco(5f, -16.6f, 2.2f)
            vagalumesDourados(5f, -16f, 110f, 26)
            oCavaleiroSeCurva(5f, -17f)
        }
    }

    // ---- O bosque -------------------------------------------------------------------------------------------

    private val BOSQUE: Map<String, Marcacao> by lazy {
        mapOf(
            "sussurros" to marcacao {
                AKARI em (2f to 0f)
                comeco { oCarvalhoFala() }
                fala(0) { depois(0.8f) { olha(AKARI, Direcao.CIMA) } }
                fala(1) { aJuraDosSeis() }
                fala(2) {
                    balao(AKARI, Balao.SUSTO)
                    fiapoDeVoz(3.4f, -2f)
                }
                fala(3) {
                    // No relógio, o retrato cobriria o rosto do próprio carvalho.
                    semRetrato(soNoRelogio = true)
                    memoria.ir(0f, 0.8f)
                    tranco(2f, 1.2f)
                    vibra(60)
                    folhasCaindo(40f)
                    foco(0f, -0.5f, 1.6f)
                    olha(HEROI, Direcao.CIMA)
                    olha(AKARI, Direcao.CIMA)
                }
                fala(4) {
                    semRetrato(soNoRelogio = true)
                    olha(HEROI, Direcao.CIMA)
                    olha(AKARI, Direcao.CIMA)
                }
                fala(5) { foco(0f, 0f, 2.5f) }
                fala(6) {
                    semRetrato(soNoRelogio = true)
                    tranco(1.5f, 1f)
                    foco(0f, -0.5f, 1.6f)
                    depois(1.6f) { balao(AKARI, Balao.PENSA) }
                }
            },
            "tecela" to marcacao {
                AKARI em (2f to 0f)
                comeco {
                    val riku = figurante(gente(RIKU), -2f, -0.5f)
                    val mio = figurante(gente(MIO), -3.2f, -0.8f)
                    depois(0.8f) { riku.pular(3, 5f) }
                    depois(1.1f) { mio.pular(3, 5f) }
                }
                fala(0) {
                    balao(AKARI, Balao.CORACAO)
                    vagalumesDourados(0f, -0.6f, 80f, 16)
                }
                fala(1) { balao(HEROI, Balao.PENSA) }
                fala(2) { olha(AKARI, Direcao.BAIXO) }
            },
            "fogueira.akari" to marcacao {
                AKARI em (1.25f to 0f)
                comeco { cai(AKARI) }
                fala(2) {
                    balao(AKARI, Balao.CORACAO)
                    depois(1.6f) { doisVagalumes(3.4f, -2.2f) }
                }
            },
        )
    }

    // ---- Os figurantes --------------------------------------------------------------------------------------

    private val JAVALI: Desenho = Palco.de(Personagens.JAVALI)
    private val ESPANTALHO: Desenho = Palco.de(Personagens.ESPANTALHO)
    private val DIABRETE: Desenho = Palco.de(Personagens.DIABRETE_NA_LUTA)
    private val BONECO: Desenho = Palco.de(Personagens.BONECO)

    private val GALINHA: Desenho = { p, x, y, direcao, quadro, tinta ->
        val s = if (quadro % 2 == 0) VidaDoMapa.GALINHA else VidaDoMapa.GALINHA_CORRENDO
        p.sprite(s, x - s.largura / 2, y - s.altura + 1 - quadro % 2, espelhar = direcao == Direcao.ESQUERDA, tinta = tinta)
    }

    private fun gente(quem: Personagem): Desenho = Palco.de(Elenco.de(quem)!!, null)

    /** Quem dança pula sem parar, um depois do outro. */
    private fun Palco.danca(vararg quem: EmCena) {
        for ((i, e) in quem.withIndex()) {
            e.pular(2, 5f)
            e.olharPara(if ((t.toInt() + i) % 2 == 0) e.x + 20f else e.x - 20f, e.y)
        }
        depois(0.9f) { danca(*quem) }
    }

    // ---- Os efeitos -----------------------------------------------------------------------------------------

    private val OURO = intArrayOf(Cor.rgb(0x5C3C10), Cor.rgb(0xB88830), Cor.rgb(0xF0C050), Cor.rgb(0xFFE48C), Cor.rgb(0xFFFBE0))

    /** O baú das armas chega ao chão com o peso delas. */
    private fun Palco.oBauCai() {
        val (x, y) = ponto(1.05f, 0.05f)
        efeito(CamadaDoPalco.MEIO, 600f, 0.1f) { p, t ->
            val s = Construcoes.BAU
            val cai = (1f - Cinema.acelera(Cinema.fase(t, 0f, 0.28f))) * 70f
            val amassa = if (t in 0.28f..0.36f) 1 else 0
            p.sprite(s, x - s.largura / 2, y - s.altura + 2 - cai.roundToInt() + amassa)
            if (t > 0.28f) poeiraDoBaque(p, x, y, t - 0.28f)
        }
        depois(0.28f) {
            tranco(4f, 0.4f)
            vibra(40)
        }
    }

    /** A estrela de uma pancada seca. */
    private fun Palco.pancada(dc: Float, dl: Float) {
        val (x, y) = ponto(dc, dl)
        efeito(CamadaDoPalco.LUZ, 0.5f) { p, t ->
            val k = Cinema.fase(t, 0f, 0.3f)
            for (i in 0 until 8) {
                val a = i * Cinema.VOLTA / 8f + 0.3f
                val r0 = 4f + 12f * k
                val r1 = 4f + 20f * Cinema.suave(k)
                p.linha((x + cos(a) * r0).roundToInt(), (y + sin(a) * r0).roundToInt(), (x + cos(a) * r1).roundToInt(), (y + sin(a) * r1).roundToInt(), if (i % 2 == 0) Paleta.BRANCO else OURO[3])
            }
            if (t < 0.12f) p.circuloCheio(x, y, 6, Paleta.BRANCO)
            Cinema.faiscas(p, t, x, y, 14, 26f, OURO, semente = 31)
        }
    }

    /** Os fogos da festa: sobem riscando, param um instante e se abrem em cores. */
    private fun Palco.fogosDeArtificio() {
        val rampas = listOf(
            intArrayOf(Cor.rgb(0x681020), Cor.rgb(0xE83848), Cor.rgb(0xFFB0A0)),
            intArrayOf(Cor.rgb(0x5C3C10), Cor.rgb(0xF0C050), Cor.rgb(0xFFF8D0)),
            intArrayOf(Cor.rgb(0x103C68), Cor.rgb(0x48A8F0), Cor.rgb(0xD8F8FF)),
            intArrayOf(Cor.rgb(0x1C5020), Cor.rgb(0x68D860), Cor.rgb(0xE8FFD0)),
            intArrayOf(Cor.rgb(0x501C68), Cor.rgb(0xC078F0), Cor.rgb(0xF8E0FF)),
        )
        val (cx, cy) = ponto(0f, 0f)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            for (i in 0 until 5) {
                val ciclo = 2.6f + 0.35f * i
                val u = t - i * 0.42f
                if (u < 0f) continue
                val volta = (u / ciclo).toInt()
                val f = u - volta * ciclo
                val s = i * 7 + volta * 13
                val x = cx + ((Cinema.sorte(s, 61) - 0.5f) * 116f).roundToInt()
                val alto = 34f + 26f * Cinema.sorte(s, 62)
                val cores = rampas[(i + volta) % rampas.size]
                if (f < 0.45f) {
                    val k = Cinema.suave(f / 0.45f)
                    val y = cy - (alto * k).roundToInt()
                    for (j in 0 until 7) p.ponto(x + (sin(f * 40f + j) * 0.6f).roundToInt(), y + j, Cor.comAlfa(cores[if (j < 2) 2 else 1], 235 - j * 30))
                    continue
                }
                val e = (f - 0.45f) / 1.25f
                if (e >= 1f) continue
                val y = cy - alto.roundToInt()
                if (e < 0.12f) Cinema.brilho(p, x.toFloat(), y.toFloat(), 20f, cores[2], 0.8f)
                val raio = (17f + 9f * Cinema.sorte(s, 63)) * Cinema.suave(e.coerceAtMost(0.7f) / 0.7f)
                for (j in 0 until 28) {
                    val a = j * Cinema.VOLTA / 14f + if (j >= 14) 0.22f else 0f
                    val r = raio * (if (j >= 14) 0.6f else 1f)
                    val px = (x + cos(a) * r).roundToInt()
                    val py = (y + sin(a) * r * 0.92f + e * e * 13f).roundToInt()
                    val some = 1f - Cinema.fase(e, 0.55f, 1f)
                    if (some < 1f && Cinema.sorte(j + (t * 20f).toInt(), 64) > some) continue
                    p.ponto(px, py, Cor.comAlfa(cores[if (e < 0.45f) 2 else 1], (255 * some).toInt()))
                    p.ponto((x + cos(a) * r * 0.86f).roundToInt(), (y + sin(a) * r * 0.8f + e * e * 11f).roundToInt(), Cor.comAlfa(cores[1], (190 * some).toInt()))
                }
            }
        }
    }

    /** O rosto do carvalho: pisca de vez em quando, e a boca se mexe quando é a vez dela. */
    private fun Palco.oCarvalhoFala() {
        trocas[Marcos.CARVALHA] = {
            Marcos.carvalha(
                bocaAberta = falaAgora(Personagem.CARVALHA) && (t * 4.5f).toInt() % 2 == 0,
                olhosFechados = t % 4.1f > 3.85f || (dono == Personagem.CARVALHA && t % 2.7f > 2.5f),
            )
        }
    }

    /**
     * A voz que o bosque guardou: os seis que saíram para matar o Rei Demônio há quarenta e cinco anos juram, em volta
     * do carvalho, que ninguém volta sozinho. Depois seguem viagem, e o último fica comendo o pão.
     */
    private fun Palco.aJuraDosSeis() {
        // O da lança ninguém nomeia: só quem reparar no jeito dele de andar.
        val lanceiro = Palco.de(
            Figurino(
                Aparencia("", TomDePele.MORENA, CorDoCabelo.PRETO, RoupaInicial.ANDARILHO, Genero.HEROI, Penteado.RABO),
                Equipamento(arma = Empunhada(Arma.LANCA_DE_GUERRA)),
            ), null,
        )
        val seis = listOf(
            gente(Personagem.JULIUS) to 0.6f, lanceiro to -0.6f, gente(Personagem.RURI) to 1.7f,
            gente(Personagem.MAMORU) to -1.8f, gente(Personagem.ZENJI) to 2.9f, gente(Personagem.KOJI) to -3f,
        )
        val (cx, cy) = ponto(0f, -1.15f)
        memoria.ir(1f, 0.7f)
        val vultos = seis.mapIndexed { i, (desenho, dc) ->
            lembranca(desenho, dc, if (i < 2) -1.35f else -1.15f, 0.6f + i * 0.12f).also { it.olharPara(cx.toFloat(), cy.toFloat() + 8f) }
        }
        depois(2f) { for (v in vultos) v.pular(1, 6f) }
        depois(3.6f) {
            for ((i, v) in vultos.withIndex()) depois(i * 0.2f + if (i == 5) 2.4f else 0f) {
                v.irPara(ponto(7f, -1.15f).first.toFloat(), v.y, if (i == 5) 6f else 2.6f, some = true)
                v.lembrar(0f, if (i == 5) 1.6f else 3f)
            }
        }
    }

    /** O cavaleiro sem rosto, só na lembrança de quem fala dele. */
    private fun Palco.vultoSemRosto(dc: Float, dl: Float) {
        val (x, y) = ponto(dc, dl)
        memoria.ir(0.55f, 0.6f)
        depois(3.4f) { memoria.ir(0f, 1.4f) }
        efeito(CamadaDoPalco.LUZ, 5f) { p, t ->
            val forca = Cinema.fase(t, 0.2f, 1.2f) * (1f - Cinema.fase(t, 3.4f, 4.8f))
            cavaleiro(p, x, y, 0f, t, forca)
        }
    }

    private fun poeiraDoBaque(p: Pincel, x: Int, y: Int, t: Float) {
        if (t > 0.6f) return
        val k = Cinema.suave(t / 0.6f)
        for (i in 0 until 14) {
            val lado = if (i % 2 == 0) 1 else -1
            val px = x + lado * (6 + (Cinema.sorte(i, 1) * 16f * k)).roundToInt()
            val py = y - (Cinema.sorte(i, 2) * 6f * k).roundToInt()
            p.circuloCheio(px, py, 1 + (2 * (1f - k)).toInt(), Cor.comAlfa(Cor.rgb(0xD8C8A0), (190 * (1f - k)).toInt()))
        }
    }

    /** Fogo e fagulhas de quem chega do meio das chamas. */
    private fun Palco.explosaoDeBrasa(dc: Float, dl: Float) {
        val (x, y) = ponto(dc, dl)
        efeito(CamadaDoPalco.LUZ, 1.1f) { p, t ->
            Cinema.brilho(p, x.toFloat(), y - 14f, 26f * Cinema.suave(Cinema.fase(t, 0f, 0.2f)), Fogo.CORES[2], 0.9f * (1f - Cinema.fase(t, 0.15f, 0.6f)))
            Cinema.onda(p, t, 0f, 0.5f, x, y - 12, 34f, 0.7f, 3f, Fogo.CORES[3])
            Cinema.faiscas(p, t, x, y - 14, 26, 34f, Fogo.CORES, semente = 3)
        }
    }

    /** O círculo de chamas em volta de quem ficou preso em ([dc], [dl]). */
    private fun Palco.cercaDeFogo(dc: Float, dl: Float) {
        val (x, y) = ponto(dc, dl)
        for (i in 0 until 9) {
            val a = i * Cinema.VOLTA / 9f
            val fx = x + (cos(a) * 15f).roundToInt()
            val fy = y + (sin(a) * 6f).roundToInt()
            // Na frente, o fogo é baixo: o rosto de quem pede socorro fica à vista.
            val alto = if (sin(a) > 0f) 7f else 15f
            efeito(CamadaDoPalco.MEIO, 60f, dl + sin(a) * 6f / 16f + (if (sin(a) > 0f) 0.3f else -0.2f)) { p, t ->
                Fogo.labareda(p, fx, fy, alto * Cinema.suave(Cinema.fase(t, 0f, 0.4f)), t, i * 7)
            }
        }
        luzes += Lume(x, y - 8, Fogo.CORES[2], 30)
    }

    /** A Marca da Aurora na mão do herói, que pisca como uma estrela. */
    private fun Palco.marcaNaMao(segundos: Float) {
        efeito(CamadaDoPalco.LUZ, segundos) { p, t ->
            val k = Cinema.suave(Cinema.fase(t, 0f, 0.5f)) * (1f - Cinema.fase(t, segundos - 0.5f, segundos))
            val x = heroi.x.roundToInt() - 5
            val y = (heroi.y - heroi.altura).roundToInt() - 8
            val pulso = 0.6f + 0.4f * sin(t * 4f)
            Cinema.brilho(p, x.toFloat(), y.toFloat(), 9f * k * (0.8f + 0.2f * pulso), OURO[3], 0.75f * k)
            Cinema.estrela(p, x, y, if (pulso > 0.75f) 3 else 2, OURO[3])
        }
    }

    /** O círculo de runas, as ondas e a coluna de luz do instante em que a bênção desce. */
    private fun Palco.aBencaoDesce() {
        val (x, y) = ponto(0f, 0f)
        efeito(CamadaDoPalco.LUZ, 60f) { p, t ->
            val some = if (parado.valor < 0.9f) parado.valor / 0.9f else 1f
            if (some > 0.05f) Cinema.circulo(p, x, y, 34f, 0.42f, t * 1.4f, Cinema.fase(t, 0.1f, 0.9f) * some, Cor.comAlfa(OURO[4], (240 * some).toInt()), Cor.comAlfa(OURO[2], (190 * some).toInt()), pontas = 6)
            for (k in 0 until 3) Cinema.onda(p, t, 0.15f + k * 0.28f, 0.8f, x, y, 90f, 0.42f, 3f, OURO[4 - k / 2])
            Cinema.coluna(p, x, y - 260, y + 2, 13f * (1f - Cinema.acelera(Cinema.fase(t, 0.35f, 1.5f))), t, OURO, 0.95f)
            Cinema.faiscas(p, t - 0.1f, x, y - 14, 40, 62f, OURO, semente = 9, peso = -20f)
        }
        marcaNaMao(60f)
    }

    /** A luz acerta o Fagulho, que sai rolando para o sudeste, pingando brasa. */
    private fun Palco.oFagulhoVoa() {
        ator(FAGULHO)?.visivel = false
        val (hx, hy) = ponto(0f, 0f)
        val (fx, fy) = ponto(2.7f, -0.6f)
        val figura = Personagens.DIABRETE_NA_LUTA.sprite
        clarao.por(0.7f)
        clarao.ir(0f, 0.4f)
        tranco(6f, 0.6f)
        vibra(120)
        // Onde ele está em cada instante: para no golpe, depois quica pelo trigo até sumir.
        fun onde(t: Float): Triple<Float, Float, Float> {
            val k = maxOf(0f, t - 0.22f)
            val x = fx + 70f * k + 12f * k * k
            val pulo = abs(sin(k * 6.2f)) * 16f / (1f + k * 1.4f)
            return Triple(x, fy + 10f * k - 14f - pulo, k * 15f)
        }
        efeito(CamadaDoPalco.LUZ, 0.45f) { p, t ->
            val f = 1f - Cinema.fase(t, 0.12f, 0.45f)
            val grossura = (5f * f).roundToInt()
            for (d in -grossura..grossura) {
                val cor = if (abs(d) <= grossura / 2) Paleta.BRANCO else OURO[3]
                p.linha(hx + 6, hy - 14 + d, fx, fy - 16 + d, Cor.comAlfa(cor, (235 * f).toInt()))
            }
        }
        efeito(CamadaDoPalco.LUZ, 1.4f) { p, t ->
            Cinema.onda(p, t, 0.05f, 0.5f, fx, fy - 14, 40f, 0.8f, 4f, OURO[4])
            Cinema.faiscas(p, t - 0.05f, fx, fy - 14, 34, 46f, OURO, semente = 21)
        }
        efeito(CamadaDoPalco.MEIO, 4f, 0.6f) { p, t ->
            for (j in 1..14) {
                val antes = t - j * 0.05f
                if (antes < 0.2f) continue
                val (bx, by, _) = onde(antes)
                p.ponto(bx.roundToInt() + (Cinema.sorte(j, 4) * 6f - 3f).roundToInt(), (by + 6f + j * 0.7f).roundToInt(), Fogo.CORES[if (j < 5) 3 else if (j < 10) 2 else 1])
            }
            val (x, y, giro) = onde(t)
            Cinema.girado(p, figura, x, y, giro, 1f) { c -> if (t < 0.22f) Paleta.BRANCO else c }
        }
        depois(0.5f) { balao(YUTO, Balao.SUSTO) }
    }

    /** O fogo do corpo do Fagulho, que pisca como lareira no fim da noite. */
    private fun Palco.fogoFraco(quem: Personagem) {
        val a = ator(quem) ?: return
        val x = a.x.roundToInt()
        val y = a.y.roundToInt()
        for (i in 0 until 5) {
            efeito(CamadaDoPalco.MEIO, 120f, if (i % 2 == 0) 0.2f else -0.3f) { p, t ->
                val k = (1f - a.desfeito) * (0.55f + 0.45f * abs(sin(t * 2.3f + i)))
                Fogo.labareda(p, x - 9 + i * 4, y + (if (i % 2 == 0) 2 else -3), 8f * k, t * 0.7f, i * 5)
            }
        }
        luzes += Lume(x, y - 6, Fogo.CORES[2], 30)
        efeito(CamadaDoPalco.LUZ, 120f) { p, t ->
            // A cinza sai pela fenda, rumo à estrada do leste.
            val d = a.desfeito
            if (d <= 0.1f) return@efeito
            for (i in 0 until 30) {
                val f = (t * 0.5f + Cinema.sorte(i, 61)) % 1f
                val px = x + (f * 80f + (Cinema.sorte(i, 62) - 0.5f) * 14f).roundToInt()
                val py = y - 8 - (f * 26f + sin(f * 8f + i) * 4f).roundToInt()
                p.ponto(px, py, Cor.comAlfa(if (i % 5 == 0) Fogo.CORES[2] else Cor.rgb(0xA89C98), (220 * (1f - f) * minOf(1f, d * 2f)).toInt()))
            }
        }
    }

    /** A manhã depois do incêndio: o trigo queimado, a brasa que ainda respira, a fumaça que sobe e a cinza que cai. */
    private fun Palco.oQueSobrou() {
        val x0 = heroi.x.roundToInt()
        val y0 = heroi.y.roundToInt()
        val t0 = mapa.terreno
        val queimados = buildList {
            for (l in 0 until t0.linhas) for (c in 0 until t0.colunas) {
                if (t0[c, l] == Solo.TRIGO && abs(c * TILE - x0) < 150 && abs(l * TILE - y0) < 200) add(c * TILE + 8 to l * TILE + 8)
            }
        }
        efeito(CamadaDoPalco.CHAO, 600f) { p, t ->
            for ((i, b) in queimados.withIndex()) {
                val (x, y) = b
                // Quase nada sobrou de pé: só uma moita ou outra.
                if (Cinema.sorte(i, 73) > 0.86f) continue
                val r = 8 + (Cinema.sorte(i, 74) * 3f).toInt()
                for (dy in -r + 1 until r) for (dx in -r until r) {
                    val d = (dx * dx + dy * dy) / (r * r).toFloat()
                    if (d > 1f || 1.15f - d < Cinema.limiar(x + dx, y + dy)) continue
                    p.ponto(x + dx, y + dy, if ((x + dx * 3 + (y + dy) * 5).mod(11) == 0) CINZA_CLARA else if ((dx + dy).mod(3) == 0) CARVAO_CLARO else CARVAO)
                }
                if (i % 3 == 0) {
                    val brasa = 0.5f + 0.5f * sin(t * 2.2f + i)
                    p.ponto(x + i % 5 - 2, y + i % 3, Cor.comAlfa(Fogo.CORES[2], (230 * brasa).toInt()))
                    p.ponto(x + i % 5 - 1, y + i % 3, Cor.comAlfa(Fogo.CORES[1], (200 * brasa).toInt()))
                }
            }
        }
        val casas = Focos(mapa, x0, y0).lista.filter { it.deCasa && it.semente % 4 == 0 }
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            for (f in casas) Fogo.colunaDeFumaca(p, f.x, f.y, t * 0.6f, f.semente, 0.55f)
            for ((i, b) in queimados.withIndex()) if (i % 7 == 0) Fogo.fumaca(p, b.first, b.second, t * 0.5f, i, 0.8f)
            for (i in 0 until 22) {
                val k = (t * 0.09f + Cinema.sorte(i, 71)) % 1f
                val x = x0 - 90 + (Cinema.sorte(i, 72) * 180f + sin(k * 9f + i) * 6f).roundToInt()
                val y = y0 - 80 + (k * 110f).roundToInt()
                p.ponto(x, y, Cor.comAlfa(Cor.rgb(0xD0C8C8), 210))
            }
        }
    }

    private val CARVAO = Cor.rgb(0x2A2024)
    private val CARVAO_CLARO = Cor.rgb(0x40322E)
    private val CINZA_CLARA = Cor.rgb(0x7C7070)

    /** As bandeirinhas da festa e os lampiões entre elas, balançando na brisa. */
    private fun Palco.bandeirinhas() {
        val cores = intArrayOf(Cor.rgb(0xE84838), Cor.rgb(0xF8C840), Cor.rgb(0x48A8E8), Cor.rgb(0x58B848), Cor.rgb(0xF8F0E0), Cor.rgb(0xE878B0))
        val (x0, y0) = ponto(-7f, -3f)
        efeito(CamadaDoPalco.MEIO, 600f, 6f) { p, t ->
            var x = 0
            while (x < 14 * 16) {
                val u = (x % VAO) / VAO.toFloat()
                val y = y0 + (12f * (1f - (2f * u - 1f) * (2f * u - 1f)) + sin(t * 1.4f + x * 0.03f) * 1.2f).roundToInt()
                p.ponto(x0 + x, y, Cor.rgb(0x584030))
                if (x % 7 == 0) {
                    val cor = cores[(x / 7) % cores.size]
                    val vento = (sin(t * 3f + x * 0.4f) * 1.4f).roundToInt()
                    for (k in 0 until 5) p.linhaH(x0 + x - 2 + k / 2 + (if (k > 2) vento else 0), y + 1 + k, 5 - k, if (k == 0) Cor.misturar(cor, Paleta.BRANCO, 0.35f) else cor)
                }
                if (x % VAO == VAO / 2) {
                    val brilho = 0.75f + 0.25f * sin(t * 5f + x)
                    Cinema.brilho(p, x0 + x + 0.5f, y + 9f, 13f, Cor.rgb(0xFFB048), 0.5f * brilho)
                    p.elipseCheia(x0 + x, y + 9, 3, 4, Cor.rgb(0xF88038))
                    p.elipseCheia(x0 + x, y + 9, 1, 2, Cor.rgb(0xFFF0A8))
                    p.linhaH(x0 + x - 1, y + 5, 3, Cor.rgb(0x583020))
                }
                x++
            }
        }
    }

    /** O vão entre um poste e outro das bandeirinhas, em pixels. */
    private const val VAO = 48

    /** Os vagalumes dourados que sobem do trigal: os olhos da Senhora. */
    private fun Palco.vagalumesDourados(dc: Float, dl: Float, largura: Float, quantos: Int) {
        val (x0, y0) = ponto(dc, dl)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            for (i in 0 until quantos) {
                val vida = 4f + 3f * Cinema.sorte(i, 51)
                val k = (t / vida + Cinema.sorte(i, 52)) % 1f
                val nasceu = Cinema.fase(t, 0f, 1.5f + Cinema.sorte(i, 53))
                val x = x0 + ((Cinema.sorte(i, 54) - 0.5f) * 2f * largura + sin(t * 1.3f + i * 2f) * 6f).roundToInt()
                val y = y0 + 14 - (k * 92f).roundToInt()
                val a = nasceu * sin(k * PI.toFloat()) * (0.65f + 0.35f * sin(t * 5f + i * 1.7f))
                if (a <= 0.03f) continue
                val perto = Cinema.sorte(i, 55) > 0.62f
                Cinema.brilho(p, x + 0.5f, y + 0.5f, if (perto) 7f else 4.5f, OURO[2], 0.62f * a)
                p.ponto(x, y, Cor.comAlfa(OURO[4], (255 * a).toInt()))
                p.ponto(x + 1, y, Cor.comAlfa(OURO[3], (200 * a).toInt()))
                if (perto) {
                    // Os mais perto têm as asinhas acesas.
                    p.ponto(x, y + 1, Cor.comAlfa(OURO[3], (220 * a).toInt()))
                    p.ponto(x + 1, y + 1, Cor.comAlfa(OURO[2], (180 * a).toInt()))
                    p.ponto(x, y - 1, Cor.comAlfa(OURO[3], (130 * a).toInt()))
                    p.ponto(x - 1, y, Cor.comAlfa(OURO[3], (130 * a).toInt()))
                }
            }
        }
    }

    /** Dois vagalumes dourados parados no escuro, um do lado do outro, que piscam juntos. */
    private fun Palco.doisVagalumes(dc: Float, dl: Float) {
        val (x, y) = ponto(dc, dl)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
            val pisca = t % 3.4f
            if (pisca in 2.9f..3.05f) return@efeito
            val a = Cinema.fase(t, 0f, 1.6f)
            for (lado in intArrayOf(-4, 4)) {
                Cinema.brilho(p, x + lado + 0.5f, y + 0.5f, 5f, OURO[2], 0.7f * a)
                p.linhaH(x + lado - 1, y, 3, Cor.comAlfa(OURO[4], (255 * a).toInt()))
            }
        }
    }

    /** Uma voz de outro tempo: um fiapo de luz que se enrola no ar e some. */
    private fun Palco.fiapoDeVoz(dc: Float, dl: Float) {
        val (x0, y0) = ponto(dc, dl)
        efeito(CamadaDoPalco.LUZ, 4.5f) { p, t ->
            for (j in 0 until 46) {
                val f = t * 0.9f - j * 0.03f
                if (f <= 0f) continue
                val x = x0 + (sin(f * 3.1f) * 15f - x0.compareTo(origemX.toInt()) * f * 7f).roundToInt()
                val y = y0 - 8 - (f * 5f + sin(f * 5.3f) * 7f).roundToInt()
                val a = (1f - j / 46f) * (1f - Cinema.fase(t, 3.4f, 4.5f))
                p.ponto(x, y, Cor.comAlfa(if (j < 6) Cor.rgb(0xF0FFFF) else Cor.rgb(0x88E8D8), (240 * a).toInt()))
                if (j % 3 == 0) p.ponto(x, y + 1, Cor.comAlfa(Cor.rgb(0x48A8A0), (150 * a).toInt()))
            }
        }
    }

    /** As folhas que o carvalho solta quando fala. */
    private fun Palco.folhasCaindo(segundos: Float) {
        val cores = intArrayOf(Cor.rgb(0x58A048), Cor.rgb(0x88C858), Cor.rgb(0xC8B048), Cor.rgb(0x387838))
        val cx = origemX.roundToInt()
        val cy = origemY.roundToInt()
        efeito(CamadaDoPalco.LUZ, segundos) { p, t ->
            for (i in 0 until 26) {
                val vida = 3f + 2f * Cinema.sorte(i, 81)
                val k = (t / vida + Cinema.sorte(i, 82)) % 1f
                if (t / vida + Cinema.sorte(i, 82) < 1f && Cinema.sorte(i, 82) > 0.4f) continue
                val x = cx + ((Cinema.sorte(i, 83) - 0.5f) * 150f + sin(k * 11f + i) * 8f).roundToInt()
                val y = cy - 92 + (k * 108f).roundToInt()
                val vira = (k * 14f + i).toInt() % 2 == 0
                val cor = cores[i % cores.size]
                p.ponto(x, y, cor)
                if (vira) p.ponto(x + 1, y, cor) else p.ponto(x, y + 1, cor)
                if (vira) p.ponto(x - 1, y - 1, Cor.misturar(cor, Paleta.PRETO, 0.3f))
            }
        }
    }

    /** O Varion em tamanho de mapa: maior que gente, de armadura escura, com a luz fria que sai das rachaduras. */
    private val CAVALEIRO: Sprite by lazy { reduzido(FigurasDosChefes.de(Chefe.VARION).sprite, 3.5f, Cor.rgb(0x06060E)) }

    /** O cavaleiro sem rosto com os pés em ([x], [y]). [curva] vai de 0 (de pé) a 1 (curvado); [forca], de nada a inteiro. */
    private fun cavaleiro(p: Pincel, x: Int, y: Int, curva: Float, t: Float, forca: Float) {
        if (forca <= 0.02f) return
        val s = CAVALEIRO
        val x0 = x - s.largura / 2
        val y0 = y - s.altura + 2
        val ombros = s.altura * 40 / 100
        val cintura = s.altura * 64 / 100
        val desce = (s.altura * 0.24f * curva).roundToInt()
        val pulso = 0.65f + 0.35f * sin(t * 3.1f)
        fun linha(de: Int, em: Int) {
            for (sx in 0 until s.largura) {
                val c = s[sx, de]
                if (c ushr 24 == 0) continue
                val acesa = maxOf(Cor.verde(c), Cor.azul(c)) > 200 && Cor.azul(c) - Cor.vermelho(c) > 60
                val cor = if (acesa) Cor.misturar(Cor.rgb(0x2C6CA0), Cor.rgb(0xC8FAFF), pulso) else Cor.misturar(c, Cor.rgb(0x080814), 0.28f)
                p.ponto(x0 + sx, y0 + em, if (forca >= 1f) cor else Cor.comAlfa(cor, (255 * forca).toInt()))
            }
        }
        p.elipseCheia(x, y + 1, 10, 3, Cor.comAlfa(Paleta.PRETO, (130 * forca).toInt()))
        Cinema.brilho(p, x.toFloat(), y0 + s.altura * 0.45f + desce, 20f, Cor.rgb(0x3C90D0), 0.32f * pulso * forca)
        // As pernas ficam; o tronco se encolhe; a cabeça e os ombros descem por cima dele.
        for (sy in cintura until s.altura) linha(sy, sy)
        val alto = cintura - ombros - desce
        for (k in 0 until alto) linha(ombros + k * (cintura - ombros) / alto, ombros + desce + k)
        for (sy in 0 until ombros) linha(sy, sy + desce)
        // O frio que sai dele.
        for (i in 0 until 9) {
            val f = (t * (0.35f + 0.2f * Cinema.sorte(i, 91)) + Cinema.sorte(i, 92)) % 1f
            val px = x + ((Cinema.sorte(i, 93) - 0.5f) * 26f + sin(t * 2f + i) * 2f).roundToInt()
            p.ponto(px, y - 6 - (f * 34f).roundToInt(), Cor.comAlfa(Cor.rgb(0x88D8F8), (200 * (1f - f) * forca).toInt()))
        }
    }

    /** O cavaleiro sem rosto no alto do morro, que olha a luz descer e se curva para a dona dela. */
    private fun Palco.oCavaleiroSeCurva(dc: Float, dl: Float) {
        val (x, y) = ponto(dc, dl)
        efeito(CamadaDoPalco.LUZ, 600f) { p, t -> cavaleiro(p, x, y, Cinema.macio(Cinema.fase(t, 3f, 4.4f)), t, 1f) }
    }
}
