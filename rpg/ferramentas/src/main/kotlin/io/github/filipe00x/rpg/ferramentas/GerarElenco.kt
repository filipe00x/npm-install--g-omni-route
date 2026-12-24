package io.github.filipe00x.rpg.ferramentas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Boca
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Expressao
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Retratos
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.Regiao
import java.awt.image.BufferedImage
import java.io.File

/** `run --args="elenco pasta"`: todo mundo da história no mapa, no tamanho grande e nos retratos das conversas. */
internal fun gerarElenco(destino: File, salvar: (BufferedImage, File) -> Unit) {
    val quem = Elenco.todos
    val colunas = 7
    val w = 104
    val h = 74
    val img = Imagem(colunas * w, ((quem.size + colunas - 1) / colunas) * h)
    img.preencher(Cor.rgb(0x5C9850))
    val p = Pincel(img)
    val heroi = Aparencia("Caio")
    for ((i, q) in quem.withIndex()) {
        val f = Elenco.de(q)!!
        val a = f.aoLadoDe(heroi)
        val x = i % colunas * w + 3
        val y = i / colunas * h + 3
        val passos = f.andando(heroi)
        p.sprite(passos.frente[0], x, y + 20)
        p.sprite(passos.costas[1], x + 22, y + 20)
        p.sprite(Heroi.grande(a, f.equipamento), x + 48, y + 4)
        p.texto(q.nome.take(16), x, y + 56, Paleta.BRANCO)
    }
    salvar(ampliada(img, 2, false), File(destino, "elenco.png"))

    // Os conjuntos no mapa, de frente e de costas.
    val vestidos = Imagem(7 * 52, 3 * 40)
    vestidos.preencher(Cor.rgb(0x5C9850))
    val pv = Pincel(vestidos)
    for ((i, c) in Conjunto.entries.withIndex()) {
        val passos = Heroi.andandoNoMapa(heroi, Equipamento.completo(c, Tier.T1, null))
        pv.sprite(passos.frente[0], i % 7 * 52 + 3, i / 7 * 40 + 2)
        pv.sprite(passos.costas[0], i % 7 * 52 + 27, i / 7 * 40 + 2)
        pv.texto(c.name.take(10), i % 7 * 52 + 3, i / 7 * 40 + 29, Paleta.BRANCO, Fontes.mini)
    }
    salvar(ampliada(vestidos, 4, false), File(destino, "conjuntos-no-mapa.png"))

    // Os retratos das conversas: parado, piscando, com a boca no meio e aberta.
    val expressoes = listOf(Expressao(), Expressao(fechados = true), Expressao(boca = Boca.MEIA), Expressao(boca = Boca.ABERTA))
    val retratos = Retratos.comRetrato
    val porLinha = 4
    val rostos = Imagem(porLinha * 172, ((retratos.size + porLinha - 1) / porLinha) * 54)
    rostos.preencher(Cor.rgb(0x101828))
    val r = Pincel(rostos)
    for ((i, q) in retratos.withIndex()) {
        val x = i % porLinha * 172 + 3
        val y = i / porLinha * 54 + 2
        for ((k, e) in expressoes.withIndex()) r.sprite(Retratos.de(q, e, heroi)!!, x + k * 42, y)
        r.texto(q.nome, x, y + 40, Paleta.BRANCO)
    }
    salvar(ampliada(rostos, 2, false), File(destino, "retratos.png"))

    // O herói: os penteados, as roupas e as armaduras, em cada região.
    val conjuntos = Conjunto.entries
    val herois = Imagem(12 * 42 + 4, 6 * 42 + 4)
    herois.preencher(Cor.rgb(0x101828))
    val h2 = Pincel(herois)
    var n = 0
    fun por(a: Aparencia, eq: Equipamento, regiao: Regiao) {
        h2.sprite(Retratos.doHeroi(a, eq, regiao), n % 12 * 42 + 3, n / 12 * 42 + 3)
        n++
    }
    for (genero in Genero.entries) for ((i, pt) in Penteado.entries.withIndex()) for (j in 0 until 2) por(
        Aparencia("", TomDePele.entries[(i + j * 3) % 6], CorDoCabelo.entries[(i * 2 + j * 3 + genero.ordinal) % CorDoCabelo.entries.size], RoupaInicial.entries[(i + j) % 3], genero, pt),
        Equipamento(), Regiao.entries[(i + j * 6) % Regiao.entries.size],
    )
    for ((i, c) in conjuntos.withIndex()) for (genero in Genero.entries) por(
        Aparencia("", TomDePele.entries[i % 6], CorDoCabelo.entries[i % CorDoCabelo.entries.size], RoupaInicial.LENHADOR, genero, Penteado.entries[(i + genero.ordinal * 3) % 6]),
        // Na primeira vez, o conjunto inteiro; na segunda, só o peito, com o cabelo à mostra.
        Vestido(c, Tier.entries[i % 8]).let { Equipamento(cabeca = it.takeIf { genero == Genero.HEROI }, peito = it) }, Regiao.entries[i % Regiao.entries.size],
    )
    salvar(ampliada(herois, 3, false), File(destino, "retratos-heroi.png"))
    // As cabeças dos 21 conjuntos, nos dois jeitos de rosto.
    val cabecas = Imagem(7 * 42 + 4, 6 * 42 + 4)
    cabecas.preencher(Cor.rgb(0x101828))
    val h3 = Pincel(cabecas)
    for ((k, genero) in Genero.entries.withIndex()) for ((i, c) in conjuntos.withIndex()) h3.sprite(
        Retratos.doHeroi(
            Aparencia("", TomDePele.entries[(i + k) % 6], CorDoCabelo.entries[(i + k * 3) % CorDoCabelo.entries.size], RoupaInicial.LENHADOR, genero, Penteado.entries[(i + k * 3) % 6]),
            Vestido(c, Tier.entries[(i + k) % 8]).let { Equipamento(cabeca = it, peito = it) }, Regiao.entries[(i + k) % Regiao.entries.size],
        ),
        i % 7 * 42 + 3, (i / 7 + k * 3) * 42 + 3,
    )
    salvar(ampliada(cabecas, 4, false), File(destino, "retratos-cabecas.png"))
}
