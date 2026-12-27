package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.gfx.Ampliacao
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import java.awt.image.BufferedImage
import java.io.File

/** `run --args="criaturas pasta"`: as criaturas das ults, como espírito e como matéria. */
internal fun gerarCriaturas(destino: File, salvar: (BufferedImage, File) -> Unit) {
    val quadros = Criaturas.amostra().map { (_, s) ->
        Imagem(120, 94).also { img ->
            img.preencher(0xFF23402A.toInt())
            Pincel(img).sprite(s, (120 - s.largura) / 2, (94 - s.altura) / 2)
        }
    }
    salvar(folhaDeQuadros(quadros, 4, 5, false), File(destino, "criaturas.png"))
}

/** `run --args="gigante pasta ARMA…"`: o herói da abertura das ults, ampliado, para conferir o traço. */
internal fun gerarGigantes(destino: File, pedidos: List<String>, salvar: (BufferedImage, File) -> Unit) {
    val quadros = pedidos.mapIndexed { i, nome ->
        val arma = Arma.valueOf(nome)
        val eq = if (i % 3 == 2) Equipamento(arma = Empunhada(arma)) else Equipamento.completo(conjuntoDa(arma.tipo), if (i % 2 == 0) Tier.T3 else Tier.T6, arma)
        val s = Ampliacao.tresVezes(Heroi.grande(Aparencia("Teste"), eq))
        Imagem(s.largura, s.altura).also { img ->
            img.preencher(0xFF2A2440.toInt())
            Pincel(img).sprite(s, 0, 0)
        }
    }
    salvar(folhaDeQuadros(quadros, 3, 5, false), File(destino, "gigantes.png"))
}
