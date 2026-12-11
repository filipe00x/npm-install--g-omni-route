"""Exporta os desenhos para o jogo, como arquivos Kotlin.

Rode na pasta rpg/:  python3 ferramentas/arte/exportar.py

Cada peça sai já sombreada, recortada no tamanho dela e com a posição na grade. O contorno
preto e as trocas de cor (pele, cabelo e nível do material) são feitos pelo jogo, na hora.
"""
import os, sys
AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)

from nucleo import RAMPAS, Camada, empilhar, sombrear
import heroi
import conjuntos as cj
import armas
import niveis
import arena2
import diabrete
import deusa
import heroi_mapa
import heroi_exportar as hx

DESTINO = os.path.join(AQUI, '..', '..', 'core', 'src', 'commonMain', 'kotlin', 'io', 'github', 'filipe00x', 'rpg', 'arte')
SIMBOLOS = '0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ'
AVISO = '// Gerado por ferramentas/arte/exportar.py. Não edite à mão: mude o desenho lá e rode o script de novo.\n'


def kotlin_peca(nome, pixels, doc=None, recuo='    '):
    """pixels: {(x, y): 0xRRGGBB}. Devolve a declaração Kotlin da peça, recortada."""
    if not pixels:
        raise ValueError(f'Peça vazia: {nome}')
    xs = [x for x, _ in pixels]; ys = [y for _, y in pixels]
    x0, y0, x1, y1 = min(xs), min(ys), max(xs), max(ys)
    cores = []
    for c in sorted(set(pixels.values())):
        cores.append(c)
    if len(cores) > len(SIMBOLOS):
        raise ValueError(f'{nome}: {len(cores)} cores, o máximo é {len(SIMBOLOS)}')
    indice = {c: SIMBOLOS[i] for i, c in enumerate(cores)}
    linhas = []
    for y in range(y0, y1 + 1):
        linhas.append(''.join(indice[pixels[(x, y)]] if (x, y) in pixels else '.' for x in range(x0, x1 + 1)))
    out = []
    if doc: out.append(f'{recuo}/** {doc} */')
    out.append(f'{recuo}val {nome}: Peca by lazy {{')
    out.append(f'{recuo}    peca(')
    out.append(f'{recuo}        {x0}, {y0},')
    texto_cores = ' '.join('%06X' % c for c in cores)
    out.append(f'{recuo}        "{texto_cores}",')
    out.append(f'{recuo}        """')
    for l in linhas: out.append(f'{recuo}        {l}')
    out.append(f'{recuo}        """,')
    out.append(f'{recuo}    )')
    out.append(f'{recuo}}}')
    return '\n'.join(out)


def cor_de(v):
    rampa, i = v
    return RAMPAS[rampa][i]


# ---- Herói grande (44x48) -----------------------------------------------------------------

def sombreado(camadas):
    s = sombrear(empilhar(camadas, heroi.W, heroi.H))
    heroi.retocar(s)
    return s


def pecas_do_contexto(camadas):
    """Sombreia o conjunto e devolve, para cada camada, os seus pixels já sombreados.
    Onde uma camada fica escondida por outra de cima, usa o sombreado só até ela."""
    cheio = sombreado(camadas)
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
                if parcial is None: parcial = sombreado(camadas[:i + 1])
                v = parcial.g[y][x]
            px[(x, y)] = cor_de(v)
        saida.append(px)
    return saida


def heroi_grande():
    rosto, cabelo, mao = heroi.corpo_partes()
    blocos = []
    # Corpo e roupas iniciais, cada uma no seu próprio contexto.
    for nome in ('lenhador', 'lavrador', 'andarilho'):
        p = cj.PEITOS[nome]
        r, c, pe, pp, pt, m = pecas_do_contexto([rosto, cabelo, p.pernas, p.pes, p.tronco, mao])
        if nome == 'lenhador':
            blocos.append(kotlin_peca('ROSTO', r, 'Rosto, orelha e pescoço.'))
            blocos.append(kotlin_peca('CABELO', c, 'Cabelo inteiro (o chapéu do Sábio esconde a parte de cima).'))
            blocos.append(kotlin_peca('MAO', m, 'A mão da frente, por cima da arma.'))
        N = nome.upper()
        blocos.append(kotlin_peca(f'{N}_PERNAS', pe))
        blocos.append(kotlin_peca(f'{N}_PES', pp))
        blocos.append(kotlin_peca(f'{N}_TRONCO', pt))
    # Conjuntos de armadura.
    # Nomes no jogo: o conjunto de placas é o do Cavaleiro e o de couro, o do Rastreador.
    for nome, N in (('guardiao', 'CAVALEIRO'), ('cacador', 'RASTREADOR'), ('sabio', 'SABIO')):
        p = cj.PEITOS[nome]
        cab = cj.CABECAS[nome]
        cabelo_visivel = Camada(heroi.W, heroi.H)
        for x, y, v in cabelo.pixels():
            if y >= cab.esconde_ate: cabelo_visivel.px(x, y, v)
        capa = cj.CAPAS.get(nome)
        botas = cj.PES.get(nome)
        ordem = ([capa] if capa else []) + [rosto]
        if cab.esconde_ate < heroi.H: ordem.append(cabelo_visivel)
        ordem += ([p.pernas] if p.pernas else []) + [botas or p.pes, p.tronco, cab.camada, p.luva or mao]
        res = dict(zip(map(id, ordem), pecas_do_contexto(ordem)))
        if capa: blocos.append(kotlin_peca(f'{N}_CAPA', res[id(capa)]))
        if p.pernas: blocos.append(kotlin_peca(f'{N}_PERNAS', res[id(p.pernas)]))
        if botas: blocos.append(kotlin_peca(f'{N}_BOTAS', res[id(botas)]))
        blocos.append(kotlin_peca(f'{N}_TRONCO', res[id(p.tronco)]))
        blocos.append(kotlin_peca(f'{N}_CABECA', res[id(cab.camada)]))
        if p.luva: blocos.append(kotlin_peca(f'{N}_LUVA', res[id(p.luva)]))
        # Pés simples, para quando o peito é usado sem as botas.
        ordem2 = [rosto, cabelo] + ([p.pernas] if p.pernas else []) + [p.pes, p.tronco, p.luva or mao]
        res2 = dict(zip(map(id, ordem2), pecas_do_contexto(ordem2)))
        blocos.append(kotlin_peca(f'{N}_PES', res2[id(p.pes)]))
    # Armas, com o lenhador.
    p = cj.PEITOS['lenhador']
    for nome, a in armas.ARMAS.items():
        ordem = [rosto, cabelo, p.pernas, p.pes, p.tronco, a, mao]
        res = pecas_do_contexto(ordem)
        blocos.append(kotlin_peca(f'ARMA_{nome.upper()}', res[5]))
    return blocos


def rampa_kotlin(cores):
    return 'intArrayOf(' + ', '.join('0x%06X' % c for c in cores) + ')'


def niveis_kotlin(nome, tabela, rampas_usadas):
    linhas = [f'    /** Trocas de cor de cada nível (I a V) da linha {nome.title()}: cor padrão para a cor do nível. */']
    linhas.append(f'    val NIVEIS_{nome.upper()}: List<Map<Int, Int>> by lazy {{')
    linhas.append('        listOf(')
    for n in range(1, 6):
        trocas = tabela[n]
        pares = []
        for rampa, novas in trocas.items():
            for i, c in enumerate(RAMPAS[rampa]):
                pares.append('0x%06X to 0x%06X' % (c, novas[min(i, len(novas) - 1)]))
        linhas.append(f'            trocas({", ".join(pares)}),' if pares else '            emptyMap(),')
    linhas.append('        )')
    linhas.append('    }')
    return '\n'.join(linhas)


def checar_cores_unicas():
    """As trocas de cor funcionam por cor: a pele e o cabelo não podem repetir cor de outra rampa."""
    dono = {}
    for rampa, cores in RAMPAS.items():
        for c in cores:
            dono.setdefault(c, set()).add(rampa)
    for rampa in ('pele', 'cabelo', 'aco', 'ouro', 'tabardo', 'vermelho', 'couro_esc', 'musgo', 'pelo', 'couro',
                  'purpura', 'linho'):
        for c in RAMPAS[rampa]:
            outros = dono[c] - {rampa}
            if outros and not (rampa in ('olho', 'contorno')):
                raise ValueError(f'A cor {c:06X} da rampa {rampa} também está em {outros}')


def arquivo_heroi():
    checar_cores_unicas()
    blocos = heroi_grande()
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** Peças do herói grande (44×48), virado para a esquerda, para a criação e o equipamento. */',
              'internal object DesenhosDoHeroi {',
              '    const val LARGURA = %d' % heroi.W,
              '    const val ALTURA = %d' % heroi.H,
              '    /** O chapéu do Sábio esconde o cabelo acima desta linha. */',
              '    const val CHAPEU_ESCONDE_ATE = %d\n' % cj.CABECAS['sabio'].esconde_ate,
              '    /** Rampas padrão da pele e do cabelo, do escuro ao claro. */',
              '    val PELE_PADRAO = ' + rampa_kotlin(RAMPAS['pele']),
              '    val CABELO_PADRAO = ' + rampa_kotlin(RAMPAS['cabelo']) + '\n',
              niveis_kotlin('placas', niveis.NIVEIS_PLACAS, None) + '\n',
              niveis_kotlin('couro', niveis.NIVEIS_COURO, None) + '\n',
              niveis_kotlin('tecido', niveis.NIVEIS_TECIDO, None) + '\n']
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


# ---- Arena, mapa, monstros e retratos ---------------------------------------------------------

def pixels_de_camada(c):
    return {(x, y): cor_de(v) for x, y, v in c.pixels()}


def pixels_de_grade(g, paleta):
    return {(x, y): paleta[g.g[y][x]] for y in range(g.h) for x in range(g.w) if g.g[y][x] != '.'}


def arquivo_personagens():
    from nucleo import contornar
    blocos = []
    # Herói da arena: lenhador com espada.
    g = arena2.grade(arena2.CORPO)
    g2 = arena2.espada([r[:] for r in g])
    g2[19][19:22] = list('SsS'); g2[20][19:22] = list('ssl')
    blocos.append(kotlin_peca('HEROI_ARENA', pixels_de_camada(contornar(arena2.camada_de(g2))),
                              'O herói na arena, de lado, virado para a direita: lenhador com espada. Já tem contorno.'))
    # Diabrete.
    blocos.append(kotlin_peca('DIABRETE', pixels_de_grade(diabrete.diabrete(), diabrete.COR),
                              'Diabrete, de frente, com contorno: magro, chifres, olhos acesos e asas rasgadas.'))
    # Retrato da Deusa (quadro inteiro, com o céu).
    px = {(x, y): deusa.img[y][x] for y in range(deusa.H) for x in range(deusa.W)}
    blocos.append(kotlin_peca('RETRATO_DEUSA', px, 'Retrato da Deusa, 40×40, com o céu estrelado atrás.'))
    # Herói no mapa (16x20, de frente), em camadas: arma nas costas, corpo, roupa.
    cam = heroi_mapa.camadas()
    pal = hx.PALETA
    for nome in ('corpo', 'roupa_lenhador', 'roupa_lavrador', 'roupa_andarilho', 'roupa_couro', 'roupa_malha',
                 'arma_forcado', 'arma_espada', 'arma_machado'):
        blocos.append(kotlin_peca('MAPA_' + nome.upper(), pixels_de_grade(cam[nome], pal)))
    partes = [AVISO, 'package io.github.filipe00x.rpg.arte\n',
              '/** Desenhos do herói pequeno (arena e mapa), dos monstros e dos retratos. */',
              'internal object DesenhosDePersonagens {',
              '    /** Cor do contorno do herói no mapa. */',
              '    const val CONTORNO_MAPA = 0x%06X\n' % pal['k']]
    partes.append('\n\n'.join(blocos))
    partes.append('}\n')
    return '\n'.join(partes)


if __name__ == '__main__':
    for nome, texto in (('DesenhosDoHeroi.kt', arquivo_heroi()), ('DesenhosDePersonagens.kt', arquivo_personagens())):
        caminho = os.path.normpath(os.path.join(DESTINO, nome))
        with open(caminho, 'w') as f: f.write(texto)
        print(f'{caminho}: {texto.count(chr(10))} linhas')
