"""Exporta os desenhos para o jogo, como arquivos Kotlin.

Rode na pasta rpg/:  python3 ferramentas/arte/exportar.py

Cada peça sai já sombreada, recortada no tamanho dela e com a posição na grade. O contorno e as
trocas de cor (pele, cabelo e a gema do tier) são feitos pelo jogo, na hora.

Arquivos gerados (pasta core/.../rpg/arte):
  DesenhosDoHeroi.kt       corpo, rostos, penteados, roupas iniciais e as cores das gemas
  Catalogo.kt              os conjuntos de armadura e as armas, com nomes e tipos
  DesenhosDasArmaduras.kt  as peças dos 21 conjuntos
  DesenhosDasArmas.kt      as 71 armas (70 de classe e o forcado)
  DesenhosDePersonagens.kt o diabrete e os retratos (a Deusa e os personagens de retratos40.py)
  DesenhosDaLuta.kt        os monstros do Vale do Trigo e as armas na mão do herói, para a luta
  DesenhosDosChefes.kt     o Rei Demônio, os Arquidemônios e os Altos Demônios de corpo inteiro (figuras.py),
                           para a apresentação antes da luta
  DesenhosDosDragoes.kt    os quatro Altos Dragões de corpo inteiro (dragoes.py), para as cenas e as provas

Para gerar só alguns arquivos, passe os nomes:  python3 ferramentas/arte/exportar.py DesenhosDaLuta.kt
"""
import os, re, sys, unicodedata
AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)

from nucleo import RAMPAS, Camada, empilhar, sombrear
import heroi
import conjuntos as cj
from pecas import Conjunto, montar
from placas import PLACAS
from couro import COURO
from tecido import TECIDO
import armas_novas as an
import penteados as pt
import gemas
import diabrete
import deusa
# Os retratos 40×40 que o jogo usa hoje. Os novos, 64×64, ficam em retratos.py e entram no jogo
# quando todos estiverem desenhados.
import retratos40 as retratos
import heroi_exportar as hx
import mapa
import luta
import figuras
import dragoes

DESTINO = os.path.join(AQUI, '..', '..', 'core', 'src', 'commonMain', 'kotlin', 'io', 'github', 'filipe00x', 'rpg', 'arte')
SIMBOLOS = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
AVISO = '// Gerado por ferramentas/arte/exportar.py. Não edite à mão: mude o desenho lá e rode o script de novo.\n'
W, H = heroi.W, heroi.H
CONJUNTOS = PLACAS + COURO + TECIDO
LINHAS = (('placas', 'PLACAS', 'Placas'), ('couro', 'COURO', 'Couro'), ('tecido', 'TECIDO', 'Tecido'))


def identificador(nome):
    """'Lança-dragão' vira LANCA_DRAGAO."""
    s = unicodedata.normalize('NFD', nome)
    s = ''.join(ch for ch in s if unicodedata.category(ch) != 'Mn')
    return re.sub(r'[^A-Za-z0-9]+', '_', s).strip('_').upper()


def texto_kotlin(s):
    return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$') + '"'


def kotlin_peca(nome, pixels, doc=None, recuo='    ', declaracao=True):
    """pixels: {(x, y): 0xRRGGBB}. Devolve a peça em Kotlin, recortada: a declaração inteira
    (val NOME: Peca by lazy) ou só a chamada peca(...), com declaracao=False."""
    if not pixels:
        raise ValueError(f'Peça vazia: {nome}')
    xs = [x for x, _ in pixels]; ys = [y for _, y in pixels]
    x0, y0, x1, y1 = min(xs), min(ys), max(xs), max(ys)
    cores = sorted(set(pixels.values()))
    if len(cores) > len(SIMBOLOS):
        raise ValueError(f'{nome}: {len(cores)} cores, o máximo é {len(SIMBOLOS)}')
    indice = {c: SIMBOLOS[i] for i, c in enumerate(cores)}
    linhas = []
    for y in range(y0, y1 + 1):
        linhas.append(''.join(indice[pixels[(x, y)]] if (x, y) in pixels else '.' for x in range(x0, x1 + 1)))
    corpo = []
    corpo.append('peca(')
    corpo.append(f'    {x0}, {y0},')
    corpo.append('    "' + ' '.join('%06X' % c for c in cores) + '",')
    corpo.append('    """')
    for l in linhas: corpo.append(f'    {l}')
    corpo.append('    """,')
    corpo.append(')')
    if not declaracao:
        return '\n'.join(recuo + l for l in corpo)
    out = []
    if doc: out.append(f'{recuo}/** {doc} */')
    out.append(f'{recuo}val {nome}: Peca by lazy {{')
    out.extend(f'{recuo}    {l}' for l in corpo)
    out.append(f'{recuo}}}')
    return '\n'.join(out)


def cor_de(v):
    rampa, i = v
    return RAMPAS[rampa][i]


# ---- Sombreado no contexto ---------------------------------------------------------------------

def sombreado(camadas, mechas=True, feminino=False):
    s = sombrear(empilhar(camadas, W, H))
    heroi.retocar(s, mechas=mechas)
    if feminino: pt.feminizar(s)
    return s


def pecas_do_contexto(camadas, **kw):
    """Sombreia as camadas juntas e devolve, para cada uma, os seus pixels já sombreados.
    Onde uma camada fica escondida por outra de cima, usa o sombreado só até ela."""
    cheio = sombreado(camadas, **kw)
    topo = {}
    for i, c in enumerate(camadas):
        for x, y, _ in c.pixels(): topo[(x, y)] = i
    saida = []
    for i, c in enumerate(camadas):
        parcial = None
        px = {}
        for x, y, _ in c.pixels():
            if topo[(x, y)] == i:
                v = cheio.g[y][x]
            else:
                if parcial is None: parcial = sombreado(camadas[:i + 1], **kw)
                v = parcial.g[y][x]
            if v is not None: px[(x, y)] = cor_de(v)
        saida.append(px)
    return saida


def no_contexto(camadas, alvos, **kw):
    """{id(camada): pixels} das camadas pedidas."""
    res = dict(zip(map(id, camadas), pecas_do_contexto(camadas, **kw)))
    return {id(a): res[id(a)] for a in alvos if a is not None}


def roupa_inicial(nome):
    r = cj.ROUPAS[nome]
    return Conjunto(nome, nome.title(), 'roupa', 0, None, r.tronco, r.pernas, r.pes)


# ---- DesenhosDoHeroi.kt: corpo, rostos, penteados e roupas iniciais -----------------------------

def rampa_kotlin(cores):
    return 'intArrayOf(' + ', '.join('0x%06X' % c for c in cores) + ')'


def checar_cores_unicas():
    """As trocas de cor funcionam por cor: a pele, o cabelo e a gema marcadora não podem repetir a cor
    de outra rampa."""
    dono = {}
    for rampa, cores in RAMPAS.items():
        for c in cores:
            dono.setdefault(c, set()).add(rampa)
    for rampa in ('pele', 'cabelo', 'tier'):
        for c in RAMPAS[rampa]:
            outros = dono[c] - {rampa}
            if outros:
                raise ValueError(f'A cor {c:06X} da rampa {rampa} também está em {outros}')
    # As cores dos tiers também não podem cair em cima da pele ou do cabelo.
    for nome, cores in gemas.TIERS:
        for c in cores:
            if c in RAMPAS['pele'] or c in RAMPAS['cabelo']:
                raise ValueError(f'A cor {c:06X} da gema {nome} é igual a uma cor de pele ou de cabelo')


def heroi_grande():
    rosto, espetado, mao = heroi.corpo_partes()
    lenhador = roupa_inicial('lenhador')
    blocos = []
    base = montar(roupa=lenhador, rosto=rosto, cabelo=espetado, mao=mao)
    px = no_contexto(base, [rosto, mao])
    blocos.append(kotlin_peca('ROSTO', px[id(rosto)], 'Rosto, orelha e pescoço do herói.'))
    px_f = no_contexto(base, [rosto], feminino=True)
    blocos.append(kotlin_peca('ROSTO_FEMININO', px_f[id(rosto)], 'Rosto da heroína: cílios, boca e queixo mais finos.'))
    blocos.append(kotlin_peca('MAO', px[id(mao)], 'A mão da frente, por cima da arma.'))
    # Penteados, cada um com o seu próprio sombreado.
    for chave, (nome, cabelo, mechas) in pt.PENTEADOS.items():
        camadas = montar(roupa=lenhador, rosto=rosto, cabelo=cabelo, mao=mao)
        px = no_contexto(camadas, [cabelo], mechas=mechas)
        blocos.append(kotlin_peca('CABELO_' + identificador(chave), px[id(cabelo)], f'Penteado: {nome}.'))
    # Roupas iniciais, cada uma no seu contexto.
    for nome in ('lenhador', 'lavrador', 'andarilho'):
        r = roupa_inicial(nome)
        camadas = montar(roupa=r)
        px = no_contexto(camadas, [r.pernas, r.pes, r.tronco])
        N = nome.upper()
        blocos.append(kotlin_peca(f'{N}_PERNAS', px[id(r.pernas)]))
        blocos.append(kotlin_peca(f'{N}_PES', px[id(r.pes)]))
        blocos.append(kotlin_peca(f'{N}_TRONCO', px[id(r.tronco)]))
    return blocos


def arquivo_heroi():
    checar_cores_unicas()
    blocos = heroi_grande()
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** Peças do herói grande (44×48), virado para a esquerda, para a criação e o equipamento. */',
              'internal object DesenhosDoHeroi {',
              '    const val LARGURA = %d' % W,
              '    const val ALTURA = %d\n' % H,
              '    /** Rampas padrão da pele e do cabelo, do escuro ao claro. */',
              '    val PELE_PADRAO = ' + rampa_kotlin(RAMPAS['pele']),
              '    val CABELO_PADRAO = ' + rampa_kotlin(RAMPAS['cabelo']) + '\n',
              '    /** As cores da gema nas peças, do escuro ao claro. O jogo troca estas cores pelas do tier. */',
              '    val GEMA_MARCADORA = ' + rampa_kotlin(RAMPAS['tier']) + '\n',
              '    /** Nome da gema e rampa (do escuro ao claro) de cada tier, do T1 ao T8. */',
              '    val GEMAS_DOS_TIERS: List<Pair<String, IntArray>> = listOf(']
    for nome, cores in gemas.TIERS:
        partes.append(f'        {texto_kotlin(nome)} to {rampa_kotlin(cores)},')
    partes.append('    )\n')
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


# ---- Catalogo.kt, DesenhosDasArmaduras.kt e DesenhosDasArmas.kt -------------------------------

def pecas_do_conjunto(c):
    """As peças de um conjunto (já com as gemas), sombreadas no conjunto inteiro."""
    g = gemas.conjunto_com_gemas(c)
    vestido = montar(peito=g, cabeca=g, pes=g, capa=g)
    px = no_contexto(vestido, [g.capa, g.pernas, g.botas, g.tronco, g.cabeca, g.luva])
    # Os pés simples aparecem quando o peito é usado sem as botas do conjunto.
    sem_botas = montar(peito=g)
    px.update(no_contexto(sem_botas, [g.pes]))
    return g, px


def arquivo_armaduras():
    blocos = []
    for c in CONJUNTOS:
        g, px = pecas_do_conjunto(c)
        nome = identificador(c.chave)
        def campo(rotulo, camada, recuo='            '):
            if camada is None: return f'{recuo}{rotulo} = null,'
            return f'{recuo}{rotulo} =\n' + kotlin_peca(nome, px[id(camada)], recuo=recuo + '    ', declaracao=False) + ','
        linhas = [f'    /** {c.nome} ({c.linha}). */',
                  f'    val {nome}: PecasDoConjunto by lazy {{',
                  '        PecasDoConjunto(',
                  campo('cabeca', g.cabeca), campo('tronco', g.tronco), campo('pernas', g.pernas),
                  campo('pesSimples', g.pes), campo('luva', g.luva), campo('botas', g.botas), campo('capa', g.capa),
                  f'            escondeCabeloAte = {c.esconde_ate},',
                  '        )',
                  '    }']
        blocos.append('\n'.join(linhas))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/**',
              ' * As peças de um conjunto de armadura no herói grande. pesSimples são os pés que o peito mostra',
              ' * quando o herói está sem as botas; escondeCabeloAte diz até que linha a cabeça esconde o cabelo',
              ' * (0 não esconde nada; a altura do desenho esconde tudo).',
              ' */',
              'internal class PecasDoConjunto(',
              '    val cabeca: Peca,',
              '    val tronco: Peca,',
              '    val pernas: Peca?,',
              '    val pesSimples: Peca,',
              '    val luva: Peca?,',
              '    val botas: Peca,',
              '    val capa: Peca,',
              '    val escondeCabeloAte: Int,',
              ')\n',
              '/** Os 21 conjuntos de armadura, com uma gema marcadora em cada peça. */',
              'internal object DesenhosDasArmaduras {']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


def roupa_das_armas():
    return roupa_inicial('lenhador')


def armas_exportadas():
    """[(identificador, nome, tipo, camada já com a gema)] — o forcado primeiro, sem gema."""
    roupa = roupa_das_armas()
    lista = [('FORCADO', 'Forcado', None, an.FORCADO)]
    for tipo, classe, nome_tipo, armas in an.CLASSES:
        for a, nome in armas:
            pos = gemas.gema_da_arma(a, tipo, roupa, nome)
            lista.append((identificador(nome), nome, tipo, gemas.com_gema(a, *pos)))
    return lista


def arquivo_armas():
    roupa = roupa_das_armas()
    blocos = []
    for ident, nome, tipo, a in armas_exportadas():
        camadas = montar(roupa=roupa, arma=a)
        px = no_contexto(camadas, [a])
        blocos.append(kotlin_peca(ident, px[id(a)], nome + '.'))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** As armas na mão do herói grande, com uma gema marcadora (menos o forcado). */',
              'internal object DesenhosDasArmas {']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


def arquivo_catalogo():
    L = []
    L += [AVISO, 'package io.github.filipe00x.rpg.arte\n']
    L.append('/** As 3 linhas de armadura. Qualquer classe pode vestir qualquer linha. */')
    L.append('enum class LinhaDeArmadura(val nome: String) {')
    for chave, ID, nome in LINHAS:
        L.append(f'    {ID}({texto_kotlin(nome)}),')
    L.append('}\n')
    L.append('/**')
    L.append(' * Os conjuntos de armadura, 7 por linha. Cada um tem cabeça, peito, botas e capa, vendidas em')
    L.append(' * separado, do tier 1 ao 8. O desenho não muda com o tier: só a cor da gema de cada peça.')
    L.append(' */')
    L.append('enum class Conjunto(')
    L.append('    val nome: String,')
    L.append('    val linha: LinhaDeArmadura,')
    L.append('    val nomeDaCabeca: String,')
    L.append('    val nomeDoPeito: String,')
    L.append('    val nomeDasBotas: String,')
    L.append('    val nomeDaCapa: String,')
    L.append(') {')
    for c in CONJUNTOS:
        n = c.nomes
        linha = dict((k, ID) for k, ID, _ in LINHAS)[c.linha]
        L.append(f'    {identificador(c.chave)}(')
        L.append(f'        {texto_kotlin(c.nome)}, LinhaDeArmadura.{linha},')
        L.append(f'        {texto_kotlin(n["cabeca"])}, {texto_kotlin(n["peito"])}, {texto_kotlin(n["botas"])}, {texto_kotlin(n["capa"])},')
        L.append('    ),')
    L.append('    ;\n')
    L.append('    internal val desenho: PecasDoConjunto')
    L.append('        get() = when (this) {')
    for c in CONJUNTOS:
        i = identificador(c.chave)
        L.append(f'            {i} -> DesenhosDasArmaduras.{i}')
    L.append('        }\n')
    L.append('    internal val mapa: PecasDoMapa')
    L.append('        get() = when (this) {')
    for c in CONJUNTOS:
        i = identificador(c.chave)
        L.append(f'            {i} -> DesenhosDoMapa.{i}')
    L.append('        }')
    L.append('}\n')
    L.append('/** Os 10 tipos de arma. A arma equipada define a classe do herói. */')
    L.append('enum class TipoDeArma(val nome: String, val classe: String) {')
    for tipo, classe, nome_tipo, _ in an.CLASSES:
        L.append(f'    {identificador(tipo)}({texto_kotlin(nome_tipo)}, {texto_kotlin(classe)}),')
    L.append('    ;\n')
    L.append('    /** A arma nas costas (ou na cintura) do herói do mapa: o desenho é o mesmo para o tipo todo. */')
    L.append('    internal val mapa: ArmaDoMapa')
    L.append('        get() = when (this) {')
    for tipo, _, _, _ in an.CLASSES:
        L.append(f'            {identificador(tipo)} -> DesenhosDoMapa.{identificador(tipo)}')
    L.append('        }')
    L.append('}\n')
    L.append('/**')
    L.append(' * As armas: o forcado do começo e 7 de cada tipo, do tier 1 ao 8. Como nas armaduras, o desenho não')
    L.append(' * muda com o tier, só a cor da gema; o forcado não tem gema nem tier.')
    L.append(' */')
    L.append('enum class Arma(val nome: String, val tipo: TipoDeArma) {')
    for ident, nome, tipo, _ in armas_exportadas():
        t = 'LANCA' if tipo is None else identificador(tipo)
        L.append(f'    {ident}({texto_kotlin(nome)}, TipoDeArma.{t}),')
    L.append('    ;\n')
    L.append('    /** O forcado é a arma do camponês: não tem tier nem gema. */')
    L.append('    val temTier: Boolean get() = this != FORCADO\n')
    L.append('    internal val peca: Peca')
    L.append('        get() = when (this) {')
    for ident, _, _, _ in armas_exportadas():
        L.append(f'            {ident} -> DesenhosDasArmas.{ident}')
    L.append('        }')
    L.append('}')
    return '\n'.join(L) + '\n'


# ---- Luta, mapa, monstros e retratos ----------------------------------------------------------

def pixels_de_camada(c):
    return {(x, y): cor_de(v) for x, y, v in c.pixels()}


def pixels_de_grade(g, paleta):
    return {(x, y): paleta[g.g[y][x]] for y in range(g.h) for x in range(g.w) if g.g[y][x] != '.'}


def arquivo_personagens():
    blocos = []
    # Diabrete.
    blocos.append(kotlin_peca('DIABRETE', pixels_de_grade(diabrete.diabrete(), diabrete.COR),
                              'Diabrete, de frente, com contorno: magro, chifres, olhos acesos e asas rasgadas.'))
    # Retrato da Deusa (quadro inteiro, com o céu).
    contorno = deusa.com_contorno()
    px = {(x, y): contorno[y][x] for y in range(deusa.H) for x in range(deusa.W)}
    blocos.append(kotlin_peca('RETRATO_DEUSA', px, 'Retrato da Deusa, 40×40, com o céu estrelado atrás.'))
    # Os retratos dos personagens da história (retratos40.py), cada um com o seu fundo.
    for nome, (_, doc) in retratos.RETRATOS.items():
        img = retratos.imagem(nome)
        px = {(x, y): img[y][x] for y in range(retratos.H) for x in range(retratos.W)}
        blocos.append(kotlin_peca('RETRATO_' + nome, px, doc))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** Desenhos dos monstros e dos retratos. */',
              'internal object DesenhosDePersonagens {']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


def arquivo_luta():
    blocos = [
        kotlin_peca('JAVALI', luta.pixels(luta.javali()),
                    'O Javali Corrompido, de lado, virado para a esquerda: a crina roxa brilha com a corrupção. Já tem contorno.'),
        kotlin_peca('CORVO', luta.pixels(luta.corvo()),
                    'O Corvo Agourento voando, de asas abertas, virado para a direita. Já tem contorno.'),
        kotlin_peca('ESPANTALHO', luta.pixels(luta.espantalho()),
                    'O Espantalho Possuído, de frente: chapéu pontudo, saco de estopa com olhos roxos e boca costurada. Já tem contorno.'),
    ]
    for chave in luta.ARMAS_NA_MAO:
        px, (mx, my), outra = luta.arma_na_mao(chave)
        linhas = [f'    val {chave}: ArmaNaMao by lazy {{', '        ArmaNaMao(',
                  kotlin_peca('', px, recuo='            ', declaracao=False) + ',',
                  f'            maoX = {mx}, maoY = {my},']
        if outra is not None:
            opx, (ox, oy) = outra
            linhas.append('            outra =')
            linhas.append(kotlin_peca('', opx, recuo='                ', declaracao=False) + ',')
            linhas.append(f'            outraX = {ox}, outraY = {oy},')
        linhas += ['        )', '    }']
        blocos.append('\n'.join(linhas))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/**',
              ' * Uma arma na mão do herói da luta, em pé, com a ponta para cima e sem contorno. ([maoX], [maoY]) é o',
              ' * pixel do cabo que fica na mão. [outra] vai na outra mão: o escudo do martelo e a segunda adaga.',
              ' */',
              'internal class ArmaNaMao(',
              '    val peca: Peca,',
              '    val maoX: Int,',
              '    val maoY: Int,',
              '    val outra: Peca? = null,',
              '    val outraX: Int = 0,',
              '    val outraY: Int = 0,',
              ')\n',
              '/** Os monstros do Vale do Trigo e as armas na mão do herói, para a luta no terreno. */',
              'internal object DesenhosDaLuta {']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


def arquivo_mapa():
    pecas, conjuntos, armas = mapa.exportaveis()
    L = [AVISO, 'package io.github.filipe00x.rpg.arte\n']
    L.append('/** As peças de um conjunto no herói do mapa. [escondeCabeloAte]: a cabeça esconde o cabelo acima desta linha. */')
    L.append('internal class PecasDoMapa(val cabeca: Peca, val escondeCabeloAte: Int, val peito: Peca, val botas: Peca, val capa: Peca)\n')
    L.append('/** Uma arma no herói do mapa: a parte que fica atrás do corpo e a que fica na frente. */')
    L.append('internal class ArmaDoMapa(val atras: Peca?, val frente: Peca?)\n')
    L.append('/**')
    L.append(' * O herói do mapa (20×22, de frente). O corpo ocupa o meio da tela; a folga dos lados e em cima')
    L.append(' * é das armas, dos chapéus e do contorno. Ordem das camadas: capa, arma (atrás), rosto, botas,')
    L.append(' * peito, cabelo, cabeça e arma (frente).')
    L.append(' */')
    L.append('internal object DesenhosDoMapa {')
    L.append(f'    const val LARGURA = {mapa.W}')
    L.append(f'    const val ALTURA = {mapa.H}\n')
    L.append('    /** O chapéu de palha do lavrador esconde o cabelo acima desta linha. */')
    L.append(f'    const val CHAPEU_LAVRADOR_ESCONDE = {mapa.CHAPEU_LAVRADOR_ESCONDE + mapa.DY}\n')
    blocos = [kotlin_peca(nome, px) for nome, px in pecas.items()]
    for chave, d in conjuntos.items():
        def campo(rotulo, px):
            return f'            {rotulo} =\n' + kotlin_peca('', px, recuo='                ', declaracao=False) + ','
        nome = identificador(chave)
        blocos.append('\n'.join([
            f'    val {nome}: PecasDoMapa by lazy {{',
            '        PecasDoMapa(',
            campo('cabeca', d['cabeca']),
            f'            escondeCabeloAte = {d["esconde"]},',
            campo('peito', d['peito']), campo('botas', d['botas']), campo('capa', d['capa']),
            '        )',
            '    }']))
    for tipo, d in armas.items():
        def campo(rotulo, px):
            if px is None: return f'            {rotulo} = null,'
            return f'            {rotulo} =\n' + kotlin_peca('', px, recuo='                ', declaracao=False) + ','
        blocos.append('\n'.join([
            f'    val {identificador(tipo)}: ArmaDoMapa by lazy {{',
            '        ArmaDoMapa(',
            campo('atras', d['atras']), campo('frente', d['frente']),
            '        )',
            '    }']))
    L.append('\n\n'.join(blocos))
    L.append('}')
    return '\n'.join(L) + '\n'


def kotlin_pontos(nome, pontos, doc, recuo='    '):
    """[(x, y)] em Kotlin: um IntArray com x e y seguidos, até 12 pontos por linha."""
    pares = [f'{x}, {y}' for x, y in pontos]
    linhas = [', '.join(pares[i:i + 12]) + ',' for i in range(0, len(pares), 12)]
    out = [f'{recuo}/** {doc} */', f'{recuo}val {nome} = intArrayOf(']
    out.extend(f'{recuo}    {l}' for l in linhas)
    out.append(f'{recuo})')
    return '\n'.join(out)


def arquivo_chefes():
    blocos = []
    for nome, (_, titulo) in figuras.FIGURAS.items():
        blocos.append(kotlin_peca(nome, figuras.figura_sem_fundo(nome),
                                  f'{titulo}, de corpo inteiro e sem o fundo, na grade de 128×128.'))
        olhos = figuras.olhos(nome)
        if not olhos:
            raise ValueError(f'{nome}: sem olhos marcados em figuras.py')
        blocos.append(kotlin_pontos(f'OLHOS_{nome}', olhos,
                                    'Os olhos, que acendem na silhueta antes do clarão (x e y seguidos, na mesma grade).'))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** Os chefes de corpo inteiro (figuras.py), para a apresentação antes da luta. */',
              'internal object DesenhosDosChefes {']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


def arquivo_dragoes():
    blocos = []
    for nome, (_, titulo) in dragoes.DRAGOES.items():
        blocos.append(kotlin_peca(nome, dragoes.figura_sem_fundo(nome),
                                  f'{titulo}, de corpo inteiro e sem o fundo, na grade de 128×128.'))
        olhos = dragoes.olhos(nome)
        if not olhos:
            raise ValueError(f'{nome}: sem olhos marcados em dragoes.py')
        blocos.append(kotlin_pontos(f'OLHOS_{nome}', olhos,
                                    'Os olhos (x e y seguidos, na mesma grade).'))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** Os quatro Altos Dragões de corpo inteiro (dragoes.py), para as cenas e as provas. */',
              'internal object DesenhosDosDragoes {']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


if __name__ == '__main__':
    arquivos = (('DesenhosDoHeroi.kt', arquivo_heroi), ('Catalogo.kt', arquivo_catalogo),
                ('DesenhosDasArmaduras.kt', arquivo_armaduras), ('DesenhosDasArmas.kt', arquivo_armas),
                ('DesenhosDePersonagens.kt', arquivo_personagens), ('DesenhosDoMapa.kt', arquivo_mapa),
                ('DesenhosDaLuta.kt', arquivo_luta), ('DesenhosDosChefes.kt', arquivo_chefes),
                ('DesenhosDosDragoes.kt', arquivo_dragoes))
    pedidos = set(sys.argv[1:])
    for nome, gerar in arquivos:
        if pedidos and nome not in pedidos: continue
        texto = gerar()
        caminho = os.path.normpath(os.path.join(DESTINO, nome))
        with open(caminho, 'w') as f: f.write(texto)
        print(f'{caminho}: {texto.count(chr(10))} linhas')
