"""Níveis de material (I a V): trocas de rampa aplicadas só às peças de armadura."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from previas import caminho_previa
from armas import *

NIVEIS_PLACAS = {
    1: {'aco': [0x2A2826, 0x4A4642, 0x726C64, 0x9C958A, 0xC8C0B2],
        'ouro': [0x3A2410, 0x6A4220, 0x9A6430, 0xC48C4C, 0xE2B47A],
        'tabardo': [0x2A1A10, 0x4A2E1A, 0x6E4A2C, 0x94704A, 0xB89A70],
        'vermelho': [0x3A1E14, 0x5E3020, 0x86482E, 0xAE6640, 0xD08A5C]},
    2: {},
    3: {'aco': [0x1C2440, 0x34446E, 0x5C74A6, 0x9CB4DE, 0xE6F2FF],
        'ouro': [0x3A4050, 0x6A7488, 0x9EA8BC, 0xD2DAE8, 0xFFFFFF],
        'tabardo': [0x3A3A5A, 0x6A6E9A, 0xA4AAD2, 0xD8DCF4, 0xFFFFFF],
        'vermelho': [0x0E2048, 0x1E3C80, 0x3460B8, 0x5C8CE4, 0xA0C4FF]},
    4: {'aco': [0x4A3410, 0x8A6420, 0xC4963A, 0xEEC864, 0xFFF4C0],
        'ouro': [0x6A6050, 0xA49C88, 0xD8D2C0, 0xF4F0E4, 0xFFFFFF],
        'tabardo': [0x3A0A14, 0x6E1426, 0xA42238, 0xD44450, 0xF48080],
        'vermelho': [0x7A7A8A, 0xB4B4C4, 0xDCDCE8, 0xF4F4FA, 0xFFFFFF]},
    5: {'aco': [0x140C14, 0x2A1622, 0x46222E, 0x6E3440, 0xA45460],
        'ouro': [0x5A2A08, 0x9A4E12, 0xD88A22, 0xF8C048, 0xFFF0A0],
        'tabardo': [0x0E0608, 0x22100E, 0x3E1A16, 0x662A20, 0x9A4030],
        'vermelho': [0x5A1004, 0x9A2208, 0xD84A10, 0xF88A28, 0xFFD070]},
}
NIVEIS_COURO = {
    1: {'couro_esc': [0x3A2C1E, 0x5A4632, 0x7A6248, 0x9A8062, 0xBCA282], 'musgo': [0x2A2418, 0x42392A, 0x5E523E, 0x7C6E56, 0x9E8E72]},
    2: {},
    3: {'couro_esc': [0x10141E, 0x1E2432, 0x30384A, 0x485266, 0x687488], 'musgo': [0x0E1220, 0x1A2236, 0x2C3650, 0x44506E, 0x66729A],
        'pelo': [0x2E3038, 0x4E525C, 0x7A7E88, 0xA8ACB4, 0xD8DADE]},
    4: {'couro_esc': [0x0C2018, 0x16382A, 0x22543C, 0x347452, 0x54986E], 'musgo': [0x062224, 0x0E3A3C, 0x185658, 0x287678, 0x4CA0A0],
        'couro': [0x24321A, 0x3E5228, 0x5C7436, 0x7E9A48, 0xA4C066]},
    5: {'couro_esc': [0x1E0A0A, 0x3A1210, 0x5A1C16, 0x7E2A1E, 0xA83E2A], 'musgo': [0x120808, 0x241010, 0x3A1A18, 0x562622, 0x7A3830],
        'couro': [0x3A1408, 0x6A2410, 0x9A3A18, 0xC85A26, 0xEC8A3C], 'pelo': [0x5A2A08, 0x9A4E12, 0xD88A22, 0xF8C048, 0xFFF0A0]},
}
NIVEIS_TECIDO = {
    1: {'purpura': [0x2E2418, 0x4E3E2A, 0x705C40, 0x947C58, 0xB8A07A], 'linho': [0x6A6450, 0x9C9478, 0xC4BC9E, 0xE4DEC4, 0xF8F4E4],
        'ouro': [0x3A2410, 0x6A4220, 0x9A6430, 0xC48C4C, 0xE2B47A]},
    2: {'purpura': [0x101A40, 0x1C2E6A, 0x2C4696, 0x4466C0, 0x6E90E0]},
    3: {},
    4: {'purpura': [0x08303A, 0x105060, 0x1C7488, 0x3AA0B4, 0x7ACCDC], 'ouro': [0x3A4050, 0x6A7488, 0x9EA8BC, 0xD2DAE8, 0xFFFFFF]},
    5: {'purpura': [0x06061A, 0x0E0E30, 0x1A1A4C, 0x2C2C70, 0x4A4AA0], 'linho': [0x2A2850, 0x4A4880, 0x7A78B4, 0xB0AEE0, 0xFFFFFF]},
}

_contador = [0]
def figura_nivel(trocas, **kw):
    """Sombreia tudo junto e troca as rampas só nas camadas de armadura."""
    _contador[0] += 1
    suf = '_n%d' % _contador[0]
    ordem = montar(**kw)
    m = empilhar(ordem, W, H)
    s = sombrear(m); retocar(s)
    armadura = set()
    p = PEITOS[kw.get('peito', 'lenhador')]
    camadas_arm = [c for c in (p.tronco, p.pernas, p.pes, p.luva) if c]
    if kw.get('cabeca'): camadas_arm.append(CABECAS[kw['cabeca']].camada)
    if kw.get('pes'): camadas_arm.append(PES[kw['pes']])
    if kw.get('capa'): camadas_arm.append(CAPAS[kw['capa']])
    for c in camadas_arm:
        for x, y, _ in c.pixels(): armadura.add((x, y))
    # Pixels da arma e da mão ficam por cima: não trocar onde eles cobrem.
    por_cima = set()
    for c in ordem[ordem.index(p.tronco) + 1:]:
        if c in camadas_arm: continue
        for x, y, _ in c.pixels(): por_cima.add((x, y))
    out = Camada(W, H)
    for x, y, v in s.pixels():
        if (x, y) in armadura and (x, y) not in por_cima and v[0] in trocas:
            out.g[y][x] = (v[0] + suf, v[1])
        else:
            out.g[y][x] = v
    for nome, cores in trocas.items(): RAMPAS[nome + suf] = cores
    return contornar(out)

if __name__ == '__main__':
    linhas = []
    for niv in range(1, 6):
        linhas.append(figura_nivel(NIVEIS_PLACAS[niv], peito='guardiao', cabeca='guardiao', pes='guardiao', capa='guardiao', arma=ESPADA))
    folha(linhas, caminho_previa('teste_niveis_placas.png'), zoom=4)
    l2 = [figura_nivel(NIVEIS_COURO[n], peito='cacador', cabeca='cacador', pes='cacador', capa='cacador', arma=ARCO) for n in range(1, 6)]
    folha(l2, caminho_previa('teste_niveis_couro.png'), zoom=4)
    l3 = [figura_nivel(NIVEIS_TECIDO[n], peito='sabio', cabeca='sabio', arma=CAJADO) for n in range(1, 6)]
    folha(l3, caminho_previa('teste_niveis_tecido.png'), zoom=4)
    print('ok')
