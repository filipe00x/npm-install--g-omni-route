package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.contornarColorido
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.Energia
import io.github.filipe00x.rpg.combate.EspacoDeHabilidade
import io.github.filipe00x.rpg.combate.HabilidadeDaClasse
import io.github.filipe00x.rpg.combate.HabilidadeDeLuta
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.itens.Efeitos

/** Um ícone vazio, para o botão de um espaço trancado, que leva o cadeado por cima do escuro. */
private val NADA = Sprite(1, 1, IntArray(1))

/** Os 4 botões que o herói leva para a luta, além da esquiva e da poção. */
enum class EspacoDaMontagem(val rotulo: String) {
    SIMPLES("Simples"),
    FORTE("Forte"),
    ULT("Ult"),
    PEITO("Peito"),
}

/**
 * A montagem para a luta, no campo de treino do Piaro. O herói leva 4 botões: a simples e a forte, a
 * ult, que vem da arma, e a ativa, que vem do peito. A simples e a forte começam sendo as da própria arma,
 * a primeira opção de cada aba, e podem dar lugar às 3 de cada espaço da classe (as que a proficiência
 * ainda não liberou ficam com cadeado). Para trocar a ult ou a ativa, troca-se a peça. [espaco] é a aba
 * aberta e [selecionado], a opção marcada nela. No relógio, a coroa troca a opção e um toque no nome abre a
 * descrição ([detalhes]).
 */
class TelaHabilidades(
    val aparencia: Aparencia,
    val equipamento: Equipamento,
    /** A proficiência com o tipo da arma na mão. */
    val proficiencia: Int,
    val montagem: Montagem,
    val espaco: EspacoDaMontagem,
    val selecionado: Int,
    val detalhes: Boolean = false,
) {
    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    /** Sem arma, o herói está com o forcado, que conta como uma lança. */
    private val arma: Arma = equipamento.arma?.arma ?: Arma.FORCADO
    val tipo: TipoDeArma = arma.tipo
    private val ult = Habilidades.ultDa(arma)
    private val ativa = equipamento.peito?.let { Efeitos.doConjunto(it.conjunto).peito }

    /** Uma linha da ficha de uma opção: o que é e quanto vale. [alerta] pinta o valor de vermelho. */
    class Dado(val rotulo: String, val valor: String, val alerta: Boolean = false)

    /** Uma opção da aba: o que mostrar e em que estado ela está. */
    class Opcao(
        val nome: String,
        val icone: Sprite,
        val etiqueta: String,
        val descricao: String,
        val liberada: Boolean,
        val emUso: Boolean,
        /** O que ela pede, ou de onde ela vem. */
        val origem: String,
        val ficha: List<Dado>,
    )

    /** A que vai para a luta em cada um dos dois botões: a escolhida, se a proficiência já a libera, ou a da arma. */
    private val valendo = if (montagem.valeCom(proficiencia)) montagem else Montagem.DA_ARMA
    private val simples: HabilidadeDeLuta = valendo.simplesCom(arma)
    private val forte: HabilidadeDeLuta = valendo.forteCom(arma)

    /** A primeira opção é a da própria [arma]; as outras 3, as da classe, que servem para qualquer arma do tipo. */
    private fun deLuta(h: HabilidadeDeLuta): Opcao {
        val daClasse = h is HabilidadeDaClasse
        val liberada = h.proficiencia <= proficiencia
        return Opcao(
            h.nome, IconesDasHabilidades.de(h),
            "${h.espaco.nome.uppercase()} · ${h.recarga} S" + if (h.movimento) " · MOVE" else "",
            h.descricao, liberada, emUso = h == simples || h == forte, origem = if (daClasse) "PROF. ${h.proficiencia}" else "DA ARMA",
            ficha = listOfNotNull(
                Dado("RECARGA", "${h.recarga} S"),
                Dado("MAGIA", "${if (h.espaco == EspacoDeHabilidade.SIMPLES) Batalha.CUSTO_SIMPLES else Batalha.CUSTO_FORTE}"),
                if (daClasse) Dado("LIBERA NA", "PROFICIÊNCIA ${h.proficiencia}", alerta = !liberada) else Dado("VEM DE", arma.nome.uppercase()),
                if (h.movimento) Dado("MOVIMENTO", "TAMBÉM LEVA O HERÓI") else null,
            ),
        )
    }

    /** As opções da aba aberta: a da arma e 3 da classe nas de luta, 1 na da ult e 1 (ou nenhuma) na do peito. */
    val opcoes: List<Opcao> = when (espaco) {
        EspacoDaMontagem.SIMPLES -> (listOf(Habilidades.daArma(arma).simples) + Habilidades.simples(tipo)).map(::deLuta)
        EspacoDaMontagem.FORTE -> (listOf(Habilidades.daArma(arma).forte) + Habilidades.fortes(tipo)).map(::deLuta)
        EspacoDaMontagem.ULT -> listOf(
            Opcao(
                ult.nome, IconesDasHabilidades.de(ult), "ULT · ENERGIA", ult.descricao, liberada = true, emUso = true,
                origem = "DA ARMA",
                ficha = listOf(
                    Dado("POR SEGUNDO", "+${Energia.POR_SEGUNDO}"),
                    Dado("POR GOLPE", "+${Energia.POR_GOLPE}"),
                    Dado("POR HABILIDADE", "+${Energia.POR_HABILIDADE}"),
                    Dado("POR ESQUIVA", "+${Energia.POR_DESVIO}"),
                    Dado("POR ${Energia.VIDA_POR_PONTO}% DE VIDA PERDIDA", "+1"),
                ),
            ),
        )
        EspacoDaMontagem.PEITO -> listOfNotNull(
            ativa?.let { a ->
                val peito = equipamento.peito!!
                Opcao(
                    a.nome, IconesDasHabilidades.PEITO, "ATIVA · ${a.recarga} S", a.descricao, liberada = true, emUso = true,
                    origem = "DO PEITO",
                    ficha = listOf(
                        Dado("RECARGA", "${a.recarga} S"),
                        Dado("VEM DE", "${peito.conjunto.nomeDoPeito.uppercase()} ${peito.tier.nome}"),
                    ),
                )
            },
        )
    }

    private val opcao: Opcao? = opcoes.getOrNull(selecionado.coerceIn(0, maxOf(0, opcoes.lastIndex)))

    /** O que o botão de baixo diz e se ele está aceso. */
    private val acao: Pair<String, Boolean>
        get() {
            val o = opcao ?: return "Sem peito" to false
            return when {
                espaco == EspacoDaMontagem.ULT -> "Da arma" to false
                espaco == EspacoDaMontagem.PEITO -> "Do peito" to false
                o.emUso -> "Em uso" to false
                !o.liberada -> "Prof. ${o.origem.removePrefix("PROF. ")}" to false
                else -> "Usar" to true
            }
        }

    /** A frase de baixo nas abas da ult e do peito, que não se escolhem aqui. */
    private val dica: String?
        get() = when (espaco) {
            EspacoDaMontagem.ULT -> "Vem da arma: ${arma.nome.lowercase()}. A energia que sobra fica para a próxima luta."
            EspacoDaMontagem.PEITO ->
                if (ativa != null) "Vem da peça de peito. Troque o peito para trocar." else "Vista uma peça de peito para ganhar este botão."
            else -> null
        }

    // ---- Os 4 botões da montagem ----------------------------------------------------------------

    /**
     * Os botões que vão para a luta, em fila, com o nome de cada um. O espaço da aba aberta fica
     * dourado; a ult aparece cheia, como fica quando está pronta. No relógio o nome fica numa
     * plaquinha por cima da borda de baixo do botão ([plaquinha]); no celular, embaixo dele.
     */
    private fun fileiraDaMontagem(p: Pincel, cx: Int, cy: Int, passo: Int, raio: Int, plaquinha: Boolean) {
        val m = Fontes.mini
        for ((i, e) in EspacoDaMontagem.entries.withIndex()) {
            val bx = cx + (2 * i - 3) * passo / 2
            val escolhido = e == espaco
            // Um espaço ainda fechado (o peito sem peça) fica escuro, com cadeado.
            fun trancado() {
                Interface.botaoRedondo(p, bx, cy, raio, NADA, destaque = escolhido)
                p.circuloCheio(bx, cy, raio - 2, Cor.comAlfa(Paleta.PRETO, 120))
                p.sprite(Interface.CADEADO, bx - Interface.CADEADO.largura / 2, cy - Interface.CADEADO.altura / 2)
            }
            when (e) {
                EspacoDaMontagem.SIMPLES -> Interface.botaoRedondo(p, bx, cy, raio, IconesDasHabilidades.de(simples), destaque = escolhido)
                EspacoDaMontagem.FORTE -> Interface.botaoRedondo(p, bx, cy, raio, IconesDasHabilidades.de(forte), destaque = escolhido)
                EspacoDaMontagem.ULT -> {
                    if (escolhido) p.circuloCheio(bx, cy, raio + 3, Paleta.DESTAQUE)
                    Interface.botaoDaUlt(p, bx, cy, raio, IconesDasHabilidades.de(ult), 1f)
                }
                EspacoDaMontagem.PEITO -> if (ativa != null) {
                    Interface.botaoRedondo(p, bx, cy, raio, IconesDasHabilidades.PEITO, destaque = escolhido)
                } else {
                    trancado()
                }
            }
            p.alvoRedondo(bx, cy, raio + 3, Toque.Aba(i))
            val r = e.rotulo.uppercase()
            val ly = if (plaquinha) cy + raio - 2 else cy + raio + 4
            p.retangulo(bx - m.largura(r) / 2 - 2, ly - 1, m.largura(r) + 4, m.altura + 2, Cor.comAlfa(Paleta.PRETO, if (plaquinha) 220 else 150))
            p.texto(r, bx - m.largura(r) / 2, ly, if (escolhido) Paleta.DESTAQUE else Paleta.TEXTO, m)
        }
    }

    /** O título: a classe e a proficiência com a arma. */
    private fun titulo(p: Pincel, cx: Int, y: Int) {
        val f = Fontes.normal
        val m = Fontes.mini
        val classe = tipo.classe
        val prof = "PROF. $proficiencia"
        val largura = f.largura(classe) + 6 + m.largura(prof) + 16
        val x = cx - largura / 2
        Interface.janela(p, x, y, largura, 15)
        p.texto(classe, x + 8, y + 2, Paleta.TEXTO)
        p.texto(prof, x + 8 + f.largura(classe) + 6, y + 6, Paleta.DESTAQUE, m)
    }

    private fun botaoDeAcao(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        val (rotulo, aceso) = acao
        val f = Fontes.normal
        Interface.janela(p, x, y, largura, altura, destaque = aceso)
        val bloqueada = opcao?.let { !it.liberada } == true
        val cor = when {
            aceso -> Paleta.DESTAQUE
            bloqueada -> Paleta.VIDA_INIMIGO
            else -> Paleta.TEXTO_APAGADO
        }
        val icone = if (bloqueada) Interface.CADEADO else null
        val total = f.largura(rotulo) + (icone?.let { it.largura + 3 } ?: 0)
        var tx = x + (largura - total) / 2
        val meio = y + altura / 2
        if (icone != null) {
            p.sprite(icone, tx, meio - icone.altura / 2)
            tx += icone.largura + 3
        }
        p.texto(rotulo, tx, meio - f.alturaMaiuscula / 2 - f.topoMaiuscula, cor, f)
    }

    // ---- Relógio --------------------------------------------------------------------------------

    private fun relogio(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val cx = ap.centroX
        val m = Fontes.mini
        // No alto, o campo do Vale com o título e os 4 botões. No relógio não cabe o herói.
        val yTitulo = ap.altura - ap.ultimaLinhaComMeiaLargura(48)
        val raio = 11
        val yBotoes = yTitulo + 15 + 3 + raio
        val yPainel = maxOf(yBotoes + raio - 2 + m.altura + 1 + 3, ap.altura * 45 / 100)
        CenarioBatalha.desenhar(p, 0, 0, w, yPainel, horizonte = yPainel * 62 / 100)
        titulo(p, cx, yTitulo)
        if (detalhes) {
            p.alvo(0, yTitulo + 19, w, ap.altura - yTitulo - 19, Toque.Detalhes)
            paginaDaDescricao(p, ap, yTitulo + 19)
            return
        }
        fileiraDaMontagem(p, cx, yBotoes, passo = 2 * raio + 8, raio = raio, plaquinha = true)
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)

        // Embaixo, o botão, o mais baixo que o círculo deixar. Entre ele e o painel, as opções da
        // aba, o nome da marcada e a etiqueta, que só aparece se couber (no relógio menor, não).
        val larguraBotao = 64
        val base = minOf(ap.ultimaLinhaComMeiaLargura(larguraBotao / 2 + 2), ap.altura - 6)
        val yBotao = base - 15
        val topo = yPainel + 5
        val livre = yBotao - topo
        val lado = if (livre >= 22 + 4 + 11 + 2) 22 else 18
        val vaoDoNome = if (lado == 22) 4 else 3
        val comEtiqueta = livre >= lado + vaoDoNome + 11 + 8 + 2
        val ocupado = lado + vaoDoNome + 11 + if (comEtiqueta) 8 else 0
        var y = topo + maxOf(0, (livre - 2 - ocupado) / 2)

        // As opções, em caixas: a marcada fica dourada, a que está em uso ganha um visto e as que a
        // proficiência ainda não liberou ficam apagadas, com cadeado.
        val vao = 6
        if (opcoes.isNotEmpty()) {
            val total = opcoes.size * lado + (opcoes.size - 1) * vao
            for ((i, o) in opcoes.withIndex()) {
                val x = cx - total / 2 + i * (lado + vao)
                caixaDaOpcao(p, x, y, lado, o, marcada = o === opcao)
                p.alvo(x - 2, y - 2, lado + 4, lado + 4, Toque.Opcao(i))
            }
            if (opcoes.size > 1) Componentes.setasDeGirar(p, cx - total / 2 - 5, cx + total / 2 + 4, y + lado / 2)
        }
        y += lado + vaoDoNome

        val o = opcao
        if (o != null) {
            val cor = if (o.liberada) Paleta.DESTAQUE else Paleta.TEXTO_APAGADO
            p.alvo(cx - 50, y - 2, 100, 13, Toque.Detalhes)
            p.textoCentro(caber(o.nome, 2 * ap.meiaLarguraNaFaixa(y, y + 10) - 10), cx, y, cor)
            if (comEtiqueta) p.textoCentro(o.etiqueta, cx, y + 11, Paleta.TEXTO_APAGADO, m)
        } else {
            Componentes.textoNoCirculo(p, ap, dica ?: "", topo + 2, yBotao - 2, Paleta.TEXTO_APAGADO)
        }
        botaoDeAcao(p, cx - larguraBotao / 2, yBotao, larguraBotao, 15)
        p.alvo(cx - larguraBotao / 2, yBotao - 2, larguraBotao, 19, Toque.Confirmar)
    }

    private fun caixaDaOpcao(p: Pincel, x: Int, y: Int, lado: Int, o: Opcao, marcada: Boolean) {
        Interface.janela(p, x, y, lado, lado, destaque = marcada)
        val ic = o.icone
        p.sprite(ic, x + (lado - ic.largura) / 2, y + (lado - ic.altura) / 2)
        if (!o.liberada) {
            p.retangulo(x + 2, y + 2, lado - 4, lado - 4, Cor.comAlfa(Paleta.PRETO, 150))
            val c = Interface.CADEADO
            p.sprite(c, x + (lado - c.largura) / 2, y + (lado - c.altura) / 2)
        }
        if (o.emUso) {
            // Um visto dourado no canto de cima.
            val vx = x + lado - 6
            val vy = y + 1
            p.retangulo(vx - 1, vy - 1, 7, 6, Paleta.PRETO)
            p.ponto(vx, vy + 2, Paleta.DESTAQUE)
            p.ponto(vx + 1, vy + 3, Paleta.DESTAQUE)
            p.ponto(vx + 2, vy + 2, Paleta.DESTAQUE)
            p.ponto(vx + 3, vy + 1, Paleta.DESTAQUE)
            p.ponto(vx + 4, vy, Paleta.DESTAQUE)
        }
    }

    /** No relógio: a descrição inteira da opção marcada, logo abaixo do título. */
    private fun paginaDaDescricao(p: Pincel, ap: Aparelho, y0: Int) {
        val f = Fontes.normal
        val m = Fontes.mini
        val cx = ap.centroX
        Componentes.painel(p, 0, y0, ap.largura, ap.altura - y0)
        var y = y0 + 5
        val o = opcao
        if (o == null) {
            Componentes.textoNoCirculo(p, ap, dica ?: "", y, ap.ultimaLinhaComMeiaLargura(36), Paleta.TEXTO_APAGADO)
            return
        }
        p.textoCentro(o.nome, cx, y, if (o.liberada) Paleta.DESTAQUE else Paleta.TEXTO_APAGADO, f)
        y += 11
        p.textoCentro(o.etiqueta, cx, y, Paleta.TEXTO_APAGADO, m)
        y += 9
        y = Componentes.textoNoCirculo(p, ap, o.descricao, y, ap.ultimaLinhaComMeiaLargura(36) - 9, Paleta.TEXTO)
        y += 2
        val daClasse = espaco == EspacoDaMontagem.SIMPLES || espaco == EspacoDaMontagem.FORTE
        val origem = if (o.liberada || !daClasse) o.origem else "PRECISA DE ${o.origem}"
        p.textoCentro(origem, cx, y, if (o.liberada) Paleta.TEXTO_APAGADO else Paleta.VIDA_INIMIGO, m)
    }

    // ---- Celular --------------------------------------------------------------------------------

    private val heroi: Sprite by lazy { Heroi.grande(aparencia, equipamento) }

    /** O campo de treino: o herói de frente para o boneco de palha, numa clareira do Vale. */
    private fun campoDeTreino(p: Pincel, largura: Int, altura: Int, pesY: Int) {
        CenarioBatalha.desenhar(p, 0, 0, largura, altura, horizonte = pesY - 14)
        CenarioBatalha.clareira(p, largura / 2, pesY - 1, 34, 5)
        val boneco = BonecoDeTreino.sprite
        val xBoneco = largura * 30 / 100
        p.elipseCheia(xBoneco, pesY, 9, 2, Cor.comAlfa(Paleta.PRETO, 80))
        p.sprite(boneco, xBoneco - boneco.largura / 2, pesY + 2 - boneco.altura)
        val xHeroi = largura * 66 / 100
        p.elipseCheia(xHeroi, pesY, 13, 2, Cor.comAlfa(Paleta.PRETO, 80))
        p.sprite(heroi, xHeroi - Heroi.LARGURA / 2 + 2, pesY + 2 - Heroi.ALTURA)
    }

    /** A altura de cada linha da lista do celular: cabe o ícone; nas telas altas, com folga. */
    private fun linhaDaLista(ap: Aparelho) = if (ap.altura >= 440) 17 else 14

    /**
     * A altura da cena do celular: a de sempre ou, se a lista e a maior descrição da aba precisarem, menos. Assim o texto
     * nunca é cortado, e a cena não muda de tamanho ao trocar de opção.
     */
    internal fun alturaDaCena(ap: Aparelho): Int {
        val janela = opcoes.maxOfOrNull { alturaDaDescricao(it, ap.largura - 12) } ?: 0
        val lista = maxOf(1, opcoes.size) * linhaDaLista(ap) + 4
        val painel = 5 + 19 + lista + 4 + janela + 4 + ALTURA_DO_BOTAO + 4 + ap.margemBase
        return minOf(ap.alturaDaCenaNoCelular, ap.altura - ap.margemTopo - painel)
    }

    /** A altura da janela que mostra a opção inteira, com a dica, num celular em que ela tem [largura]. */
    private fun alturaDaDescricao(o: Opcao, largura: Int): Int {
        val f = Fontes.normal
        val doTexto = f.quebrar(o.descricao, largura - 14).size * 10
        val daDica = dica?.let { 6 + f.quebrar(it, largura - 14).size * 10 } ?: 0
        return 4 + 12 + doTexto + (if (o.ficha.isEmpty()) 0 else 7 + o.ficha.size * 8) + daDica + 4
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val linha = linhaDaLista(ap)
        val alturaLista = maxOf(1, opcoes.size) * linha + 4
        val alturaCena = alturaDaCena(ap)
        p.retangulo(0, 0, w, topo, Paleta.PRETO)
        val f = Fontes.normal
        val m = Fontes.mini

        // A cena na metade da resolução, ampliada 2×, como na criação e na loja. Embaixo dela, por
        // cima do campo, os 4 botões que vão para a luta.
        val meia = Imagem((w + 1) / 2, (alturaCena + 1) / 2)
        val yFileira = alturaCena - 30
        campoDeTreino(Pincel(meia), meia.largura, meia.altura, pesY = (yFileira - 18) / 2)
        p.recortado(0, topo, w, alturaCena) { p.ampliada(meia, 0, topo, 2) }
        titulo(p, w / 2, topo + 6)
        fileiraDaMontagem(p, w / 2, topo + yFileira, passo = 46, raio = 14, plaquinha = false)

        // Painel de baixo: as abas, as opções, a descrição e o botão.
        val yPainel = topo + alturaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val base = ap.altura - ap.margemBase - 4
        var y = yPainel + 5
        val larguraAba = (w - 12 - 3 * 3) / 4
        for ((i, e) in EspacoDaMontagem.entries.withIndex()) {
            Interface.botao(p, 6 + i * (larguraAba + 3), y, larguraAba, 15, e.rotulo, selecionado = e == espaco)
            p.alvo(6 + i * (larguraAba + 3), y - 2, larguraAba, 18, Toque.Aba(i))
        }
        y += 19

        // A lista: o ícone, o nome e, à direita, se está em uso, a recarga ou o cadeado.
        Interface.janela(p, 6, y, w - 12, alturaLista)
        if (opcoes.isEmpty()) p.texto("Nenhuma peça de peito", 12, y + 3, Paleta.TEXTO_APAGADO)
        for ((i, o) in opcoes.withIndex()) {
            val ly = y + 2 + i * linha
            val marcada = o === opcao
            p.alvo(8, ly, w - 16, linha, Toque.Opcao(i))
            if (marcada) p.retangulo(8, ly, w - 16, linha, Paleta.JANELA_FUNDO_CLARO)
            val ic = o.icone
            p.sprite(ic, 9 + (15 - ic.largura) / 2, ly + (linha - ic.altura) / 2)
            val deLuta = espaco == EspacoDaMontagem.SIMPLES || espaco == EspacoDaMontagem.FORTE
            val (direita, corDireita) = when {
                o.emUso -> (if (deLuta) "EM USO" else o.origem) to Paleta.DESTAQUE
                !o.liberada -> o.origem to Paleta.VIDA_INIMIGO
                else -> o.etiqueta.substringAfter("· ").substringBefore(" ·") to Paleta.TEXTO_APAGADO
            }
            val xd = w - 11 - m.largura(direita)
            if (!o.liberada) p.sprite(Interface.CADEADO, xd - Interface.CADEADO.largura - 3, ly + (linha - Interface.CADEADO.altura) / 2)
            val corNome = when {
                !o.liberada -> Paleta.TEXTO_APAGADO
                marcada -> Paleta.DESTAQUE
                else -> Paleta.TEXTO
            }
            p.texto(caber(o.nome, xd - 14 - 28), 28, ly + (linha - 12) / 2 + 1, corNome, f)
            p.texto(direita, xd, ly + (linha - 12) / 2 + 4, corDireita, m)
        }
        y += alturaLista + 4

        val alturaBotao = ALTURA_DO_BOTAO
        janelaDaDescricao(p, 6, y, w - 12, (base - alturaBotao - 4) - y)

        // A proficiência com a arma, em 10 marcas, e o botão.
        val yBotao = base - alturaBotao
        p.texto("PROFICIÊNCIA", 9, yBotao + 2, Paleta.TEXTO_APAGADO, m)
        for (i in 0 until 10) {
            val px = 9 + i * 8
            val cheia = i < proficiencia
            p.retangulo(px, yBotao + 10, 6, 7, Paleta.PRETO)
            p.retangulo(px + 1, yBotao + 11, 4, 5, if (cheia) Paleta.DESTAQUE else Paleta.BARRA_VAZIA)
            if (cheia) p.linhaH(px + 1, yBotao + 15, 4, Paleta.OURO1)
        }
        val larguraBotao = 86
        botaoDeAcao(p, w - 6 - larguraBotao, yBotao, larguraBotao, alturaBotao)
        p.alvo(w - 6 - larguraBotao, yBotao, larguraBotao, alturaBotao, Toque.Confirmar)
    }

    /**
     * No celular: o nome e a etiqueta, a descrição, a ficha (recarga e o que libera; na ult, quanto
     * de energia cada coisa dá) e, embaixo, a dica das abas que não se escolhem aqui.
     */
    private fun janelaDaDescricao(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        val f = Fontes.normal
        val m = Fontes.mini
        Interface.janela(p, x, y, largura, altura)
        val xt = x + 6
        val larguraTexto = largura - 14
        val fundo = y + altura - 4
        val linhasDaDica = dica?.let { f.quebrar(it, larguraTexto) } ?: emptyList()
        val o = opcao
        var dy = y + 4
        if (o == null) {
            for (l in linhasDaDica) {
                p.texto(l, xt, dy, Paleta.TEXTO_APAGADO, f)
                dy += 10
            }
            return
        }
        p.texto(o.nome, xt, dy, if (o.liberada) Paleta.DESTAQUE else Paleta.TEXTO_APAGADO, f)
        p.texto(o.etiqueta, x + largura - 6 - m.largura(o.etiqueta), dy + 4, Paleta.TEXTO_APAGADO, m)
        dy += 12
        val alturaDaFicha = if (o.ficha.isEmpty()) 0 else 7 + o.ficha.size * 8
        val alturaDaDica = if (linhasDaDica.isEmpty()) 0 else 4 + linhasDaDica.size * 10
        val cabem = ((fundo - alturaDaDica - alturaDaFicha) - dy) / 10
        for (l in f.quebrar(o.descricao, larguraTexto).take(cabem.coerceAtLeast(1))) {
            p.texto(l, xt, dy, Paleta.TEXTO, f)
            dy += 10
        }
        if (o.ficha.isNotEmpty()) {
            dy += 3
            p.linhaH(xt, dy, larguraTexto, Paleta.JANELA_BORDA_INTERNA)
            dy += 4
            val xValor = xt + o.ficha.maxOf { m.largura(it.rotulo) } + 8
            for (d in o.ficha) {
                p.texto(d.rotulo, xt, dy, Paleta.TEXTO_APAGADO, m)
                p.texto(d.valor, xValor, dy, if (d.alerta) Paleta.VIDA_INIMIGO else Paleta.TEXTO, m)
                dy += 8
            }
        }
        if (linhasDaDica.isNotEmpty()) {
            var yd = fundo - linhasDaDica.size * 10
            p.linhaH(xt, yd - 3, larguraTexto, Paleta.JANELA_BORDA_INTERNA)
            for (l in linhasDaDica) {
                p.texto(l, xt, yd, Paleta.TEXTO_APAGADO, f)
                yd += 10
            }
        }
    }

    private companion object {
        /** A altura do botão de baixo, no celular. */
        const val ALTURA_DO_BOTAO = 20
    }
}

/**
 * O boneco de treino do Piaro: uma cabeça de estopa com um alvo pintado, um corpo de palha amarrado
 * na cintura, braços de pau com feixes de palha nas pontas e um poste num pé de tábuas.
 */
internal object BonecoDeTreino {
    private val CORES = mapOf(
        'k' to Paleta.MADEIRA0, 'm' to Paleta.MADEIRA1, 'M' to Paleta.MADEIRA2, 'n' to Paleta.MADEIRA3,
        't' to Paleta.TRIGO0, 'u' to Paleta.TRIGO1, 'v' to Paleta.TRIGO2, 'w' to Paleta.TRIGO3,
        'a' to Paleta.TERRA0, 'b' to Paleta.TERRA1, 'c' to Paleta.TERRA2, 'd' to Paleta.TERRA3,
        'r' to Paleta.TELHA1, 'R' to Paleta.FLOR_VERMELHA, 'W' to Paleta.PAREDE3,
        'o' to Paleta.PAREDE0, 'O' to Paleta.PAREDE1,
    )

    private const val DESENHO = """
        ............w.v
        ...........vwvwv
        ..........dddcccb
        .........ddddcccbb
        ........dddcRRRcccb
        ........ddcRWWWRccb
        ........dccRWRWRcbb
        ........cccRWWWrcbb
        ........cccbrrrbbba
        .........cccbbbbba
        ..........bbbbbaa
        ...........OOOOo
        ..w......wvvvuuuut......v
        .wvv....vwwvvvuuuut....vut
        .vvuOMMvwvvwvuuvuuttMMOuut
        .vuuOmmvwvvwvuuuuuttmmOutt
        .utu...vvwvvvuvuutut...utu
        ..t....wvwvvwuuuutut....t
        .......wvwvvwuuvuuut
        .......vvvwvvuuvuttt
        .......vwvwvvvuuuutt
        .......vwvvvwvuuutut
        .......OOOOOOOOOOOoo
        .......vvwvvvuuOutut
        .......vwvvwvuuOuttt
        .......wvvwvvuvouutt
        .......vvwvvwuuuuutt
        .......vwvvvvuuvuttt
        .......vvwvwvuuuutut
        ........vvvvuuuuutt
        .........vvuuuuutt
        .........v.wMmku.t
        ............Mmk
        ............Mmk
        ............Mmk
        ............Mmk
        ............Mmk
        ............Mmk
        .......nnMMMMMMMMMMm
        .......mmmmmmmmmmmmk
    """

    val sprite: Sprite by lazy {
        val desenho = Sprite.de(DESENHO, CORES)
        val img = Imagem(desenho.largura + 2, desenho.altura + 2)
        Pincel(img).sprite(desenho, 1, 1)
        contornarColorido(img)
        Sprite.de(img)
    }
}
