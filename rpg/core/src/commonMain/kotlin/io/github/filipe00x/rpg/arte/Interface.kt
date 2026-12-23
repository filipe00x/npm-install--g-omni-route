package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fonte
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** Elementos de interface: janelas, botões, barras e ícones. */
object Interface {

    /**
     * Janela com fundo escuro e borda clara de cantos arredondados.
     * Com [destaque], a borda fica dourada e o fundo um pouco mais claro.
     */
    fun janela(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, destaque: Boolean = false) {
        val borda = if (destaque) Paleta.DESTAQUE else Paleta.JANELA_BORDA
        val fundo = if (destaque) Paleta.JANELA_FUNDO_CLARO else Paleta.JANELA_FUNDO
        // Contorno preto por fora, para a janela se destacar sobre o cenário.
        p.linhaH(x + 2, y - 1, largura - 4, Paleta.PRETO)
        p.linhaH(x + 2, y + altura, largura - 4, Paleta.PRETO)
        p.linhaV(x - 1, y + 2, altura - 4, Paleta.PRETO)
        p.linhaV(x + largura, y + 2, altura - 4, Paleta.PRETO)
        p.ponto(x, y, Paleta.PRETO)
        p.ponto(x + largura - 1, y, Paleta.PRETO)
        p.ponto(x, y + altura - 1, Paleta.PRETO)
        p.ponto(x + largura - 1, y + altura - 1, Paleta.PRETO)
        p.retangulo(x + 2, y + 2, largura - 4, altura - 4, fundo)
        p.linhaH(x + 2, y, largura - 4, borda)
        p.linhaH(x + 2, y + altura - 1, largura - 4, borda)
        p.linhaV(x, y + 2, altura - 4, borda)
        p.linhaV(x + largura - 1, y + 2, altura - 4, borda)
        p.ponto(x + 1, y + 1, borda)
        p.ponto(x + largura - 2, y + 1, borda)
        p.ponto(x + 1, y + altura - 2, borda)
        p.ponto(x + largura - 2, y + altura - 2, borda)
        val interna = if (destaque) Paleta.OURO0 else Paleta.JANELA_BORDA_INTERNA
        p.linhaH(x + 2, y + 1, largura - 4, interna)
        p.linhaH(x + 2, y + altura - 2, largura - 4, interna)
        p.linhaV(x + 1, y + 2, altura - 4, interna)
        p.linhaV(x + largura - 2, y + 2, altura - 4, interna)
    }

    /** Botão com ícone opcional e rótulo centralizados. */
    fun botao(
        p: Pincel, x: Int, y: Int, largura: Int, altura: Int, rotulo: String,
        icone: Sprite? = null, selecionado: Boolean = false, fonte: Fonte = Fontes.normal,
    ) {
        janela(p, x, y, largura, altura, destaque = selecionado)
        val corTexto = if (selecionado) Paleta.DESTAQUE else Paleta.TEXTO
        val larguraTexto = fonte.largura(rotulo)
        val larguraIcone = if (icone != null) icone.largura + 3 else 0
        val total = larguraIcone + larguraTexto
        var cx = x + (largura - total) / 2
        val meio = y + altura / 2
        if (icone != null) {
            p.sprite(icone, cx, meio - icone.altura / 2)
            cx += larguraIcone
        }
        // Centraliza pelo corpo das maiúsculas, não pela célula inteira.
        val topo = meio - fonte.alturaMaiuscula / 2 - fonte.topoMaiuscula
        p.texto(rotulo, cx, topo, corTexto, fonte)
    }

    /** Barra de vida ou magia, com 5 px de altura. */
    fun barra(p: Pincel, x: Int, y: Int, largura: Int, valor: Int, maximo: Int, cheia: Int, escura: Int) {
        p.retangulo(x, y, largura, 5, Paleta.PRETO)
        p.retangulo(x + 1, y + 1, largura - 2, 3, Paleta.BARRA_VAZIA)
        val preenchido = if (maximo <= 0) 0 else ((largura - 2) * valor.coerceIn(0, maximo)) / maximo
        if (preenchido > 0) {
            p.retangulo(x + 1, y + 1, preenchido, 2, cheia)
            p.linhaH(x + 1, y + 3, preenchido, escura)
        }
    }

    private val PALETA_ICONES = mapOf(
        'k' to Paleta.CONTORNO,
        'a' to Paleta.PEDRA3, 'A' to Paleta.PEDRA2,
        'o' to Paleta.OURO2, 'O' to Paleta.OURO1, 'y' to Paleta.OURO3,
        'r' to Paleta.FLOR_VERMELHA, 'R' to Paleta.TELHA1,
        'w' to Paleta.BRANCO, 'g' to Paleta.AGUA4,
        'b' to Paleta.TUNICA2, 'B' to Paleta.TUNICA1,
        't' to Paleta.TELHA2, 'p' to Paleta.PAREDE3, 'm' to Paleta.MADEIRA1,
        'v' to Paleta.VIDA, 'c' to Paleta.TEXTO,
        'x' to Paleta.ROXO2, 'X' to Paleta.ROXO1, 'M' to Paleta.MADEIRA2,
        'e' to Paleta.ENERGIA, 'E' to Paleta.ENERGIA_CLARA,
    )

    private fun icone(desenho: String) = Sprite.de(desenho, PALETA_ICONES)

    val ESPADA: Sprite by lazy {
        icone(
            """
            ......kk
            .....kak
            ....kak.
            .k.kak..
            .kkak...
            ..kk....
            .kokk...
            kok.....
            """,
        )
    }

    val BRILHO: Sprite by lazy {
        icone(
            """
            ...o...
            ...o...
            ..oyo..
            ooywyoo
            ..oyo..
            ...o...
            ...o...
            """,
        )
    }

    val POCAO: Sprite by lazy {
        icone(
            """
            ..kkk..
            ..kgk..
            .kgggk.
            krrrrrk
            krwrrrk
            krrrrrk
            .kRRRk.
            ..kkk..
            """,
        )
    }

    val ESCUDO: Sprite by lazy {
        icone(
            """
            kkkkkkk
            kbbobbk
            kbbobbk
            koooook
            kBBoBBk
            .kBoBk.
            ..kok..
            ...k...
            """,
        )
    }

    val CASA: Sprite by lazy {
        icone(
            """
            ...kk...
            ..kttk..
            .kttttk.
            kttttttk
            .kppppk.
            .kpmmpk.
            .kpmmpk.
            .kkkkkk.
            """,
        )
    }

    val ALERTA: Sprite by lazy {
        icone(
            """
            .kkkkk.
            kwwowwk
            kwwowwk
            kwwowwk
            kwwwwwk
            kwwowwk
            .kkkkk.
            ...k...
            """,
        )
    }

    /** O balão dourado com "!" em cima de quem tem um pedido para o herói (uma missão nova). */
    val PEDIDO: Sprite by lazy {
        icone(
            """
            .kkkkk.
            kyokook
            kookook
            kookook
            kooooOk
            kookoOk
            .kkkkk.
            ...k...
            """,
        )
    }

    /** O balão dourado com "?" em cima de quem espera o herói voltar (uma missão para entregar). */
    val ENTREGA: Sprite by lazy {
        icone(
            """
            .kkkkk.
            kykkkok
            koookok
            kookkok
            kooooOk
            kookoOk
            .kkkkk.
            ...k...
            """,
        )
    }

    /** O marcador do lugar da missão seguida: uma seta grande, dourada, que aponta para o chão. */
    val ALVO: Sprite by lazy {
        icone(
            """
            kkkkkkkkk
            kyooooook
            .kyoooOk.
            ..kyoOk..
            ...kok...
            ....k....
            """,
        )
    }

    val SETA_DIREITA: Sprite by lazy {
        icone(
            """
            k...
            kk..
            kok.
            kook
            kok.
            kk..
            k...
            """,
        )
    }

    val SETA_BAIXO: Sprite by lazy {
        icone(
            """
            kkkkkkk
            .koook.
            ..kok..
            ...k...
            """,
        )
    }

    /** A seta de "continua" das falas, que fica na borda da caixa. */
    val SETA_CONTINUA: Sprite by lazy {
        icone(
            """
            kkkkkkkkk
            kyyooooOk
            .kyoooOk.
            ..kooOk..
            ...kOk...
            ....k....
            """,
        )
    }

    val CADEADO: Sprite by lazy {
        icone(
            """
            ..kkk..
            .k...k.
            .k...k.
            kkkkkkk
            koooook
            kooOook
            koooook
            kkkkkkk
            """,
        )
    }

    val CORACAO: Sprite by lazy {
        icone(
            """
            .kk.kk.
            krrkrrk
            krwrrrk
            krrrrrk
            .krrrk.
            ..krk..
            ...k...
            """,
        )
    }

    /** Corte Duplo: dois golpes cruzados. */
    val CORTE_DUPLO: Sprite by lazy {
        icone(
            """
            w.......w
            gw.....wg
            .gw...wg.
            ..gw.wg..
            ...gwg...
            ..wg.gw..
            .wg...gw.
            wg.....gw
            g.......g
            """,
        )
    }

    /** Guarda Alta: a espada em pé, aparando, com faíscas dos dois lados. */
    val GUARDA_ALTA: Sprite by lazy {
        icone(
            """
            ....w....
            ...kak...
            ...kak...
            y..kak..y
            .y.kak.y.
            ..ooooo..
            ....m....
            ....m....
            ....o....
            """,
        )
    }

    /** Investida: seta para a frente, com riscos de velocidade. */
    val INVESTIDA: Sprite by lazy {
        icone(
            """
            .....k...
            .....kk..
            cc...kok.
            ..kkkkook
            c.koooook
            ..kkkkook
            cc...kok.
            .....kk..
            .....k...
            """,
        )
    }

    /** Esquiva: rolar para longe do perigo. */
    val ESQUIVA: Sprite by lazy {
        icone(
            """
            kk..kk...
            kgk.kgk..
            .kgk.kgk.
            ..kgk.kgk
            .kgk.kgk.
            kgk.kgk..
            kk..kk...
            """,
        )
    }

    /** Talho: um corte pesado na diagonal, pingando sangue. */
    val TALHO: Sprite by lazy {
        icone(
            """
            .......ww
            ......wwg
            .....wwg.
            ....wwg..
            ...wwg...
            ..wwg..r.
            .wwg...r.
            wwg...rr.
            wg.......
            """,
        )
    }

    /** Corte Giratório: um giro completo, com a seta mostrando o sentido. */
    val CORTE_GIRATORIO: Sprite by lazy {
        icone(
            """
            ...ww....
            .ww...o..
            .w....oo.
            w.....ooo
            w.......w
            w.......w
            .w.....w.
            .ww...ww.
            ...www...
            """,
        )
    }

    /** Golpe Preciso: a mira em cima do alvo. */
    val GOLPE_PRECISO: Sprite by lazy {
        icone(
            """
            ....r....
            ..rr.rr..
            .r..w..r.
            .r..w..r.
            r.wwwww.r
            .r..w..r.
            .r..w..r.
            ..rr.rr..
            ....r....
            """,
        )
    }

    /** Corte do Horizonte, a ult da espada longa: um corte largo em meia-lua, com um brilho. */
    val CORTE_DO_HORIZONTE: Sprite by lazy {
        icone(
            """
            .....o.....
            ....oyo....
            ww...o...ww
            gww.....wwg
            .gwww.wwwg.
            ..ggwwwgg..
            ....ggg....
            """,
        )
    }

    /** Uma habilidade simples que ainda não tem ícone próprio: um corte. */
    val HABILIDADE_SIMPLES: Sprite by lazy {
        icone(
            """
            .......wg
            ......wg.
            .....wg..
            ....wg...
            ...wg....
            ..wg.....
            .kk......
            kOk......
            kk.......
            """,
        )
    }

    /** Uma habilidade forte que ainda não tem ícone próprio: uma explosão dourada. */
    val HABILIDADE_FORTE: Sprite by lazy {
        icone(
            """
            ....o....
            .o..o..o.
            ..o.y.o..
            ...yyy...
            ooyywyyoo
            ...yyy...
            ..o.y.o..
            .o..o..o.
            ....o....
            """,
        )
    }

    /** Uma ult que ainda não tem ícone próprio: uma estrela violeta, a cor da energia. */
    val ULT: Sprite by lazy {
        icone(
            """
            .....e.....
            .....E.....
            ....eEe....
            ...eEwEe...
            eeEEwwwEEee
            ...eEwEe...
            ....eEe....
            .....E.....
            .....e.....
            """,
        )
    }

    /** Couraça com ombreiras e cinto: o botão da habilidade da peça de peito. */
    val ARMADURA: Sprite by lazy {
        icone(
            """
            kkk...kkk
            kwakkkaAk
            kwaaoaaAk
            kkwaoaAkk
            .kwaoaAk.
            .kwaoaAk.
            .kOoooOk.
            .kkkkkkk.
            """,
        )
    }

    /** Moeda de ouro, para os preços. */
    val MOEDA: Sprite by lazy {
        icone(
            """
            .kkkk.
            kyyook
            kyoOok
            koOoOk
            kOooOk
            .kkkk.
            """,
        )
    }

    // ---- Espaços do corpo (para as listas da loja e do equipamento) -----------------------

    val CABECA: Sprite by lazy {
        icone(
            """
            ..kkkk..
            .kaaaAk.
            kaaaaaAk
            kkkkkkkk
            kaakkaAk
            kaakkaAk
            .kaaaAk.
            ..kkkk..
            """,
        )
    }

    val PES: Sprite by lazy {
        icone(
            """
            .kkkk...
            .kaAk...
            .kaAk...
            .kaAk...
            .kaAkk..
            kaaaaAk.
            kaaaaaAk
            kkkkkkkk
            """,
        )
    }

    val CAPA: Sprite by lazy {
        icone(
            """
            .kkkkkk.
            kRtttRRk
            ktttttRk
            ktttttRk
            kttttRRk
            ktttttRk
            kRttRtRk
            kkk.kkkk
            """,
        )
    }

    // ---- Um ícone por tipo de arma ---------------------------------------------------------

    val LANCA: Sprite by lazy {
        icone(
            """
            .....kkk
            .....kak
            ....kaAk
            ...kmkk.
            ..kmk...
            .kmk....
            kmk.....
            kk......
            """,
        )
    }

    val MACHADO: Sprite by lazy {
        icone(
            """
            .kkk....
            kaaak...
            kaaAkk..
            kaAkmk..
            .kkmk...
            ..kmk...
            .kmk....
            .kk.....
            """,
        )
    }

    val ARCO: Sprite by lazy {
        icone(
            """
            .kk.....
            kMMk....
            kMkck...
            kM.kck..
            kM.kck..
            kMkck...
            kMMk....
            .kk.....
            """,
        )
    }

    val BESTA: Sprite by lazy {
        icone(
            """
            kkkkkkkk
            kaaaaaAk
            .kkmmkk.
            ..kmmk..
            ..kmmk..
            ..kmmk..
            ..kMMk..
            ..kkkk..
            """,
        )
    }

    val ADAGAS: Sprite by lazy {
        icone(
            """
            kk....kk
            kak..kak
            .kak.ak.
            ..kaak..
            ..kook..
            .kmkkmk.
            kmk..kmk
            kk....kk
            """,
        )
    }

    val CAJADO: Sprite by lazy {
        icone(
            """
            ..kkk...
            .kgggk..
            .kgwgk..
            .kgggk..
            ..kmk...
            ..kmk...
            ..kmk...
            ..kkk...
            """,
        )
    }

    val CETRO: Sprite by lazy {
        icone(
            """
            ...k....
            ..kok...
            .koyok..
            ..kok...
            ..kok...
            ..kok...
            ..kOk...
            ..kkk...
            """,
        )
    }

    val GRIMORIO: Sprite by lazy {
        icone(
            """
            .kkkkkk.
            kxxxxxpk
            kxooxxpk
            kxoyoxpk
            kxooxxpk
            kxxxxxpk
            kXXXXXpk
            .kkkkkk.
            """,
        )
    }

    /** Pausa. */
    val PAUSA: Sprite by lazy {
        icone(
            """
            kkk.kkk
            kwk.kwk
            kwk.kwk
            kwk.kwk
            kwk.kwk
            kkk.kkk
            """,
        )
    }

    /** Gota de magia. */
    val GOTA: Sprite by lazy {
        icone(
            """
            ..k..
            .kbk.
            .kbk.
            kbgbk
            kbbbk
            kBbBk
            .kkk.
            """,
        )
    }

    /**
     * O botão da ult. A borda é a barra de energia: enche no sentido do relógio, a partir do
     * meio-dia, com [energia] de 0 a 1. Enquanto não enche, o ícone fica apagado, com a
     * porcentagem no meio; cheia, a borda acende, brilha e o ícone aparece por inteiro.
     */
    fun botaoDaUlt(p: Pincel, cx: Int, cy: Int, raio: Int, icone: Sprite, energia: Float) {
        val cheia = energia >= 1f
        val limite = energia.coerceIn(0f, 1f) * 360f
        p.circuloCheio(cx, cy, raio + 1, Paleta.PRETO)
        p.circuloCheio(cx, cy, raio, Paleta.ENERGIA_ESCURA)
        // A barra: um anel de 3 px que enche no sentido do relógio.
        val fora = raio * raio + raio
        val dentro = (raio - 3) * (raio - 3) + (raio - 3)
        p.filtrar(cx - raio, cy - raio, 2 * raio + 1, 2 * raio + 1) { cor, x, y ->
            val dx = x - cx
            val dy = y - cy
            val d2 = dx * dx + dy * dy
            if (d2 > fora || d2 <= dentro) return@filtrar cor
            var a = kotlin.math.atan2(dx.toFloat(), -dy.toFloat()) * 57.29578f
            if (a < 0) a += 360f
            when {
                a > limite -> cor
                // Cheia, a borda fica clara, com a linha de dentro mais forte.
                cheia -> if (d2 > (raio - 1) * (raio - 1)) Paleta.ENERGIA_CLARA else Paleta.ENERGIA
                // A ponta que está enchendo brilha mais.
                a > limite - 18f -> Paleta.ENERGIA_CLARA
                else -> Paleta.ENERGIA
            }
        }
        p.circuloCheio(cx, cy, raio - 3, Paleta.PRETO)
        val fundo = Cor.misturar(Paleta.JANELA_FUNDO_CLARO, Paleta.ENERGIA_ESCURA, 0.4f)
        p.circuloCheio(cx, cy, raio - 4, fundo)
        p.recortado(cx - raio, cy - raio, 2 * raio + 1, raio - 3) {
            p.circuloCheio(cx, cy, raio - 5, Cor.misturar(fundo, Paleta.ENERGIA, 0.3f))
        }
        p.circuloCheio(cx, cy + 1, raio - 6, fundo)
        p.sprite(icone, cx - icone.largura / 2, cy - icone.altura / 2)
        if (cheia) {
            // Faíscas na borda, nas diagonais.
            val d = ((raio - 1) * 0.7071f).toInt()
            for ((sx, sy) in listOf(-1 to -1, 1 to -1, 1 to 1, -1 to 1)) {
                val fx = cx + sx * d
                val fy = cy + sy * d
                p.ponto(fx, fy, Paleta.BRANCO)
                p.ponto(fx - 1, fy, Paleta.ENERGIA_CLARA)
                p.ponto(fx + 1, fy, Paleta.ENERGIA_CLARA)
                p.ponto(fx, fy - 1, Paleta.ENERGIA_CLARA)
                p.ponto(fx, fy + 1, Paleta.ENERGIA_CLARA)
            }
        } else {
            val r2 = (raio - 4) * (raio - 4) + raio - 4
            p.filtrar(cx - raio, cy - raio, 2 * raio + 1, 2 * raio + 1) { cor, x, y ->
                val dx = x - cx
                val dy = y - cy
                if (dx * dx + dy * dy > r2) cor else Cor.misturar(cor, Paleta.PRETO, 0.55f)
            }
            val t = "${(energia.coerceIn(0f, 1f) * 100).toInt()}%"
            val f = Fontes.normal
            p.texto(t, cx - f.largura(t) / 2 + 1, cy - f.topoMaiuscula - f.alturaMaiuscula / 2, Paleta.ENERGIA_CLARA, f, sombra = Paleta.PRETO)
        }
    }

    /**
     * Botão redondo da batalha. [recarga] é a fração do tempo de recarga que ainda falta
     * (0 = pronto): uma fatia escura cobre o botão e os [segundos] aparecem no meio.
     * [contador] aparece num cantinho (quantas poções restam, por exemplo).
     */
    fun botaoRedondo(
        p: Pincel, cx: Int, cy: Int, raio: Int, icone: Sprite,
        recarga: Float = 0f, segundos: Int = 0, destaque: Boolean = false, contador: Int? = null,
    ) {
        val borda = if (destaque) Paleta.DESTAQUE else Paleta.JANELA_BORDA
        p.circuloCheio(cx, cy, raio + 1, Paleta.PRETO)
        p.circuloCheio(cx, cy, raio, borda)
        p.circuloCheio(cx, cy, raio - 1, if (destaque) Paleta.OURO0 else Paleta.JANELA_BORDA_INTERNA)
        p.circuloCheio(cx, cy, raio - 2, Paleta.JANELA_FUNDO_CLARO)
        // Brilho no alto, para parecer um botão de verdade.
        p.recortado(cx - raio, cy - raio, 2 * raio + 1, raio - 2) {
            p.circuloCheio(cx, cy, raio - 3, Cor.misturar(Paleta.JANELA_FUNDO_CLARO, Paleta.JANELA_BORDA_INTERNA, 0.55f))
        }
        p.circuloCheio(cx, cy + 1, raio - 4, Paleta.JANELA_FUNDO_CLARO)
        p.sprite(icone, cx - icone.largura / 2, cy - icone.altura / 2)
        if (recarga > 0f) {
            val limite = recarga.coerceAtMost(1f) * 360f
            val r2 = (raio - 1) * (raio - 1) + raio
            p.filtrar(cx - raio, cy - raio, 2 * raio + 1, 2 * raio + 1) { cor, x, y ->
                val dx = x - cx
                val dy = y - cy
                if (dx * dx + dy * dy > r2) return@filtrar cor
                // Ângulo a partir do meio-dia, no sentido do relógio.
                var a = (kotlin.math.atan2(dx.toFloat(), -dy.toFloat()) * 57.29578f)
                if (a < 0) a += 360f
                if (a <= limite) Cor.misturar(cor, Paleta.PRETO, 0.62f) else cor
            }
            val t = "$segundos"
            val f = Fontes.normal
            p.texto(t, cx - f.largura(t) / 2 + 1, cy - f.topoMaiuscula - f.alturaMaiuscula / 2, Paleta.TEXTO, f, sombra = Paleta.PRETO)
        }
        if (contador != null) {
            val t = "$contador"
            val m = Fontes.mini
            val lx = cx + raio - m.largura(t) - 1
            val ly = cy + raio - m.altura - 1
            p.retangulo(lx - 2, ly - 1, m.largura(t) + 4, m.altura + 2, Paleta.PRETO)
            p.texto(t, lx, ly, Paleta.DESTAQUE, m)
        }
    }
}
