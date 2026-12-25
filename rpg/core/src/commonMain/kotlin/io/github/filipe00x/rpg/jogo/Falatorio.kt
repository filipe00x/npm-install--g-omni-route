package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * O que os moradores dizem quando o herói fala com eles no mapa, fora das cenas da história: uma ou duas
 * falas curtas, que mudam com a partida (antes e depois do chefe da área, com o herói no teto de nível) e
 * a cada conversa ([vez]), para a vila parecer viva. As marcas de [io.github.filipe00x.rpg.historia.Texto]
 * valem aqui: {nome} e {a|b}.
 */
object Falatorio {
    fun falas(quem: Personagem, p: Partida, vez: Int): List<Fala> {
        if (p.regiao != Regiao.VALE_DO_TRIGO) {
            val prosa = Contos.da(p.regiao).prosas[quem]?.na(vez, p.regiao.marcoDoChefe in p.marcos)
            return (prosa ?: listOf("...")).map { Fala(quem, it) }
        }
        val chefeVencido = Regiao.VALE_DO_TRIGO.marcoDoChefe in p.marcos
        val opcoes: List<List<String>> = when (quem) {
            Personagem.VO_UME -> if (chefeVencido) {
                listOf(
                    listOf("O vale inteiro dormiu em paz esta noite. Faz tempo que eu não via isso, {nome}."),
                    listOf("Seu tio-avô Julius também voltava cheirando a fumaça. Só que um dia ele não voltou.", "Volte, ouviu?"),
                )
            } else {
                listOf(
                    listOf("Cansad{o|a}? A casa está aberta. Deite um pouco antes de sair de novo."),
                    listOf("Julius era o meu irmão mais velho. Ele também saiu por essa estrada, com essa mesma cara."),
                    listOf("Vi fumaça para os lados da pedreira. Nada que queima sozinho fica quieto tanto tempo."),
                )
            }
            Personagem.YUTO -> if (chefeVencido) {
                listOf(
                    listOf("Todo mundo está falando de você! Me conta de novo como foi o diabrete gigante!"),
                    listOf("Quando eu crescer, vou ser herói igual a você. Mas com uma espada maior."),
                )
            } else {
                listOf(
                    listOf("Você viu um javali de olho vermelho? O menino da fazenda disse que viu um do tamanho de uma carroça!"),
                    listOf("Me deixa segurar a sua arma? Só um pouquinho. Eu não conto pra vó."),
                    listOf("Os corvos do trigal me olham esquisito. Corvo não devia olhar assim, né?"),
                )
            }
            Personagem.AKARI -> listOf(
                listOf("A Madre diz que a bênção da Deusa é um presente. Eu acho que é um peso, também."),
                listOf("Se você se machucar, me procure. Eu ainda erro um pouco as rezas de cura, mas só um pouco."),
            )
            Personagem.AYAME -> if (chefeVencido) {
                listOf(
                    listOf("A Deusa Paimon sorri para você, {nome}. Ela sempre escolhe bem quem vai servi-la."),
                )
            } else {
                listOf(
                    listOf("Que a luz da Deusa Paimon guie os seus passos. Ela vê tudo o que você faz."),
                    listOf("Reze antes de dormir. A Deusa gosta de saber que pensamos nela."),
                )
            }
            Personagem.TETSU -> listOf(
                listOf("Ferro bom não se compra com pressa. Olhe a forja com calma e escolha o que combina com a sua mão."),
                listOf("Armadura pesada segura pancada, mas cansa a perna. Pense nisso antes de subir a pedreira."),
                listOf("Ninguém desce na pedreira desde o ataque. Se for, leve poções. Muitas."),
            )
            Personagem.PIARO -> when {
                p.noTeto && !chefeVencido -> listOf(
                    listOf("Você já tirou do vale tudo o que ele ensina. O resto está na Toca das Brasas, ao sudeste."),
                )
                chefeVencido -> listOf(
                    listOf("Hum. Nada mal. Mas não se encante com uma vitória: a próxima estrada é mais escura."),
                )
                else -> listOf(
                    listOf("Esquivar na hora certa vale mais que bater forte. Olhe o bicho antes de olhar a arma."),
                    listOf("Golpe forte é para quem está aberto. Espere ele errar, aí sim."),
                    listOf("Os monstros de longe são os mais chatos. Chegue perto pelo lado, não pela frente."),
                )
            }
            Personagem.INABA -> if (chefeVencido) {
                listOf(
                    listOf("Achei o meu feno no fundo da toca, todo chamuscado. Pelo menos os espantalhos sossegaram."),
                )
            } else {
                listOf(
                    listOf("Alguém anda roubando o feno do meu celeiro. O rastro vai para o sudeste, para a Toca das Brasas."),
                    listOf("Os espantalhos andam de noite. Eu vi! Ninguém acredita, mas eu vi."),
                    listOf("Se um espantalho do trigal piscar para você, corre. Não pergunta nada, corre."),
                )
            }
            else -> listOf(listOf("..."))
        }
        val escolhidas = opcoes[vez.mod(opcoes.size)]
        return escolhidas.map { Fala(quem, it) }
    }
}
