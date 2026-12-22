package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Progressao
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Cada família de arma ataca do seu jeito: a forma, o ritmo, as cores e o que cada golpe deixa. */
class ArmasTest {
    private val campo = MapaRegiao("Teste", "", Terreno.de((0 until 16).joinToString("\n") { ",".repeat(20) }), emptyList(), emptyList())
    private val x0 = 10 * TILE + TILE / 2f
    private val y0 = 8 * TILE + TILE / 2f

    private fun heroi(arma: Arma) =
        Lutador("Teste", 10, arma.tipo, vidaMax = 99999, magiaMax = 50, x = x0, y = y0, arma = arma).also { it.invulneravel = 999f }

    /** Os bonecos não giram o cajado (a luta fica só com o golpe do herói). */
    private fun quietos(b: Batalha) {
        for (m in b.inimigos) m.recargas.fill(999f)
    }

    /**
     * Um golpe só da [arma] no alvo em ([ax], [ay]) (a partir do herói), com outro boneco em ([bx], [by]).
     * Devolve se o alvo e o outro levaram dano.
     */
    private fun golpe(arma: Arma, ax: Float, ay: Float, bx: Float, by: Float): Pair<Boolean, Boolean> {
        val alvo = Inimigo(Especie.BONECO, x0 + ax, y0 + ay)
        val outro = Inimigo(Especie.BONECO, x0 + bx, y0 + by)
        val b = Batalha(campo, heroi(arma), listOf(alvo, outro))
        quietos(b)
        assertTrue(b.golpear(Comando(alvo = alvo)), "${arma.name}: o golpe não saiu")
        // O tiro voa até o alvo.
        repeat(60) {
            quietos(b)
            b.passo(Batalha.PASSO)
        }
        return (alvo.vida < alvo.vidaMax) to (outro.vida < outro.vidaMax)
    }

    /** O outro boneco em ([bx], [by]) leva o golpe: está dentro da forma. */
    private fun dentro(arma: Arma, ax: Float, ay: Float, bx: Float, by: Float) {
        val (_, pegou) = golpe(arma, ax, ay, bx, by)
        assertTrue(pegou, "${arma.name}: o boneco em ($bx, $by) está dentro da forma e não levou o golpe")
    }

    /** O outro boneco em ([bx], [by]) fica de fora; o alvo leva. */
    private fun fora(arma: Arma, ax: Float, ay: Float, bx: Float, by: Float) {
        val (alvo, pegou) = golpe(arma, ax, ay, bx, by)
        assertTrue(alvo, "${arma.name}: o alvo não levou o golpe")
        assertFalse(pegou, "${arma.name}: o boneco em ($bx, $by) está fora da forma e levou o golpe")
    }

    /**
     * Cada família acerta o que está dentro da forma do golpe e só isso (o 1º golpe, de armas puras). Os dois
     * bonecos ficam a mais de 14 px um do outro, para não se empurrarem.
     */
    @Test
    fun cadaFamiliaAcertaSoDentroDaForma() {
        // As estocadas: a linha pega o primeiro no caminho; do lado e atrás, nada.
        for ((arma, alcance) in listOf(Arma.FORCADO to 26f, Arma.LANCA_DE_JAVALI to 34f)) {
            dentro(arma, alcance, 0f, 10f, 1f)
            fora(arma, alcance, 0f, 12f, 16f)
            fora(arma, alcance, 0f, -14f, 0f)
        }
        // Os cortes: o arco pega quem está na abertura; atrás, do lado e longe, não.
        dentro(Arma.ESPADA_DA_VANGUARDA, 18f, 0f, 11.6f, 13.8f)
        fora(Arma.ESPADA_DA_VANGUARDA, 18f, 0f, -3f, 16f)
        fora(Arma.ESPADA_DA_VANGUARDA, 18f, 0f, 32f, 12f)
        dentro(Arma.MACHADO_BARBADO, 18f, 0f, 5f, 17f)
        fora(Arma.MACHADO_BARBADO, 18f, 0f, -8f, 14f)
        dentro(Arma.PUNHAL_E_FACAS, 20f, 0f, 14.9f, -13.4f)
        fora(Arma.PUNHAL_E_FACAS, 20f, 0f, 5f, -16f)
        // A pancada: o círculo na frente do herói.
        dentro(Arma.MACA_E_BROQUEL, 14f, 0f, 14f, 15f)
        fora(Arma.MACA_E_BROQUEL, 14f, 0f, -12f, 0f)
        // Os tiros: pegam o primeiro no caminho; fora do caminho, nada.
        for (arma in listOf(Arma.ARCO_DE_CACA, Arma.BESTA_LEVE, Arma.CAJADO_DE_GALHO_VIVO, Arma.LIVRO_DE_FIVELAS)) {
            dentro(arma, 60f, 0f, 30f, 0f)
            fora(arma, 60f, 0f, 30f, 24f)
        }
        // O feixe: só o alvo.
        fora(Arma.BORDAO_DO_PEREGRINO, 50f, 0f, 25f, 14f)
    }

    /** A armadura de cada família: tecido para as de magia (o poder mágico vem dela), couro para as outras. */
    private fun linha(tipo: TipoDeArma) = if (Progressao.magico(tipo)) LinhaDeArmadura.TECIDO else LinhaDeArmadura.COURO

    /** O dano por segundo de cada família, num alvo só, em 30 s, com a força de par. */
    private fun dps(tipo: TipoDeArma): Float {
        val h = heroiDePar(30, tipo, linha(tipo), x = x0, y = y0).also { it.invulneravel = 999f }
        val longe = h.ataque.aDistancia
        val ax = x0 + if (longe) 50f else 14f
        val boneco = Inimigo(Especie.BONECO, ax, y0, nivel = 5)
        val b = Batalha(campo, h, listOf(boneco), semente = 7)
        while (b.tempo < 30f) {
            // Os dois ficam no lugar: o empurrão e o passo do golpe não tiram ninguém do alcance.
            h.x = x0
            h.y = y0
            boneco.x = ax
            boneco.y = y0
            boneco.postura = boneco.posturaMax
            boneco.vida = boneco.vidaMax
            quietos(b)
            b.passo(Batalha.PASSO, Comando(alvo = boneco))
        }
        return b.estatisticas.danoCausado / b.tempo
    }

    @Test
    fun oDanoPorSegundoDeCadaFamiliaFicaPertoDoDaEspada() {
        val espada = dps(TipoDeArma.ESPADA)
        assertTrue(espada > 0f)
        val fora = TipoDeArma.entries.map { it to dps(it) / espada }.filter { abs(it.second - 1f) > 0.1f }
        assertTrue(fora.isEmpty(), "longe do DPS da espada (±10%): ${fora.joinToString { "${it.first} ${"%.2f".format(it.second)}" }}")
    }

    @Test
    fun cadaArmaTemCoresEPropriedadeOuEPura() {
        assertTrue(Arma.entries.size >= 71)
        for (arma in Arma.entries) {
            val a = AtaqueDaArma.de(arma)
            assertEquals(arma, a.arma)
            if (a.pura) {
                assertTrue(a.propriedades.isEmpty(), "${arma.name}: pura e com propriedade")
                continue
            }
            // A que não é pura tem rastro colorido e muda alguma coisa no jogo: a propriedade, um especial, a
            // forma, o alcance, o ritmo ou o 3º golpe (a tabela A.3 do adendo).
            assertTrue(a.cor1 != CorDoRastro.BRANCO || a.cor2 != CorDoRastro.BRANCO, "${arma.name}: rastro branco e não é pura")
            val comoAFamilia = AtaqueDaArma.daFamilia(a.familia)
            assertTrue(
                a.copy(arma = null, cor1 = comoAFamilia.cor1, cor2 = comoAFamilia.cor2) != comoAFamilia,
                "${arma.name}: não é pura e não muda nada da família",
            )
        }
        // As famílias base: a da espada, a da lança e as outras são as do adendo (forma e 3º golpe).
        assertEquals(FormaDoAtaque.ARCO, AtaqueDaArma.de(TipoDeArma.ESPADA).forma)
        assertEquals(FormaDoAtaque.LINHA, AtaqueDaArma.de(TipoDeArma.LANCA).forma)
        assertEquals(FormaDoAtaque.CIRCULO, AtaqueDaArma.de(TipoDeArma.MARTELO).forma)
        assertEquals(FormaDoAtaque.FEIXE, AtaqueDaArma.de(TipoDeArma.CETRO).forma)
        assertEquals(FormaDoAtaque.MAO, AtaqueDaArma.de(TipoDeArma.GRIMORIO).forma)
        assertEquals(FamiliaDeArma.FORCADO, AtaqueDaArma.de(Arma.FORCADO).familia)
    }

    /** O que o registro guardou em 3 s de golpes da [arma], sem os números dos quadros e sem o nome da família. */
    private fun sequencia(arma: Arma): List<String> {
        val a = AtaqueDaArma.de(arma)
        val ax = x0 + if (a.aDistancia) 50f else 14f
        val boneco = Inimigo(Especie.BONECO, ax, y0)
        val b = Batalha(campo, heroi(arma), listOf(boneco), semente = 3)
        b.registrando = true
        while (b.tempo < 3f) {
            b.heroi.x = x0
            b.heroi.y = y0
            boneco.x = ax
            boneco.y = y0
            boneco.vida = boneco.vidaMax
            quietos(b)
            b.passo(Batalha.PASSO, Comando(alvo = boneco))
        }
        return b.registro.map { it.substringAfter(' ').replace(a.familia.name, "") }
    }

    @Test
    fun emTresSegundosCadaFamiliaFazUmaSequenciaDiferente() {
        val armas = listOf(
            Arma.FORCADO, Arma.ESPADA_DA_VANGUARDA, Arma.LANCA_DE_JAVALI, Arma.MACHADO_BARBADO, Arma.MACA_E_BROQUEL,
            Arma.PUNHAL_E_FACAS, Arma.ARCO_DE_CACA, Arma.BESTA_LEVE, Arma.CAJADO_DE_GALHO_VIVO,
            Arma.BORDAO_DO_PEREGRINO, Arma.LIVRO_DE_FIVELAS,
        )
        val sequencias = armas.associateWith { sequencia(it) }
        for ((arma, s) in sequencias) {
            // Em 3 s, toda família chega ao 3º golpe.
            assertTrue(s.any { it.startsWith("contato") && it.split(' ').size == 3 }, "${arma.name} não chegou ao 3º golpe: $s")
        }
        val lista = sequencias.entries.toList()
        for (i in lista.indices) for (j in i + 1 until lista.size) {
            assertTrue(
                lista[i].value != lista[j].value,
                "${lista[i].key.name} e ${lista[j].key.name} fazem a mesma sequência: ${lista[i].value}",
            )
        }
    }
}
