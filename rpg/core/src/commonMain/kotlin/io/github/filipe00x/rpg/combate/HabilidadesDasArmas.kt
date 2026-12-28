package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Elemento.AGUA
import io.github.filipe00x.rpg.combate.Elemento.AREIA
import io.github.filipe00x.rpg.combate.Elemento.FISICO
import io.github.filipe00x.rpg.combate.Elemento.FOGO
import io.github.filipe00x.rpg.combate.Elemento.GELO
import io.github.filipe00x.rpg.combate.Elemento.LUA
import io.github.filipe00x.rpg.combate.Elemento.LUZ
import io.github.filipe00x.rpg.combate.Elemento.NATUREZA
import io.github.filipe00x.rpg.combate.Elemento.RAIO
import io.github.filipe00x.rpg.combate.Elemento.SANGUE
import io.github.filipe00x.rpg.combate.Elemento.TREVAS
import io.github.filipe00x.rpg.combate.Elemento.VENENO
import io.github.filipe00x.rpg.combate.GestoDaLuta.ARMAR
import io.github.filipe00x.rpg.combate.GestoDaLuta.ARREMESSO
import io.github.filipe00x.rpg.combate.GestoDaLuta.CORTE
import io.github.filipe00x.rpg.combate.GestoDaLuta.CRAVAR
import io.github.filipe00x.rpg.combate.GestoDaLuta.DANCA
import io.github.filipe00x.rpg.combate.GestoDaLuta.ERGUER
import io.github.filipe00x.rpg.combate.GestoDaLuta.ESTOCADA
import io.github.filipe00x.rpg.combate.GestoDaLuta.GIRO
import io.github.filipe00x.rpg.combate.GestoDaLuta.GRITO
import io.github.filipe00x.rpg.combate.GestoDaLuta.INVESTIDA
import io.github.filipe00x.rpg.combate.GestoDaLuta.LANCAMENTO
import io.github.filipe00x.rpg.combate.GestoDaLuta.LANCAR
import io.github.filipe00x.rpg.combate.GestoDaLuta.PANCADA
import io.github.filipe00x.rpg.combate.GestoDaLuta.PASSO
import io.github.filipe00x.rpg.combate.GestoDaLuta.RECUO
import io.github.filipe00x.rpg.combate.GestoDaLuta.REVES
import io.github.filipe00x.rpg.combate.GestoDaLuta.REZA
import io.github.filipe00x.rpg.combate.GestoDaLuta.SALTO
import io.github.filipe00x.rpg.combate.GestoDaLuta.SOPRO
import io.github.filipe00x.rpg.combate.GestoDaLuta.TIRO
import io.github.filipe00x.rpg.combate.GestoDaLuta.TIRO_PARA_CIMA
import io.github.filipe00x.rpg.combate.GestoDaLuta.TRES_ESTOCADAS
import kotlin.math.max

/** De onde uma habilidade sai: os gestos, até onde ela pega e quanto o herói escorrega até o alvo. */
internal class Jeito(val gestos: List<GestoDaLuta>, val alcance: Float, val avanca: Float, val uso: Uso, val preparo: Float = 0f)

/** Com a arma na mão: o herói escorrega até o alvo e bate. */
internal fun perto(vararg gestos: GestoDaLuta, alcance: Float = 26f, avanca: Float = 22f, uso: Uso = Uso.ALVO) =
    Jeito(gestos.toList(), alcance, avanca, uso)

/** De longe: um tiro, uma magia, uma corrida. */
internal fun longe(vararg gestos: GestoDaLuta, ate: Float = 95f, uso: Uso = Uso.ALVO, preparo: Float = 0f) = Jeito(gestos.toList(), ate, 0f, uso, preparo)

/** Em volta do herói, até [raio] px. */
internal fun emVolta(gesto: GestoDaLuta, raio: Float) = Jeito(listOf(gesto), raio - 4f, 10f, Uso.GRUPO)

/** No próprio herói: não pede alvo. */
internal fun emMim(gesto: GestoDaLuta, uso: Uso) = Jeito(listOf(gesto), 0f, 0f, uso)

/**
 * As duas habilidades de cada uma das 71 armas. Cada uma tem o gesto, a forma e o elemento dela: trocar de arma muda o
 * jeito de lutar, e não só os números. A rápida (r) volta em 4 a 6 s; a forte (f), em 9 a 14 s.
 *
 * O que está no texto é o que o efeito faz: mudou um, muda o outro. As porcentagens estão na escala de
 * [LancesDaHabilidade] (100% é um golpe e meio).
 */
internal object HabilidadesDasArmas {
    fun de(a: Arma): HabilidadesDaArma = TODAS.getValue(a)

    private val TODAS: Map<Arma, HabilidadesDaArma> by lazy {
        Arma.entries.associateWith { a ->
            val (r, f) = par(a)
            HabilidadesDaArma(r.para(a, EspacoDeHabilidade.SIMPLES), f.para(a, EspacoDeHabilidade.FORTE))
        }
    }

    private class Rascunho(
        val nome: String,
        val recarga: Int,
        val descricao: String,
        val elemento: Elemento,
        val jeito: Jeito,
        val movimento: Boolean,
        val efeito: LancesDaHabilidade.(Int) -> Unit,
    ) {
        fun para(a: Arma, espaco: EspacoDeHabilidade) = HabilidadeDaArma(
            nome, descricao, espaco, recarga, movimento, a,
            Coreografia(elemento, jeito.gestos, jeito.alcance, jeito.uso, jeito.avanca, jeito.preparo, efeito),
        )
    }

    private fun r(nome: String, recarga: Int, elemento: Elemento, jeito: Jeito, descricao: String, movimento: Boolean = false, efeito: LancesDaHabilidade.(Int) -> Unit) =
        Rascunho(nome, recarga, descricao, elemento, jeito, movimento, efeito)

    private fun f(nome: String, recarga: Int, elemento: Elemento, jeito: Jeito, descricao: String, movimento: Boolean = false, efeito: LancesDaHabilidade.(Int) -> Unit) =
        Rascunho(nome, recarga, descricao, elemento, jeito, movimento, efeito)

    private fun par(a: Arma): Pair<Rascunho, Rascunho> = when (a.tipo) {
        TipoDeArma.ESPADA -> espada(a)
        TipoDeArma.LANCA -> lanca(a)
        TipoDeArma.MACHADO -> machado(a)
        TipoDeArma.MARTELO -> martelo(a)
        TipoDeArma.ARCO -> arco(a)
        TipoDeArma.BESTA -> besta(a)
        TipoDeArma.ADAGAS -> adagas(a)
        TipoDeArma.CAJADO -> cajado(a)
        TipoDeArma.CETRO -> cetro(a)
        TipoDeArma.GRIMORIO -> grimorio(a)
    }

    // ---- As espadas -----------------------------------------------------------------------------------------

    private fun espada(a: Arma) = when (a) {
        Arma.ESPADA_DA_VANGUARDA ->
            r("Corte em Cruz", 4, FISICO, perto(CORTE, REVES), "Dois cortes que se cruzam no alvo: 80% cada um.") {
                no(80f, Visual.CRUZ, 16f + it)
            } to f("Avanço da Vanguarda", 10, FISICO, longe(INVESTIDA, ate = 80f), "Avança com o escudo na frente: 160% em quem estiver no caminho, e um escudo de 12% da vida por 4 s.", movimento = true) {
                escudo(0.12f, 4f)
                avancar(160f, 92f, 24f, Visual.ESCUDADA) { m, d -> empurrar(m, h.x, h.y, 18f, d) }
            }

        Arma.ESPADA_LONGA ->
            r("Talho Largo", 5, FISICO, perto(CORTE, uso = Uso.GRUPO), "Um talho aberto, que pega todos na frente: 130%.") {
                leque(130f, 38f, 170f, Visual.TALHO)
            } to f("Onda de Aço", 10, FISICO, longe(PANCADA, ate = 82f), "Bate no chão e solta uma lâmina de vento que atravessa todos: 190%.") {
                linha(190f, 96f, 28f, 230f, Visual.LUA_QUE_CORRE)
            }

        Arma.SABRE_CRESCENTE ->
            r("Crescente", 4, LUA, longe(CORTE, ate = 60f), "Uma meia-lua voa em linha reta: 135%, e deixa lento por 2 s.") {
                linha(135f, 70f, 20f, 260f, Visual.LUA_QUE_CORRE) { m, _ -> esfriar(m, 2f) }
            } to f("Passo do Luar", 11, LUA, longe(PASSO, ate = 80f), "Some e aparece ao lado de até 3 inimigos, com um corte de 95% em cada um.", movimento = true) {
                trocarDeLugar(3, 0.2f, 95f, 60f)
            }

        Arma.FLAMBERGA_SOLAR ->
            r("Raio da Manhã", 6, LUZ, perto(ERGUER, alcance = 40f, avanca = 14f, uso = Uso.GRUPO), "A lâmina acende na frente: 115%, e cega por 1,5 s.") {
                leque(115f, 48f, 80f, Visual.SOPRO, 0.16f) { m, _ -> cegar(m, 1.5f) }
            } to f("Espada do Meio-Dia", 12, LUZ, longe(CRAVAR, ate = 80f), "Uma espada de luz cai em cima do alvo: 210% em volta, e os demônios pegam fogo.") {
                cai(210f, px, py, 26f, 0.32f, Visual.LANCA_QUE_CAI, Visual.CLARAO, forte = true) { m, _ -> if (m.especie.demonio) queimar(m, 4f) }
            }

        Arma.PRESA_DE_DRAGAO ->
            r("Dentada", 5, SANGUE, perto(CORTE), "A lâmina morde: 130%, e faz sangrar.") {
                no(130f, Visual.MORDIDA_MIUDA, 18f) { m, _ -> sangrar(m) }
            } to f("Boca do Dragão", 12, SANGUE, longe(CRAVAR, ate = 60f), "Duas fileiras de dentes fecham em volta do alvo: 200%, e um quarto do dano volta como vida.") {
                roda(200f, 28f, Visual.BOCA, px, py, 0.2f) { _, d -> drenar(d, 0.25f) }
            }

        Arma.RAPIEIRA_DO_CORSARIO ->
            r("Três Estocadas", 5, FISICO, perto(TRES_ESTOCADAS, alcance = 32f), "Três estocadas, uma atrás da outra: 55% cada.") {
                linha(55f, 42f, 10f, 520f, Visual.ESTOQUE, desvio = (it - 1) * 9f)
            } to f("Finta do Corsário", 10, FISICO, perto(RECUO, ESTOCADA, alcance = 60f), "Um passo para trás, e volta numa estocada comprida de 230%, sempre crítica.", movimento = true) {
                if (it == 0) recuar(26f) else faixa(h.x, h.y, angulo, 76f, 12f, 620f, Visual.ESTOQUE) { m, _ -> bater(m, 230f, certo = true) }
            }

        else ->
            r("Corte em Brasa", 5, FOGO, perto(CORTE, uso = Uso.GRUPO), "A lâmina deixa um rastro de fogo: 125% na frente, e queima.") {
                leque(125f, 34f, 130f, Visual.TALHO) { m, _ -> queimar(m, 4f) }
            } to f("Fio de Magma", 12, FOGO, longe(CRAVAR, ate = 85f), "Crava a lâmina e abre uma fenda de lava: 170% na linha, que ainda queima por 2 s.") {
                linha(170f, 94f, 14f, 260f, Visual.FENDA_VIVA, fica = 2f) { m, _ -> queimar(m, 3f) }
            }
    }

    // ---- As lanças (e o forcado do começo) -------------------------------------------------------------------

    private fun lanca(a: Arma) = when (a) {
        Arma.FORCADO ->
            r("Garfada", 5, FISICO, perto(ESTOCADA, alcance = 34f), "Os três dentes de uma vez: 135% na linha, e empurra.") {
                linha(135f, 46f, 16f, 450f, Visual.ESTOQUE) { m, d -> empurrarPara(m, angulo, 16f, d) }
            } to f("Monte de Feno", 11, FISICO, longe(ARREMESSO, ate = 72f, uso = Uso.GRUPO), "Joga um monte de feno que estoura no alvo: 150% em volta, e cega por 2 s.") {
                cai(150f, px, py, 28f, 0.42f, Visual.FARDO, Visual.PALHEIRO, daMao = true, forte = true) { m, _ -> cegar(m, 2f) }
            }

        Arma.LANCA_DE_JAVALI ->
            r("Chifrada", 5, FISICO, perto(ESTOCADA, alcance = 34f), "Uma estocada com o peso do corpo: 140%, e joga o alvo longe.") {
                linha(140f, 46f, 14f, 460f, Visual.ESTOQUE) { m, d -> empurrarPara(m, angulo, 30f, d) }
            } to f("Bote do Caçador", 10, FISICO, longe(INVESTIDA, ate = 85f), "Corre até o alvo e prega o pé dele no chão: 180%, e preso por 2 s.", movimento = true) {
                avancar(180f, 90f, 20f, Visual.AVANCO, alem = 0f) { m, _ -> prender(m, 2f) }
            }

        Arma.LANCA_DE_GUERRA ->
            r("Fileira", 5, FISICO, longe(ESTOCADA, ate = 56f), "Uma estocada comprida, que atravessa a fila inteira: 125% em cada um.") {
                linha(125f, 72f, 12f, 540f, Visual.ESTOQUE)
            } to f("Chuva de Lanças", 12, FISICO, longe(TIRO_PARA_CIMA, ate = 90f, uso = Uso.GRUPO), "Cinco lanças caem do céu, em volta do alvo: 80% cada uma.") {
                chuva(5, 80f, 15f, Visual.LANCA_QUE_CAI, Visual.ESTOURO_MIUDO, cada = 0.13f)
            }

        Arma.GLAIVE_LUNAR ->
            r("Meia-Volta", 5, LUA, emVolta(GIRO, 36f), "Gira a glaive em volta: 110%, e deixa lento por 2 s.") {
                roda(110f, 36f, Visual.RODA) { m, _ -> esfriar(m, 2f) }
            } to f("Disco da Lua", 10, LUA, longe(ARREMESSO, ate = 85f), "Joga a glaive como um disco: 105% na ida e 105% na volta.") {
                linha(105f, 92f, 22f, 240f, Visual.GIRA_E_VOLTA, volta = true)
            }

        Arma.LANCA_DOS_RAIOS ->
            r("Faísca", 4, RAIO, perto(ESTOCADA, alcance = 36f), "Uma estocada de 110%, e a faísca pula para até 2 inimigos perto, com 45%.") {
                val m = alvo
                linha(110f, 48f, 12f, 600f, Visual.ESTOQUE)
                if (m != null) pula(m, 2, 45f, Visual.FAISCA)
            } to f("Para-Raios", 13, RAIO, longe(CRAVAR, ate = 72f), "Um raio finca a lança perto do alvo: por 3 s, seis raios de 55% caem em quem estiver em volta.") {
                val (x, y) = adiante(max(12f, distanciaNoChao(h.x, h.y, px, py) - 12f))
                zona(x, y, 44f, 3f, 0.5f, Visual.MASTRO) { z ->
                    dentro(z).randomOrNull(b.sorte)?.let { m -> cai(55f, m.x, m.y, 12f, 0.08f, Visual.RAIO_MIUDO, Visual.ESTOURO_MIUDO) }
                }
            }

        Arma.LANCA_DRAGAO ->
            r("Língua de Fogo", 5, FOGO, perto(SOPRO, alcance = 44f, avanca = 10f), "A ponta cospe fogo num leque estreito: 120%, e queima.") {
                leque(120f, 54f, 44f, Visual.SOPRO, 0.18f) { m, _ -> queimar(m, 3f) }
            } to f("Cauda do Dragão", 11, FOGO, emVolta(GIRO, 42f), "Gira como a cauda de um dragão: 165% em volta, e joga todos longe.") {
                roda(165f, 42f, Visual.CAUDA) { m, d -> empurrar(m, h.x, h.y, 26f, d) }
            }

        Arma.TRIDENTE_DAS_MARES ->
            r("Três Jatos", 5, AGUA, longe(ESTOCADA, ate = 62f), "Três jatos de água em leque: 65% cada um, e encharcam.") {
                for (k in -1..1) linha(65f, 74f, 10f, 420f, Visual.JATO, desvio = k * 15f) { m, _ -> encharcar(m) }
            } to f("Poça Viva", 12, AGUA, longe(CRAVAR, ate = 78f, uso = Uso.GRUPO), "Um redemoinho no chão por 3 s: puxa, deixa lento e dá 65% por segundo.") {
                zona(px, py, 34f, 3f, 0.25f, Visual.POCA) { z ->
                    for (m in dentro(z)) {
                        puxar(m, z.x, z.y, 3f)
                        m.lento = max(m.lento, 0.6f)
                        encharcar(m)
                        bater(m, 65f * 0.25f)
                    }
                }
            }

        else ->
            r("Gancho", 6, FISICO, perto(CORTE, alcance = 46f, avanca = 8f), "Engancha o alvo e o traz para perto: 130%.") {
                no(130f, Visual.TALHO, 20f) { m, _ -> puxar(m, h.x, h.y, 40f) }
            } to f("Telhado Abaixo", 12, FISICO, longe(SALTO, ate = 75f, uso = Uso.GRUPO), "Salta e desce com a alabarda inteira: 175% em volta, e atordoa por 1 s.", movimento = true) {
                saltarNoAlvo(26f) { roda(175f, 34f, Visual.PISAO) { m, _ -> atordoar(m, 1f) } }
            }
    }

    // ---- Os machados ----------------------------------------------------------------------------------------

    private fun machado(a: Arma) = when (a) {
        Arma.MACHADO_BARBADO ->
            r("Puxão de Lenha", 5, FISICO, perto(CORTE, uso = Uso.GRUPO), "Engancha todos na frente e puxa: 125%.") {
                leque(125f, 38f, 150f, Visual.TALHO) { m, _ -> puxar(m, h.x, h.y, 18f) }
            } to f("Racha-Tora", 10, FISICO, longe(PANCADA, ate = 60f), "O machado racha o chão numa linha: 200% em quem estiver nela.") {
                linha(200f, 74f, 18f, 320f, Visual.FENDA_VIVA)
            }

        Arma.MACHADO_DE_BATALHA ->
            r("Golpe Cruzado", 4, FISICO, perto(CORTE, REVES, uso = Uso.GRUPO), "Um golpe para cada lado: 75% cada, em todos na frente.") {
                leque(75f, 34f, 140f, Visual.TALHO)
            } to f("Turbilhão", 12, FISICO, emVolta(GIRO, 36f), "Gira por 1,6 s, andando: quatro voltas de 60%, que puxam quem está perto.") {
                zona(h.x, h.y, 36f, 1.6f, 0.4f, Visual.RODOPIO, noHeroi = true) { z ->
                    for (m in dentro(z)) {
                        bater(m, 60f)
                        puxar(m, z.x, z.y, 6f)
                    }
                }
            }

        Arma.MACHADO_DAS_DUAS_LUAS ->
            r("Lua Nova", 5, LUA, perto(CORTE, uso = Uso.GRUPO), "Um corte frio como a noite: 125% na frente, e deixa lento por 2 s.") {
                leque(125f, 36f, 140f, Visual.TALHO) { m, _ -> esfriar(m, 2f) }
            } to f("Eclipse de Aço", 11, LUA, emVolta(GIRO, 40f), "Uma volta inteira com as duas lâminas: 160%, e quem levou leva 15% a mais por 4 s.") {
                roda(160f, 40f, Visual.RODA) { m, _ -> marcar(m, 4f, 0.15f) }
            }

        Arma.MACHADO_DO_SOL ->
            r("Alvorecer", 5, LUZ, perto(PANCADA), "O golpe acende a manhã no chão: 125% em volta do alvo, e cura 3% da vida.") {
                val (x, y) = adiante(18f)
                roda(125f, 24f, Visual.PISAO, x, y)
                curar(0.03f)
            } to f("Disco Solar", 11, LUZ, longe(ARREMESSO, ate = 85f), "O machado voa como um sol: 110% na ida e na volta, e cega por 1 s.") {
                linha(110f, 92f, 24f, 220f, Visual.GIRA_E_VOLTA, volta = true) { m, _ -> cegar(m, 1f) }
            }

        Arma.MACHADO_SERRILHADO ->
            r("Serra", 5, SANGUE, perto(CORTE, REVES, CORTE), "Três serradas de 50% no alvo, e cada uma faz sangrar mais.") {
                no(50f, Visual.GARRA, 15f) { m, _ -> sangrar(m) }
            } to f("Rasga-Couro", 11, SANGUE, longe(INVESTIDA, ate = 78f), "Avança rasgando: 175%, e a defesa de quem levou cai 30 pontos por 6 s.", movimento = true) {
                avancar(175f, 86f, 22f, Visual.AVANCO) { m, _ ->
                    impactoMiudo(m, 15f, Visual.GARRA)
                    desproteger(m, 6f)
                }
            }

        Arma.MACHADO_DE_OBSIDIANA ->
            r("Lasca de Vulcão", 5, FOGO, longe(LANCAMENTO, ate = 85f), "Joga uma lasca que estoura em lava: 130% em volta do alvo, e queima.") {
                cai(130f, px, py, 20f, 0.32f, Visual.BOMBA, Visual.ESTOURO_MIUDO, daMao = true) { m, _ -> queimar(m, 3f) }
            } to f("Chão em Brasa", 12, FOGO, emVolta(PANCADA, 38f), "Estoura o chão em volta: 145%, e ele fica em brasa por 3 s, com 40% por segundo.") {
                roda(145f, 38f, Visual.PISAO)
                zona(h.x, h.y, 34f, 3f, 0.5f, Visual.BRASEIRO) { z -> for (m in dentro(z)) bater(m, 20f) }
            }

        else ->
            r("Poda", 5, NATUREZA, perto(CORTE, uso = Uso.GRUPO), "Corta e colhe: 125% na frente, e 15% do dano volta como vida.") {
                leque(125f, 34f, 130f, Visual.TALHO) { _, d -> drenar(d, 0.15f) }
            } to f("Toco Espinhoso", 11, NATUREZA, longe(CRAVAR, ate = 78f, uso = Uso.GRUPO), "Espinhos brotam embaixo do alvo: 165% em volta, e prendem por 1,5 s.") {
                roda(165f, 32f, Visual.BROTA, px, py, 0.2f) { m, _ -> prender(m, 1.5f) }
            }
    }

    // ---- Os martelos e escudos --------------------------------------------------------------------------------

    private fun martelo(a: Arma) = when (a) {
        Arma.MACA_E_BROQUEL ->
            r("Broquelada", 6, FISICO, perto(INVESTIDA, avanca = 30f), "Bate com o broquel no queixo: 110%, e atordoa por 1 s.") {
                no(110f, Visual.BROQUEL, 15f) { m, _ -> atordoar(m, 1f) }
            } to f("Maça Rodopiante", 10, FISICO, emVolta(GIRO, 34f), "Duas voltas da maça: 95% cada uma, em todos em volta.") {
                roda(95f, 34f, Visual.RODA)
                depois(0.27f) { roda(95f, 34f, Visual.RODA) }
            }

        Arma.MARTELO_E_ESCUDO_PIPA ->
            r("Bate-Estaca", 5, FISICO, perto(PANCADA), "Uma martelada de cima para baixo: 140%, e abala muito a postura.") {
                no(140f, Visual.PISAO, 18f) { m, _ -> if (m.vivo) b.danoDePostura(m, 30f) }
            } to f("Parede de Aço", 13, FISICO, emMim(ERGUER, Uso.DEFESA), "Levanta o escudo: 2,5 s sem levar golpes de frente, e um escudo de 15% da vida.") {
                reforcar(Reforco.GUARDA, 2.5f)
                escudo(0.15f, 5f)
            }

        Arma.MARTELO_E_PAVES_LUNAR ->
            r("Reflexo da Lua", 5, LUA, perto(CORTE, alcance = 38f, avanca = 12f, uso = Uso.GRUPO), "O pavês joga o luar na frente: 120%, e deixa lento por 2 s.") {
                leque(120f, 48f, 100f, Visual.SOPRO, 0.16f) { m, _ -> esfriar(m, 2f) }
            } to f("Maré Cheia", 11, LUA, longe(PANCADA, ate = 64f, uso = Uso.GRUPO), "Uma onda larga de luar sai do martelo: 165%, e empurra.") {
                linha(165f, 78f, 46f, 190f, Visual.MARE) { m, d -> empurrarPara(m, angulo, 24f, d) }
            }

        Arma.MALHO_E_ESCUDO_DO_SOL ->
            r("Toque do Gongo", 6, LUZ, emVolta(PANCADA, 36f), "O escudo soa como um gongo: 105% em volta, e atordoa os demônios por 1 s.") {
                roda(105f, 36f, Visual.GONGO) { m, _ -> if (m.especie.demonio) atordoar(m, 1f) }
            } to f("Carro do Sol", 11, LUZ, longe(INVESTIDA, ate = 88f), "Avança como o carro do sol: 175% em quem estiver no caminho, e queima.", movimento = true) {
                avancar(175f, 98f, 26f, Visual.CARRO_DO_SOL, 360f, 16f) { m, _ -> queimar(m, 3f) }
            }

        Arma.MARTELO_E_ESCUDO_DE_ESCAMAS ->
            r("Escama Solta", 5, AGUA, longe(LANCAMENTO, ate = 82f), "Joga três escamas do escudo, em leque: 60% cada uma.") {
                for (k in -1..1) linha(60f, 88f, 9f, 330f, Visual.ESCAMA_MIUDA, desvio = k * 10f, para = true)
            } to f("Rugido de Escamas", 12, AGUA, emVolta(GRITO, 44f), "Um rugido do fundo do mar: 125% em volta, e todos batem 20% mais fraco por 5 s.") {
                roda(125f, 44f, Visual.GRITO, duracao = 0.24f) { m, _ -> enfraquecer(m, 5f, 0.2f) }
            }

        Arma.MALHO_E_ESCUDO_DE_OBSIDIANA ->
            r("Martelo em Brasa", 5, FOGO, perto(PANCADA), "O malho desce em brasa: 125% em volta do alvo, e queima.") {
                val (x, y) = adiante(18f)
                roda(125f, 24f, Visual.PISAO, x, y) { m, _ -> queimar(m, 4f) }
            } to f("Erupção", 12, FOGO, emVolta(CRAVAR, 52f), "O chão cospe lava em cinco lugares em volta: 90% cada um, e queima.") {
                val perto = u.vivos().filter { distanciaNoChao(h.x, h.y, it.x, it.y) <= 56f + it.raio }
                for (i in 0 until 5) depois(i * 0.1f) {
                    val m = perto.getOrNull(i)?.takeIf { it.vivo }
                    val (x, y) = if (m != null) m.x to m.y else adiante(30f + 8f * (i % 2), 72f * i)
                    cai(90f, x, y, 17f, 0.26f, Visual.LAVA_QUE_SOBE, Visual.ESTOURO_MIUDO) { o, _ -> queimar(o, 3f) }
                }
            }

        else ->
            r("Raiz Viva", 5, NATUREZA, longe(CRAVAR, ate = 64f), "Uma raiz corre pelo chão: 125% na linha, e prende por 1 s.") {
                linha(125f, 74f, 12f, 260f, Visual.FENDA_VIVA) { m, _ -> prender(m, 1f) }
            } to f("Broto da Vida", 14, NATUREZA, emMim(REZA, Uso.CURA), "Cura 12% da vida e planta um canteiro por 4 s: dentro dele, mais 3% por segundo.") {
                curar(0.12f)
                impacto(h.x, h.y, 20f, Visual.CURA)
                zona(h.x, h.y, 32f, 4f, 0.5f, Visual.CANTEIRO) { z -> if (distanciaNoChao(z.x, z.y, h.x, h.y) <= z.raio) curar(0.015f) }
            }
    }

    // ---- Os arcos --------------------------------------------------------------------------------------------

    private fun arco(a: Arma) = when (a) {
        Arma.ARCO_DE_CACA ->
            r("Tiro no Pé", 5, FISICO, longe(TIRO, ate = 105f), "Uma flecha que prega o pé do alvo no chão: 130%, e preso por 1 s.") {
                tiro(130f, Visual.FLECHA_MIUDA, 340f) { m, _ -> prender(m, 1f) }
            } to f("Revoada", 11, FISICO, longe(TIRO_PARA_CIMA, ate = 105f, uso = Uso.GRUPO), "Um bando de flechas cai em volta do alvo: oito, de 48% cada.") {
                chuva(8, 48f, 13f, Visual.FLECHA_QUE_CAI, Visual.ESTOURO_MIUDO, cada = 0.07f, atraso = 0.26f)
            }

        Arma.ARCO_RECURVO ->
            r("Flecha Rasante", 5, FISICO, longe(TIRO, ate = 105f), "Uma flecha que atravessa todos na linha: 130%.") {
                linha(130f, 122f, 9f, 430f, Visual.FLECHA_MIUDA)
            } to f("Salto e Tiro", 9, FISICO, longe(RECUO, ate = 95f), "Pula para trás e solta três flechas no ar: 75% cada uma.", movimento = true) {
                recuar(40f)
                for (k in -1..1) depois(0.04f * (k + 1)) { tiro(75f, Visual.FLECHA_MIUDA, 360f, repartidos(3).getOrNull(k + 1)) }
            }

        Arma.ARCO_CRESCENTE ->
            r("Flecha de Luar", 5, LUA, longe(TIRO, ate = 105f), "Uma flecha de luar: 140%, e deixa lento por 3 s.") {
                tiro(140f, Visual.SETA, 320f) { m, _ -> esfriar(m, 3f) }
            } to f("Três Luas", 12, LUA, longe(TIRO_PARA_CIMA, ate = 105f, uso = Uso.GRUPO), "Três luas caem, uma atrás da outra, onde os inimigos estão: 100% cada, e deixam lento.") {
                chuva(3, 100f, 22f, Visual.LUA_QUE_CAI, Visual.CLARAO, cada = 0.24f, atraso = 0.4f) { m, _ -> esfriar(m, 2f) }
            }

        Arma.ARCO_DOS_RAIOS ->
            r("Flecha Elétrica", 5, RAIO, longe(TIRO, ate = 105f), "Uma flecha de 120%, e o raio pula para até 2 inimigos perto, com 50%.") {
                tiro(120f, Visual.SETA, 420f) { m, _ -> pula(m, 2, 50f, Visual.FAISCA) }
            } to f("Nuvem Carregada", 13, RAIO, longe(TIRO_PARA_CIMA, ate = 105f, uso = Uso.GRUPO), "Uma nuvem de tempestade em cima do alvo por 3 s, com seis raios de 58%.") {
                zona(px, py, 38f, 3f, 0.5f, Visual.NUVEM) { z ->
                    dentro(z).randomOrNull(b.sorte)?.let { m -> cai(58f, m.x, m.y, 12f, 0.08f, Visual.RAIO_MIUDO, Visual.ESTOURO_MIUDO) }
                }
            }

        Arma.ARCO_DE_OSSO_DE_DRAGAO ->
            r("Flecha em Chamas", 5, FOGO, longe(TIRO, ate = 105f), "Uma flecha que estoura no alvo: 125% em volta, e queima.") {
                projetil(alvo, Visual.SETA, 340f, px, py - 6f) { m ->
                    if (m != null) roda(125f, 20f, Visual.ESTOURO_MIUDO, m.x, m.y, 0.1f) { o, _ -> queimar(o, 3f) }
                }
            } to f("Flecha-Dragão", 12, FOGO, longe(TIRO, ate = 105f), "Uma flecha em forma de dragão atravessa a linha: 190%, e queima.") {
                linha(190f, 124f, 24f, 280f, Visual.CABECA_DE_FOGO) { m, _ -> queimar(m, 4f) }
            }

        Arma.ARCO_ELFICO ->
            r("Flecha Guia", 5, FISICO, longe(TIRO, ate = 105f), "Uma flecha que acha o caminho: 105% no alvo, e 65% em mais 2 perto dele.") {
                val feitos = mutableSetOf<Inimigo>()
                cadeia(3, 0.13f, false, Visual.RICOCHETE, { i, ultimo ->
                    (if (i == 0) alvo else u.vivos().filter { it !in feitos && ultimo != null && distanciaNoChao(ultimo.x, ultimo.y, it.x, it.y) <= 60f }
                        .minByOrNull { distanciaNoChao(ultimo!!.x, ultimo.y, it.x, it.y) })?.also { feitos += it }
                }) { m, i -> bater(m, if (i == 0) 105f else 65f) }
            } to f("Círculo de Estrelas", 12, LUZ, longe(TIRO_PARA_CIMA, ate = 100f, uso = Uso.GRUPO), "Seis estrelas caem em roda, fechando o alvo no meio: 65% cada uma.") {
                val cx = px
                val cy = py
                for (i in 0 until 6) depois(i * 0.09f) {
                    // A roda gira em volta de onde o alvo está, e a última cai em cima dele.
                    val m = alvo?.takeIf { it.vivo }
                    val ang = i * Lances.VOLTA / 5f
                    val r = if (i == 5) 0f else 17f
                    cai(65f, (m?.x ?: cx) + kotlin.math.cos(ang) * r, (m?.y ?: cy) + kotlin.math.sin(ang) * r * Aviso.ACHATAMENTO, 15f, 0.3f, Visual.ESTRELA_QUE_CAI, Visual.ESTOURO_MIUDO)
                }
            }

        else ->
            r("Tiro de Topada", 5, FISICO, longe(TIRO, ate = 100f), "Uma flecha grossa como um chifre: 135%, e joga o alvo longe.") {
                tiro(135f, Visual.FLECHA_MIUDA, 300f) { m, d -> empurrarPara(m, angulo, 38f, d) }
            } to f("Toque de Debandada", 14, FISICO, emVolta(GRITO, 52f), "Toca o chifre: 90% em volta, e os monstros fogem por 2 s.") {
                roda(90f, 52f, Visual.GRITO, duracao = 0.26f) { m, _ -> assustar(m, 2f) }
            }
    }

    // ---- As bestas -------------------------------------------------------------------------------------------

    private fun besta(a: Arma) = when (a) {
        Arma.BESTA_LEVE ->
            r("Tiro Duplo", 4, FISICO, longe(TIRO), "Dois virotes, um atrás do outro: 75% cada.") {
                tiro(75f, Visual.VIROTE_MIUDO, 420f)
                depois(0.13f) { tiro(75f, Visual.VIROTE_MIUDO, 420f) }
            } to f("Cambalhota", 9, FISICO, longe(RECUO, ate = 90f), "Rola para longe e atira nos três mais perto: 85% em cada um.", movimento = true) {
                recuar(46f)
                for ((i, m) in repartidos(3, 90f).withIndex()) depois(0.05f * i) { tiro(85f, Visual.VIROTE_MIUDO, 420f, m) }
            }

        Arma.BESTA_DE_CACA ->
            r("Virote Farpado", 5, FISICO, longe(TIRO), "Um virote com farpas: 130%, e faz sangrar.") {
                tiro(130f, Visual.VIROTE_MIUDO, 420f) { m, _ -> sangrar(m) }
            } to f("Armadilha de Dentes", 10, FISICO, longe(ARMAR, ate = 70f), "Joga uma armadilha no caminho do alvo, por 12 s: 190%, e preso por 2,5 s, em quem pisar.") {
                val (x, y) = adiante(max(16f, distanciaNoChao(h.x, h.y, px, py) * 0.55f))
                armar(x, y, 13f, 12f, Visual.ARMADILHA) { ax, ay -> roda(190f, 13f, Visual.MORDIDA_MIUDA, ax, ay, 0.06f) { m, _ -> prender(m, 2.5f) } }
            }

        Arma.BESTA_DE_REPETICAO ->
            r("Rajada Curta", 5, FISICO, longe(TIRO), "Quatro virotes de uma vez só no alvo: 40% cada.") {
                for (i in 0 until 4) depois(i * 0.07f) { tiro(40f, Visual.VIROTE_MIUDO, 460f) }
            } to f("Varrer o Campo", 11, FISICO, longe(SOPRO, ate = 85f, uso = Uso.GRUPO), "Varre a frente de um lado ao outro: nove virotes, de 60% cada.") {
                for (i in 0 until 9) depois(i * 0.06f) { linha(60f, 100f, 9f, 440f, Visual.VIROTE_MIUDO, desvio = -40f + i * 10f, para = true) }
            }

        Arma.BESTA_PESADA_DO_SOL ->
            r("Virote de Luz", 5, LUZ, longe(TIRO), "Um risco de luz que atravessa todos na linha: 130%.") {
                linha(130f, 118f, 10f, 620f, Visual.JATO)
            } to f("Clarão", 12, LUZ, longe(TIRO_PARA_CIMA, uso = Uso.GRUPO), "Um virote de luz estoura no ar: 160% em volta do alvo, e cega por 2 s.") {
                cai(160f, px, py, 38f, 0.42f, Visual.VIROTE_DE_LUZ, Visual.CLARAO, daMao = true, forte = true) { m, _ -> cegar(m, 2f) }
            }

        Arma.BESTA_MANDIBULA ->
            r("Mordida de Ferro", 5, FISICO, longe(TIRO), "Uma mandíbula de ferro voa e fecha no alvo: 125%, e preso por 1,5 s.") {
                projetil(alvo, Visual.LASCA, 360f, px, py - 6f) { m ->
                    if (m != null) {
                        impactoMiudo(m, 17f, Visual.MORDIDA_MIUDA)
                        bater(m, 125f)
                        prender(m, 1.5f)
                    }
                }
            } to f("Três Bocas", 13, FISICO, longe(ARMAR, ate = 70f), "Joga três armadilhas à frente, por 12 s: 130%, e preso por 1,5 s, em quem pisar.") {
                for (k in -1..1) {
                    val (x, y) = adiante(if (k == 0) 24f else 32f, k * 42f)
                    armar(x, y, 13f, 12f, Visual.ARMADILHA) { ax, ay -> roda(130f, 13f, Visual.MORDIDA_MIUDA, ax, ay, 0.06f, forte = false) { m, _ -> prender(m, 1.5f) } }
                }
            }

        Arma.BESTA_DE_MAO_DO_CORSARIO ->
            r("Tiro à Queima-Roupa", 5, FOGO, perto(TIRO, alcance = 40f, avanca = 14f, uso = Uso.GRUPO), "Pólvora na cara: 135% num leque curto, e empurra.") {
                leque(135f, 48f, 54f, Visual.POLVORA, 0.08f) { m, d -> empurrarPara(m, angulo, 20f, d) }
            } to f("Três Bombinhas", 11, FOGO, longe(LANCAMENTO, ate = 85f, uso = Uso.GRUPO), "Três bombas de pavio curto: 95% cada uma, em volta de onde caem.") {
                for (i in 0 until 3) depois(i * 0.12f) {
                    val (x, y) = lugar(i, 22f)
                    cai(95f, x, y, 21f, 0.36f, Visual.BOMBA, Visual.ESTOURO_MIUDO, daMao = true)
                }
            }

        else ->
            r("Fisgada", 6, AGUA, longe(TIRO, ate = 100f), "O arpão pega o primeiro da linha: 125%, e o traz para perto.") {
                linha(125f, 112f, 12f, 420f, Visual.ELO, para = true) { m, _ -> puxar(m, h.x, h.y, 70f) }
            } to f("Rede de Pesca", 12, AGUA, longe(LANCAMENTO, ate = 82f, uso = Uso.GRUPO), "Joga a rede em cima do alvo: 120% em volta, e todos presos por 2 s.") {
                cai(120f, px, py, 34f, 0.4f, Visual.REDE, Visual.MALHA, daMao = true, forte = true) { m, _ -> prender(m, 2f) }
            }
    }

    // ---- As adagas -------------------------------------------------------------------------------------------

    private fun adagas(a: Arma) = when (a) {
        Arma.PUNHAL_E_FACAS ->
            r("Faca Ligeira", 4, FISICO, longe(LANCAMENTO, ate = 85f), "Três facas, uma atrás da outra: 50% cada.") {
                for (i in 0 until 3) depois(i * 0.07f) { tiro(50f, Visual.FACA_MIUDA, 380f) }
            } to f("Roda de Facas", 12, FISICO, emVolta(GIRO, 38f), "Facas giram em volta do herói por 3 s: 80% por segundo em quem chegar perto.") {
                zona(h.x, h.y, 32f, 3f, 0.5f, Visual.FACAS_EM_VOLTA, noHeroi = true, canaliza = false) { z -> for (m in dentro(z)) bater(m, 40f) }
            }

        Arma.ADAGAS_GEMEAS ->
            r("Tesoura", 4, FISICO, perto(CORTE), "As duas lâminas fecham no alvo ao mesmo tempo: 150%.") {
                no(150f, Visual.CRUZ, 17f)
            } to f("Passo Duplo", 9, FISICO, longe(PASSO, ate = 80f), "Some e aparece ao lado do alvo, com dois golpes de 125%, sempre críticos.", movimento = true) {
                val m = alvo
                trocarDeLugar(2, 0.16f, 125f, 82f, certo = true)
                if (m != null) m.lento = max(m.lento, 0.5f)
            }

        Arma.KRIS_LUNARES ->
            r("Ferroada", 5, VENENO, perto(ESTOCADA), "Uma picada funda: 100%, e um veneno forte de 30% por segundo por 5 s.") {
                no(100f, Visual.ESTOQUE, 16f) { m, _ ->
                    envenenar(m)
                    ferida(m, 30f, 5f, TipoDeNumero.VENENO)
                }
            } to f("Névoa da Kris", 12, VENENO, longe(LANCAMENTO, ate = 75f, uso = Uso.GRUPO), "Uma nuvem de veneno em volta do alvo por 4 s: 55% por segundo, e deixa lento.") {
                zona(px, py, 34f, 4f, 0.5f, Visual.NUVEM) { z ->
                    for (m in dentro(z)) {
                        bater(m, 27.5f)
                        m.lento = max(m.lento, 0.7f)
                    }
                }
            }

        Arma.ADAGAS_DO_SOL ->
            r("Risco de Sol", 5, LUZ, longe(INVESTIDA, ate = 50f), "Passa pelo alvo num risco de luz: 125% em quem estiver no caminho.", movimento = true) {
                avancar(125f, 66f, 18f, Visual.AVANCO, 420f, 18f)
            } to f("Roda de Luz", 11, LUZ, emVolta(DANCA, 34f), "Dança com as lâminas acesas: quatro voltas de 52% em todos em volta.") {
                roda(52f, 34f, Visual.RODA, duracao = 0.08f, forte = false)
            }

        Arma.GARRAS_DE_DRAGAO ->
            r("Arranhão", 4, SANGUE, perto(CORTE, REVES, CORTE, uso = Uso.GRUPO), "Três arranhões na frente: 45% cada um.") {
                leque(45f, 32f, 120f, Visual.GARRA, 0.06f)
            } to f("Bote do Dragão", 11, SANGUE, longe(SALTO, ate = 78f), "Salta no alvo com as garras: 210%, e um quarto do dano volta como vida.", movimento = true) {
                saltarNoAlvo(20f) { leque(210f, 30f, 150f, Visual.GARRA, 0.08f) { _, d -> drenar(d, 0.25f) } }
            }

        Arma.PUNHAIS_DE_OBSIDIANA ->
            r("Lasca Quente", 5, FOGO, longe(LANCAMENTO, ate = 85f), "Uma lasca em brasa: 120%, queima e racha a armadura do alvo.") {
                tiro(120f, Visual.LASCA, 380f) { m, _ ->
                    queimar(m, 3f)
                    if (m.vivo) {
                        m.rachaduras = minOf(3, m.rachaduras + 1)
                        m.rachado = 4f
                    }
                }
            } to f("Rastro de Brasas", 10, FOGO, longe(INVESTIDA, ate = 80f), "Corre deixando o chão em brasa: 145% no caminho, e o rastro queima por 3 s.", movimento = true) {
                val x = h.x
                val y = h.y
                avancar(145f, 90f, 20f, Visual.AVANCO, 380f, 18f) { m, _ -> queimar(m, 2f) }
                val d = minOf(90f, distanciaNoChao(x, y, px, py) + 18f)
                zona(x, y, 9f, 3f, 0.5f, Visual.BRASEIRO, angulo = angulo, comprimento = d) { z -> for (m in dentro(z)) bater(m, 20f) }
            }

        else ->
            r("Areia nos Olhos", 6, AREIA, longe(LANCAMENTO, ate = 46f, uso = Uso.GRUPO), "Um punhado de areia na cara: 90% na frente, e cega por 2 s.") {
                leque(90f, 54f, 74f, Visual.SOPRO, 0.16f) { m, _ -> cegar(m, 2f) }
            } to f("Dança do Siroco", 12, AREIA, longe(PASSO, ate = 82f), "Vira vento e corta cinco vezes, de inimigo em inimigo: 58% cada corte.", movimento = true) {
                trocarDeLugar(5, 0.15f, 58f, 64f)
            }
    }

    // ---- Os cajados ------------------------------------------------------------------------------------------

    private fun cajado(a: Arma) = when (a) {
        Arma.CAJADO_DE_GALHO_VIVO ->
            r("Espinho", 4, NATUREZA, longe(LANCAR), "Um espinho comprido, que segue o alvo: 130%, e preso por 0,7 s.") {
                tiro(130f, Visual.SETA, 300f) { m, _ -> prender(m, 0.7f) }
            } to f("Roseira", 13, NATUREZA, emVolta(CRAVAR, 40f), "Uma roseira brota em volta do herói: 130%, prende por 1 s e dá um escudo de 12% da vida.") {
                roda(130f, 40f, Visual.ROSEIRA, duracao = 0.22f) { m, _ -> prender(m, 1f) }
                escudo(0.12f, 5f)
            }

        Arma.CAJADO_DOS_ELEMENTOS ->
            r("Três Centelhas", 5, FOGO, longe(LANCAR), "Uma de fogo, uma de gelo e uma de raio: 55% cada, e cada uma faz o que sabe.") {
                val alvos = repartidos(3)
                val tipos = listOf(FOGO, GELO, RAIO)
                for (i in 0 until 3) depois(i * 0.1f) {
                    tiro(55f, Visual.BOLA, 260f, alvos.getOrNull(i), tipos[i]) { m, _ ->
                        if (i == 0) queimar(m, 3f) else if (i == 1) esfriar(m, 2f) else if (m.vivo) b.danoDePostura(m, 12f)
                    }
                }
            } to f("Prisma", 12, RAIO, emVolta(ERGUER, 46f), "Três anéis abrem em volta do herói, de fogo, de gelo e de raio: 72% cada um.") {
                roda(72f, 32f, Visual.BROTA, duracao = 0.18f, elemento = FOGO) { m, _ -> queimar(m, 3f) }
                depois(0.22f) { roda(72f, 40f, Visual.BROTA, duracao = 0.18f, elemento = GELO) { m, _ -> esfriar(m, 3f) } }
                depois(0.44f) { roda(72f, 48f, Visual.RODA, duracao = 0.18f, elemento = RAIO) }
            }

        Arma.CAJADO_DA_LUA ->
            r("Estilhaço Frio", 5, GELO, longe(LANCAR), "Três estilhaços de gelo em leque: 60% cada um, e deixam lento por 3 s.") {
                for (k in -1..1) linha(60f, 108f, 9f, 330f, Visual.LASCA, desvio = k * 9f, para = true) { m, _ -> esfriar(m, 3f) }
            } to f("Granizo", 12, GELO, longe(ERGUER, uso = Uso.GRUPO), "Dez pedras de gelo caem em volta do alvo: 42% cada uma, e deixam lento.") {
                chuva(10, 42f, 14f, Visual.GRANIZO, Visual.ESTOURO_MIUDO, cada = 0.11f, atraso = 0.28f, espalha = 32f) { m, _ -> esfriar(m, 2f) }
            }

        Arma.CAJADO_DO_SOL ->
            r("Sol Rolante", 5, FOGO, longe(LANCAR), "Um sol pequeno rola pelo chão e passa por todos na linha: 130%, e queima.") {
                linha(130f, 108f, 20f, 170f, Visual.SOL_QUE_ROLA) { m, _ -> queimar(m, 4f) }
            } to f("Anel de Fogo", 12, FOGO, emVolta(ERGUER, 48f), "Um anel de fogo abre em volta do herói: 155%, e queima.") {
                roda(155f, 48f, Visual.RODA, duracao = 0.32f) { m, _ -> queimar(m, 4f) }
            }

        Arma.CAJADO_DO_DRAGAO ->
            r("Cuspida", 5, FOGO, longe(LANCAR, ate = 85f), "Três bolas de fogo em leque: 60% cada uma, e queimam.") {
                for (k in -1..1) linha(60f, 98f, 11f, 260f, Visual.BOLA, desvio = k * 14f, para = true) { m, _ -> queimar(m, 3f) }
            } to f("Asa de Fogo", 11, FOGO, longe(SOPRO, ate = 54f, uso = Uso.GRUPO), "Uma asa de chamas varre a frente: 170%, queima e empurra.") {
                leque(170f, 62f, 120f, Visual.ASA_DE_FOGO, 0.22f) { m, d ->
                    queimar(m, 4f)
                    empurrar(m, h.x, h.y, 24f, d)
                }
            }

        Arma.CAJADO_DE_CORAL ->
            r("Bolha", 5, AGUA, longe(LANCAR), "Uma bolha que segue o alvo e estoura: 125% em volta, encharca e deixa lento por 3 s.") {
                projetil(alvo, Visual.BOLHA, 170f, px, py - 6f) { m ->
                    if (m != null) roda(125f, 18f, Visual.ESTOURO_MIUDO, m.x, m.y, 0.08f) { o, _ ->
                        encharcar(o)
                        esfriar(o, 3f)
                    }
                }
            } to f("Onda do Recife", 11, AGUA, longe(ERGUER, ate = 78f, uso = Uso.GRUPO), "Uma onda larga atravessa a frente: 165%, encharca e empurra.") {
                linha(165f, 94f, 48f, 200f, Visual.MARE) { m, d ->
                    encharcar(m)
                    empurrarPara(m, angulo, 24f, d)
                }
            }

        else ->
            r("Fagulhas", 5, FOGO, longe(LANCAR), "Quatro fagulhas que procuram os inimigos: 40% cada, e queimam.") {
                for ((i, m) in repartidos(4).withIndex()) depois(i * 0.06f) { tiro(40f, Visual.BOLA, 230f, m) { o, _ -> queimar(o, 2f) } }
            } to f("Três Cometas", 12, FOGO, longe(ERGUER, uso = Uso.GRUPO), "Três cometas caem onde os inimigos estão: 100% cada um, e queimam.") {
                chuva(3, 100f, 24f, Visual.COMETA, Visual.ESTOURO_MIUDO, cada = 0.26f, atraso = 0.45f) { m, _ -> queimar(m, 4f) }
            }
    }

    // ---- Os cetros -------------------------------------------------------------------------------------------

    private fun cetro(a: Arma) = when (a) {
        Arma.BORDAO_DO_PEREGRINO ->
            r("Batida de Luz", 5, LUZ, emVolta(PANCADA, 34f), "O bordão bate no chão, e a luz abre em volta: 115%.") {
                roda(115f, 34f, Visual.PISAO)
            } to f("Pouso do Peregrino", 14, LUZ, emMim(REZA, Uso.CURA), "Um círculo de luz por 5 s: quem descansa nele cura 5% da vida por segundo.") {
                zona(h.x, h.y, 34f, 5f, 0.5f, Visual.CIRCULO) { z ->
                    if (distanciaNoChao(z.x, z.y, h.x, h.y) <= z.raio) curar(0.025f)
                    for (m in dentro(z)) if (m.especie.demonio || m.especie.mortoVivo) bater(m, 20f)
                }
            }

        Arma.CETRO_DO_SOL_NASCENTE ->
            r("Primeiro Raio", 4, LUZ, longe(LANCAR, ate = 88f), "O primeiro raio do dia, reto e rápido: 125% em todos na linha.") {
                linha(125f, 104f, 9f, 700f, Visual.JATO)
            } to f("Aurora", 13, LUZ, longe(ERGUER, ate = 52f, uso = Uso.GRUPO), "O sol nasce atrás do herói: 145% num leque largo, e cura 12% da vida.") {
                leque(145f, 60f, 130f, Visual.NASCENTE, 0.24f)
                curar(0.12f)
                impacto(h.x, h.y, 18f, Visual.CURA, forte = false)
            }

        Arma.CETRO_DA_PEROLA ->
            r("Gota de Pérola", 5, AGUA, longe(LANCAR, ate = 88f), "Uma pérola que segue o alvo: 125%, e cura 4% da vida.") {
                tiro(125f, Visual.PEROLA_MIUDA, 250f) { _, _ -> curar(0.04f) }
            } to f("Concha", 13, AGUA, emMim(REZA, Uso.DEFESA), "Fecha uma concha em volta: escudo de 22% da vida por 6 s, e 100% em quem está colado.") {
                escudo(0.22f, 6f)
                roda(100f, 34f, Visual.CONCHA)
            }

        Arma.CETRO_DA_ESTRELA ->
            r("Estrelinhas", 4, LUZ, longe(LANCAR, ate = 88f), "Três estrelas que procuram os inimigos: 48% cada uma.") {
                for ((i, m) in repartidos(3).withIndex()) depois(i * 0.08f) { tiro(48f, Visual.ESTRELINHA, 280f, m) }
            } to f("Constelação", 12, LUZ, longe(ERGUER, ate = 90f, uso = Uso.GRUPO), "Cinco estrelas caem, uma atrás da outra, onde os inimigos estão: 75% cada.") {
                chuva(5, 75f, 16f, Visual.ESTRELA_QUE_CAI, Visual.CLARAO, cada = 0.16f, atraso = 0.34f, espalha = 26f)
            }

        Arma.CETRO_DAS_ASAS ->
            r("Penas de Luz", 4, LUZ, longe(LANCAR, ate = 88f), "Três penas em leque, que atravessam: 60% cada uma.") {
                for (k in -1..1) linha(60f, 100f, 10f, 340f, Visual.PENA, desvio = k * 12f)
            } to f("Bater de Asas", 11, LUZ, longe(GRITO, ate = 54f, uso = Uso.GRUPO), "Um bater de asas sopra a frente: 130%, joga todos longe e cura 8% da vida.") {
                leque(130f, 62f, 140f, Visual.VENTO_DE_PENAS, 0.22f) { m, d -> empurrar(m, h.x, h.y, 34f, d) }
                curar(0.08f)
            }

        Arma.LANTERNA_SAGRADA ->
            r("Facho", 5, LUZ, longe(SOPRO, ate = 72f), "Um facho estreito de luz: 115%, e cega por 1,5 s.") {
                leque(115f, 84f, 32f, Visual.FACHO, 0.16f) { m, _ -> cegar(m, 1.5f) }
            } to f("Luz que Não Apaga", 13, LUZ, longe(ERGUER, ate = 80f, uso = Uso.GRUPO), "Uma luz acesa no chão por 4 s: 50% por segundo, e nenhum demônio corre nela.") {
                zona(px, py, 38f, 4f, 0.5f, Visual.CIRCULO) { z ->
                    for (m in dentro(z)) {
                        bater(m, 25f)
                        if (m.especie.demonio) m.lento = max(m.lento, 0.8f)
                    }
                }
            }

        else ->
            r("Pétalas", 5, NATUREZA, longe(LANCAR, ate = 88f), "Cinco pétalas que procuram os inimigos: 30% cada, e cada uma cura 1% da vida.") {
                for ((i, m) in repartidos(5).withIndex()) depois(i * 0.06f) { tiro(30f, Visual.PETALA, 220f, m) { _, _ -> curar(0.01f) } }
            } to f("Lótus Aberta", 14, NATUREZA, emMim(REZA, Uso.CURA), "Uma flor de luz abre embaixo do herói: cura 22% da vida, e dá 105% em volta.") {
                curar(0.22f)
                roda(105f, 40f, Visual.LOTUS, duracao = 0.24f)
            }
    }

    // ---- Os grimórios ----------------------------------------------------------------------------------------

    private fun grimorio(a: Arma) = when (a) {
        Arma.LIVRO_DE_FIVELAS ->
            r("Folha Cortante", 4, TREVAS, longe(LANCAR, ate = 88f), "Três páginas soltas, que cortam e atravessam: 60% cada uma.") {
                for (k in -1..1) linha(60f, 100f, 10f, 300f, Visual.FOLHA, desvio = k * 11f)
            } to f("Fivelada", 12, TREVAS, longe(ERGUER, ate = 82f, uso = Uso.GRUPO), "Cintas de couro prendem até 3 inimigos por 2 s: 120% em cada um.") {
                for (m in repartidos(3, 46f).distinct()) {
                    bater(m, 120f)
                    prender(m, 2f)
                    marca(m, 2f, Visual.GRILHOES)
                }
            }

        Arma.GRIMORIO_DO_OLHO ->
            r("Piscadela", 4, TREVAS, longe(LANCAR, ate = 95f), "O olho pisca, e um raio negro sai dele: 130% em todos na linha.") {
                linha(130f, 112f, 9f, 800f, Visual.JATO)
            } to f("Cem Olhos", 13, TREVAS, longe(ERGUER, ate = 85f, uso = Uso.GRUPO), "Olhos abrem no chão por 4 s: 45% por segundo, e quem eles veem leva 20% a mais.") {
                zona(px, py, 38f, 4f, 0.5f, Visual.CEM_OLHOS) { z ->
                    for (m in dentro(z)) {
                        marcar(m, 1.5f, 0.2f)
                        bater(m, 22.5f)
                    }
                }
            }

        Arma.GRIMORIO_ACORRENTADO ->
            r("Elo", 5, TREVAS, longe(LANCAR, ate = 88f), "Uma corrente sai do livro: 130% no primeiro da linha, e preso por 1,5 s.") {
                linha(130f, 100f, 12f, 420f, Visual.ELO, para = true) { m, _ -> prender(m, 1.5f) }
            } to f("Bola e Corrente", 11, TREVAS, longe(LANCAMENTO, ate = 78f), "Uma bola de ferro enorme cai no alvo: 200% em volta, e atordoa por 1 s.") {
                cai(200f, px, py, 28f, 0.42f, Visual.BOLA_DE_FERRO, Visual.BOLA_CAIDA, daMao = true, forte = true) { m, _ -> atordoar(m, 1f) }
            }

        Arma.GRIMORIO_DO_ECLIPSE ->
            r("Sombra Breve", 5, TREVAS, longe(LANCAR, ate = 88f), "Uma seta de sombra: 120%, e um quarto do dano volta como vida.") {
                tiro(120f, Visual.SETA, 300f) { _, d -> drenar(d, 0.25f) }
            } to f("Lua Negra", 12, TREVAS, longe(ERGUER, ate = 85f, uso = Uso.GRUPO), "Uma lua preta puxa todos para baixo dela e cai: 185% em volta.") {
                val x = px
                val y = py
                for (i in 0 until 6) depois(i * 0.1f) {
                    for (m in u.vivos()) if (distanciaNoChao(x, y, m.x, m.y) <= 46f) puxar(m, x, y, 3.5f)
                }
                cai(185f, x, y, 34f, 0.66f, Visual.LUA_QUE_CAI, Visual.CLARAO, forte = true)
            }

        Arma.GRIMORIO_DE_ESCAMAS ->
            r("Cuspe de Sombra", 5, TREVAS, longe(LANCAR, ate = 88f), "Uma bola de sombra que estoura: 115% em volta, e todos batem 20% mais fraco por 4 s.") {
                projetil(alvo, Visual.BOLA, 260f, px, py - 6f) { m ->
                    if (m != null) roda(115f, 20f, Visual.ESTOURO_MIUDO, m.x, m.y, 0.1f) { o, _ -> enfraquecer(o, 4f, 0.2f) }
                }
            } to f("Cauda de Sombra", 11, TREVAS, emVolta(GIRO, 44f), "Uma cauda de sombra varre em volta: 160%, e joga todos longe.") {
                roda(160f, 44f, Visual.CAUDA, duracao = 0.2f) { m, d -> empurrar(m, h.x, h.y, 26f, d) }
            }

        Arma.GRIMORIO_DO_CORVO ->
            r("Bicada", 5, TREVAS, longe(LANCAR, ate = 90f), "Um corvo sai do livro e bica o alvo três vezes: 48% cada.") {
                projetil(alvo, Visual.CORVO_MIUDO, 240f, px, py - 6f) { m ->
                    if (m != null) golpes(m, 3, 0.18f, Visual.BICADA, prende = false) { o, _ -> bater(o, 48f) }
                }
            } to f("Voo Rasante", 12, TREVAS, longe(ERGUER, ate = 88f, uso = Uso.GRUPO), "Um bando de corvos atravessa a frente: 165%, e cega por 1,5 s.") {
                linha(165f, 112f, 42f, 210f, Visual.BANDO) { m, _ -> cegar(m, 1.5f) }
            }

        else ->
            r("Raiz Faminta", 5, NATUREZA, longe(CRAVAR, ate = 85f), "Raízes negras sobem no alvo: 120%, preso por 1 s, e 20% do dano volta como vida.") {
                roda(120f, 17f, Visual.BROTA, px, py, 0.12f) { m, d ->
                    prender(m, 1f)
                    drenar(d, 0.2f)
                }
            } to f("Muda Sombria", 13, NATUREZA, longe(ARMAR, ate = 75f, uso = Uso.GRUPO), "Planta uma flor carnívora perto do alvo por 5 s: ela morde seis vezes, com 60%.") {
                zona(px, py + 3f, 38f, 5f, 0.83f, Visual.PLANTA) { z ->
                    dentro(z).minByOrNull { distanciaNoChao(z.x, z.y, it.x, it.y) }?.let { m ->
                        impactoMiudo(m, 15f, Visual.MORDIDA_MIUDA)
                        bater(m, 60f)
                    }
                }
            }
    }
}
