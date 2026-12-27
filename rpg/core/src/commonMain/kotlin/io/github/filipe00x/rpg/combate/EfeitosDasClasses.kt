package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.combate.Elemento.FISICO
import io.github.filipe00x.rpg.combate.Elemento.FOGO
import io.github.filipe00x.rpg.combate.Elemento.GELO
import io.github.filipe00x.rpg.combate.Elemento.LUZ
import io.github.filipe00x.rpg.combate.Elemento.RAIO
import io.github.filipe00x.rpg.combate.Elemento.SANGUE
import io.github.filipe00x.rpg.combate.Elemento.TREVAS
import io.github.filipe00x.rpg.combate.Elemento.VENENO
import io.github.filipe00x.rpg.combate.GestoDaLuta.ARMAR
import io.github.filipe00x.rpg.combate.GestoDaLuta.CORTE
import io.github.filipe00x.rpg.combate.GestoDaLuta.CRAVAR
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
import io.github.filipe00x.rpg.combate.GestoDaLuta.TIRO
import io.github.filipe00x.rpg.combate.GestoDaLuta.TIRO_PARA_CIMA
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * O que cada uma das 60 habilidades das classes faz na luta, pelo nome dela. O texto fica em [Habilidades]; aqui ficam o
 * gesto, a forma e o efeito, escritos com os mesmos [LancesDaHabilidade] das armas.
 */
internal object EfeitosDasClasses {
    fun de(h: HabilidadeDaClasse): Coreografia = TODAS[h.nome] ?: if (h.espaco == EspacoDeHabilidade.SIMPLES) GENERICA_SIMPLES else GENERICA_FORTE

    /** Se a habilidade tem o efeito dela (as dos dragões, que ainda não entram na luta, usam o genérico). */
    fun tem(nome: String) = nome in TODAS

    private fun e(elemento: Elemento, jeito: Jeito, efeito: LancesDaHabilidade.(Int) -> Unit) =
        Coreografia(elemento, jeito.gestos, jeito.alcance, jeito.uso, jeito.avanca, jeito.preparo, efeito)

    private val GENERICA_SIMPLES by lazy { e(FISICO, perto(CORTE)) { no(130f, Visual.TALHO, 18f) } }
    private val GENERICA_FORTE by lazy { e(FISICO, emVolta(PANCADA, 36f)) { roda(160f, 36f, Visual.PISAO) } }

    private val TODAS: Map<String, Coreografia> by lazy {
        mapOf(
            // ---- Espadachim ----
            "Corte Duplo" to e(FISICO, perto(CORTE, REVES)) { no(70f, Visual.TALHO, 18f) },
            "Investida" to e(FISICO, longe(INVESTIDA, ate = 82f)) { avancar(120f, 86f, 20f, Visual.AVANCO, alem = 4f) { m, _ -> sangrar(m) } },
            "Talho" to e(SANGUE, perto(CORTE)) { no(110f, Visual.TALHO, 20f) { m, _ -> sangrar(m) } },
            "Guarda Alta" to e(FISICO, emMim(ERGUER, Uso.DEFESA)) { reforcar(Reforco.GUARDA_ALTA, 2f) },
            "Corte Giratório" to e(FISICO, emVolta(GIRO, 32f)) { roda(80f, 32f, Visual.RODA) },
            "Golpe Preciso" to e(FISICO, perto(ESTOCADA)) { no(250f, Visual.CRUZ, 20f, certo = true) },

            // ---- Lanceiro ----
            "Estocada" to e(FISICO, perto(ESTOCADA, alcance = 44f)) {
                faixa(h.x, h.y, angulo, 62f, 12f, 560f, Visual.ESTOQUE) { m, _ -> semDefesa(m) { bater(m, 140f) } }
            },
            "Salto" to e(FISICO, longe(SALTO, ate = 74f, uso = Uso.GRUPO)) { saltarNoAlvo(30f) { roda(200f, 32f, Visual.PISAO) } },
            "Perfurar Fileira" to e(FISICO, longe(ESTOCADA, ate = 88f)) { linha(100f, 104f, 14f, 560f, Visual.ESTOQUE) },
            "Muralha de Lanças" to e(FISICO, emMim(CRAVAR, Uso.DEFESA)) { reforcar(Reforco.LANCAS, 3f) },
            "Quebra-Guarda" to e(FISICO, perto(PANCADA)) {
                no(100f, Visual.ESTOURO_MIUDO, 16f) { m, _ ->
                    desproteger(m, 6f)
                    if (m.vivo) b.danoDePostura(m, 10f)
                }
            },
            "Varredura" to e(FISICO, emVolta(GIRO, 36f)) { roda(150f, 36f, Visual.RODA) { m, d -> empurrar(m, h.x, h.y, 40f, d) } },

            // ---- Guerreiro ----
            "Golpe Brutal" to e(FISICO, perto(PANCADA)) { no(160f, Visual.PISAO, 18f) { m, _ -> if (m.vivo) b.danoDePostura(m, 10f) } },
            "Racha-Crânio" to e(FISICO, longe(SALTO, ate = 82f)) {
                saltarNoAlvo(24f) { no(180f, Visual.PISAO, 22f) { m, _ -> atordoar(m, 1.5f) } }
            },
            "Sede de Sangue" to e(SANGUE, perto(CORTE)) { no(120f, Visual.GARRA, 18f) { _, d -> drenar(d, 0.5f) } },
            "Rodopio" to e(FISICO, emVolta(GIRO, 32f)) {
                zona(h.x, h.y, 32f, 2f, 0.5f, Visual.RODOPIO, noHeroi = true) { z -> for (m in dentro(z)) bater(m, 60f) }
            },
            "Corte Baixo" to e(FISICO, perto(REVES)) { no(110f, Visual.TALHO, 17f) { m, _ -> esfriar(m, 3f) } },
            "Grito de Guerra" to e(SANGUE, emMim(GRITO, Uso.DEFESA)) {
                reforcar(Reforco.GRITO, 8f)
                impacto(h.x, h.y, 34f, Visual.GRITO, forte = false)
            },

            // ---- Guardião ----
            "Golpe de Escudo" to e(FISICO, perto(INVESTIDA)) { no(100f, Visual.ESTOURO_MIUDO, 15f) { m, _ -> atordoar(m, 1f) } },
            "Carga de Escudo" to e(FISICO, longe(INVESTIDA, ate = 90f)) {
                avancar(80f, 94f, 24f, Visual.AVANCO, alem = 0f) { m, d ->
                    empurrar(m, h.x, h.y, 30f, d)
                    atordoar(m, 1f)
                }
            },
            "Martelada" to e(FISICO, perto(PANCADA)) { no(150f, Visual.PISAO, 18f) { m, _ -> enfraquecer(m, 5f, 0.2f) } },
            "Fortaleza" to e(FISICO, emMim(ERGUER, Uso.DEFESA)) { reforcar(Reforco.FORTALEZA, 4f) },
            "Eco do Escudo" to e(FISICO, emVolta(PANCADA, 32f)) { roda(70f, 32f, Visual.GRITO) { m, _ -> esfriar(m, 2f) } },
            "Terremoto" to e(FISICO, emVolta(PANCADA, 44f)) {
                b.tremer(3f, 0.4f)
                roda(150f, 44f, Visual.PISAO, duracao = 0.24f) { m, _ -> atordoar(m, 1.5f) }
            },

            // ---- Arqueiro ----
            "Tiro Certeiro" to e(FISICO, longe(TIRO, ate = 110f)) { tiro(150f, Visual.FLECHA_MIUDA, 420f) },
            "Salto para Trás" to e(FISICO, longe(RECUO, ate = 95f)) {
                recuar(50f)
                tiro(120f, Visual.FLECHA_MIUDA, 380f)
            },
            "Flecha Envenenada" to e(VENENO, longe(TIRO, ate = 110f)) { tiro(100f, Visual.SETA, 340f) { m, _ -> envenenar(m) } },
            "Chuva de Flechas" to e(FISICO, longe(TIRO_PARA_CIMA, ate = 105f, uso = Uso.GRUPO)) {
                zona(px, py, 32f, 3f, 0.5f, Visual.CHUVA) { z -> for (m in dentro(z)) bater(m, 35f) }
            },
            "Tiro Triplo" to e(FISICO, longe(TIRO, ate = 100f)) {
                for (k in -1..1) linha(70f, 116f, 9f, 420f, Visual.FLECHA_MIUDA, desvio = k * 13f, para = true)
            },
            "Tiro Mirado" to e(FISICO, longe(TIRO, ate = 115f, preparo = 1f)) { tiro(300f, Visual.FLECHA_MIUDA, 620f, certo = true) },

            // ---- Caçador ----
            "Marca do Caçador" to e(FISICO, longe(TIRO)) {
                tiro(80f, Visual.VIROTE_MIUDO, 440f) { m, _ ->
                    marcar(m, 8f, 0.25f)
                    if (m.vivo) marca(m, 8f, Visual.RETICULO)
                }
            },
            "Armadilha de Ferro" to e(FISICO, longe(ARMAR, ate = 70f)) {
                val (x, y) = adiante(max(16f, distanciaNoChao(h.x, h.y, px, py) * 0.5f))
                armar(x, y, 13f, 15f, Visual.ARMADILHA) { ax, ay -> roda(80f, 13f, Visual.MORDIDA_MIUDA, ax, ay, 0.06f, forte = false) { m, _ -> prender(m, 2f) } }
            },
            "Virote Explosivo" to e(FOGO, longe(TIRO)) {
                projetil(alvo, Visual.VIROTE_MIUDO, 420f, px, py - 6f) { m ->
                    if (m != null) {
                        val x = m.x
                        val y = m.y
                        bater(m, 120f)
                        onda(x, y, 24f, Visual.ESTOURO_MIUDO, duracao = 0.1f, resto = 0f) { o -> if (o !== m) bater(o, 60f) }
                    }
                }
            },
            "Rolamento com Rede" to e(FISICO, longe(RECUO, ate = 85f)) {
                recuar(45f)
                cai(40f, px, py, 20f, 0.4f, Visual.REDE, Visual.ESTOURO_MIUDO, daMao = true) { m, _ -> prender(m, 2f) }
            },
            "Tiro na Fraqueza" to e(FISICO, longe(TIRO)) { tiro(if ((alvo?.marcado ?: 0f) > 0f) 250f else 150f, Visual.VIROTE_MIUDO, 480f) },
            "Campo Minado" to e(FOGO, emMim(ARMAR, Uso.DEFESA)) {
                for (k in 0 until 3) {
                    val (x, y) = adiante(26f, k * 120f)
                    armar(x, y, 12f, 10f, Visual.MINA) { ax, ay -> roda(120f, 22f, Visual.ESTOURO_MIUDO, ax, ay, 0.1f, forte = false) }
                }
            },

            // ---- Assassino ----
            "Golpe Furtivo" to e(FISICO, perto(ESTOCADA)) { no(if (alvo?.jaAtacou == false) 250f else 150f, Visual.CRUZ, 16f) },
            "Passo Sombrio" to e(TREVAS, longe(PASSO, ate = 80f)) {
                alvo?.let { m ->
                    val d = m.raio + 10f
                    aparecer(m.x + cos(angulo) * d, m.y + sin(angulo) * d * Aviso.ACHATAMENTO)
                    b.virarPara(m)
                    h.critico = true
                }
            },
            "Lâmina Venenosa" to e(VENENO, perto(CORTE)) {
                no(90f, Visual.TALHO, 18f) { m, _ ->
                    envenenar(m)
                    ferida(m, 14f, 6f, TipoDeNumero.VENENO)
                }
            },
            "Sombra" to e(TREVAS, emMim(PASSO, Uso.DEFESA)) {
                impacto(h.x, h.y, 16f, Visual.SUMICO, forte = false)
                reforcar(Reforco.SOMBRA, 3f)
                h.critico = true
            },
            "Leque de Facas" to e(FISICO, longe(LANCAMENTO, ate = 85f, uso = Uso.GRUPO)) {
                for (k in -2..2) linha(50f, 92f, 9f, 380f, Visual.FACA_MIUDA, desvio = k * 15f, para = true)
            },
            "Executar" to e(FISICO, perto(CORTE)) {
                val m = alvo
                val forte = m != null && (m.especie.papel == Papel.ELITE || m.especie.papel == Papel.CHEFE)
                if (m != null && !forte && m.especie.papel != Papel.BRUTO && m.vida < m.vidaMax * 0.2f && distanciaNoChao(h.x, h.y, m.x, m.y) <= 44f + m.raio) {
                    impacto(m.x, m.y, 20f, Visual.CRUZ, forte = false, angulo = angulo)
                    b.ferir(m, m.vida, critico = true)
                } else {
                    no(if (forte) 300f else 150f, Visual.CRUZ, 20f)
                }
            },

            // ---- Mago Elemental ----
            "Bola de Fogo" to e(FOGO, longe(LANCAR)) {
                projetil(alvo, Visual.BOLA, 260f, px, py - 6f) { m -> if (m != null) roda(150f, 14f, Visual.ESTOURO_MIUDO, m.x, m.y, 0.08f) { o, _ -> queimar(o, 3f) } }
            },
            "Teleporte" to e(GELO, emMim(PASSO, Uso.DEFESA)) {
                val x = h.x
                val y = h.y
                aparecer(x + cos(fuga) * 60f, y + sin(fuga) * 60f * Aviso.ACHATAMENTO)
                roda(80f, 28f, Visual.BROTA, x, y) { m, _ -> esfriar(m, 2f) }
            },
            "Lança de Gelo" to e(GELO, longe(LANCAR)) { linha(130f, 108f, 11f, 380f, Visual.LASCA) { m, _ -> esfriar(m, 2f) } },
            "Muralha de Fogo" to e(FOGO, longe(ERGUER, ate = 85f, uso = Uso.GRUPO)) {
                val (cx, cy) = adiante(max(14f, distanciaNoChao(h.x, h.y, px, py) - 6f))
                val a = angulo + PI.toFloat() / 2f
                zona(cx - cos(a) * 30f, cy - sin(a) * 30f * Aviso.ACHATAMENTO, 9f, 4f, 0.5f, Visual.MURO, angulo = a, comprimento = 60f) { z ->
                    for (m in dentro(z)) {
                        bater(m, 30f)
                        queimar(m, 2f)
                    }
                }
            },
            "Corrente Elétrica" to e(RAIO, longe(LANCAR, uso = Uso.GRUPO)) {
                val feitos = mutableSetOf<Inimigo>()
                cadeia(4, 0.09f, false, Visual.FAISCA, { i, ultimo ->
                    (if (i == 0) alvo else u.vivos().filter { it !in feitos && ultimo != null && distanciaNoChao(ultimo.x, ultimo.y, it.x, it.y) <= 50f + it.raio }
                        .minByOrNull { distanciaNoChao(ultimo!!.x, ultimo.y, it.x, it.y) })?.also { feitos += it }
                }) { m, _ -> bater(m, 90f) }
            },
            "Nevasca" to e(GELO, longe(ERGUER, uso = Uso.GRUPO)) {
                zona(px, py, 44f, 4f, 0.5f, Visual.CHUVA) { z ->
                    for (m in dentro(z)) {
                        bater(m, 30f)
                        if (m.vivo) m.lento = max(m.lento, 0.7f)
                        if (b.sorte.nextFloat() < 0.1f) congelar(m, 1.5f)
                    }
                }
            },

            // ---- Clérigo ----
            "Luz Sagrada" to e(LUZ, longe(LANCAR, ate = 90f)) { cai(140f, px, py, 14f, 0.14f, Visual.VIROTE_DE_LUZ, Visual.CLARAO) },
            "Cura" to e(LUZ, emMim(REZA, Uso.CURA)) {
                curar(0.35f)
                h.queimando = 0f
                impacto(h.x, h.y, 26f, Visual.CURA)
            },
            "Prece" to e(LUZ, emMim(REZA, Uso.CURA)) {
                curar(0.1f)
                impacto(h.x, h.y, 18f, Visual.CURA, forte = false)
                reforcar(Reforco.PRECE, 4f)
            },
            "Passo de Luz" to e(LUZ, emMim(PASSO, Uso.DEFESA)) {
                aparecer(h.x + cos(fuga) * 42f, h.y + sin(fuga) * 42f * Aviso.ACHATAMENTO)
                h.invulneravel = max(h.invulneravel, 1f)
            },
            "Lança de Luz" to e(LUZ, longe(LANCAR, ate = 90f)) { linha(120f, 104f, 9f, 640f, Visual.JATO) },
            "Julgamento" to e(LUZ, longe(ERGUER, ate = 88f, uso = Uso.GRUPO)) {
                cai(220f, px, py, 36f, 0.45f, Visual.LANCA_QUE_CAI, Visual.CLARAO, forte = true) { m, _ -> if (m.especie.demonio) atordoar(m, 1.5f) }
            },

            // ---- Mago das Sombras ----
            "Toque Sombrio" to e(TREVAS, longe(LANCAR, ate = 90f)) { tiro(120f, Visual.SETA, 300f) { _, d -> drenar(d, 0.3f) } },
            "Praga" to e(TREVAS, longe(ERGUER, ate = 88f, uso = Uso.GRUPO)) {
                zona(px, py, 38f, 6f, 0.5f, Visual.NUVEM) { z -> for (m in dentro(z)) bater(m, 25f) }
            },
            "Maldição da Fraqueza" to e(TREVAS, longe(LANCAR, ate = 90f)) { tiro(60f, Visual.BOLA, 260f) { m, _ -> enfraquecer(m, 8f, 0.3f) } },
            "Forma de Névoa" to e(TREVAS, emMim(PASSO, Uso.DEFESA)) {
                impacto(h.x, h.y, 16f, Visual.SUMICO, forte = false)
                reforcar(Reforco.NEVOA, 1.5f)
            },
            "Seta Sombria" to e(TREVAS, longe(LANCAR, ate = 90f)) {
                for ((i, m) in repartidos(3, 90f).withIndex()) depois(i * 0.07f) { tiro(60f, Visual.SETA, 280f, m) }
            },
            "Medo" to e(TREVAS, emVolta(GRITO, 46f)) {
                onda(h.x, h.y, 46f, Visual.GRITO, duracao = 0.24f, resto = 0f) { m ->
                    marcar(m, 2f, 0.2f)
                    assustar(m, 2f)
                }
            },
        )
    }

    /** [acao] com a defesa de [m] em zero. */
    private fun semDefesa(m: Inimigo, acao: () -> Unit) {
        m.semDefesa = true
        acao()
        m.semDefesa = false
    }
}
