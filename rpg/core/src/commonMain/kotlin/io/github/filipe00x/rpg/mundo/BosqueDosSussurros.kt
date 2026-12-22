package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Casas
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Estilo
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.Placa
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.historia.Personagem

/**
 * O Bosque dos Sussurros, a região 2 (níveis 30 a 75), 60×44 tiles. A estrada entra pelo oeste, vinda do
 * Vale, passa pela clareira da Vovó Carvalha, cruza o riacho, atravessa a Aldeia do Musgo e some na Mata Funda,
 * a leste, onde as teias da Tecelã a fecham. Dela saem as trilhas: a dos lobos, ao sul da entrada; a do
 * santuário esquecido, ao norte da aldeia; a dos cogumelos, a nordeste; a do charco, ao sul; e a das teias, a
 * sudeste, que acaba na boca do ninho.
 */
object BosqueDosSussurros {
    const val ID = "bosque"

    /** Onde aparece quem vem do Vale, da Estrada Real e do ninho. */
    val DO_VALE = 1 to 12
    val DA_ESTRADA = 55 to 20
    val DO_NINHO = 50 to 37

    /** De frente para a Vovó Carvalha. */
    val CARVALHA = 13 to 10

    /** Ao lado da fogueira da praça. */
    val FOGUEIRA = 33 to 19

    private val LUZ_AZUL = Cor.rgb(0x8CE8F0)
    private val LUZ_DO_FOGO = Cor.rgb(0xF8A848)

    val mapa: MapaRegiao by lazy {
        Construtor(60, 44, Bioma.BOSQUE, semente = 2).run {
            // ---- O chão: o riacho, os caminhos e as clareiras.
            mancha(Solo.FLORES, 13f, 9.5f, 6f, 4.5f)
            mancha(Solo.CAMINHO, 31.5f, 17.5f, 6.5f, 3.4f)
            rio(2.4f, 22 to 0, 20 to 7, 19 to 15, 20 to 22, 24 to 29, 26 to 33)
            mancha(Solo.LAMA, 28f, 36.5f, 10f, 5.5f)
            mancha(Solo.AGUA, 24f, 36f, 3.4f, 2.2f)
            mancha(Solo.AGUA, 33f, 38.5f, 3f, 1.8f)
            mancha(Solo.AGUA, 4f, 4f, 2.6f, 1.9f)
            trilha(2, 0 to 12, 16 to 12)
            trilha(1, 15 to 12, 24 to 12)
            trilha(2, 23 to 12, 26 to 16, 38 to 17, 44 to 19, 52 to 20, 59 to 20)
            // As trilhas que saem da estrada.
            trilha(1, 7 to 13, 7 to 19, 10 to 23, 8 to 28)
            trilha(1, 29 to 15, 29 to 9, 32 to 6)
            trilha(1, 41 to 18, 45 to 13, 50 to 8)
            trilha(1, 30 to 20, 29 to 27, 28 to 32)
            trilha(1, 50 to 20, 47 to 27, 47 to 34, 50 to 37)
            trilha(1, 13 to 12, 13 to 10)
            // O mato alto da mata: samambaias que escondem.
            mancha(Solo.TRIGO, 12f, 27f, 2.6f, 2f, sobre = setOf(Solo.GRAMA))
            mancha(Solo.TRIGO, 49f, 17f, 2.6f, 1.4f, sobre = setOf(Solo.GRAMA))
            mancha(Solo.TRIGO, 45f, 24.5f, 2.6f, 1.8f, sobre = setOf(Solo.GRAMA))
            mancha(Solo.FLORES, 50f, 6.5f, 6f, 3.6f, sobre = setOf(Solo.GRAMA))
            mancha(Solo.ROCHA, 32f, 5f, 4.4f, 2.6f)
            mancha(Solo.ROCHA, 7f, 28.5f, 3.4f, 2.2f, sobre = setOf(Solo.GRAMA))
            ponte(18, 12, 4)

            // ---- A clareira da Vovó Carvalha.
            parado("carvalha", Personagem.CARVALHA, Marcos.CARVALHA, 11, 5, 4, 4, pc = 13, pl = 9)
            placa("bosque", 4, 10, "Bosque dos Sussurros. Fale baixo: as árvores repetem.")
            placa("musgo", 24, 14, "Aldeia do Musgo, à frente. Tranque a janela ao dormir. É sério.")

            // ---- A Aldeia do Musgo.
            predio("curtume", "Curtume da Hisa", TipoDePonto.LOJA, Casas.casa(Estilo.MUSGO, 3, Placa.LOJA), 25, 10)
            predio("estalagem", "Estalagem do Toco", TipoDePonto.ESTALAGEM, Casas.casa(Estilo.MUSGO, 4, Placa.ESTALAGEM, 1), 32, 10, w = 4)
            casa(Casas.casa(Estilo.MUSGO, 3, variante = 2), 38, 11)
            predio(
                "curandeira", "Casa da Dona Shiho", TipoDePonto.CASA, Casas.casa(Estilo.MUSGO, 3, Placa.POCOES, 3), 24, 20,
                texto = "Dona Shiho faz você beber uma coisa amarga e deitar um pouco. Você acorda novo. Vida e magia cheias.",
            )
            casa(Casas.casa(Estilo.MUSGO, 3, variante = 1), 37, 20)
            fumaca(25, 10, 48 - 11, -4)
            fumaca(32, 10, 64 - 11, -4)
            fumaca(38, 11, 48 - 11, -4)
            fumaca(37, 20, 48 - 11, -4)
            quadro(30, 14)
            por(Construcoes.POCO, 35, 16, tipo = TipoDeObjeto.PEDRA)
            por(Marcos.FOGUEIRA, 31, 19, w = 2, tipo = TipoDeObjeto.CERCA)
            varios(Marcos.BANCO_DE_TORA, TipoDeObjeto.CERCA, 30 to 21, 34 to 20)
            varios(Marcos.LAMPIAO, TipoDeObjeto.CERCA, 27 to 15, 37 to 16, 35 to 20)
            varios(Marcos.TOCO, TipoDeObjeto.CERCA, 42 to 14, 43 to 16)
            por(Marcos.LENHA, 41, 12, w = 2, tipo = TipoDeObjeto.CERCA)
            trilha(1, 26 to 13, 26 to 16)
            trilha(1, 34 to 13, 34 to 16)
            trilha(1, 25 to 23, 29 to 23)
            galinheiro(38, 15, 3, 2)
            lume(31, 19, LUZ_DO_FOGO, raio = 34, dx = 16, dy = 8)
            for ((c, l) in listOf(27 to 15, 37 to 16, 35 to 20)) lume(c, l, Cor.rgb(0xF8D078), raio = 24, dy = -8)

            // ---- O santuário esquecido, ao norte da aldeia.
            monumento(
                "santuario", "Santuário da Aurora", Marcos.SANTUARIO, 30, 2, 3, 2,
                "A Senhora da Aurora, de mãos juntas. Alguém riscou os olhos dela com uma faca, com muita força.",
            )
            varios(Construcoes.MURO, TipoDeObjeto.CERCA, 27 to 4, 28 to 4, 35 to 4, 36 to 5, 27 to 6)
            bau("santuario", 35, 6)

            // ---- A clareira dos cogumelos.
            varios(Natureza.COGUMELAO, TipoDeObjeto.ARVORE, 45 to 4, 53 to 3, 56 to 7, 46 to 9, 49 to 2, w = 2, h = 2)
            varios(Natureza.COGUMELO_AZUL, TipoDeObjeto.CERCA, 48 to 7, 52 to 6, 55 to 10)
            varios(Natureza.COGUMELO_ROXO, TipoDeObjeto.CERCA, 47 to 5, 54 to 9)
            for ((c, l) in listOf(45 to 4, 53 to 3, 56 to 7, 46 to 9, 49 to 2)) lume(c, l, LUZ_AZUL, raio = 26, dx = 16, dy = 6)
            for ((c, l) in listOf(48 to 7, 52 to 6, 55 to 10)) lume(c, l, LUZ_AZUL, raio = 16)
            bau("cogumelos", 57, 4)

            // ---- A trilha dos lobos: a pedra grande e a toca deles.
            varios(Construcoes.ROCHEDO, TipoDeObjeto.PEDRA, 3 to 27, 5 to 24, 4 to 30, w = 2, h = 2)
            varios(Construcoes.OSSOS, TipoDeObjeto.ENFEITE, 6 to 28, 9 to 30, 8 to 27, noChao = true)
            por(Natureza.TRONCO_CAIDO, 11, 21, w = 2, tipo = TipoDeObjeto.CERCA)
            bau("lobos", 2, 32, pc = 3, pl = 32)

            // ---- O charco das vagens.
            varios(Natureza.TABOA, TipoDeObjeto.ENFEITE, 21 to 35, 26 to 38, 30 to 40, 36 to 37, 22 to 38, 31 to 36, 35 to 40)
            varios(Natureza.CASULO, TipoDeObjeto.CERCA, 34 to 34, 37 to 35, 20 to 40)
            varios(Natureza.ARVORE_DO_BREJO, TipoDeObjeto.ARVORE, 18 to 32, 38 to 38, 27 to 41, w = 2, h = 2)
            bau("charco", 37, 41)

            // ---- As teias, até a boca do ninho.
            predio(
                "ninho", "Ninho da Tecelã", TipoDePonto.TOCA, Marcos.BOCA_DO_NINHO, 49, 34, w = 4, h = 2, porta = 1,
                destino = Triple(NinhoDaTecela.ID, NinhoDaTecela.ENTRADA.first, NinhoDaTecela.ENTRADA.second), solidez = TipoDeObjeto.PEDRA,
            )
            varios(Natureza.TEIA, TipoDeObjeto.CERCA, 43 to 31, 54 to 33, 44 to 38, 54 to 39, w = 2)
            varios(Natureza.CASULO, TipoDeObjeto.CERCA, 46 to 32, 53 to 37, 48 to 40, 56 to 36, 42 to 35)
            varios(Natureza.TEIA_NO_CHAO, TipoDeObjeto.ENFEITE, 49 to 38, 45 to 35, 52 to 31, w = 2, h = 2, noChao = true)
            varios(Natureza.ARVORE_MORTA, TipoDeObjeto.ARVORE, 42 to 28, 55 to 29, 41 to 39, 57 to 41, 51 to 41, w = 2, h = 2)
            bau("teias", 57, 38)

            // ---- As passagens: o Vale, a oeste, e a Estrada Real, a leste, fechada pelas teias.
            passagem(
                "saida.vale", "Vale do Trigo", TipoDePonto.SAIDA, 0, 11, 1, 3, 0, 12,
                Triple(ValeDoTrigo.ID, ValeDoTrigo.DO_BOSQUE.first, ValeDoTrigo.DO_BOSQUE.second),
            )
            passageiro(Marcos.TEIAS_NA_ESTRADA, 57, 19, h = 4, ate = Regiao.BOSQUE_DOS_SUSSURROS.marcoDoChefe)
            passagem(
                "saida.estrada", "Estrada Real", TipoDePonto.SAIDA, 57, 19, 3, 3, 56, 20, null,
                exige = Regiao.BOSQUE_DOS_SUSSURROS.marcoDoChefe,
                fechado = "Fios grossos como corda fecham a estrada de tronco a tronco. Enquanto a dona deles viver, eles voltam a crescer.",
            )

            // ---- A gente da aldeia.
            morador(
                Personagem.HISA, Aparencia("Hisa", TomDePele.CLARA, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.TRANCA),
                28, 14, equipamento = Equipamento(peito = Vestido(Conjunto.RASTREADOR)),
            )
            morador(Personagem.KODA, Aparencia("Koda", TomDePele.MORENA, CorDoCabelo.CASTANHO, RoupaInicial.LENHADOR), 39, 18)
            morador(
                Personagem.SHIHO, Aparencia("Shiho", TomDePele.DOURADA, CorDoCabelo.GRISALHO, RoupaInicial.LAVRADOR, Genero.HEROINA, Penteado.COQUE),
                27, 19, velocidade = 1f,
            )
            morador(
                Personagem.MIO, Aparencia("Mio", TomDePele.CLARA, CorDoCabelo.PRETO, RoupaInicial.LAVRADOR, Genero.HEROINA, Penteado.CHANEL),
                36, 18, crianca = true,
            )
            morador(
                Personagem.RIKU, Aparencia("Riku", TomDePele.CLARA, CorDoCabelo.PRETO, RoupaInicial.ANDARILHO, Genero.HEROI, Penteado.ESPETADO),
                36, 19, raio = 3, crianca = true, desde = Regiao.BOSQUE_DOS_SUSSURROS.marcoDoChefe,
            )

            // ---- As áreas com nome.
            zona("Aldeia do Musgo", 22, 8, 20, 17)
            zona("Clareira da Carvalha", 8, 4, 12, 10)
            zona("Poço dos Ecos", 0, 0, 9, 8, niveis = 31..38)
            zona("Trilha dos Lobos", 1, 17, 17, 16, niveis = 30..40)
            zona("Santuário Esquecido", 24, 0, 16, 8, niveis = 40..49)
            zona("Clareira dos Cogumelos", 42, 0, 18, 13, niveis = 37..47)
            zona("Charco das Vagens", 17, 30, 23, 14, niveis = 45..56)
            zona("Mata Funda", 42, 13, 18, 14, niveis = 50..64)
            zona("Reino das Teias", 40, 27, 20, 17, niveis = 60..73)
            lugar(Lugar("Aldeia do Musgo", "Curtume, estalagem e quadro", TipoLugar.VILA, 31, 17, resumo = "Curtume e estalagem"))
            lugar(Lugar("Vale do Trigo", "Região 1 · nível 1 a 30", TipoLugar.SAIDA, 0, 12, resumo = "Nível 1 a 30"))
            lugar(Lugar("Estrada Real", "Região 3 · nível 75 ou mais", TipoLugar.SAIDA, 59, 20, resumo = "Nível 75 ou mais"))

            // ---- A mata, por fim, no que sobrou.
            val funda = listOf(Natureza.ARVORE_FUNDA, Natureza.ARVORE_FUNDA, Natureza.PINHEIRO, Natureza.PINHEIRO_AZUL)
            val pinhal = listOf(Natureza.PINHEIRO, Natureza.PINHEIRO, Natureza.PINHEIRO_AZUL)
            reservar(4, 21, 8, 10)
            reservar(24, 33, 9, 6)
            reservar(46, 3, 8, 7)
            reservar(44, 16, 12, 8)
            reservar(44, 29, 12, 12)
            reservar(28, 2, 8, 6)
            borda(pinhal, fundura = 4)
            mata(funda, 17f, 5f, 3.5f, 4.5f)
            mata(funda, 25f, 5f, 3f, 4.5f)
            mata(funda, 40f, 6f, 3.4f, 5.5f)
            mata(pinhal, 14f, 18f, 5f, 3f)
            mata(pinhal, 15f, 32f, 3.6f, 8f)
            mata(funda, 36f, 28f, 6f, 3.4f)
            mata(funda, 53f, 25f, 7f, 3.4f)
            mata(funda, 41f, 25f, 2.6f, 3f)
            mata(funda, 53f, 14f, 6.5f, 2.4f)
            mata(pinhal, 7f, 38f, 8f, 5f)
            espalhar(26, listOf(Natureza.MOITA_DA_MATA), TipoDeObjeto.ARBUSTO)
            espalhar(12, listOf(Natureza.COGUMELO_AZUL, Natureza.COGUMELO_VERMELHO), TipoDeObjeto.CERCA)
            espalhar(6, listOf(Natureza.COGUMELO_AZUL), TipoDeObjeto.CERCA, 0, 0, 10, 9)
            espalhar(10, funda, TipoDeObjeto.ARVORE, lado = 2)
            espalhar(8, listOf(Marcos.TOCO), TipoDeObjeto.CERCA)

            fechar(ID, "Bosque dos Sussurros", Regiao.BOSQUE_DOS_SUSSURROS.faixa, DO_VALE, clima = Clima.VAGALUMES, penumbra = 34)
        }
    }
}
