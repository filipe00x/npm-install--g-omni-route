package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.molde
import io.github.filipe00x.rpg.arte.peca
import io.github.filipe00x.rpg.combate.CadeiaDaUlt
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.FaixaDaUlt
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.QuedaDaUlt
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.CenaDaUlt.Companion.ACH
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/** A cena da ult da arma do herói: cada uma das 71 armas chama a sua coisa gigante. */
internal fun cenaDa(m: MesaDaUlt): CenaDaUlt = CenaDaUlt(m).apply {
    when (arma.tipo) {
        TipoDeArma.ESPADA -> espadas()
        TipoDeArma.LANCA -> lancas()
        TipoDeArma.MACHADO -> machados()
        TipoDeArma.MARTELO -> martelos()
        TipoDeArma.ARCO -> arcos()
        TipoDeArma.BESTA -> bestas()
        TipoDeArma.ADAGAS -> adagas()
        TipoDeArma.CAJADO -> cajados()
        TipoDeArma.CETRO -> cetros()
        TipoDeArma.GRIMORIO -> grimorios()
    }
}

private val PI_F = PI.toFloat()

// ---- Espadachim -------------------------------------------------------------------------------------------

private fun CenaDaUlt.espadas() {
    when (arma) {
        // Riposta: a espada-mãe se ergue e duas gêmeas cruzam atrás dela.
        Arma.ESPADA_DA_VANGUARDA -> {
            atras { p, x, y, k, t ->
                fachos(p, x, y - 46f, k, t)
                runas(p, x, y, k, t)
                for (s in -1..1 step 2) Gigantes.arma(p, arma, cs, x + s * 13f, y - 2f, s * 0.62f * Cinema.suave(k), 0.68f * k, s > 0, k)
                erguida(p, x, y, k, escala = 0.92f)
            }
            porCima { p, t -> cruz(p, h.x, h.y - 12f, t, 130f) }
        }
        // Corte do Horizonte: um fio de luz atravessa a tela inteira, e o mundo racha nele.
        Arma.ESPADA_LONGA -> {
            dura = 1.25f
            fundo = 0.7f
            racha = { t -> 5f * (1f - Cinema.macio(Cinema.fase(t, 0.06f, 0.46f))) }
            atras { p, x, y, k, t ->
                Gigantes.risco(p, v.cx, y - 11f, 0f, v.largura * 1.6f * k, 1.6f + 1.2f * sin(t * 40f), 1f, cs)
                runas(p, x, y, k, t, 42f, 8)
                erguida(p, x, y, k, vai = -lado * 1.9f, escala = 1.05f)
            }
            porCima { p, t ->
                val g = 11f * (1f - Cinema.fase(t, 0.1f, 0.5f))
                Gigantes.risco(p, v.cx, h.y - 11f, 0f, v.largura * 1.8f, g, 1f, cs)
            }
        }
        // Lua Cheia: a lua nasce atrás do herói e o sabre corta contra ela.
        Arma.SABRE_CRESCENTE -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                estrelas(p, k, t, 22)
                lua(p, x, y, k, 50f)
                erguida(p, x, y, k, angulo = -lado * 0.25f, vai = -lado * 1.8f, escala = 0.9f)
            }
            chao { p, t -> if (t < 1.2f) lua(p, h.x, h.y, 1f - Cinema.fase(t, 0.55f, 1.2f), 50f) }
        }
        // Coluna Solar: um sol no alto e a espada gigante pendurada, que crava no chão.
        Arma.FLAMBERGA_SOLAR -> {
            dura = 1.25f
            atras { p, x, y, k, t ->
                val topo = v.y0 + 30f
                fachos(p, x, topo, k, t, 150f, 16, cs[3], 95)
                Gigantes.sol(p, x, topo, 19f * Cinema.suave(k), t, cs)
                runas(p, x, y, k, t, 44f, 8)
                paraBaixo(p, x, y, 22f + 60f * (1f - Cinema.suave(k)) + 16f * Cinema.macio(puxa), 0.9f, k)
            }
            chao { p, t -> if (t < 1f) paraBaixo(p, h.x, h.y, -9f, 0.9f, 1f - Cinema.fase(t, 0.6f, 1f)) }
        }
        // Mordida do Dragão: a cabeça vermelha aparece atrás do herói e abre a boca.
        Arma.PRESA_DE_DRAGAO -> atras { p, x, y, k, t ->
            adiante = -10f
            Colossos.chamas(p, x, y + 5f, 36f * k, 52f * k, t, cs, 3)
            runas(p, x, y, k, t, 34f, 5)
            Colossos.dragao(p, x - lado * (6f + 14f * puxa), y - 40f + 14f * (1f - k), lado, k * (0.35f + 0.65f * puxa) + 0.06f * sin(t * 9f), 0.95f * k, cs, k)
        }
        // Dança das Lâminas: a rapieira gigante e os riscos que se cruzam no ar.
        Arma.RAPIEIRA_DO_CORSARIO -> {
            fundo = 0.72f
            dura = 1.7f
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 56f, 5)
                for (i in 0 until 7) {
                    val s = Cinema.fase(t, 0.05f + i * 0.06f, 0.17f + i * 0.06f)
                    if (s <= 0f) continue
                    val a = 0.35f + i * 0.45f
                    Gigantes.risco(p, x + cos(i * 2.4f) * 20f, y - 34f + sin(i * 2.4f) * 16f, a, 120f, 3.4f - 1.6f * s, s, cs)
                }
                erguida(p, x, y, k, angulo = lado * 0.5f, vai = lado * 1.1f)
            }
            porCima { p, t -> fimDaCadeia(p, t, 74f) }
        }
        // Corte Vulcânico: o chão já racha na carga, e a lâmina negra cai da altura da tela.
        Arma.LAMINA_DE_OBSIDIANA -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k, 0.6f)
                Gigantes.rachaduras(p, x, y, 52f, k, 0.6f + 0.4f * sin(t * 14f), cs, 5, 10)
                Colossos.chamas(p, x, y + 4f, 30f * k, 26f * k, t, cs, 2)
                paraBaixo(p, x, y, 24f + 60f * (1f - Cinema.suave(k)) + 20f * Cinema.macio(puxa), 1f, k)
            }
            chao { p, t -> if (t < 1f) paraBaixo(p, h.x, h.y, -12f, 1f, 1f - Cinema.fase(t, 0.6f, 1f)) }
        }
        else -> padrao()
    }
}

/** Dois riscos em cruz torta sobre ([x], [y]): o golpe que abre os reforços de lâmina. */
private fun CenaDaUlt.cruz(p: Pincel, x: Float, y: Float, t: Float, comprimento: Float) {
    if (t > 0.34f) return
    for (i in 0..1) {
        val s = t - i * 0.06f
        if (s < 0f) continue
        Gigantes.risco(p, x, y, if (i == 0) 0.62f else -0.78f, comprimento, 14f * (1f - Cinema.fase(s, 0.05f, 0.26f)), Cinema.fase(s, 0f, 0.05f).coerceAtLeast(0.3f), cs)
    }
}

/** O estouro no fim de uma dança: todos os riscos do caminho brilham ao mesmo tempo no último alvo. */
private fun CenaDaUlt.fimDaCadeia(p: Pincel, t: Float, raio: Float) {
    val c = u.pecas.firstOrNull { it is CadeiaDaUlt } as? CadeiaDaUlt ?: return
    if (t < 0f || c.caminho.isEmpty()) return
    val falta = c.duracao - c.idade
    if (falta > 0.24f || c.caminho.size < 2) return
    val k = 1f - falta / 0.24f
    val (x, y) = c.caminho.last()
    Gigantes.estrelao(p, x, y, raio * (0.5f + 0.5f * Cinema.suave(k)) * (1f - 0.5f * k), 14, 0.3f, Paleta.BRANCO, cs[4])
}

/** O que serve para qualquer arma: os fachos, as runas e a arma gigante. */
private fun CenaDaUlt.padrao() = atras { p, x, y, k, t ->
    fachos(p, x, y - 46f, k, t)
    runas(p, x, y, k, t)
    erguida(p, x, y, k)
}

// ---- Lanceiro ---------------------------------------------------------------------------------------------

private fun CenaDaUlt.lancas() {
    when (arma) {
        // Revirar o Feno: um redemoinho de palha com o forcado gigante no meio, e os fardos voando.
        Arma.FORCADO -> {
            atras { p, x, y, k, t ->
                Colossos.tornado(p, x, y + 4f, 104f * k, 38f * k, t, cs, 0.55f)
                erguida(p, x, y, k, vai = -lado * 1.6f)
            }
            naFrente { p, x, y, k, t -> sobem(p, x, y, 40f, 90f, t, k, 26) { px, py, g, i -> folha(p, px, py, g, 4f, cs[4], cs[2 + i % 2]) } }
            porCima { p, t ->
                if (t > 1.1f) return@porCima
                val some = 1f - Cinema.fase(t, 0.55f, 1.1f)
                Colossos.tornado(p, h.x, h.y + 4f, 118f, 46f + 18f * Cinema.suave(Cinema.fase(t, 0f, 0.3f)), t * 1.4f, cs, 0.8f * some)
                val fardo = Construcoes.FENO
                for (i in 0 until 5) {
                    val a = i * Cinema.VOLTA / 5f + 0.5f
                    val d = 18f + 118f * t
                    val sobe = 150f * t - 210f * t * t
                    p.peca(fardo, fardo.largura / 2f, fardo.altura / 2f, h.x + cos(a) * d, h.y + sin(a) * d * ACH - 10f - max(0f, sobe), t * 9f + i, 0.9f, 0.9f, false, some)
                }
            }
        }
        // Carga do Javali: o espírito cava o chão atrás do herói.
        Arma.LANCA_DE_JAVALI -> atras { p, x, y, k, t ->
            val cava = abs(sin(t * 11f)) * 3f
            val vira = if (cos(u.angulo) < 0f) -1f else 1f
            runas(p, x, y, k, t, 44f, 5)
            p.molde(Criaturas.JAVALI, cs, x - vira * (10f + 16f * puxa) + vira * cava, y - 33f + cava * 0.4f, vira * (0.1f - 0.16f * puxa), 1.25f * Cinema.mola(k), vira < 0f, k)
            Gigantes.poeirao(p, x - vira * 34f, y + 2f, 22f, (t * 1.4f) % 0.5f, 0.5f, Gigantes.POEIRA, (t * 2.8f).toInt(), 9)
        }
        // Lança Celeste: a lança do tamanho da tela, deitada na mira, com os anéis que a apontam.
        Arma.LANCA_DE_GUERRA -> {
            fundo = 0.66f
            atras { p, x, y, k, t ->
                val a = naTela
                val ux = cos(a)
                val uy = sin(a)
                val ate = Gigantes.alcance(arma) * 1.1f
                val recua = 26f * Cinema.macio(puxa) + 40f * (1f - Cinema.suave(k))
                fachos(p, x, y - 26f, k, t, 90f)
                Gigantes.risco(p, x + ux * 90f, y - 26f + uy * 90f, a, 280f * k, 2.4f, 1f, cs)
                Gigantes.arma(p, arma, cs, x - ux * (ate * 0.45f + recua), y - 26f - uy * (ate * 0.45f + recua), a + PI_F / 2f, 1.1f, false, k)
                for (i in 0..2) anelDeRunas(p, x + ux * (26f + i * 24f), y - 26f + uy * (26f + i * 24f), a, (15f - i * 3f) * Cinema.suave(Cinema.fase(k, 0.2f * i, 0.6f + 0.2f * i)), t)
            }
        }
        // Roda da Lua: a lua acima e a glaive que já gira.
        Arma.GLAIVE_LUNAR -> {
            dura = 1.6f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                estrelas(p, k, t, 20)
                lua(p, x, y, k, 44f, 62f)
                Gigantes.armaSolta(p, arma, cs, x, y - 34f, t * (3f + 10f * k), 0.95f * Cinema.mola(k), k)
            }
            chao { p, t -> if (t < 3f) lua(p, h.x, h.y, 1f - Cinema.fase(t, 2.2f, 3f), 44f, 62f) }
        }
        // Lança do Trovão: a tempestade fecha no alto e os raios procuram a ponta da lança.
        Arma.LANCA_DOS_RAIOS -> {
            dura = 1.5f
            fundo = 0.68f
            atras { p, x, y, k, t ->
                nuvens(p, k, t)
                runas(p, x, y, k, t, 36f, 8)
                erguida(p, x, y, k)
                paraRaios(p, x, y - 6f - Gigantes.alcance(arma) * 0.96f, k, t)
            }
            porCima { p, t -> if (t < 1.3f) nuvens(p, 1f - Cinema.fase(t, 0.8f, 1.3f), t) }
        }
        // Mergulho do Dragão: o dragão de fogo olha por cima do herói antes de subir com ele.
        Arma.LANCA_DRAGAO -> {
            dura = 1.6f
            adiante = -4f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k, 0.55f)
                Colossos.chamas(p, x, y + 5f, 46f * k, 66f * k, t, cs, 4)
                Colossos.dragao(p, x - lado * 4f, y - 52f + 26f * (1f - k), lado, 0.25f + 0.75f * puxa + 0.08f * sin(t * 10f), 1.05f * k, cs, k)
                erguida(p, x, y, k, vai = lado * 0.5f, escala = 0.7f)
            }
        }
        // Maremoto: a onda cresce atrás do herói até ficar mais alta do que ele.
        Arma.TRIDENTE_DAS_MARES -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                val a = u.angulo
                Colossos.redemoinho(p, x, y + 2f, 46f * k, t, cs, 0.7f * k)
                Colossos.ondaGigante(p, x + cos(a) * (14f - 10f * puxa), y - 3f - sin(a) * 12f * ACH, a, 1.12f * Cinema.suave(k) * (1f + 0.1f * puxa), t, cs, k)
                erguida(p, x, y, k, vai = lado * 0.35f, escala = 0.75f)
            }
        }
        // Ceifa Tripla: três alabardas em leque, uma para cada volta.
        Arma.ALABARDA -> {
            dura = 1.6f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 40f, k, t, 90f, 10)
                runas(p, x, y, k, t, 40f, 3)
                for (i in 0..2) Gigantes.arma(p, arma, cs, x, y - 8f, (i - 1) * 0.72f * Cinema.suave(k) - lado * 1.4f * Cinema.macio(puxa), (if (i == 1) 1f else 0.8f) * Cinema.mola(k), lado > 0f, k)
            }
        }
        else -> padrao()
    }
}

/** Um anel de runas em pé, atravessado por quem voa no ângulo [a] da tela. */
private fun CenaDaUlt.anelDeRunas(p: Pincel, x: Float, y: Float, a: Float, r: Float, t: Float) {
    if (r < 3f) return
    val ux = cos(a)
    val uy = sin(a)
    for (anel in 0..1) {
        val raio = r * (if (anel == 0) 1f else 0.72f)
        val n = 56
        for (i in 0 until n) {
            if (anel == 1 && (i + (t * 20f).toInt()) % 6 >= 4) continue
            val th = i * Cinema.VOLTA / n
            val px = x - uy * raio * cos(th) + ux * raio * 0.34f * sin(th)
            val py = y + ux * raio * cos(th) + uy * raio * 0.34f * sin(th)
            p.ponto(px.roundToInt(), py.roundToInt(), if (anel == 0) cs[4] else cs[3])
            if (anel == 0) p.ponto(px.roundToInt() + 1, py.roundToInt(), cs[3])
        }
    }
    for (i in 0 until 6) {
        val th = t * 3f + i * Cinema.VOLTA / 6f
        Cinema.estrela(p, (x - uy * r * cos(th) + ux * r * 0.34f * sin(th)).roundToInt(), (y + ux * r * cos(th) + uy * r * 0.34f * sin(th)).roundToInt(), 1, cs[4])
    }
}

/** Os raios que descem das nuvens para a ponta erguida em ([x], [y]). */
private fun CenaDaUlt.paraRaios(p: Pincel, x: Float, y: Float, k: Float, t: Float) {
    val q = (t * 15f).toInt()
    if (k < 0.5f || q % 3 == 2) return
    Gigantes.raio(p, x + (Cinema.sorte(q, 5) - 0.5f) * 90f, v.y0 + 18f, x, max(y, v.y0 + 40f), 2f + 2f * puxa, q, cs, 3)
    Gigantes.estrelao(p, x, max(y, v.y0 + 40f), 10f + 8f * puxa, 8, q.toFloat(), Paleta.BRANCO, cs[3])
}

// ---- Guerreiro --------------------------------------------------------------------------------------------

private fun CenaDaUlt.machados() {
    when (arma) {
        // Golpe do Lenhador: o machado gigante se ergue e pende para trás; as lascas já voam.
        Arma.MACHADO_BARBADO -> {
            dura = 1.2f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 46f, k, t, 92f, 10)
                Gigantes.rachaduras(p, x, y, 34f, k, 0.2f, cs, 3, 7)
                erguida(p, x, y, k, angulo = -lado * 0.2f, vai = -lado * 0.85f, escala = 1.1f)
            }
        }
        // Fúria Imortal: dois machados cruzados dentro de uma fogueira de sangue.
        Arma.MACHADO_DE_BATALHA -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k, 0.6f)
                Colossos.chamas(p, x, y + 5f, 44f * k, 84f * k, t, cs, 6)
                for (s in -1..1 step 2) Gigantes.arma(p, arma, cs, x - s * 20f, y - 2f, s * (0.55f + 0.25f * puxa) * Cinema.suave(k), 0.88f * Cinema.mola(k), s > 0, k)
            }
            chao { p, t -> erupcao(p, t, 50f, 110f) }
        }
        // Duas Luas: duas luas nascem dos lados e o machado já gira no meio.
        Arma.MACHADO_DAS_DUAS_LUAS -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                estrelas(p, k, t, 18)
                for (s in -1..1 step 2) Gigantes.lua(p, paraOMeio(x) + s * 40f, y - 62f + s * 6f + 20f * (1f - k), 25f * k, cs, 0.72f, k)
                Gigantes.armaSolta(p, arma, cs, x, y - 40f, t * (4f + 14f * k), 0.85f * Cinema.mola(k), k)
            }
            chao { p, t ->
                val k = 1f - Cinema.fase(t, 0.6f, 1.2f)
                if (k > 0f) for (s in -1..1 step 2) Gigantes.lua(p, paraOMeio(h.x) + s * 40f, h.y - 62f + s * 6f, 25f, cs, 0.72f, k)
            }
        }
        // Fúria do Sol: a coroa do sol atrás da cabeça e as chamas douradas.
        Arma.MACHADO_DO_SOL -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 40f, k, t, 130f, 16, cs[3], 100)
                Gigantes.sol(p, x, y - 40f, 32f * Cinema.suave(k), t, cs, 18)
                erguida(p, x, y, k)
            }
            chao { p, t ->
                erupcao(p, t, 42f, 84f)
                val k = 1f - Cinema.fase(t, 0.6f, 1.1f)
                if (k > 0.05f) Gigantes.sol(p, h.x, h.y - 40f, 32f * k, t, cs, 18)
            }
        }
        // Retalhar: a serra gigante e os cortes que esperam o alvo.
        Arma.MACHADO_SERRILHADO -> {
            fundo = 0.7f
            dura = 1.5f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k, 0.6f)
                for (i in 0 until 5) Gigantes.risco(p, x, y - 42f, (if (i % 2 == 0) 0.75f else -0.75f) + (i - 2) * 0.22f, 150f * Cinema.fase(k, i * 0.12f, 0.4f + i * 0.12f), 3f + sin(t * 30f + i), 1f, cs)
                erguida(p, x, y, k, vai = -lado * 0.9f, escala = 1.05f)
            }
            porCima { p, t -> if (t in 0.8f..1.02f) u.alvo?.let { a -> Gigantes.estrelao(p, a.x, a.y - 10f, 46f * (1f - Cinema.fase(t, 0.84f, 1.02f)), 13, 0.5f, Paleta.BRANCO, cs[3]) } }
        }
        // Fenda de Magma: a lava corre pelas rachaduras até o machado.
        Arma.MACHADO_DE_OBSIDIANA -> {
            dura = 1.5f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k, 0.6f)
                Gigantes.rachaduras(p, x, y, 62f, k, 0.6f + 0.4f * sin(t * 12f), cs, 8, 11)
                for (i in 0 until 5) m.impactos.geiser(p, x + cos(i * 1.26f + 0.4f) * 34f, y + sin(i * 1.26f + 0.4f) * 34f * ACH, 30f, (t - i * 0.08f).mod(0.8f), cs, i)
                erguida(p, x, y, k, vai = -lado * 1.1f, escala = 1.05f)
            }
        }
        // Ira do Bosque: a carvalha gigante atrás dele, e as raízes que já se mexem.
        Arma.MACHADO_DO_BOSQUE -> {
            dura = 1.5f
            atras { p, x, y, k, t -> carvalho(p, x, y, k, t); erguida(p, x, y, k, vai = -lado * 0.8f, escala = 0.8f) }
            naFrente { p, x, y, k, t -> sobem(p, x, y, 46f, 96f, t, k, 22) { px, py, g, i -> folha(p, px, py, g, 4f, cs[3 + i % 2], cs[2]) } }
            chao { p, t -> if (t < 1.2f) carvalho(p, h.x, h.y, 1f - Cinema.fase(t, 0.6f, 1.2f), t) }
        }
        else -> padrao()
    }
}

/** A labareda que sobe com o herói no meio quando um reforço de fúria começa. */
private fun CenaDaUlt.erupcao(p: Pincel, t: Float, meia: Float, alto: Float) {
    val k = 1f - Cinema.fase(t, 0.3f, 1f)
    if (k <= 0.02f) return
    Colossos.chamas(p, h.x, h.y + 6f, meia * (0.4f + 0.6f * k), alto * k * Cinema.suave(Cinema.fase(t, -0.05f, 0.1f)), relogio, cs, 5)
}

/** A Carvalha feita de luz, com as raízes grossas em volta. */
private fun CenaDaUlt.carvalho(p: Pincel, x: Float, y: Float, k: Float, t: Float) {
    if (k <= 0.02f) return
    val bx = paraOMeio(x, 0.2f)
    fachos(p, bx, y - 60f, k, t, 110f, 12)
    espirito(p, "carvalha", Marcos.CARVALHA, bx, y + 6f, 0.62f * Cinema.mola(k), k)
    for (i in 0 until 6) {
        val s = if (i % 2 == 0) -1f else 1f
        Gigantes.espinho(p, x + s * (20f + i * 7f), y + 8f - i, 26f + 5f * i, 9f, s * (10f + 4f * i), Cinema.suave(Cinema.fase(k, 0.1f * i, 0.5f + 0.08f * i)), cs, farpas = false)
    }
}

// ---- Guardião ---------------------------------------------------------------------------------------------

private fun CenaDaUlt.martelos() {
    when (arma) {
        // Tempestade de Maça: três maças em leque atrás do broquel.
        Arma.MACA_E_BROQUEL -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 44f, k, t, 90f, 10)
                runas(p, x, y, k, t, 36f, 6)
                for (i in 0..2) Gigantes.arma(p, arma, cs, x, y - 8f, (i - 1) * 0.78f * Cinema.suave(k) - lado * 0.8f * Cinema.macio(puxa), (if (i == 1) 1f else 0.8f) * Cinema.mola(k), lado > 0f, k)
            }
            naFrente { p, x, y, k, _ -> Gigantes.escudo(p, arma, cs, x + lado * 17f, y - 10f, 0.75f * Cinema.mola(k), alfa = 0.92f * k) }
        }
        // Bastião: o escudo do tamanho de uma porta de castelo.
        Arma.MARTELO_E_ESCUDO_PIPA -> {
            atras { p, x, y, k, t -> escudao(p, x, y, k, t) }
            porCima { p, t -> escudoQueVem(p, t) }
        }
        // Muralha de Prata: o pavês com a lua atrás.
        Arma.MARTELO_E_PAVES_LUNAR -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                estrelas(p, k, t, 20)
                lua(p, x, y, k, 52f, 46f)
                escudao(p, x, y, k, t, luz = false)
            }
            porCima { p, t -> escudoQueVem(p, t) }
        }
        // Sol Invicto: o sol nasce atrás do escudo.
        Arma.MALHO_E_ESCUDO_DO_SOL -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 44f, k, t, 140f, 18, cs[3], 100)
                Gigantes.sol(p, x, y - 44f, 44f * Cinema.suave(k), t, cs, 20)
                // A silhueta escura por trás separa o escudo do disco.
                Gigantes.escudo(p, arma, cs, x, y - 44f, 1.5f * Cinema.mola(k), alfa = k) { cs[1] }
                Gigantes.escudo(p, arma, cs, x, y - 44f, 1.35f * Cinema.mola(k), alfa = k)
            }
            porCima { p, t -> escudoQueVem(p, t) }
        }
        // Espelho de Escamas: as escamas voam de toda parte e montam o escudo.
        Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> {
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 40f, 8)
                Gigantes.escudo(p, arma, cs, x, y - 42f, 1.7f * Cinema.mola(k), alfa = k)
                for (i in 0 until 16) {
                    val a = i * Cinema.VOLTA / 16f + t * 1.6f
                    val d = 44f + 90f * (1f - Cinema.suave(Cinema.fase(k, 0.02f * i, 0.5f + 0.03f * i)))
                    Colossos.escama(p, x + cos(a) * d, y - 40f + sin(a) * d, 5.5f, cs, (i + (t * 9f).toInt()) % 5 == 0)
                }
            }
            porCima { p, t -> escudoQueVem(p, t) }
        }
        // Queda Vulcânica: o malho gigante sobe com ele e a terra já ferve.
        Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> {
            dura = 1.5f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k, 0.6f)
                Gigantes.rachaduras(p, x, y, 50f, k, 0.6f + 0.4f * sin(t * 13f), cs, 4, 9)
                Colossos.chamas(p, x, y + 5f, 34f * k, 34f * k, t, cs, 9)
                erguida(p, x, y, k, vai = -lado * 0.9f, escala = 1.1f)
            }
        }
        // Casca de Carvalho: o espírito da carvalha fecha o herói na casca.
        Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> {
            dura = 1.4f
            atras { p, x, y, k, t -> carvalho(p, x, y, k, t) }
            naFrente { p, x, y, k, t -> sobem(p, x, y, 44f, 90f, t, k, 20) { px, py, g, i -> folha(p, px, py, g, 4f, cs[3 + i % 2], cs[2]) } }
            chao { p, t -> if (t < 1f) carvalho(p, h.x, h.y, 1f - Cinema.fase(t, 0.5f, 1f), t) }
            porCima { p, t -> escudoQueVem(p, t) }
        }
        else -> padrao()
    }
}

/** O escudo gigante em pé atrás do herói, com os fachos. */
private fun CenaDaUlt.escudao(p: Pincel, x: Float, y: Float, k: Float, t: Float, luz: Boolean = true) {
    if (luz) fachos(p, x, y - 42f, k, t, 120f, 14)
    runas(p, x, y, k, t, 40f, 8)
    Gigantes.escudo(p, arma, cs, x, y - 40f + 26f * (1f - Cinema.suave(k)), 1.75f * Cinema.mola(k), alfa = k)
}

/** No disparo, o escudo gigante vem do fundo, bate no herói e vira a guarda dele. */
private fun CenaDaUlt.escudoQueVem(p: Pincel, t: Float) {
    if (t > 0.42f) return
    val k = Cinema.suave(Cinema.fase(t, 0f, 0.2f))
    val some = 1f - Cinema.fase(t, 0.16f, 0.42f)
    Gigantes.escudo(p, arma, cs, h.x + lado * 5f * k, h.y - 40f + 29f * k, 1.75f - 1.1f * k + 0.5f * (1f - some), alfa = 0.9f * some)
}

// ---- Arqueiro ---------------------------------------------------------------------------------------------

private fun CenaDaUlt.arcos() {
    when (arma) {
        // Abate: o falcão gigante abre as asas; as flechas são os filhotes dele.
        Arma.ARCO_DE_CACA -> {
            atras { p, x, y, k, t ->
                fachos(p, x, y - 50f, k, t, 90f, 10)
                p.molde(Criaturas.FALCAO, cs, x, y - 52f + 3f * sin(t * 6f), -PI_F / 2f + (naTela + PI_F / 2f) * 0f, 1.25f * Cinema.mola(k), false, k)
                apontada(p, x, y - 12f, k, 0.6f)
            }
        }
        // Tiro Distante: o arco do tamanho dele puxa uma flecha de luz.
        Arma.ARCO_RECURVO -> {
            fundo = 0.68f
            atras { p, x, y, k, t ->
                val a = naTela
                val puxado = 20f * Cinema.macio(puxa) + 6f * sin(t * 26f) * 0.15f
                fachos(p, x, y - 22f, k, t, 84f)
                Gigantes.risco(p, x + cos(a) * 90f, y - 22f + sin(a) * 90f, a, 260f * k, 2f, 1f, cs)
                apontada(p, x - cos(a) * 4f, y - 22f - sin(a) * 4f, k, 1.15f)
                Colossos.flecha(p, x + cos(a) * (62f * k - puxado), y - 22f + sin(a) * (62f * k - puxado), cos(a), sin(a), 84f * k + 4f, 4.6f, cs)
            }
        }
        // Leque de Luar: a lua cheia no fundo e as cinco flechas já no arco.
        Arma.ARCO_CRESCENTE -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                estrelas(p, k, t, 24)
                lua(p, x, y, k, 50f)
                apontada(p, x, y - 18f, k, 1.05f)
                val a = naTela
                for (i in -2..2) {
                    val b = a + i * 0.2f
                    val d = 50f * Cinema.suave(Cinema.fase(k, 0.1f * abs(i), 0.6f + 0.1f * abs(i))) - 14f * puxa
                    Colossos.flecha(p, x + cos(b) * d, y - 18f + sin(b) * d, cos(b), sin(b), 40f, 2.4f, cs)
                }
            }
            chao { p, t -> if (t < 1.1f) lua(p, h.x, h.y, 1f - Cinema.fase(t, 0.5f, 1.1f), 50f) }
        }
        // Flecha Trovejante: a tempestade se junta e desce pelo arco.
        Arma.ARCO_DOS_RAIOS -> {
            dura = 1.5f
            fundo = 0.7f
            atras { p, x, y, k, t ->
                nuvens(p, k, t)
                apontada(p, x, y - 20f, k, 1.1f)
                paraRaios(p, x, y - 24f, k, t)
            }
            porCima { p, t -> if (t < 1.3f) nuvens(p, 1f - Cinema.fase(t, 0.8f, 1.3f), t) }
        }
        // Mira do Dragão: o olho do dragão se abre no escuro.
        Arma.ARCO_DE_OSSO_DE_DRAGAO -> {
            dura = 1.4f
            fundo = 0.66f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                Colossos.chamas(p, x, y + 5f, 34f * k, 34f * k, t, cs, 2)
                val a = naTela
                Colossos.olho(p, paraOMeio(x), y - 62f, 54f, Cinema.suave(k), cos(a) * 0.8f, 0.5f + 0.4f * sin(a), cs)
                apontada(p, x, y - 14f, k, 0.7f)
            }
            chao { p, t -> if (t < 0.7f) Colossos.olho(p, paraOMeio(h.x), h.y - 62f, 54f, 1f - Cinema.fase(t, 0.35f, 0.7f), 0f, 0.6f, cs) }
        }
        // Flecha Estelar: as constelações descem para a ponta da flecha.
        Arma.ARCO_ELFICO -> {
            dura = 1.5f
            fundo = 0.72f
            atras { p, x, y, k, t ->
                val a = naTela
                ceu(p, cs[1], k)
                estrelas(p, k, t, 46)
                Colossos.puxados(p, x + cos(a) * 30f, y - 20f + sin(a) * 30f, 96f, t, k, cs, 26, achatado = 1f)
                for (i in 0..2) anelDeRunas(p, x + cos(a) * (28f + i * 20f), y - 20f + sin(a) * (28f + i * 20f), a, (34f - i * 9f) * Cinema.suave(Cinema.fase(k, 0.16f * i, 0.6f + 0.16f * i)), t * (if (i % 2 == 0) 1f else -1.4f))
                apontada(p, x, y - 20f, k, 1.05f)
                Gigantes.estrelao(p, x + cos(a) * 30f, y - 20f + sin(a) * 30f, 7f + 13f * puxa + 2f * sin(t * 20f), 8, t * 4f, Paleta.BRANCO, cs[4])
            }
        }
        // Estouro da Manada: o touro-guia bufa atrás dele; quando a flecha cai, a manada passa por cima.
        Arma.ARCO_DE_CHIFRE -> {
            dura = 1.7f
            atras { p, x, y, k, t ->
                val vira = if (cos(u.angulo) < 0f) -1f else 1f
                val cava = abs(sin(t * 10f)) * 3f
                p.molde(Criaturas.TOURO, cs, x - vira * (6f + 12f * puxa), y - 40f + cava * 0.4f, vira * 0.06f, 1.35f * Cinema.mola(k), vira < 0f, k)
                Gigantes.poeirao(p, x - vira * 30f, y + 2f, 22f, (t * 1.5f) % 0.5f, 0.5f, Gigantes.POEIRA, (t * 3f).toInt(), 9)
                apontada(p, x, y - 12f, k, 0.6f)
            }
            porCima { p, _ -> impacto(Visual.ESTOURO)?.let { e -> manada(p, e.x, e.y, atan2(e.y - h.y, e.x - h.x), e.idade) } }
        }
        else -> padrao()
    }
}

/** Seis touros de luz atravessam ([x], [y]) no ângulo [a], cada um na sua fila. */
private fun CenaDaUlt.manada(p: Pincel, x: Float, y: Float, a: Float, t: Float) {
    if (t > 0.95f) return
    val vira = if (cos(a) < 0f) -1f else 1f
    val ordem = (0 until 6).sortedBy { (it % 3 - 1) * 17f * cos(a) }
    for (i in ordem) {
        val fila = (i % 3 - 1) * 19f
        val s = t - (i / 3) * 0.16f - 0.03f * (i % 3)
        val d = -70f + 235f * s
        val bx = x + cos(a) * d - sin(a) * fila
        val by = y + sin(a) * d * ACH + cos(a) * fila * ACH
        val some = Cinema.fase(s, -0.02f, 0.08f) * (1f - Cinema.fase(s, 0.5f, 0.72f))
        if (some <= 0.02f) continue
        val galope = abs(sin(t * 20f + i * 1.7f)) * 5f
        Gigantes.poeirao(p, bx - cos(a) * 20f, by, 13f, (t + i * 0.1f) % 0.4f, 0.4f, Gigantes.POEIRA, i, 6)
        p.molde(Criaturas.TOURO, cs, bx, by - 20f - galope, 0f, 0.62f, vira < 0f, 0.95f * some)
    }
}

// ---- Caçador ----------------------------------------------------------------------------------------------

private fun CenaDaUlt.bestas() {
    when (arma) {
        // Tiro Relâmpago: três bestas, três virotes.
        Arma.BESTA_LEVE -> {
            atras { p, x, y, k, t ->
                fachos(p, x, y - 26f, k, t, 84f, 9)
                val a = naTela
                for (i in -1..1) apontada(p, x - sin(a) * i * 26f - cos(a) * 5f * abs(i), y - 28f + cos(a) * i * 26f - sin(a) * 5f * abs(i), Cinema.fase(k, 0.15f * (i + 1), 0.7f + 0.15f * (i + 1)), if (i == 0) 1f else 0.8f)
                Gigantes.risco(p, x + cos(a) * 80f, y - 28f + sin(a) * 80f, a, 220f * k, 2f, 1f, cs)
            }
            porCima { p, t -> clarorDaBoca(p, t) }
        }
        // Caçada Final: o retículo fecha no alvo e não solta mais.
        Arma.BESTA_DE_CACA -> {
            fundo = 0.7f
            dura = 2.2f
            var preso: Inimigo? = null
            comeca { preso = null }
            atras { p, x, y, k, t ->
                apontada(p, x, y - 26f, k, 1.05f)
                val a = u.alvo ?: return@atras
                Colossos.reticulo(p, a.x, a.y - 9f, 26f + 70f * (1f - Cinema.suave(k)) - 5f * puxa, t * (1f + 2f * (1f - k)), cs, k)
                Gigantes.risco(p, (x + a.x) / 2f, (y - 26f + a.y - 9f) / 2f, atan2(a.y - 9f - y + 26f, a.x - x), 200f * k, 1.2f, 1f, cs)
            }
            porCima { p, t ->
                if (preso == null) preso = u.alvo
                val a = preso ?: return@porCima
                if (t < 2.1f && a.vivo) Colossos.reticulo(p, a.x, a.y - 9f - a.altura, 24f + 5f * abs(sin(t * 7.8f)), t * 2f, cs, 1f - Cinema.fase(t, 1.8f, 2.1f))
                clarorDaBoca(p, t % 0.4f)
            }
        }
        // Saraivada: o leque de virotes armado como uma cauda atrás dele.
        Arma.BESTA_DE_REPETICAO -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                for (i in 0 until 13) {
                    val b = -PI_F / 2f + (i - 6) * 0.22f * Cinema.suave(k)
                    val d = (52f + 7f * sin(t * 14f + i)) * Cinema.suave(Cinema.fase(k, 0.03f * i, 0.55f + 0.03f * i))
                    Colossos.flecha(p, x + cos(b) * (d + 22f), y - 20f + sin(b) * (d + 22f), cos(b), sin(b), 30f, 2.4f, cs)
                }
                apontada(p, x, y - 24f, k, 1f)
            }
        }
        // Sol a Pino: o virote sobe, e um sol pequeno acende em cima do ponto.
        Arma.BESTA_PESADA_DO_SOL -> {
            dura = 1.6f
            atras { p, x, y, k, t ->
                fachos(p, u.pontoX, v.y0 + 30f, k, t, 130f, 14, cs[3], 95)
                Gigantes.sol(p, u.pontoX, v.y0 + 30f, 13f * Cinema.suave(k), t, cs)
                apontada(p, x, y - 18f, k, 1.1f, angulo = -PI_F / 2f + (if (cos(u.angulo) < 0f) -0.2f else 0.2f))
            }
        }
        // Bocarra: as mandíbulas de ferro se armam em volta dele; depois fecham em quem for pego.
        Arma.BESTA_MANDIBULA -> {
            dura = 1.5f
            var onde: Pair<Float, Float>? = null
            var quando = 0f
            comeca { onde = null }
            atras { p, x, y, k, t ->
                Colossos.mandibula(p, x, y - 4f, 46f * Cinema.suave(k), 0.35f + 0.1f * sin(t * 16f) - 0.25f * puxa, frente = false, cs)
                apontada(p, x, y - 30f, k, 1f)
            }
            naFrente { p, x, y, k, t -> Colossos.mandibula(p, x, y - 4f, 46f * Cinema.suave(k), 0.12f - 0.1f * puxa + 0.03f * sin(t * 16f), frente = true, cs) }
            porCima { p, t ->
                val fx = u.pecas.firstOrNull { it is FaixaDaUlt && it.visual == Visual.MANDIBULA } as? FaixaDaUlt
                if (onde == null && fx != null && fx.parou >= 0f) {
                    onde = fx.xEm(fx.parou) to fx.yEm(fx.parou)
                    quando = t
                }
                val (x, y) = onde ?: return@porCima
                val s = t - quando
                if (s > 4f) return@porCima
                val fecha = Cinema.acelera(Cinema.fase(s, 0f, 0.07f)) * 0.86f + (if (s in 0.07f..0.4f) 0.05f * sin(s * 60f) else 0f)
                val abre = Cinema.fase(s, 3.7f, 4f)
                if (s < 0.1f) Gigantes.estrelao(p, x, y - 14f, 38f * (1f - s * 5f), 11, 0.3f, Paleta.BRANCO, cs[4])
                Colossos.mandibula(p, x, y + 2f, 27f, fecha * (1f - abre), frente = false, cs)
                Colossos.mandibula(p, x, y + 2f, 27f, fecha * (1f - abre), frente = true, cs)
                Gigantes.poeirao(p, x, y, 30f, s, 0.6f, Gigantes.POEIRA, 4, 13)
            }
        }
        // Barril Explosivo: o barril gigante com o pavio aceso.
        Arma.BESTA_DE_MAO_DO_CORSARIO -> {
            dura = 1.8f
            atras { p, x, y, k, t ->
                val treme = sin(t * 60f) * 1.5f * puxa
                fachos(p, x, y - 44f, k, t, 96f, 10)
                m.barril(p, x + treme, y - 40f, sin(t * 7f) * 0.12f, 1.35f * Cinema.mola(k), if (puxa > 0f && (t * 20f).toInt() % 2 == 0) cs[4] else 0)
                pavio(p, x + treme + 8f * k, y - 40f - 38f * k, t, 13f * k)
                apontada(p, x, y - 10f, k, 0.6f)
            }
        }
        // Grande Pescaria: o arpão do tamanho de um mastro, a corrente enrolada e a água que espirra.
        Arma.BESTA_ARPAO -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                val a = naTela
                Colossos.redemoinho(p, x, y + 2f, 42f * k, t, cs, 0.75f * k)
                for (i in 0 until 14) {
                    val b = i * 0.45f + t * 3f
                    val b2 = b + 0.5f
                    val d = 34f * Cinema.suave(k)
                    if (sin(b) < 0.1f) Colossos.corrente(p, x + cos(b) * d, y - 20f + sin(b) * d * 0.5f, x + cos(b2) * d, y - 20f + sin(b2) * d * 0.5f, 9f, m.ferro)
                }
                Colossos.flecha(p, x + cos(a) * (76f * k - 18f * puxa), y - 30f + sin(a) * (76f * k - 18f * puxa), cos(a), sin(a), 112f * k + 4f, 7f, m.ferro)
                apontada(p, x, y - 20f, k, 0.8f)
            }
            porCima { p, t -> if (t < 0.6f) respingo(p, h.x, h.y, t, 40f) }
        }
        else -> padrao()
    }
}

/** O clarão na boca da besta quando ela dispara. */
private fun CenaDaUlt.clarorDaBoca(p: Pincel, t: Float) {
    if (t < 0f || t > 0.1f) return
    val a = naTela
    Gigantes.estrelao(p, h.x + cos(a) * 17f, h.y - 10f + sin(a) * 17f, 24f * (1f - t * 7f), 8, a, Paleta.BRANCO, cs[4])
}

/** A faísca do pavio aceso. */
private fun CenaDaUlt.pavio(p: Pincel, x: Float, y: Float, t: Float, r: Float) {
    if (r < 2f) return
    val fogo = CoresDaUlt.FOGO
    Gigantes.estrelao(p, x, y, r * (if ((t * 24f).toInt() % 2 == 0) 1f else 0.65f), 7, t * 9f, Paleta.BRANCO, fogo[3])
    for (i in 0 until 8) {
        val s = (t * 2.4f + i * 0.13f) % 1f
        val a = -PI_F / 2f + (Cinema.sorte(i, 7) - 0.5f) * 2.4f
        p.retangulo((x + cos(a) * 26f * s).roundToInt(), (y + sin(a) * 26f * s + 22f * s * s).roundToInt(), 2, 2, if (s < 0.5f) fogo[4] else fogo[3])
    }
}

/** A coroa de água que sobe em volta de ([x], [y]) e cai. */
private fun CenaDaUlt.respingo(p: Pincel, x: Float, y: Float, t: Float, raio: Float) {
    for (i in 0 until 22) {
        val a = i * Cinema.VOLTA / 22f
        val vai = 0.7f + 0.6f * Cinema.sorte(i, 12)
        fun em(s: Float): Pair<Float, Float> = (x + cos(a) * raio * (0.4f + 1.4f * s) * vai) to (y + sin(a) * raio * (0.4f + 1.4f * s) * vai * ACH - max(-2f, 190f * s * vai - 380f * s * s))
        val (px, py) = em(t)
        val (qx, qy) = em(max(0f, t - 0.05f))
        val g = 4.5f * (1f - t / 0.7f)
        if (g > 0.4f) {
            p.traco(qx, qy, px, py, 1f, g + 1.6f, cs[2])
            p.traco(qx, qy, px, py, 0.6f, g, cs[4])
        }
    }
}

// ---- Assassino --------------------------------------------------------------------------------------------

private fun CenaDaUlt.adagas() {
    when (arma) {
        // Tempestade de Facas: a roda de facas gira em volta dele antes de sair.
        Arma.PUNHAL_E_FACAS -> {
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 54f, 12)
                rodaDeFacas(p, x, y, k, t, atras = true)
                erguida(p, x, y, k, escala = 0.8f)
            }
            naFrente { p, x, y, k, t -> rodaDeFacas(p, x, y, k, t, atras = false) }
            porCima { p, t -> Gigantes.poeirao(p, h.x, h.y, 34f, t, 1f, FUMACA, 6, 18) }
        }
        // Mil Cortes: o escuro, as duas lâminas cruzadas e, no fim, o estouro.
        Arma.ADAGAS_GEMEAS -> {
            dura = 2.2f
            fundo = 0.86f
            atras { p, x, y, k, _ ->
                for (s in -1..1 step 2) Gigantes.arma(p, arma, cs, x - s * 16f, y - 6f, s * (0.72f + 0.5f * puxa) * Cinema.suave(k), 1f * Cinema.mola(k), s > 0, k)
            }
            porCima { p, t -> fimDaCadeia(p, t, 96f) }
        }
        // Picada Lunar: a naja se ergue contra a lua verde.
        Arma.KRIS_LUNARES -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                lua(p, x, y, k, 46f, 56f)
                p.molde(Criaturas.SERPENTE, cs, x - lado * (10f + 12f * puxa), y + 8f, lado * (0.1f * sin(t * 5f) - 0.12f * puxa), 1.15f * Cinema.mola(k), lado < 0f, k)
            }
        }
        // Lâminas da Aurora: o dia nasce atrás dele em raios.
        Arma.ADAGAS_DO_SOL -> {
            dura = 1.5f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 10f, k, t, 170f, 18, cs[3], 120)
                Gigantes.sol(p, x, y - 12f, 38f * Cinema.suave(k), t, cs, 18)
                for (s in -1..1 step 2) Gigantes.arma(p, arma, cs, x - s * 14f, y - 8f, s * (0.6f + 0.3f * puxa) * Cinema.suave(k), 0.9f * Cinema.mola(k), s > 0, k)
            }
        }
        // Frenesi do Dragão: as duas patas se levantam e rasgam a tela.
        Arma.GARRAS_DE_DRAGAO -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                Colossos.chamas(p, x, y + 5f, 40f * k, 62f * k, t, cs, 8)
                for (s in -1..1 step 2) p.molde(Criaturas.PATA, cs, x + s * (36f + 5f * puxa), y - 58f - 18f * puxa + 30f * (1f - k), s * (0.22f + 0.2f * puxa), 0.92f * Cinema.mola(k), s < 0, k)
            }
            porCima { p, t -> garras(p, t) }
            chao { p, t -> erupcao(p, t, 40f, 80f) }
        }
        // Estouro de Obsidiana: os cristais negros crescem em volta dele.
        Arma.PUNHAIS_DE_OBSIDIANA -> {
            dura = 1.2f
            atras { p, x, y, k, t ->
                Gigantes.rachaduras(p, x, y, 46f, k, 0.6f + 0.4f * sin(t * 12f), cs, 6, 9)
                for (i in 0 until 9) {
                    val a = PI_F + (i + 0.5f) * PI_F / 9f
                    Gigantes.cristal(p, x + cos(a) * 40f, y + sin(a) * 18f, 40f + 26f * Cinema.sorte(i, 4), 13f, cos(a) * 18f, Cinema.mola(Cinema.fase(k, 0.05f * i, 0.55f + 0.05f * i)), m.obsidiana, escuro = true)
                }
                for (s in -1..1 step 2) Gigantes.arma(p, arma, cs, x - s * 12f, y - 8f, s * 0.6f * Cinema.suave(k), 0.85f * Cinema.mola(k), s > 0, k)
            }
        }
        // Tempestade de Areia: o tornado se levanta com ele dentro.
        Arma.JAMBIYAS_DO_DESERTO -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                Colossos.redemoinho(p, x, y + 3f, 44f * k, t, cs, 0.6f * k)
                Colossos.tornado(p, x, y + 4f, 118f * Cinema.suave(k), 44f * k, t, cs, 0.7f)
                for (s in -1..1 step 2) Gigantes.arma(p, arma, cs, x - s * 14f, y - 8f, s * 0.7f * Cinema.suave(k), 0.8f * Cinema.mola(k), s > 0, k)
            }
            porCima { p, t -> if (t < 3f) Colossos.ventania(p, v, t, 0.55f * (1f - Cinema.fase(t, 2.4f, 3f)), cs, 60, 0.12f) }
        }
        else -> padrao()
    }
}

/** As doze facas em roda, de ponta para fora: a metade de trás e a da frente do herói. */
private fun CenaDaUlt.rodaDeFacas(p: Pincel, x: Float, y: Float, k: Float, t: Float, atras: Boolean) {
    for (i in 0 until 12) {
        val a = i * Cinema.VOLTA / 12f + t * 3.4f
        if ((sin(a) < 0f) != atras) continue
        val d = 44f * Cinema.mola(Cinema.fase(k, 0.03f * i, 0.5f + 0.04f * i)) - 14f * puxa
        if (d < 4f) continue
        val c = cos(a)
        val s = sin(a) * ACH
        val px = x + c * d
        val py = y - 13f + s * d
        p.traco(px - c * 6f, py - s * 6f, px + c * 13f, py + s * 13f, 6.5f, 2f, cs[0])
        p.traco(px, py, px + c * 13f, py + s * 13f, 4.4f, 1f, cs[4])
        p.traco(px - c * 6f, py - s * 6f, px - c * 1f, py - s * 1f, 3f, 3f, cs[2])
    }
}

/** Dois pares de garras gigantes cruzam a tela, um depois do outro. */
private fun CenaDaUlt.garras(p: Pincel, t: Float) {
    if (t > 0.55f) return
    for (vez in 0..1) {
        val s = t - vez * 0.14f
        if (s < 0f) continue
        val a = if (vez == 0) 1.02f else PI_F - 1.02f
        val k = Cinema.fase(s, 0f, 0.07f).coerceAtLeast(0.25f)
        val g = 13f * (1f - Cinema.fase(s, 0.07f, 0.34f))
        for (i in 0..3) {
            val o = (i - 1.5f) * 21f
            Gigantes.risco(p, h.x - sin(a) * o, h.y - 16f + cos(a) * o, a, (if (i in 1..2) 190f else 150f), g, k, cs)
        }
    }
}

// ---- Mago Elemental ---------------------------------------------------------------------------------------

private fun CenaDaUlt.cajados() {
    when (arma) {
        // Bosque de Espinhos: a coroa de espinhos cresce atrás dele.
        Arma.CAJADO_DE_GALHO_VIVO -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 40f, k, t, 90f, 10)
                for (i in 0 until 11) {
                    val a = PI_F + (i + 0.5f) * PI_F / 11f
                    Gigantes.espinho(p, x + cos(a) * 44f, y + 4f + sin(a) * 16f, 54f + 30f * Cinema.sorte(i, 5), 12f, cos(a) * 34f, Cinema.mola(Cinema.fase(k, 0.04f * i, 0.55f + 0.04f * i)), cs)
                }
                erguida(p, x, y, k)
            }
        }
        // Tríade Elemental: o fogo, o gelo e o raio giram em cima do cajado.
        Arma.CAJADO_DOS_ELEMENTOS -> {
            dura = 1.6f
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 44f, 3)
                erguida(p, x, y, k)
                for (i in 0..2) {
                    val a = t * 3.2f + i * Cinema.VOLTA / 3f
                    val d = 42f * Cinema.suave(k) * (1f - 0.35f * puxa)
                    elemento(p, x + cos(a) * d, y - 66f + sin(a) * d * 0.55f, 13f * Cinema.mola(k), i, t)
                }
            }
        }
        // Inverno Eterno: a lua de gelo, a neve deitada pelo vento.
        Arma.CAJADO_DA_LUA -> {
            dura = 2.4f
            fundo = 0.5f
            atras { p, x, y, k, t ->
                ceu(p, cs[1], k)
                lua(p, x, y, k, 48f, 54f)
                Colossos.ventania(p, v, t, 0.5f * k, cs)
                erguida(p, x, y, k)
            }
            chao { p, t -> if (t < 1.5f) lua(p, h.x, h.y, 1f - Cinema.fase(t, 0.8f, 1.5f), 48f, 54f) }
            porCima { p, t -> if (t < 3.2f) Colossos.ventania(p, v, t, 1f - Cinema.fase(t, 2.2f, 3.2f), cs, 90) }
        }
        // Supernova: uma estrela pequena acende na ponta do cajado e puxa tudo para ela.
        Arma.CAJADO_DO_SOL -> {
            dura = 2f
            fundo = 0.7f
            atras { p, x, y, k, t ->
                Colossos.puxados(p, x, y - 56f, 110f, t, k, cs, 34, achatado = 1f)
                erguida(p, x, y, k, escala = 0.9f)
                Gigantes.sol(p, x, y - 56f, 11f * Cinema.suave(k) + 2f * sin(t * 12f), t, cs, 12)
            }
        }
        // Labareda do Dragão: o dragão enche o peito por cima do herói.
        Arma.CAJADO_DO_DRAGAO -> {
            dura = 3f
            adiante = -14f
            fundo = 0.5f
            atras { p, x, y, k, t ->
                val vira = if (cos(u.angulo) < 0f) -1f else 1f
                ceu(p, cs[1], k, 0.6f)
                Colossos.chamas(p, x, y + 5f, 40f * k, 44f * k, t, cs, 3)
                Colossos.dragao(p, x - vira * (14f + 8f * puxa), y - 48f + 20f * (1f - k), vira, 0.2f + 0.5f * k, 0.95f * k, cs, k, inclina = -vira * 0.24f * puxa)
                Colossos.puxados(p, x + vira * 22f, y - 44f, 70f, t, k, cs, 22, achatado = 1f)
            }
        }
        // Redemoinho: os tentáculos saem da água atrás dele.
        Arma.CAJADO_DE_CORAL -> {
            dura = 1.6f
            atras { p, x, y, k, t ->
                Colossos.redemoinho(p, x, y + 2f, 52f * Cinema.suave(k), t, cs, k)
                for (i in 0 until 5) {
                    val a = PI_F + (i + 0.5f) * PI_F / 5f
                    Colossos.tentaculo(p, x + cos(a) * 44f, y + sin(a) * 20f, 84f + 16f * (i % 2), 15f, t + i, Cinema.suave(Cinema.fase(k, 0.07f * i, 0.6f + 0.07f * i)), if (cos(a) > 0f) -1f else 1f, cs)
                }
                erguida(p, x, y, k, escala = 0.8f)
            }
        }
        // Meteoro: o céu fica vermelho e um ponto cresce lá em cima.
        Arma.CAJADO_DE_BRASA -> {
            dura = 2.6f
            fundo = 0.55f
            atras { p, x, y, k, t ->
                ceu(p, cs[2], k, 0.9f)
                runas(p, x, y, k, t, 44f, 8)
                erguida(p, x, y, k)
                val vem = if (u.pontoX > v.cx) -1f else 1f
                Gigantes.meteoro(p, u.pontoX + vem * 60f, v.y0 + 24f, 5f * Cinema.suave(k), atan2(70f, -vem * 40f), 34f * k, t, cs)
            }
            // O céu em brasa pinta tudo: o chão, as árvores e quem está embaixo.
            luzes { l, _ ->
                val vem = u.pecas.firstOrNull { it is QuedaDaUlt && !it.caiu }
                if (vem != null) {
                    val k = Cinema.fase(vem.idade, -0.1f, 0.2f)
                    l.escurecer(CEU_EM_BRASA) { _, y -> k * (0.92f - 0.5f * (y - v.y0) / v.altura).coerceIn(0f, 1f) }
                    l.clarear(cs[2]) { _, y -> 0.2f * k * (1f - 1.3f * (y - v.y0) / v.altura).coerceIn(0f, 1f) }
                }
            }
        }
        else -> padrao()
    }
}

/** Um dos três elementos da tríade: a bola de fogo, o cristal de gelo ou a bola de raios. */
private fun CenaDaUlt.elemento(p: Pincel, x: Float, y: Float, r: Float, qual: Int, t: Float) {
    if (r < 2f) return
    when (qual) {
        0 -> {
            val c = CoresDaUlt.de(Elemento.FOGO)
            Colossos.chamas(p, x, y + r * 0.9f, r * 1.15f, r * 2.7f, t, c, 3)
            Colossos.orbe(p, x, y, r * 0.86f, c)
        }
        1 -> {
            val c = CoresDaUlt.de(Elemento.GELO)
            for (i in 0 until 6) {
                val a = i * PI_F / 3f + t
                p.traco(x, y, x + cos(a) * r * 1.6f, y + sin(a) * r * 1.6f, 6f, 0.8f, c[3])
                p.traco(x, y, x + cos(a) * r * 1.3f, y + sin(a) * r * 1.3f, 2.4f, 0.6f, Paleta.BRANCO)
            }
            Colossos.orbe(p, x, y, r * 0.72f, c)
        }
        else -> {
            val c = CoresDaUlt.de(Elemento.RAIO)
            val q = (t * 20f).toInt()
            for (i in 0 until 3) {
                val a = Cinema.sorte(q + i, 6) * Cinema.VOLTA
                Gigantes.raio(p, x, y, x + cos(a) * r * 2f, y + sin(a) * r * 2f, 1.4f, q + i, c, 1)
            }
            Colossos.orbe(p, x, y, r * 0.86f, c)
        }
    }
}

// ---- Clérigo ----------------------------------------------------------------------------------------------

private fun CenaDaUlt.cetros() {
    when (arma) {
        // Trilha de Luz: a coluna do céu em cima do peregrino.
        Arma.BORDAO_DO_PEREGRINO -> {
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 42f, 8)
                Gigantes.coluna(p, x, v.y0.toInt(), y + 2f, 17f * Cinema.suave(k), t, cs)
                erguida(p, x, y, k)
            }
            chao { p, t -> if (t < 0.8f) Gigantes.coluna(p, h.x, v.y0.toInt(), h.y + 2f, 17f * (1f - Cinema.acelera(Cinema.fase(t, 0.25f, 0.8f))), t, cs) }
        }
        // Raiar do Sol: o sol inteiro nasce atrás dele.
        Arma.CETRO_DO_SOL_NASCENTE -> {
            dura = 1.4f
            fundo = 0.5f
            atras { p, x, y, k, t -> solNascente(p, x, y, k, t); erguida(p, x, y, k, escala = 0.8f) }
            chao { p, t -> if (t < 1.3f) solNascente(p, h.x, h.y, 1f - Cinema.fase(t, 0.6f, 1.3f), t) }
            porCima { p, t -> cura(p, t) }
        }
        // Pérola Guardiã: a concha gigante se abre e mostra a pérola.
        Arma.CETRO_DA_PEROLA -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 44f, 8)
                Colossos.concha(p, x, y - 34f, 52f * Cinema.fase(k, 0f, 0.4f), Cinema.suave(Cinema.fase(k, 0.3f, 1f)), t, cs)
            }
            chao { p, t -> if (t < 0.9f) Colossos.concha(p, h.x, h.y - 34f, 52f, 1f - 0.7f * Cinema.fase(t, 0.3f, 0.9f), t, cs, 1f - Cinema.fase(t, 0.4f, 0.9f)) }
            porCima { p, t ->
                // A pérola sai da concha para a órbita dela.
                if (t < 0.4f) {
                    val k = Cinema.macio(t / 0.4f)
                    Colossos.orbe(p, h.x + (u.perolaX - h.x) * k, h.y - 44f + (u.perolaY - 10f - h.y + 44f) * k, 13f - 6f * k, cs)
                }
            }
        }
        // Estrela Cadente: o céu inteiro de estrelas, e uma delas olha para o alvo.
        Arma.CETRO_DA_ESTRELA -> {
            dura = 1.4f
            fundo = 0.7f
            atras { p, x, y, k, t ->
                ceu(p, NOITE, k)
                estrelas(p, k, t, 54)
                val sx = u.pontoX + (if (u.pontoX > v.cx) -1f else 1f) * 50f
                fachos(p, sx, v.y0 + 34f, k, t, 60f, 8, cs[3], 110)
                Gigantes.estrelao(p, sx, v.y0 + 34f, (15f + 4f * sin(t * 10f)) * Cinema.suave(k) + 8f * puxa, 8, t, Paleta.BRANCO, cs[4])
                Gigantes.risco(p, (sx + u.pontoX) / 2f, (v.y0 + 34f + u.pontoY) / 2f, atan2(u.pontoY - v.y0 - 34f, u.pontoX - sx), 210f * k, 1.4f, 1f, cs)
                erguida(p, x, y, k, escala = 0.8f)
            }
            porCima { p, t ->
                if (t < 1f) for (i in 0 until 7) {
                    val s = Cinema.fase(t, 0.1f + i * 0.07f, 0.45f + i * 0.07f)
                    if (s <= 0f || s >= 1f) continue
                    val sx = v.x0 + v.largura * Cinema.sorte(i, 31) + 40f * (1f - s)
                    val sy = v.y0 + v.altura * (0.1f + 0.8f * s) * (0.6f + 0.4f * Cinema.sorte(i, 32))
                    Gigantes.risco(p, sx, sy, 1.95f, 26f, 3f, 1f, cs)
                }
            }
        }
        // Voo Sagrado: as asas do tamanho da tela se abrem nas costas dele.
        Arma.CETRO_DAS_ASAS -> {
            dura = 1.4f
            fundo = 0.5f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 24f, k, t, 120f, 14, cs[3], 95)
                Colossos.asas(p, x, y - 14f, Cinema.mola(k), 0.1f * sin(t * 6f) - 0.35f * puxa, cs, 1.5f)
            }
            naFrente { p, x, y, k, t -> sobem(p, x, y, 52f, 100f, t, k, 14) { px, py, g, _ -> m.pena(p, px, py, g) } }
        }
        // Farol Sagrado: a lanterna gigante e os dois fachos que varrem o escuro.
        Arma.LANTERNA_SAGRADA -> {
            dura = 1.9f
            fundo = 0.74f
            atras { p, x, y, k, t ->
                farol(p, x, y - 46f, k, t)
                erguida(p, x, y, k)
            }
            porCima { p, t -> if (t < 1.7f) farol(p, h.x, h.y - 14f, 1f - Cinema.fase(t, 1.1f, 1.7f), t) }
        }
        // Milagre: a lótus se abre com o herói no meio.
        Arma.CETRO_DO_LOTUS -> {
            dura = 1.5f
            fundo = 0.5f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 20f, k, t, 120f, 14, cs[3], 95)
                Colossos.lotus(p, x, y + 4f, 58f, Cinema.mola(k), DA_LOTUS, atras = true)
                Gigantes.coluna(p, x, v.y0.toInt(), y, 9f * Cinema.suave(Cinema.fase(k, 0.5f, 1f)), t, cs)
            }
            naFrente { p, x, y, k, t ->
                Colossos.lotus(p, x, y + 4f, 58f, Cinema.mola(k), DA_LOTUS, atras = false)
                sobem(p, x, y, 50f, 100f, t, k, 18) { px, py, g, i -> folha(p, px, py, g, 4f, DA_LOTUS[3 + i % 2], DA_LOTUS[2]) }
            }
            chao { p, t -> if (t < 1.1f) Colossos.lotus(p, h.x, h.y + 4f, 58f + 20f * t, 1f - Cinema.fase(t, 0.5f, 1.1f), DA_LOTUS, atras = true) }
            porCima { p, t ->
                if (t < 1.1f) Colossos.lotus(p, h.x, h.y + 4f, 58f + 20f * t, 1f - Cinema.fase(t, 0.5f, 1.1f), DA_LOTUS, atras = false)
                cura(p, t)
            }
        }
        else -> padrao()
    }
}

/** O sol que nasce atrás do herói, com os fachos até a beira da tela. */
private fun CenaDaUlt.solNascente(p: Pincel, x: Float, y: Float, k: Float, t: Float) {
    if (k <= 0.02f) return
    val sy = y - 12f - 30f * Cinema.suave(k)
    fachos(p, x, sy, k, t, 190f, 18, cs[3], 110)
    Gigantes.sol(p, x, sy, 44f * (0.4f + 0.6f * Cinema.suave(k)), t, cs, 20)
}

/** As cruzinhas e as estrelas verdes da cura, que sobem do herói. */
private fun CenaDaUlt.cura(p: Pincel, t: Float) {
    if (t > 1.3f) return
    for (i in 0 until 12) {
        val s = Cinema.fase(t, 0.05f * i, 0.6f + 0.05f * i)
        if (s <= 0f || s >= 1f) continue
        val x = h.x + (Cinema.sorte(i, 15) - 0.5f) * 40f
        val y = h.y - 4f - 46f * s
        val n = if (i % 2 == 0) 2 else 1
        p.retangulo(x.roundToInt() - n, y.roundToInt(), 2 * n + 1, 1, CURA)
        p.retangulo(x.roundToInt(), y.roundToInt() - n, 1, 2 * n + 1, CURA)
        p.ponto(x.roundToInt(), y.roundToInt(), Paleta.BRANCO)
    }
}

/** Os fachos do farol: dois leques de luz que giram deitados, com o brilho no meio. */
private fun CenaDaUlt.farol(p: Pincel, x: Float, y: Float, k: Float, t: Float) {
    if (k <= 0.02f) return
    for (i in 0..1) {
        val a = t * 3.4f + i * PI_F
        val c = cos(a)
        val s = sin(a) * 0.42f
        val longe = 200f * Cinema.suave(k)
        val abre = 15f + 26f * abs(sin(a))
        val claro = if (sin(a) > 0f) 150 else 95
        p.traco(x, y, x + c * longe, y + s * longe, 5f, abre * 2f, Cor.comAlfa(cs[3], (claro * k).toInt()))
        p.traco(x, y, x + c * longe, y + s * longe, 3f, abre, Cor.comAlfa(cs[4], (claro * k).toInt()))
    }
    Gigantes.estrelao(p, x, y, 26f * k + 4f * sin(t * 20f), 8, t * 2f, Paleta.BRANCO, cs[4])
}

// ---- Mago das Sombras -------------------------------------------------------------------------------------

private fun CenaDaUlt.grimorios() {
    when (arma) {
        // Página Proibida: o livro gigante se abre e as folhas saem dele numa tempestade.
        Arma.LIVRO_DE_FIVELAS -> {
            dura = 1.4f
            atras { p, x, y, k, t ->
                fachos(p, x, y - 58f, k, t, 110f, 12)
                Colossos.livro(p, paraOMeio(x), y - 58f, 52f, Cinema.mola(k), t, cs)
            }
            naFrente { p, x, y, k, t -> sobem(p, x, y, 52f, 110f, t, k, 16) { px, py, g, i -> Colossos.pagina(p, px, py, 8f + i % 3 * 2f, g, t * 7f + i, cs[1]) } }
            porCima { p, t ->
                if (t > 1.3f) return@porCima
                for (i in 0 until 46) {
                    val s = t - 0.012f * i
                    if (s < 0f || s > 0.75f) continue
                    val a = u.angulo + (Cinema.sorte(i, 25) - 0.5f) * 1.7f
                    val d = 150f * s * (0.7f + 0.6f * Cinema.sorte(i, 26))
                    Colossos.pagina(p, h.x + cos(a) * d, h.y - 14f + sin(a) * d * ACH + sin(s * 13f + i) * 7f - 14f * s, (7f + 7f * Cinema.sorte(i, 27)) * (1f - Cinema.fase(s, 0.5f, 0.75f)), i + s * 6f, s * 13f + i, cs[1])
                }
            }
        }
        // Olhar Maldito: o olho no céu procura e acha.
        Arma.GRIMORIO_DO_OLHO -> {
            dura = 1.5f
            fundo = 0.72f
            atras { p, x, y, k, t ->
                val ex = paraOMeio(x)
                val ey = y - 66f
                val a = u.alvo
                val dx = if (a == null || k < 0.7f) sin(t * 7f) else ((a.x - ex) / 60f).coerceIn(-1f, 1f)
                fachos(p, ex, ey, k, t, 120f, 14)
                Colossos.olho(p, ex, ey, 60f, Cinema.suave(k), dx, if (k < 0.7f) 0f else 0.8f, cs)
                if (a != null && puxa > 0f) p.traco(ex + dx * 16f, ey + 8f, a.x, a.y, 5f, 22f * puxa, Cor.comAlfa(cs[3], (120 * puxa).toInt()))
            }
            chao { p, t -> if (t < 0.5f) Colossos.olho(p, paraOMeio(h.x), h.y - 66f, 60f, 1f - Cinema.fase(t, 0.12f, 0.5f), 0f, 0.8f, cs) }
        }
        // Correntes Infernais: as correntes atravessam a tela até o livro.
        Arma.GRIMORIO_ACORRENTADO -> {
            dura = 1.6f
            fundo = 0.68f
            atras { p, x, y, k, t ->
                runas(p, x, y, k, t, 56f, 5)
                val cantos = listOf(v.x0 - 6f to v.y0 + 10f, v.x1 + 6f to v.y0 + 24f, v.x0 - 6f to v.y0 + v.altura * 0.78f, v.x1 + 6f to v.y0 + v.altura * 0.72f, v.cx - 40f to v.y0 - 6f, v.cx + 46f to v.y0 - 6f)
                for ((i, c) in cantos.withIndex()) Colossos.corrente(p, c.first, c.second, x, y - 40f, 13f, cs, (14f - 12f * puxa) * sin(i * 2f + 1f), Cinema.suave(Cinema.fase(k, 0.08f * i, 0.55f + 0.08f * i)))
                erguida(p, x, y + 4f, k)
            }
            chao { p, t ->
                if (t < 0.5f) {
                    val raio = 56f * Cinema.suave(Cinema.fase(t, 0f, 0.2f))
                    Cinema.circulo(p, h.x.roundToInt(), h.y.roundToInt(), raio, ACH, t * 3f, 1f - Cinema.fase(t, 0.3f, 0.5f), cs[4], cs[3], 5)
                }
            }
        }
        // Abismo: o eclipse toma o céu.
        Arma.GRIMORIO_DO_ECLIPSE -> {
            dura = 2.2f
            fundo = 0.76f
            atras { p, x, y, k, t ->
                ceu(p, Paleta.PRETO, k, 0.9f)
                estrelas(p, k, t, 24)
                Colossos.eclipse(p, paraOMeio(x, 0.6f), y - 72f + 26f * (1f - Cinema.suave(k)), 32f * Cinema.suave(k) + 3f * puxa, t, cs, k)
                erguida(p, x, y, k, escala = 0.7f)
            }
        }
        // Couraça Sombria: o dragão das sombras se debruça sobre ele.
        Arma.GRIMORIO_DE_ESCAMAS -> {
            dura = 1.3f
            atras { p, x, y, k, t ->
                Colossos.chamas(p, x, y + 5f, 42f * k, 74f * k, t, cs, 7)
                Colossos.dragao(p, x - lado * 2f, y - 50f + 24f * (1f - k), lado, 0.15f + 0.8f * puxa, 1.05f * k, cs, k)
                for (i in 0 until 12) {
                    val a = i * Cinema.VOLTA / 12f - t * 2f
                    val d = 30f + 70f * (1f - Cinema.suave(k))
                    if (sin(a) < 0f) Colossos.escama(p, x + cos(a) * d, y - 12f + sin(a) * d * 0.5f, 5f, cs, (i + (t * 8f).toInt()) % 4 == 0)
                }
            }
            chao { p, t -> erupcao(p, t, 38f, 78f) }
        }
        // Nuvem de Corvos: o corvo-mãe abre as asas e o bando sai dele.
        Arma.GRIMORIO_DO_CORVO -> {
            dura = 1.5f
            fundo = 0.66f
            atras { p, x, y, k, t ->
                ceu(p, Paleta.PRETO, k, 0.7f)
                val bx = paraOMeio(x)
                Colossos.asas(p, bx, y - 50f, Cinema.mola(k), 0.14f * sin(t * 7f) - 0.25f * puxa, cs, 1.55f)
                p.molde(Criaturas.CORVO, cs, bx, y - 52f + 2f * sin(t * 7f), 0f, 1.1f * Cinema.mola(k), lado < 0f, k)
            }
            porCima { p, t ->
                if (t < 1.1f) for (i in 0 until 11) {
                    val a = i * Cinema.VOLTA / 11f + 0.2f
                    val s = t - 0.03f * i
                    if (s < 0f) continue
                    val d = 175f * s
                    Colossos.corvo(p, h.x + cos(a) * d, h.y - 30f + sin(a) * d * 0.75f - 22f * s, if (cos(a) < 0f) -1f else 1f, sin(t * 26f + i), 0.42f, m.negro, 1f - Cinema.fase(s, 0.5f, 0.8f))
                }
            }
        }
        // Jardim Sombrio: as plantas com fome atrás dele.
        Arma.GRIMORIO_DE_RAIZES -> {
            dura = 1.6f
            atras { p, x, y, k, t ->
                Gigantes.rachaduras(p, x, y, 50f, k, 0.4f, cs, 9, 9)
                for (i in 0 until 5) {
                    val s = (i - 2) / 2f
                    val kk = Cinema.mola(Cinema.fase(k, 0.08f * i, 0.55f + 0.09f * i))
                    Colossos.carnivora(p, x + s * 48f, y + 2f - 5f * (1f - abs(s)), 88f - 26f * abs(s), kk, t + i, 0.45f + 0.45f * sin(t * 8f + i * 1.7f), if (s > 0f) -1f else 1f, cs)
                }
                erguida(p, x, y, k, escala = 0.6f)
            }
        }
        else -> padrao()
    }
}

private val FUMACA = intArrayOf(Cor.rgb(0x2A2834), Cor.rgb(0x474452), Cor.rgb(0x6C6878), Cor.rgb(0x9894A4), Cor.rgb(0xCECBD6))
private val NOITE = Cor.rgb(0x18204A)

/** O mundo embaixo do meteoro. */
private val CEU_EM_BRASA = Cor.rgb(0xC8502C)
private val CURA = Cor.rgb(0x8CF08C)

/** As cores da lótus: rosa com a beira dourada. */
private val DA_LOTUS = intArrayOf(Cor.rgb(0x4A1230), Cor.rgb(0x9C3468), Cor.rgb(0xE070A0), Cor.rgb(0xFFB4CC), Cor.rgb(0xFFF0DC))
