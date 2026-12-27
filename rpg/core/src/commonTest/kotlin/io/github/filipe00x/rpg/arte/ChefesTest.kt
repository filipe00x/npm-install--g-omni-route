package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.historia.Chefe
import kotlin.test.Test
import kotlin.test.assertTrue

/** As figuras dos chefes, para a apresentação antes da luta. */
class ChefesTest {
    @Test
    fun cadaChefeTemFiguraQueCabeNaGrade() {
        for (c in Chefe.entries) {
            val f = FigurasDosChefes.de(c)
            val s = f.sprite
            val lado = FigurasDosChefes.LADO
            assertTrue(f.x >= 0 && f.y >= 0 && f.x + s.largura <= lado && f.y + s.altura <= lado, "${c.name} sai da grade")
            assertTrue(s.pixels.count { it ushr 24 != 0 } > 1500, "${c.name} saiu quase vazio")
        }
    }

    /** Os olhos acendem na silhueta: cada ponto tem que cair num pixel da figura. */
    @Test
    fun osOlhosFicamNaFigura() {
        for (c in Chefe.entries) {
            val f = FigurasDosChefes.de(c)
            val olhos = FigurasDosChefes.olhos(c)
            assertTrue(olhos.isNotEmpty() && olhos.size % 2 == 0, "${c.name} sem olhos")
            for (i in olhos.indices step 2) {
                val x = olhos[i] - f.x
                val y = olhos[i + 1] - f.y
                val dentro = x in 0 until f.sprite.largura && y in 0 until f.sprite.altura && f.sprite[x, y] ushr 24 != 0
                assertTrue(dentro, "${c.name}: o olho (${olhos[i]}, ${olhos[i + 1]}) não cai na figura")
            }
        }
    }
}
