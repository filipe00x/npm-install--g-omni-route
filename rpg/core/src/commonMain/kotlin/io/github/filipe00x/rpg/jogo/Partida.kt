package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.combate.Montagem
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.itens.Atributos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Item
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.itens.ItemDeArmadura
import io.github.filipe00x.rpg.itens.atributos
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Os Quatro Fiéis no grupo. Cada um dá um bônus passivo ao herói, como no plano: a Akari cura depois
 * da luta, o Kazan dá mais dano contra chefes, a Dona Berta melhora as poções e a Moll acha mais ouro.
 */
enum class Companheiro(val personagem: Personagem, val bonus: String) {
    AKARI(Personagem.AKARI, "Depois de cada luta, cura 25% da vida."),
    KAZAN(Personagem.KAZAN, "Mais 15% de dano contra chefes."),
    BERTA(Personagem.BERTA, "As poções curam 45% da vida, em vez de 30%."),
    MOLL(Personagem.MOLL, "Mais 25% de ouro nas lutas."),
}

/**
 * Uma partida: tudo o que o jogo guarda entre uma sessão e outra. O herói, o nível, o ouro, o
 * equipamento e a mochila, a proficiência e a montagem de cada tipo de arma, onde ele está, o passo da
 * história e os marcos já cumpridos. [salvar] e [carregar] passam tudo para texto e de volta.
 */
class Partida(var aparencia: Aparencia) {
    var nivel = 1
    var experiencia = 0
    var ouro = 0
    var equipamento: Equipamento = Equipamento.INICIAL
    val mochila = mutableListOf<Item>()
    private val proficiencias = mutableMapOf<TipoDeArma, Int>()
    private val usos = mutableMapOf<TipoDeArma, Int>()
    private val montagens = mutableMapOf<TipoDeArma, Montagem>()
    var pocoes = 3
    var energia = 0
    var vida = 0
    var magia = 0
    var regiao = Regiao.VALE_DO_TRIGO

    /** O lugar escolhido no mapa da região (o mapa antigo, de lugares; ficou para as partidas salvas). */
    var lugar = 0

    /**
     * Onde o herói está no mapa da região, em tiles: a coluna e a linha dos pés. -1 quando ainda não
     * andou nesta região (ele começa no [io.github.filipe00x.rpg.mundo.MapaRegiao.inicio]).
     */
    var coluna = -1
    var linha = -1

    /**
     * O id do mapa em que o herói está, quando é um lugar fechado da região (a Toca das Brasas); null
     * quando ele está no mapa de fora.
     */
    var mapa: String? = null

    /** Põe o herói no tile ([c], [l]) do mapa em que ele está. */
    fun posicionar(c: Int, l: Int) {
        coluna = c
        linha = l
    }

    /** Leva o herói para o tile ([c], [l]) do mapa [id], na região dele (null: o mapa de fora da região de agora). */
    fun levarPara(id: String?, c: Int, l: Int) {
        id?.let { Mapas.regiaoDe(it) }?.let { regiao = it }
        mapa = id?.takeUnless { Mapas.deFora(it) }
        posicionar(c, l)
    }

    /** O id do mapa em que o herói está. */
    val idDoMapa: String get() = mapa ?: Mapas.idDeFora(regiao)

    /** O passo da história em que o jogador está (veja [Enredo]). */
    var passo: String = Enredo.PRIMEIRO

    /** O que já aconteceu: missões feitas, chefes derrotados, cenas vistas. */
    val marcos = mutableSetOf<String>()

    /**
     * A missão que o jogador escolheu seguir com a seta (o id), [Missoes.HISTORIA] para a história ou null para
     * a seta escolher sozinha.
     */
    var seguida: String? = null
    val companheiros = mutableListOf<Companheiro>()
    var vibracao = true

    init {
        curar()
    }

    val atributos: Atributos get() = equipamento.atributos()
    val vidaMax: Int get() = Progressao.vidaMaxima(nivel, atributos)
    val magiaMax: Int get() = Progressao.magiaMaxima(nivel, atributos)
    val experienciaProxima: Int get() = Progressao.experienciaPara(nivel)

    /** Quanto da barra de experiência está cheio, de 0 a 1. */
    val barraDeExperiencia: Float get() = (experiencia / experienciaProxima.toFloat()).coerceIn(0f, 1f)

    /** O tipo da arma na mão: ele define a classe. O forcado conta como lança. */
    val tipo: TipoDeArma get() = equipamento.arma?.arma?.tipo ?: TipoDeArma.LANCA
    val classe: String get() = tipo.classe

    fun proficiencia(t: TipoDeArma = tipo): Int = proficiencias[t] ?: 1
    fun uso(t: TipoDeArma = tipo): Int = usos[t] ?: 0

    /** A montagem do tipo de arma: a escolhida, se ainda vale, ou as duas habilidades da própria arma. */
    fun montagem(t: TipoDeArma = tipo): Montagem = montagens[t]?.takeIf { it.valeCom(proficiencia(t)) } ?: Montagem.DA_ARMA

    fun montar(t: TipoDeArma, m: Montagem) {
        montagens[t] = m
    }

    fun tem(c: Companheiro) = c in companheiros

    /** Vida e magia cheias. */
    fun curar() {
        vida = vidaMax
        magia = magiaMax
    }

    /** Ajusta a vida e a magia ao máximo de agora (depois de trocar o equipamento, por exemplo). */
    fun limitar() {
        vida = vida.coerceIn(1, vidaMax)
        magia = magia.coerceIn(0, magiaMax)
    }

    /** A etapa da jornada em que o herói está: a primeira cujo chefe ainda não caiu. */
    val etapa: Etapa? get() = Progressao.etapa(marcos)

    /** O nível mais alto que o herói pode ter agora. Sobe quando o chefe da área cai. */
    val teto: Int get() = Progressao.teto(marcos)

    /** Se o herói parou no teto: a barra de experiência fica cheia até o chefe da área cair. */
    val noTeto: Boolean get() = nivel >= teto && nivel < Progressao.NIVEL_MAXIMO

    /**
     * Soma [xp] de experiência e sobe os níveis que ela pagar, até o [teto]. No teto, a barra enche e
     * para um ponto antes do fim: o resto da experiência se perde até o chefe da área cair. Cada nível
     * novo enche a vida e a magia. Devolve os níveis alcançados.
     */
    fun ganharExperiencia(xp: Int): List<Int> {
        val novos = mutableListOf<Int>()
        if (nivel >= Progressao.NIVEL_MAXIMO) {
            experiencia = 0
            return novos
        }
        val teto = teto
        experiencia += xp
        while (nivel < teto && experiencia >= experienciaProxima) {
            experiencia -= experienciaProxima
            nivel++
            novos += nivel
        }
        experiencia = when {
            nivel >= Progressao.NIVEL_MAXIMO -> 0
            nivel >= teto -> experiencia.coerceAtMost(experienciaProxima - 1)
            else -> experiencia
        }
        if (novos.isNotEmpty()) curar()
        return novos
    }

    /**
     * Soma [pontos] de uso à arma do tipo [t] e sobe a proficiência quando eles pagarem. Devolve as
     * proficiências alcançadas.
     */
    fun usarArma(t: TipoDeArma, pontos: Int): List<Int> {
        val novas = mutableListOf<Int>()
        var p = proficiencia(t)
        if (pontos <= 0 || p >= Progressao.PROFICIENCIA_MAXIMA) return novas
        var u = uso(t) + pontos
        while (p < Progressao.PROFICIENCIA_MAXIMA && u >= Progressao.usoPara(p)) {
            u -= Progressao.usoPara(p)
            p++
            novas += p
        }
        proficiencias[t] = p
        usos[t] = if (p >= Progressao.PROFICIENCIA_MAXIMA) 0 else u
        return novas
    }

    /** A primeira classe, escolhida no treino: a primeira arma do tipo, no T1, com proficiência 2. */
    fun escolherClasse(t: TipoDeArma) {
        val arma = Arma.entries.first { it.temTier && it.tipo == t }
        equipamento = ItemDeArma(arma, Tier.T1).empunharEm(equipamento)
        if (proficiencia(t) < Progressao.PROFICIENCIA_DA_PRIMEIRA_CLASSE) proficiencias[t] = Progressao.PROFICIENCIA_DA_PRIMEIRA_CLASSE
        limitar()
    }

    /** O que impede de usar [item]: o nível ou a proficiência. Null se pode usar. */
    fun impedimento(item: Item): String? = when {
        nivel < item.nivelMinimo -> "Precisa do nível ${item.nivelMinimo}"
        item is ItemDeArma && proficiencia(item.arma.tipo) < item.proficienciaMinima ->
            "Precisa de proficiência ${item.proficienciaMinima} com ${item.arma.tipo.nome.lowercase()}"
        else -> null
    }

    /** A peça que o herói usa no mesmo espaço de [item], como item (o forcado não conta). */
    fun equipadoNo(espaco: Espaco): Item? = when (espaco) {
        Espaco.ARMA -> equipamento.arma?.takeIf { it.arma.temTier }?.let { ItemDeArma(it.arma, it.tier) }
        Espaco.CABECA -> equipamento.cabeca?.let { ItemDeArmadura(it.conjunto, espaco, it.tier) }
        Espaco.PEITO -> equipamento.peito?.let { ItemDeArmadura(it.conjunto, espaco, it.tier) }
        Espaco.PES -> equipamento.pes?.let { ItemDeArmadura(it.conjunto, espaco, it.tier) }
        Espaco.CAPA -> equipamento.capa?.let { ItemDeArmadura(it.conjunto, espaco, it.tier) }
    }

    /** Se o herói já tem [item], vestido ou na mochila. */
    fun possui(item: Item): Boolean = mesmo(equipadoNo(item.espaco), item) || mochila.any { mesmo(it, item) }

    /** Se [item] está vestido (ou na mão). */
    fun usa(item: Item): Boolean = mesmo(equipadoNo(item.espaco), item)

    /**
     * Compra [item]: paga e veste na hora, e a peça que estava no lugar vai para a mochila. Devolve o
     * motivo, se não deu para comprar.
     */
    fun comprar(item: Item): String? {
        if (possui(item)) return "Você já tem"
        if (ouro < item.preco) return "Falta ouro"
        impedimento(item)?.let { return it }
        ouro -= item.preco
        equipar(item)
        return null
    }

    /** Veste ou empunha [item]. A peça que estava no lugar vai para a mochila; [item] sai dela. */
    fun equipar(item: Item) {
        mochila.removeAll { mesmo(it, item) }
        equipadoNo(item.espaco)?.let { mochila += it }
        equipamento = when (item) {
            is ItemDeArma -> item.empunharEm(equipamento)
            is ItemDeArmadura -> item.vestirEm(equipamento)
        }
        limitar()
    }

    /** Tira a peça de armadura do [espaco] e guarda na mochila. A arma não sai da mão. */
    fun tirar(espaco: Espaco) {
        if (espaco == Espaco.ARMA) return
        val peca = equipadoNo(espaco) ?: return
        mochila += peca
        val e = equipamento
        equipamento = when (espaco) {
            Espaco.CABECA -> Equipamento(null, e.peito, e.pes, e.capa, e.arma)
            Espaco.PEITO -> Equipamento(e.cabeca, null, e.pes, e.capa, e.arma)
            Espaco.PES -> Equipamento(e.cabeca, e.peito, null, e.capa, e.arma)
            else -> Equipamento(e.cabeca, e.peito, e.pes, null, e.arma)
        }
        limitar()
    }

    /** Uma poção a mais, se couber e se houver ouro. */
    fun comprarPocao(): String? {
        if (pocoes >= Progressao.POCOES_MAXIMAS) return "A mochila está cheia"
        if (ouro < Progressao.PRECO_DA_POCAO) return "Falta ouro"
        ouro -= Progressao.PRECO_DA_POCAO
        pocoes++
        return null
    }

    // ---- O salvamento -----------------------------------------------------------------------

    /** A partida inteira em texto, uma informação por linha. */
    fun salvar(): String = buildString {
        fun linha(chave: String, valor: Any) = append(chave).append('=').append(valor).append('\n')
        append(CABECALHO).append('\n')
        val a = aparencia
        linha("nome", a.nome)
        linha("genero", a.genero.name)
        linha("pele", a.pele.name)
        linha("cabelo", a.cabelo.name)
        linha("penteado", a.penteado.name)
        linha("roupa", a.roupa.name)
        linha("escala", ESCALA_DOS_NIVEIS)
        linha("nivel", nivel)
        linha("experiencia", experiencia)
        linha("ouro", ouro)
        linha("vida", vida)
        linha("magia", magia)
        linha("pocoes", pocoes)
        linha("energia", energia)
        val e = equipamento
        e.cabeca?.let { linha("cabeca", vestido(it)) }
        e.peito?.let { linha("peito", vestido(it)) }
        e.pes?.let { linha("pes", vestido(it)) }
        e.capa?.let { linha("capa", vestido(it)) }
        e.arma?.let { linha("arma", "${it.arma.name}:${it.tier.name}") }
        if (mochila.isNotEmpty()) linha("mochila", mochila.joinToString(";") { item(it) })
        for (t in TipoDeArma.entries) {
            proficiencias[t]?.let { linha("proficiencia.${t.name}", it) }
            usos[t]?.takeIf { it > 0 }?.let { linha("uso.${t.name}", it) }
            montagens[t]?.let { m ->
                // −1 é a da própria arma. (A chave antiga, "montagem", era de quando a arma não tinha habilidades suas.)
                if (m.simples != null || m.forte != null) linha("escolha.${t.name}", "${Habilidades.simples(t).indexOf(m.simples)},${Habilidades.fortes(t).indexOf(m.forte)}")
            }
        }
        linha("regiao", regiao.name)
        linha("lugar", lugar)
        if (coluna >= 0 && linha >= 0) linha("posicao", "$coluna,$linha")
        mapa?.let { linha("mapa", it) }
        linha("passo", passo)
        if (marcos.isNotEmpty()) linha("marcos", marcos.sorted().joinToString(","))
        seguida?.let { linha("seguida", it) }
        if (companheiros.isNotEmpty()) linha("companheiros", companheiros.joinToString(",") { it.name })
        linha("vibracao", if (vibracao) 1 else 0)
    }

    companion object {
        /** A primeira linha do texto salvo, com a versão do formato. */
        const val CABECALHO = "rpg-partida 1"

        /** Até onde vão os níveis nesta versão. As partidas de antes, sem esta linha, iam até o 100. */
        private const val ESCALA_DOS_NIVEIS = 1000

        /** O nível de uma partida antiga (de 1 a 100) na escala de 1 a 1000: 1.000 × (nível/100)^1,5. */
        internal fun nivelNaEscalaNova(antigo: Int): Int =
            (ESCALA_DOS_NIVEIS * (antigo / 100.0).pow(1.5)).roundToInt().coerceAtLeast(1)

        private fun vestido(v: Vestido) = "${v.conjunto.name}:${v.tier.name}"

        private fun item(i: Item): String = when (i) {
            is ItemDeArma -> "arma:${i.arma.name}:${i.tier.name}"
            is ItemDeArmadura -> "armadura:${i.conjunto.name}:${i.espaco.name}:${i.tier.name}"
        }

        private fun mesmo(a: Item?, b: Item): Boolean = a != null && item(a) == item(b)

        /**
         * A partida salva em [texto], ou null se ele não for uma partida (outro formato, ou estragado).
         * Linhas desconhecidas são ignoradas; um valor estragado fica com o padrão.
         */
        fun carregar(texto: String): Partida? {
            val linhas = texto.lines()
            if (linhas.firstOrNull()?.trim() != CABECALHO) return null
            val v = linhas.drop(1).mapNotNull { l ->
                val i = l.indexOf('=')
                if (i <= 0) null else l.substring(0, i) to l.substring(i + 1)
            }.toMap()
            fun <T : Enum<T>> enum(valores: Array<T>, chave: String, padrao: T): T =
                valores.firstOrNull { it.name == v[chave] } ?: padrao
            val nome = v["nome"]?.takeIf { it.isNotBlank() } ?: return null
            val aparencia = Aparencia(
                nome,
                enum(TomDePele.entries.toTypedArray(), "pele", TomDePele.DOURADA),
                enum(CorDoCabelo.entries.toTypedArray(), "cabelo", CorDoCabelo.CASTANHO),
                enum(RoupaInicial.entries.toTypedArray(), "roupa", RoupaInicial.LENHADOR),
                enum(Genero.entries.toTypedArray(), "genero", Genero.HEROI),
                enum(Penteado.entries.toTypedArray(), "penteado", Penteado.ESPETADO),
            )
            val p = Partida(aparencia)
            fun int(chave: String, padrao: Int) = v[chave]?.toIntOrNull() ?: padrao
            p.nivel = int("nivel", 1).coerceIn(1, Progressao.NIVEL_MAXIMO)
            p.experiencia = int("experiencia", 0).coerceAtLeast(0)
            p.ouro = int("ouro", 0).coerceAtLeast(0)
            p.pocoes = int("pocoes", 3).coerceIn(0, Progressao.POCOES_MAXIMAS)
            p.energia = int("energia", 0).coerceIn(0, 100)
            fun vestidoDe(chave: String): Vestido? {
                val partes = v[chave]?.split(':') ?: return null
                val c = Conjunto.entries.firstOrNull { it.name == partes.getOrNull(0) } ?: return null
                val t = Tier.entries.firstOrNull { it.name == partes.getOrNull(1) } ?: Tier.T1
                return Vestido(c, t)
            }
            val arma = v["arma"]?.split(':')?.let { partes ->
                val a = Arma.entries.firstOrNull { it.name == partes.getOrNull(0) }
                val t = Tier.entries.firstOrNull { it.name == partes.getOrNull(1) } ?: Tier.T1
                a?.let { Empunhada(it, t) }
            } ?: Empunhada(Arma.FORCADO)
            p.equipamento = Equipamento(vestidoDe("cabeca"), vestidoDe("peito"), vestidoDe("pes"), vestidoDe("capa"), arma)
            v["mochila"]?.split(';')?.forEach { s -> itemDe(s)?.let { p.mochila += it } }
            for (t in TipoDeArma.entries) {
                v["proficiencia.${t.name}"]?.toIntOrNull()?.let { p.proficiencias[t] = it.coerceIn(1, Progressao.PROFICIENCIA_MAXIMA) }
                v["uso.${t.name}"]?.toIntOrNull()?.let { p.usos[t] = it.coerceAtLeast(0) }
                v["escolha.${t.name}"]?.split(',')?.let { partes ->
                    val s = Habilidades.simples(t).getOrNull(partes.getOrNull(0)?.toIntOrNull() ?: -1)
                    val f = Habilidades.fortes(t).getOrNull(partes.getOrNull(1)?.toIntOrNull() ?: -1)
                    p.montagens[t] = Montagem(s, f)
                }
            }
            p.regiao = enum(Regiao.entries.toTypedArray(), "regiao", Regiao.VALE_DO_TRIGO)
            p.lugar = int("lugar", 0).coerceAtLeast(0)
            v["posicao"]?.split(',')?.let { partes ->
                val c = partes.getOrNull(0)?.toIntOrNull()
                val l = partes.getOrNull(1)?.toIntOrNull()
                if (c != null && l != null && c >= 0 && l >= 0) p.posicionar(c, l)
            }
            p.mapa = v["mapa"]?.takeIf { Mapas.existe(it) && !Mapas.deFora(it) }
            // O lugar fechado manda na região: os dois nunca discordam.
            p.mapa?.let { id -> Mapas.regiaoDe(id)?.let { p.regiao = it } }
            v["marcos"]?.split(',')?.filter { it.isNotBlank() }?.let { p.marcos += it }
            p.passo = v["passo"]?.let { Enredo.ajustar(it, p.marcos) } ?: Enredo.PRIMEIRO
            p.seguida = v["seguida"]?.takeIf { it == Missoes.HISTORIA || Missoes.missao(it) != null }
            v["companheiros"]?.split(',')?.forEach { n -> Companheiro.entries.firstOrNull { it.name == n }?.let { p.companheiros += it } }
            p.vibracao = int("vibracao", 1) != 0
            val antiga = int("escala", 100) < ESCALA_DOS_NIVEIS
            if (antiga) {
                // Uma partida da escala antiga: o nível se converte, e a barra começa do zero.
                p.nivel = nivelNaEscalaNova(p.nivel).coerceAtMost(p.teto)
                p.experiencia = 0
            }
            // Na escala antiga a vida era 10 vezes menor: a partida abre de vida cheia.
            p.vida = if (antiga) p.vidaMax else int("vida", p.vidaMax)
            p.magia = int("magia", p.magiaMax)
            p.limitar()
            return p
        }

        private fun itemDe(s: String): Item? {
            val partes = s.split(':')
            return when (partes.firstOrNull()) {
                "arma" -> {
                    val a = Arma.entries.firstOrNull { it.name == partes.getOrNull(1) && it.temTier } ?: return null
                    ItemDeArma(a, Tier.entries.firstOrNull { it.name == partes.getOrNull(2) } ?: Tier.T1)
                }
                "armadura" -> {
                    val c = Conjunto.entries.firstOrNull { it.name == partes.getOrNull(1) } ?: return null
                    val e = Espaco.ARMADURA.firstOrNull { it.name == partes.getOrNull(2) } ?: return null
                    ItemDeArmadura(c, e, Tier.entries.firstOrNull { it.name == partes.getOrNull(3) } ?: Tier.T1)
                }
                else -> null
            }
        }
    }
}
