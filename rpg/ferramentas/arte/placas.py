"""Linha de placas: 5 conjuntos, cada um com um desenho próprio.

I   Recruta        ferro      chapéu de ferro de aba larga, peitoral sobre gibão acolchoado, saia de malha
II  Cavaleiro      aço        elmo com penacho, ombreira redonda, tabardo azul e capa vermelha
III Guarda Lunar   prata      celada com crista de lua, lâminas em crescente, saia azul e capa da noite
IV  Paladino Solar ouro       elmo fechado com coroa de raios, ombreiras de sol, tabardo e capa brancos
V   Dragonário     escamas    crânio de dragão com chifres, ombreiras com espinhos, garras e asas rasgadas
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pecas import *
import conjuntos as cj

# =================================================================================================
# Vanguarda (ferro, latão e verde)
# =================================================================================================
mat('p1_elmo', 'ferro', 2); mat('p1_elmo2', 'ferro', 1); mat('p1_aba', 'ferro', 3); mat('p1_aba2', 'ferro', 1, contato=set())
mat('p1_gambao', 'gambao', 3, 'acolchoado'); mat('p1_gambao2', 'gambao', 2, 'acolchoado')
mat('p1_brig', 'verde', 2); mat('p1_brig2', 'verde', 1); mat('p1_faixa', 'palha', 2)
mat('p1_ombro', 'ferro', 3); mat('p1_ombro2', 'ferro', 2); mat('p1_latao', 'ouro', 2)
mat('p1_cinto', 'couro', 1, 'tranca'); mat('p1_malha', 'malha', 2, 'aneis'); mat('p1_malha2', 'malha', 1, 'aneis')
mat('p1_calca', 'calca', 2); mat('p1_calca2', 'calca', 1); mat('p1_joelho', 'ferro', 3)
mat('p1_couro', 'couro', 2); mat('p1_couro2', 'couro', 1)
mat('p1_bracal', 'ferro', 2); mat('p1_pena', 'palha', 3, contato=set()); mat('p1_pena2', 'verde', 3, contato=set())
mat('p1_capa', 'verde', 2, 'pregas'); mat('p1_forro', 'palha', 1); mat('p1_borda', 'ouro', 2)
L1 = {'H': 'p1_elmo', 'h': 'p1_elmo2', 'B': 'p1_aba', 'b': 'p1_aba2', 'G': 'p1_gambao', 'g': 'p1_gambao2',
      'V': 'p1_brig', 'v': 'p1_brig2', 'Y': 'p1_faixa', 'S': 'p1_ombro', 's': 'p1_ombro2', 'O': 'p1_latao',
      'L': 'p1_cinto', 'M': 'p1_malha', 'm': 'p1_malha2', 'T': 'p1_calca', 't': 'p1_calca2', 'K': 'p1_joelho',
      'Z': 'p1_couro', 'z': 'p1_couro2', 'X': 'p1_bracal', 'F': 'p1_pena', 'f': 'p1_pena2',
      'C': 'p1_capa', 'c': 'p1_forro', 'D': 'p1_borda',
      '^': ('ferro', 4), 'o': ('ouro', 3), 'R': ('ouro', 3), '#': ('couro_esc', 0)}

VANGUARDA_CABECA = grade(L1, """
  |01234567890123456789012345678901234567890123
 2|.....................................F
 3|....................................FF
 4|.......................oo..........FFf
 5|.....................HHHHHH.......FFf
 6|...................HH^^HHHHHh....FFf
 7|..................H^^HHHHHHHHh..FFf
 8|.................H^HHHHHHHHHHHhFFf
 9|.................H^HHHHHHHHHHHhFf
10|.................HHHHHHHHHHHHHHhf
11|................RRRRRRRRRRRRRRRRR
12|.............BBBBBBBBBBBBBBBBBBBBBBB
13|............bb..........MMMMMMMMM..bb
14|.......................MMMMMMMMMM
15|.......................MMMMMMMMMM
16|.......................MMMMMMMMM
17|.......................MMMMMMMMM
18|.......................MMMMMMMM
19|.......................MMMMMMMM
20|......................MMMMMMMM
21|.......................mmmmmm
""")
VANGUARDA_TRONCO = grade(L1, """
  |01234567890123456789012345678901234567890123
21|........................SSSSS
22|...................VVVVSS^SSSs
23|..................VoVVS^SSSSSSs
24|.................VVVVoSSSSSSSSs
25|.................VoVVYYOOOOOOOO
26|.................VVVYYVGGGGGggg
27|.................VoYYVoGGGGGggg
28|..............XXXXGGGggGGGGggg
29|..............X^XXGGGggGGGGggg
30|..............XXXXGGGggGGGGggg
31|.................YYoVVVgggggggg
32|..................LLRLLLLLLLLL
33|..................LLLLLLLLLLLL
34|...............MMMMMMMMMM.MMMMM
35|..............MMMMMMMMMMM.MMMMM
36|..............MMMMMMMMMMM.MMMMM
37|...............MMMMMMMMMM..MMMM
38|................m.m.m.m.m...m.m
""")
VANGUARDA_PERNAS = grade(L1, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|................KKKKTT..tttttt
39|...............K^KKKT....tttttt
40|...............KKKKT......tttttt
41|................TTTT......ttttt
42|...............TTTTTT.....tttttt
43|...............TTTTTT......tttttt
""")
VANGUARDA_BOTAS = grade(L1, """
  |01234567890123456789012345678901234567890123
38|.................ZZZZZZ..zzzzzz
39|................SSSSSZ....zzzzzz
40|................S^SSZ......zzzzz
41|................SSSSZ......zzzzz
42|...............ZOOOOZZ....zOOOzzz
43|...............ZZZZZZ......zzzzzz
44|..............ZZZZZZZ.....zzzzzzz
45|.............SSZZZZZZ....sszzzzzz
46|............S^SZZZZZZ...ssszzzzzz
47|............#########...#########
""")
VANGUARDA_LUVA = grade(L1, """
  |01234567890123456789012345678901234567890123
28|...........S^SX
29|...........SSSX
30|...........sSSX
31|...........SSsX
""")
VANGUARDA_CAPA = grade(L1, """
  |01234567890123456789012345678901234567890123
21|..........................CCCC
22|...........................CCCCC
23|............................CCCCCc
24|.............................CCCCCc
25|..............................CCCCcc
26|..............................CCCCCcc
27|..............................CCCCCCc
28|..............................CCCCCCcc
29|..............................CCCCCCCc
30|..............................CCCCCCCcc
31|...............................CCCCCCCc
32|...............................CCCCCCCcc
33|...............................CCCCCCCCc
34|...............................CCCCCCCCc
35|...............................CCCCCCCCCc
36|...............................DDDDDDDDDD
37|...............................DD.DD.DD.D
""")
VANGUARDA = Conjunto('vanguarda', 'Vanguarda', 'placas', 1, VANGUARDA_CABECA, VANGUARDA_TRONCO, VANGUARDA_PERNAS,
                     sapatos('p1_couro', 'p1_couro2'), VANGUARDA_LUVA, VANGUARDA_BOTAS, VANGUARDA_CAPA, esconde_ate=13,
                     nomes={'cabeca': 'Chapéu de guerra com cota', 'peito': 'Brigantina da vanguarda',
                            'botas': 'Botas com grevas', 'capa': 'Meia-capa da vanguarda'})

# =================================================================================================
# II · Cavaleiro (aço): o conjunto que já existia
# =================================================================================================
CAVALEIRO = Conjunto('cavaleiro', 'Cavaleiro', 'placas', 2, cj.CABECAS['guardiao'].camada, cj.GUARDIAO.tronco,
                     cj.GUARDIAO.pernas, cj.GUARDIAO.pes, cj.GUARDIAO.luva, cj.PES['guardiao'], cj.CAPAS['guardiao'],
                     nomes={'cabeca': 'Elmo com penacho', 'peito': 'Armadura do cavaleiro', 'botas': 'Escarpes de aço',
                            'capa': 'Capa vermelha'})

# =================================================================================================
# III · Guarda Lunar (prata-lunar)
# =================================================================================================
mat('p3_elmo', 'prata', 3); mat('p3_elmo2', 'prata', 2); mat('p3_viseira', 'prata', 3); mat('p3_viseira2', 'prata', 1, contato=set())
mat('p3_lua', 'luar', 2); mat('p3_placa', 'prata', 3); mat('p3_ombro', 'prata', 3); mat('p3_lam', 'prata', 2)
mat('p3_tras', 'prata', 2); mat('p3_pano', 'noite', 3, 'pregas'); mat('p3_pano2', 'noite', 2, 'pregas')
mat('p3_capa', 'noite', 3, 'pregas'); mat('p3_forro', 'noite', 1); mat('p3_borda', 'prata', 3)
mat('p3_cinto', 'couro_esc', 2, 'tranca'); mat('p3_friso', 'luar', 2)
L3 = {'H': 'p3_elmo', 'h': 'p3_elmo2', 'V': 'p3_viseira', 'v': 'p3_viseira2', 'U': 'p3_lua', 'A': 'p3_placa',
      'a': 'p3_ombro', 'b': 'p3_lam', 'c': 'p3_tras', 'N': 'p3_pano', 'n': 'p3_pano2', 'K': 'p3_capa',
      'k': 'p3_forro', 'F': 'p3_borda', 'L': 'p3_cinto', 'Q': 'p3_friso',
      'e': ('noite', 0), 'E': ('cristal', 3), '^': ('prata', 4), '#': ('prata', 0), 'u': ('luar', 3),
      'o': ('luar', 1), '*': ('luar', 3), 'G': ('cristal', 3), 'g': ('cristal', 4)}

LUNAR_CABECA = grade(L3, """
  |01234567890123456789012345678901234567890123
 0|...................uU..........Uu
 1|...................UU..........UU
 2|....................UU........UU
 3|....................UUU......UUU
 4|.....................UUUU..UUUU
 5|......................UUUUUUUU
 6|...................HHH^HHHHHHHh
 7|.................HH^^HHHHHHHHHHh
 8|................H^^HHHHHHHHHHHHHh
 9|................H^HHHHHHHHHHHHHHHh
10|...............H^HHHHHHHHHHHHHHHHh
11|...............HHHHQQQQQQQQQQQQQQh
12|...............VVVVVVVVVHHHHHHHHHHh
13|...............V^^VVVVVVvHHHHHHHHHHh
14|...............VVVVVVVVVvHHHHHHHHHHHh
15|...............eeeEeeeVVvHHHHHHHHHHHh
16|...............VVVVVVVVvHHHHHHhhhhhhh
17|................vvvvvvvvHHHhhhhh.hhh
18|.......................HHhh
19|.......................Hhh
""")
LUNAR_TRONCO = grade(L3, """
  |01234567890123456789012345678901234567890123
21|........................aaaaa
22|...................QQQAaa^aaaaa
23|..................AQQQAa^aaaaaaQ
24|.................AA^AuAbbbbbbbbb
25|.................A^AAoAa^aaaaaaQ
26|.................^AAAoAbbbbbbbbb
27|.................AAAAAuAa^aaaaaQ
28|..............QQbb^^^^bbbbbbbbAA
29|..............QQbbbbbbbaaaaAAA
30|..............QQbbbbbbba^aaAAA
31|.................AAAAAAAAAAAAA
32|..................LuLLLLLLLLLL
33|..................LLLLLLLLLLLL
34|...............aaaNNNNNNNbbbbbb
35|..............aaaaNNNNNNNNbbbbbb
36|..............bbbbNNNNNNNNnnnnn
37|.................NNNNNNNN..nnnn
38|.................NNNNNNNN...nnn
39|.................NNNNNNN....nn
40|.................NNNNNNN
41|.................QQQQQQ
""")
LUNAR_PERNAS = grade(L3, """
  |01234567890123456789012345678901234567890123
36|...............AAAAAAAAAcccccc
37|...............A^AAAAAA.cccccc
38|...............AAAAAAA..cccccc
39|...............AAAAAAA...cccccc
40|..............uaAaaaa.....cauccc
41|...............aaaaaa......ccccc
42|...............bbbbbbb....ccccccc
43|...............bbbbbb......cccccc
""")
LUNAR_BOTAS = grade(L3, """
  |01234567890123456789012345678901234567890123
41|...............QQQQQQ......QQQQQ
42|...............b^bbbb.....ccccccc
43|...............bbbbbb......cccccc
44|..............bbbbbbb.....ccccccc
45|...........aaaaa*aaaa....aaaa*aaaa
46|..........aa^aaaaaaaa...aaaaaaaaaa
47|............#########...#########
""")
LUNAR_LUVA = grade(L3, """
  |01234567890123456789012345678901234567890123
27|..............Qa
28|...........b^^aa
29|...........aaaba
30|...........#aaba
31|...........aabaa
32|..............Qa
""")
LUNAR_CAPA = grade(L3, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKKK
23|............................KKKKKKK
24|.............................KKKKKKK
25|.............................KKKKKKKK
26|..............................KKKKKKkk
27|..............................KKKKKKKkk
28|..............................KKKKKKKKkk
29|..............................KKKKKKKKKkk
30|...............................KKKKKKKKKk
31|...............................KKKKKKuKKk
32|...............................KKKKKuKKKk
33|...............................KKKKKuKKKKk
34|...............................KKKKKKuKKKk
35|...............................KKKKKKKKKKk
36|..............................KKKKKKKKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KKKKKKKKKKKk
39|..............................KKKKKKKKKKKk
40|.............................KKKKKKKKKKKKk
41|.............................FKKKKKKKKKKKF
42|.............................FFKKKKKKKKKFF
43|..............................FFFKKKKKFFF
44|................................FFFFFFF
""")
LUNAR = Conjunto('lunar', 'Guarda Lunar', 'placas', 3, LUNAR_CABECA, LUNAR_TRONCO, LUNAR_PERNAS,
                 sapatos('p3_lam', 'p3_tras', ('prata', 0)), LUNAR_LUVA, LUNAR_BOTAS, LUNAR_CAPA,
                 nomes={'cabeca': 'Celada da lua', 'peito': 'Couraça lunar', 'botas': 'Escarpes de prata',
                        'capa': 'Capa da noite'})

# =================================================================================================
# IV · Paladino Solar (ouro solar)
# =================================================================================================
mat('p4_elmo', 'ouro', 3); mat('p4_elmo2', 'ouro', 2); mat('p4_raio', 'ouro', 3, contato=set())
mat('p4_placa', 'ouro', 3); mat('p4_ombro', 'ouro', 3); mat('p4_lam', 'ouro', 2); mat('p4_tras', 'ouro', 2)
mat('p4_tabardo', 'alvo', 3, 'pregas'); mat('p4_tabardo2', 'alvo', 2, 'pregas')
mat('p4_capa', 'alvo', 3, 'pregas'); mat('p4_forro', 'vermelho', 1); mat('p4_borda', 'ouro', 3)
mat('p4_cinto', 'vermelho', 1, 'tranca'); mat('p4_friso', 'alvo', 3)
L4 = {'H': 'p4_elmo', 'h': 'p4_elmo2', 'R': 'p4_raio', 'A': 'p4_placa', 'a': 'p4_ombro', 'b': 'p4_lam',
      'c': 'p4_tras', 'W': 'p4_tabardo', 'w': 'p4_tabardo2', 'K': 'p4_capa', 'k': 'p4_forro', 'F': 'p4_borda',
      'L': 'p4_cinto', 'Q': 'p4_friso',
      'e': ('carvao', 0), '^': ('ouro', 4), '#': ('ouro', 0), '*': ('ouro', 4), 'S': ('vermelho', 2),
      's': ('vermelho', 3), 'y': ('brasa', 2), 'G': ('gema', 2), 'g': ('gema', 4)}

SOLAR_CABECA = grade(L4, """
  |01234567890123456789012345678901234567890123
 0|.........................*
 1|...................*.....R.....*
 2|....................R....R....R
 3|.................*...R...R...R...*
 4|..................RR..R..R..R..RR
 5|....................RRRRRRRRRRR
 6|..................HHHHHHHHHHHHHh
 7|.................H^HHHHHHHHHHHHHh
 8|................H^HHHHHHHHHHHHHHh
 9|................H^HHHHHHHHHHHHHHh
10|................H^HHHHHHHHHHHHHHh
11|................QQQQQQQQQQQQQQQQQ
12|................H^HHHHHHHHHHHHHHh
13|...............HeeeeeeHHHHHHHHHHh
14|...............H^HHHHHHHHHHHHHHHh
15|...............H^HeHeHHHHHHHHHHHh
16|...............H^HHHHHHHHHHHHHHHh
17|................H^eHeHHHHHHHHHHHh
18|................HHHHHHHHHHHHHHHh
19|.................HHHHHHHHHHHHHh
20|..................QQQQQQQQQQQQ
""")
SOLAR_TRONCO = grade(L4, """
  |01234567890123456789012345678901234567890123
19|..........................R
20|......................R...a...R
21|.......................aaaaaaa
22|...................QQQaaa^aaaaa
23|..................AQQaa^aaaaaaaa
24|.................AA^aaaaSSSaaaaaa
25|.................A^RaaaaSsSaaaaaaR
26|.................^AAaaaaSSSaaaaaa
27|.................AAAAaaaaaaaaaaa
28|..............QQb^^^^baaaaaaaaa
29|..............QQbbbbbbba^aaAAAR
30|..............QQbbbbbbbaaaaAAA
31|.................AQQQQQQQQQQQQ
32|..................L*LLLLLLLLLL
33|..................LLLLLLLLLLLL
34|...............bbbWWWWWWWbbbbbb
35|..............bbbbWWWWWWWQQQQQQ
36|..............QQQQWWWSWWWW
37|..................WWSsSWW
38|..................WSs*sSW
39|..................WWSsSWW
40|..................WWWSWWW
41|..................WWWWWWW
42|..................WWWWWW
43|..................QQQQQ
""")
SOLAR_PERNAS = grade(L4, """
  |01234567890123456789012345678901234567890123
36|...............AAAAAAAAAcccccc
37|...............A^AAAAAA.cccccc
38|...............AAAAAAA..cccccc
39|...............AAAAAAA...cccccc
40|...............a*aaaa.....ca*cc
41|...............aaaaaa......ccccc
42|...............bbbbbbb....ccccccc
43|...............bbbbbb......cccccc
""")
SOLAR_BOTAS = grade(L4, """
  |01234567890123456789012345678901234567890123
40|.....................R.......R
41|...............QQQQQQR.....QQQQQR
42|...............b^bbbbR....cccccccR
43|...............bbbbbb......cccccc
44|..............bbbbbbb.....ccccccc
45|.............aa*aaaaa....aa*aaaaa
46|............a^aaaaaaa...aaaaaaaaa
47|............#########...#########
""")
SOLAR_LUVA = grade(L4, """
  |01234567890123456789012345678901234567890123
28|...........b^^bQ
29|...........aaabQ
30|...........#aabQ
31|...........aabbQ
""")
SOLAR_CAPA = grade(L4, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKKK
23|............................KKKKKKK
24|.............................KKKKKKK
25|.............................KKKKKKKK
26|..............................KKKKKKkk
27|..............................KKKKKKKkk
28|..............................KKKKKKKKkk
29|..............................KKKKKKKKKkk
30|...............................KKKKKKKKKk
31|...............................KKKKKKKKKk
32|...............................KKKKKSKKKk
33|...............................KKKKSsSKKKk
34|...............................KKKSs*sSKKk
35|...............................KKKKSsSKKKk
36|..............................KKKKKKSKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KKKKKKKKKKKk
39|..............................KKKKKKKKKKKk
40|.............................KKKKKKKKKKKKk
41|.............................KKKKKKKKKKKKk
42|.............................KKKKKKKKKKKKk
43|............................KKKKKKKKKKKKKk
44|............................KKKKKKKKKKKKKk
45|...........................KKKKKKKKKKKKKKk
46|...........................FFFFFFFFFFFFFFF
""")
SOLAR = Conjunto('solar', 'Paladino Solar', 'placas', 4, SOLAR_CABECA, SOLAR_TRONCO, SOLAR_PERNAS,
                 sapatos('p4_lam', 'p4_tras', ('ouro', 0)), SOLAR_LUVA, SOLAR_BOTAS, SOLAR_CAPA,
                 nomes={'cabeca': 'Elmo da coroa solar', 'peito': 'Couraça do sol', 'botas': 'Escarpes de ouro',
                        'capa': 'Manto do alvorecer'})

# =================================================================================================
# V · Dragonário (escama de dragão)
# =================================================================================================
mat('p5_cranio', 'osso', 2); mat('p5_cranio2', 'osso', 1); mat('p5_chifre', 'osso', 2, contato=set())
mat('p5_escama', 'dragao', 3, 'escamas'); mat('p5_escama2', 'dragao', 2, 'escamas')
mat('p5_placa', 'dragao', 3); mat('p5_ombro', 'dragao', 3, 'escamas'); mat('p5_lam', 'dragao', 2)
mat('p5_tras', 'dragao', 2, 'escamas'); mat('p5_espinho', 'osso', 2, contato=set())
mat('p5_asa', 'dragao', 2); mat('p5_asa2', 'dragao', 1); mat('p5_dedo', 'osso', 1, contato=set())
mat('p5_cinto', 'carvao', 2, 'tranca'); mat('p5_garra', 'osso', 2, contato=set())
L5 = {'X': 'p5_cranio', 'x': 'p5_cranio2', 'C': 'p5_chifre', 'D': 'p5_escama', 'd': 'p5_escama2',
      'A': 'p5_placa', 'a': 'p5_ombro', 'b': 'p5_lam', 'c': 'p5_tras', 'J': 'p5_espinho', 'K': 'p5_asa',
      'k': 'p5_asa2', 'I': 'p5_dedo', 'L': 'p5_cinto', 'T': 'p5_garra',
      'Y': ('brasa', 2), 'y': ('brasa', 3), '^': ('dragao', 4), '#': ('dragao', 0), 'w': ('osso', 3),
      'e': ('carvao', 0), '*': ('brasa', 3), 'o': ('ouro', 2)}

DRAGAO_CABECA = grade(L5, """
  |01234567890123456789012345678901234567890123
 0|.......................................C
 1|.....................................CCw
 2|...................................CCCw
 3|.................................CCCw
 4|..........................XXXX.CCCw
 5|.....................XXXXXXXXXCCCw.....C
 6|..................XXXXXXXXXXXXXXX...CCw
 7|................XXwwXXXXXXXXXXXXXXCCCw
 8|.............XXXwXXXXXXeeeXXXXXXXXCw
 9|...........XXwXXXXXXXXeYYeXXXXXXXXXJ
10|..........XwXXXXXXXXXXXeeXXXXXXXXXXXJ
11|.........XwXeXXXXXXXXXXXXXXXXXXXXXXJJ
12|.........XXXXXXXXXXXXXXXXXXXXXXXXXXXJ
13|.........xxxxxxxxxxxxxDDDDDDDDDDDDdJ
14|..........w.w.w.w.....DDDDDDDDDDDdJ
15|..........w...w........DDDDDDDDDDd
16|.......................DDDDDDDDDd
17|.......................DDDDDDDDd
18|.......................DDDDDDDd
19|......................DDDDDDd
""")
DRAGAO_TRONCO = grade(L5, """
  |01234567890123456789012345678901234567890123
18|..........................J...J
19|..........................JJ..JJ...J
20|.........................aJJ.aJJ..JJ
21|.....................JJ.aaaaaaaaaJJ
22|...................DDDDaaaaaaaaaaaa
23|..................DDDDaa^aaaaaaaaaa
24|.................DD^DDaaaaaaaaaaaa
25|.................D^DYDbbbbbbbbbbb
26|.................^DDDDDaaaaaaaaa
27|.................DDDDDDbbbbbbbb
28|..............JJb^^^^^baaaaDDD
29|..............JJbbbbbbba^aaDDD
30|..............JJbbbbbbbaaaaDDD
31|.................DLLLLLLLLLLLL
32|..................LoLLLLLLLLLL
33|..................LLLLLLLLLLLL
34|...............aaaDDDDDDDbbbbbb
35|..............aaaaDDDDDDDDbbbbbb
36|..............bbbbDDDDDDDDccccc
37|..................DDDDDDD..cccc
38|..................DDDDDDD...ccc
39|..................DD.DD.D
40|..................D..D..D
""")
DRAGAO_PERNAS = grade(L5, """
  |01234567890123456789012345678901234567890123
36|...............AAAAAAAAAcccccc
37|...............A^AAAAAA.cccccc
38|..............JAAAAAAA..cccccc
39|...............AAAAAAA...cccccc
40|...............aaaaaa.....ccccc
41|...............aaaaaa......ccccc
42|...............bbbbbbb....ccccccc
43|...............bbbbbb......cccccc
""")
DRAGAO_BOTAS = grade(L5, """
  |01234567890123456789012345678901234567890123
40|..............J..........J
41|..............JaaaaaJ.....JcccccJ
42|...............a^aaaa.....ccccccc
43|...............aaaaaa......cccccc
44|..............aaaaaaa.....ccccccc
45|............TTbbbbbbb...TTbbbbbbb
46|...........TTbbbbbbbb..TTbbbbbbbb
47|...........T#########.T#########
""")
DRAGAO_LUVA = grade(L5, """
  |01234567890123456789012345678901234567890123
27|..............J
28|.........TTb^^b
29|........TTaaaab
30|.........T#aaab
31|.........TTaabb
""")
DRAGAO_CAPA = grade(L5, """
  |01234567890123456789012345678901234567890123
20|...........................IIII
21|..........................IKKKKII
22|...........................KKKKKKIII
23|............................KKKKKKKKIIw
24|............................KKKKIKKKKKKw
25|.............................KKKIKKKKKKK
26|.............................KKKIKKKKKKk
27|..............................KKIKKKKKKk
28|..............................KKKIKKKKKk
29|..............................KKKIKKKKkk.
30|...............................KKKIKKKKk
31|...............................KKKKIKKKk
32|...............................KKKKIKKkk
33|...............................KKKKKIKk
34|...............................KKKKKIKk
35|...............................KKKKKIKk
36|..............................KKKKKKIk
37|..............................KKKKK.Ik
38|..............................KKKK..Ik
39|.............................KKKKK...I
40|.............................KK.KK
41|.............................K...K
""")
DRAGAO = Conjunto('dragonario', 'Dragonário', 'placas', 5, DRAGAO_CABECA, DRAGAO_TRONCO, DRAGAO_PERNAS,
                  sapatos('p5_lam', 'p5_tras', ('dragao', 0)), DRAGAO_LUVA, DRAGAO_BOTAS, DRAGAO_CAPA,
                  nomes={'cabeca': 'Crânio de dragão', 'peito': 'Couraça de escamas', 'botas': 'Garras de dragão',
                         'capa': 'Asas rasgadas'})

# =================================================================================================
# Cavaleiro do Bosque (bronze, folhas e galhadas)
# =================================================================================================
mat('p6_elmo', 'bronze', 2); mat('p6_elmo2', 'bronze', 1); mat('p6_chifre', 'osso', 2); mat('p6_chifre2', 'osso', 1)
mat('p6_folha', 'folha', 3, contato=set()); mat('p6_folha2', 'folha', 2, contato=set())
mat('p6_placa', 'bronze', 2, 'escamas'); mat('p6_ombro', 'bronze', 3); mat('p6_ombro2', 'bronze', 1, contato=set())
mat('p6_pano', 'musgo', 3, 'pregas'); mat('p6_pano2', 'musgo', 2, 'pregas'); mat('p6_manga', 'musgo', 2)
mat('p6_manga2', 'musgo', 1); mat('p6_cinto', 'couro', 1, 'tranca'); mat('p6_calca', 'musgo', 1); mat('p6_calca2', 'musgo', 0)
mat('p6_bota', 'bronze', 2); mat('p6_bota2', 'bronze', 1); mat('p6_raiz', 'madeira', 1, contato=set())
mat('p6_capa', 'folha', 2, 'escamas'); mat('p6_ombro3', 'bronze', 3); mat('p6_capa2', 'folha', 1, 'escamas'); mat('p6_braco', 'bronze', 2)
L6 = {'H': 'p6_elmo', 'h': 'p6_elmo2', 'A': 'p6_chifre', 'a': 'p6_chifre2', 'L': 'p6_folha', 'l': 'p6_folha2',
      'P': 'p6_placa', 'O': 'p6_ombro', 'o': 'p6_ombro2', 'N': 'p6_pano', 'n': 'p6_pano2', 'G': 'p6_manga',
      'g': 'p6_manga2', 'C': 'p6_cinto', 'T': 'p6_calca', 't': 'p6_calca2', 'B': 'p6_bota', 'b': 'p6_bota2',
      'W': 'p6_raiz', 'Q': 'p6_ombro3', 'K': 'p6_capa', 'k': 'p6_capa2', 'X': 'p6_braco',
      'v': ('folha', 4), 'E': ('folha', 4), 'R': ('bronze', 4), '^': ('bronze', 4), '#': ('madeira', 0)}

BOSQUE_CABECA = grade(L6, """
  |01234567890123456789012345678901234567890123
 0|...............A....A.........a....a
 1|...............AA...A.........a...aa
 2|................AA.A...........a.aa
 3|.................AAA...........aaa
 4|...................AA.........aa
 5|....................AHHHHHHHHaa
 6|...................HHH^^HHHHHh
 7|..................H^^HHHHHHHHHh
 8|.................H^HHHHHHHHHHHHh
 9|...............l.H^HHHHHHHHHHHHh
10|..............lLlHHHHHHHHHHHHHHHh
11|..............LlLLlLLlLLHHHHHHHHh
12|...............RRRRRRRRRHHHHHHHHh
13|...............hh.......RHHHHHHHh
14|.......................RHHHRHHHHh
15|.......................RHHHHHHHHh
16|.......................RHHHRHHHh
17|........................RHHHHHh
18|........................hhhhh
""")
BOSQUE_TRONCO = grade(L6, """
  |01234567890123456789012345678901234567890123
21|........................OOOOO
22|...................PPPPOOO^OOOOO
23|..................PPPPPO^OOOOvOOOo
24|.................PPPPPPQQQQQQQQQQQo
25|.................PPEPPPQ^QQQQQvQQQQo
26|.................PPPPPPOOOOOOOOOOOOo
27|.................PPPPPPGO^OOOOOvOOo
28|..............XXXXGGGGGGQQQQQQQQo
29|..............X^XXGGGGGGGGGoooooo
30|..............XXXXGGGGGGGGGGGGG
31|.................PPPPPPgggggggg
32|..................CCRCCCCCCCCC
33|..................CCCCCCCCCCCC
34|................NNNNNNNNNNNNNN
35|...............NNNNNNNNNNNNNNN
36|...............NNNNNNNNNNNNNNNN
37|................NNNNNNNnnnnnnnn
38|................NNNNNNN..nnnnnn
39|................N.NN.NN...n.nn
""")
BOSQUE_PERNAS = grade(L6, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|................OOOOTT..tttttt
39|...............OvOOOT....tttttt
40|...............OOOOT......tttttt
41|................TTTT......ttttt
42|...............TTTTTT.....tttttt
43|...............TTTTTT......tttttt
""")
BOSQUE_BOTAS = grade(L6, """
  |01234567890123456789012345678901234567890123
38|.................BBBBBB..bbbbbb
39|................BB^BBB....bbbbbb
40|................BBBBW......bbbbW
41|................BBBWB......bbbWb
42|...............BBBWBBB....bbbWbbb
43|...............BBWBBB......bWbbbb
44|..............BBWBBBB.....bbWbbbb
45|.............BBBBBBBB....bbbbbbbb
46|............BB^BBBBBB...bbbbbbbbb
47|............#########...#########
""")
BOSQUE_LUVA = grade(L6, """
  |01234567890123456789012345678901234567890123
28|...........XvXX
29|...........XXXX
30|...........bXXX
31|...........XXbX
""")
BOSQUE_CAPA = grade(L6, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKKK
23|............................KKKKKKk
24|.............................KKKKKKk
25|.............................KKKKKKKk
26|..............................KKKKKKkk
27|..............................KKKKKKKk
28|..............................KKKKKKKkk
29|..............................KKKKKKKKk
30|...............................KKKKKKKkk
31|...............................KKKKKKKKk
32|...............................KKKKKKKKkk
33|...............................KKKKKKKKKk
34|...............................KKKKKKKKKk
35|..............................KKKKKKKKKKKk
36|..............................KKKKKKKKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KK.KKK.KKK.k
39|..............................K...K...K
""")
BOSQUE = Conjunto('bosque', 'Cavaleiro do Bosque', 'placas', 6, BOSQUE_CABECA, BOSQUE_TRONCO, BOSQUE_PERNAS,
                  sapatos('p6_bota', 'p6_bota2', ('madeira', 0)), BOSQUE_LUVA, BOSQUE_BOTAS, BOSQUE_CAPA, esconde_ate=13,
                  nomes={'cabeca': 'Elmo da galhada', 'peito': 'Couraça de folhas de bronze',
                         'botas': 'Grevas de raiz', 'capa': 'Manto de folhas'})

# =================================================================================================
# Guardião de Obsidiana (vidro negro e lava)
# =================================================================================================
mat('p7_obs', 'obsidiana', 2); mat('p7_obs2', 'obsidiana', 1); mat('p7_obs3', 'obsidiana', 3)
mat('p7_chifre', 'osso', 2); mat('p7_chifre2', 'osso', 1)
mat('p7_malha', 'carvao', 2, 'aneis'); mat('p7_capa', 'carvao', 2, 'pregas'); mat('p7_capa2', 'carvao', 1, 'pregas')
mat('p7_calca', 'carvao', 2); mat('p7_calca2', 'carvao', 1); mat('p7_cinto', 'couro_esc', 1, 'tranca')
L7 = {'H': 'p7_obs', 'h': 'p7_obs2', 'S': 'p7_obs3', 's': 'p7_obs2', 'P': 'p7_obs', 'N': 'p7_chifre', 'n': 'p7_chifre2',
      'M': 'p7_malha', 'K': 'p7_capa', 'k': 'p7_capa2', 'T': 'p7_calca', 't': 'p7_calca2', 'C': 'p7_cinto',
      'w': ('brasa', 1), 'W': ('brasa', 2), 'Y': ('brasa', 3), '^': ('obsidiana', 4), '#': ('obsidiana', 0),
      'R': ('brasa', 2)}

OBSIDIANA_CABECA = grade(L7, """
  |01234567890123456789012345678901234567890123
 2|...........N....................n
 3|...........NN..................nn
 4|............NN................nn
 5|.............NNN..HHHHHHHH..nnn
 6|..............NNNHHH^HHHHHHnnn
 7|................NH^^HHHHHHHHHn
 8|................H^HHHHHHHHHHHHh
 9|................H^HHHHHHHHHHHHh
10|...............H^HHHHHHHHHHHHHh
11|...............HHHHHHHHHHHHHHHh
12|...............S^SSSSSSHHHHHHHh
13|...............HHHHHHHHHHHHHHHh
14|...............HHHHHHHHHHHHHHHh
15|...............wwWYWwwwHHHHHHHh
16|...............HHHHHHHHHHHHHHHh
17|...............HHHwHHHHHHHHHHh
18|................HHwHHHHHHHHHh
19|................HHHHHHHHHHHh
20|.................hhhhhhhhh
""")
OBSIDIANA_TRONCO = grade(L7, """
  |01234567890123456789012345678901234567890123
19|...........................S
20|.......................S...SS..S
21|.......................SSSSSSSSSS
22|...................PPPPSS^SSSSSSS
23|..................PPPPS^SSSSwSSSSs
24|.................PP^PPSSSSSSwSSSSs
25|.................P^PwPSsSSSSSwSSSs
26|.................PPWYwPsssssssssss
27|.................PPwWPPhHHHHHHhhh
28|..............SSSSPPPwPHHHHHHhhh
29|..............S^SSPPPPwHHHHHHhhh
30|..............SSSSPPPPPHHHHHHhhh
31|.................PPPPPPPhhhhhhhh
32|..................CCRCCCCCCCCC
33|..................CCCCCCCCCCCC
34|...............SSSSSSS.SSSSSS
35|..............SSwSSSSS.SSSSSss
36|..............sssssss..ssssss
37|...............SSSSSS..SSSSSS
38|...............sssss....ssss
""")
OBSIDIANA_PERNAS = grade(L7, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|................SSSSTT..tttttt
39|...............S^wSST....tttttt
40|...............SSSST......tttttt
41|................TTTT......ttttt
42|...............TTTTTT.....tttttt
43|...............TTTTTT......tttttt
""")
OBSIDIANA_BOTAS = grade(L7, """
  |01234567890123456789012345678901234567890123
38|.................HHHHHH..hhhhhh
39|................H^HHHH....hhhhhh
40|................HHwHH......hhwhh
41|................HHHwH......hhhwh
42|...............SSSSSSS....sssssss
43|...............HHHHHH......hhhhhh
44|..............HHHHwHH.....hhhhwhh
45|.............HHHHHHHH....hhhhhhhh
46|............SS^SSSSSS...sssssssss
47|............#########...#########
""")
OBSIDIANA_LUVA = grade(L7, """
  |01234567890123456789012345678901234567890123
28|...........S^SS
29|...........wHHS
30|...........hHHS
31|...........HHhS
""")
OBSIDIANA_CAPA = grade(L7, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKKK
23|............................KKKKKKk
24|.............................KKKKKKk
25|.............................KKKKKKKk
26|..............................KKKKKKkk
27|..............................KKKKKKKk
28|..............................KKKKKKKkk
29|..............................KKKKKKKKk
30|...............................KKKKKKKkk
31|...............................KKKKKKKKk
32|...............................KKKKKKKKkk
33|...............................KKKKKKKKKk
34|...............................KKKKKKKKKk
35|...............................KKKKKKKKKKk
36|..............................KKKKKKKKKKKk
37|..............................wKKKwKKKwKKk
38|..............................ww.wWw.Kww.w
39|...............................w...w...w
""")
OBSIDIANA = Conjunto('obsidiana', 'Guardião de Obsidiana', 'placas', 7, OBSIDIANA_CABECA, OBSIDIANA_TRONCO,
                     OBSIDIANA_PERNAS, sapatos('p7_obs', 'p7_obs2', ('obsidiana', 0)), OBSIDIANA_LUVA, OBSIDIANA_BOTAS,
                     OBSIDIANA_CAPA,
                     nomes={'cabeca': 'Elmo de chifres de obsidiana', 'peito': 'Couraça de obsidiana',
                            'botas': 'Escarpes de obsidiana', 'capa': 'Capa de cinzas'})

PLACAS = [VANGUARDA, CAVALEIRO, LUNAR, SOLAR, DRAGAO, BOSQUE, OBSIDIANA]

if __name__ == '__main__':
    from armas import ESPADA
    figs = [completo(c, arma=ESPADA) for c in PLACAS]
    print(folha(figs, caminho_previa('placas.png'), zoom=6))
