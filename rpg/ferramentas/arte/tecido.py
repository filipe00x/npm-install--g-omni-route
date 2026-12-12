"""Linha de tecido: 5 conjuntos, cada um com um desenho próprio.

I   Aprendiz           linho          gorro mole com borla, túnica de aniagem remendada, cinto de corda e capuz caído
II  Viajante Arcano    lã fina        chapéu de aba larga com pena, casaco anil com mantelete, cachecol e botas altas
III Sábio              seda           chapéu pontudo com faixa de ouro, manto roxo e gola branca
IV  Oráculo Celeste    seda celeste   véu azul com diadema de estrela, túnica branca, estola dourada e manto celeste
V   Arquimago Estelar  tecido estelar coroa de estrelas, manto do céu noturno com constelações, gola alta e capa estrelada
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pecas import *
import conjuntos as cj

# =================================================================================================
# Alquimista (cartola com óculos, casaco verde-mar, avental e frascos)
# =================================================================================================
mat('t1_cartola', 'carvao', 2); mat('t1_cartola2', 'carvao', 1); mat('t1_tira', 'couro', 2, contato=set())
mat('t1_aba', 'carvao', 3); mat('t1_aba2', 'carvao', 1, contato=set()); mat('t1_vidro', 'cristal', 3, contato=set())
mat('t1_casaco', 'serpe', 3, 'pregas'); mat('t1_casaco2', 'serpe', 2, 'pregas'); mat('t1_dobra', 'serpe', 4)
mat('t1_camisa', 'linho', 3); mat('t1_avental', 'couro', 2); mat('t1_avental2', 'couro', 1)
mat('t1_cinto', 'couro_esc', 2, 'tranca'); mat('t1_bolso', 'couro', 3)
mat('t1_calca', 'carvao', 2); mat('t1_calca2', 'carvao', 1); mat('t1_bota', 'couro', 2); mat('t1_bota2', 'couro', 1)
mat('t1_luva', 'couro_esc', 3); mat('t1_luva2', 'couro_esc', 2)
mat('t1_capa', 'couro', 2, 'pregas'); mat('t1_capa2', 'couro', 1, 'pregas')
LA = {'H': 't1_cartola', 'h': 't1_cartola2', 'R': 't1_tira', 'B': 't1_aba', 'b': 't1_aba2', 'G': 't1_vidro',
      'C': 't1_casaco', 'c': 't1_casaco2', 'V': 't1_dobra', 'S': 't1_camisa', 'A': 't1_avental', 'a': 't1_avental2',
      'L': 't1_cinto', 'P': 't1_bolso', 'T': 't1_calca', 't': 't1_calca2', 'K': 't1_bota', 'k': 't1_bota2',
      'U': 't1_luva', 'u': 't1_luva2', 'Q': 't1_capa', 'q': 't1_capa2', 'F': 'pele',
      'o': ('ouro', 3), 'O': ('ouro', 2), 'g': ('cristal', 4), 'v': ('vermelho', 3), 'e': ('folha', 4),
      'i': ('cristal', 3), 'x': ('creme', 3), 'w': ('folha', 3), '^': ('carvao', 4), '#': ('couro_esc', 0)}

ALQUIMISTA_CABECA = grade(LA, """
  |01234567890123456789012345678901234567890123
 0|.....................HHHHHHHHh
 1|.....................H^HHHHHHh
 2|.....................H^HHHHHHh..x
 3|.....................H^HHHHHHh.GG
 4|.....................H^HHHHHHh.Gw
 5|.....................H^HHHHHHhGww
 6|..................oooRRRRRRRRRww
 7|.................oGGoRRRRRRRRRR
 8|.................oGgoRRRRRRRRRR
 9|..................oooHHHHHHHHh
10|.....................HHHHHHHHh
11|..............BBBBBBBBBBBBBBBBBBBBB
12|...............bbbbbbbbbbbbbbbbbbb
""")
ALQUIMISTA_TRONCO = grade(LA, """
  |01234567890123456789012345678901234567890123
21|...................SS....CCCCC
22|..................SSSSACCCCCCCCc
23|.................AASSAACC^CCCCCc
24|.................AvAAAACCCCCCCCc
25|.................AAAeAACCCCCCCCc
26|.................AiAAAACCCCCCCCc
27|.................AAAAAACCCCCCCcc
28|..............FFFFVVCccCCCCCCCc
29|..............FFFFVVCccCCCCCCCc
30|..............FFFFVVCccCCCCCCcc
31|.................AAAAAACCCCCCCc
32|..................LLoLLLLLLLLL
33|..................LLLLLLPPLLLL
34|.................AAAAAA...CCCCC
35|.................AAAAAA...CCCCCC
36|................AAPPAA....CCCCCC
37|................AAAAAA.....CCCCC
38|................AAAAA......CCCCC
39|................aaaaa.......cccc
""")
ALQUIMISTA_PERNAS = grade(LA, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|................TTTTTT..tttttt
39|...............TTTTTT....tttttt
40|...............TTTTT......tttttt
41|................TTTT......ttttt
42|...............TTTTTT.....tttttt
43|...............TTTTTT......tttttt
""")
ALQUIMISTA_BOTAS = grade(LA, """
  |01234567890123456789012345678901234567890123
38|.................KKKKKK..kkkkkk
39|................KKKKKK....kkkkkk
40|................KoKKK......kkokk
41|................KKKKK......kkkkk
42|...............KKKKKKK....kkkkkkk
43|...............KoKKKK......kkokkk
44|..............KKKKKKK.....kkkkkkk
45|.............KKKKKKKK....kkkkkkkk
46|............KKKKKKKKK...kkkkkkkkk
47|............#########...#########
""")
ALQUIMISTA_LUVA = grade(LA, """
  |01234567890123456789012345678901234567890123
28|...........UUUUU
29|...........UUUUU
30|...........uUUUU
31|...........UUuU
""")
ALQUIMISTA_CAPA = grade(LA, """
  |01234567890123456789012345678901234567890123
21|..........................QQQQ
22|...........................QQQQQ
23|............................QQQQQq
24|.............................QQQQQq
25|.............................QQQQQQq
26|..............................QQQQQQq
27|..............................QQQQQQqq
28|..............................QQQQQQQq
29|..............................QoQQoQQqq
30|..............................QQQQQQQQq
31|..............................QQQQQQQQqq
32|..............................QQQQQQQQQq
33|..............................QQQQQQQQQq
34|..............................QQQQQQQQQQq
35|..............................QQQQQQQQQQq
36|..............................qqqqqqqqqqq
""")
ALQUIMISTA = Conjunto('alquimista', 'Alquimista', 'tecido', 1, ALQUIMISTA_CABECA, ALQUIMISTA_TRONCO,
                      ALQUIMISTA_PERNAS, sapatos('t1_bota', 't1_bota2'), ALQUIMISTA_LUVA, ALQUIMISTA_BOTAS,
                      ALQUIMISTA_CAPA, esconde_ate=12,
                      nomes={'cabeca': 'Cartola com óculos', 'peito': 'Casaco com avental', 'botas': 'Botas de fivela',
                             'capa': 'Capa de couro do alquimista'})

# =================================================================================================
# II · Viajante Arcano (lã fina)
# =================================================================================================
mat('t2_casaco', 'anil', 3, 'pregas'); mat('t2_casaco2', 'anil', 2, 'pregas'); mat('t2_manga', 'anil', 3)
mat('t2_mantelete', 'anil', 2); mat('t2_ouro', 'ouro', 3); mat('t2_chapeu', 'feltro', 3)
mat('t2_aba', 'feltro', 2); mat('t2_aba2', 'feltro', 1, contato=set()); mat('t2_faixa', 'couro', 1)
mat('t2_pena', 'vermelho', 3, contato=set()); mat('t2_cachecol', 'palha', 2); mat('t2_cachecol2', 'palha', 1)
mat('t2_calca', 'feltro', 2); mat('t2_calca2', 'feltro', 1); mat('t2_bota', 'couro', 2); mat('t2_bota2', 'couro', 1)
mat('t2_dobra', 'couro', 3); mat('t2_dobra2', 'couro', 2); mat('t2_cinto', 'couro', 1, 'tranca'); mat('t2_bolsa', 'couro', 3)
mat('t2_luva', 'couro', 3)
LV = {'U': 't2_casaco', 'u': 't2_casaco2', 'm': 't2_manga', 'M': 't2_mantelete', 'O': 't2_ouro', 'H': 't2_chapeu',
      'h': 't2_aba', 'b': 't2_aba2', 'L': 't2_faixa', 'F': 't2_pena', 'C': 't2_cachecol', 'c': 't2_cachecol2',
      'P': 't2_calca', 'p': 't2_calca2', 'K': 't2_bota', 'k': 't2_bota2', 'D': 't2_dobra', 'd': 't2_dobra2', 'Z': 't2_cinto',
      'S': 't2_bolsa', 'W': 't2_luva',
      'f': ('vermelho', 4), 'G': ('cristal', 3), '^': ('feltro', 4), '*': ('ouro', 4), '#': ('couro_esc', 0),
      'o': ('ouro', 1)}

VIAJANTE_CABECA = grade(LV, """
  |01234567890123456789012345678901234567890123
 1|...................................F
 2|..................................FFf
 3|.................................FFf
 4|.....................HHHHHH.....FFf
 5|...................HHHHHHHHHH..FFf
 6|..................HH^HHHHHHHHhFFf
 7|..................H^HHHHHHHHHHFf
 8|.................HH^HHHHHHHHHHHh
 9|.................LLLLLLLLLLLLLLL
10|.................LLLLLLLLLLLLLLL
11|..............hhhhhhhhhhhhhhhhhhhhhhh
12|...........hhhhbbbbbbbbbbbbbbbbbbbbbbbb
""")
VIAJANTE_TRONCO = grade(LV, """
  |01234567890123456789012345678901234567890123
20|.....................CCCC
21|...................CCCCCCMMMM
22|..................CCCCCMMMMMMMMM
23|.................UUCCCMMMMMMMMMMMC
24|.................UUUCMMMMMMMMMMMMCC
25|.................UUUUMMMMMMMMMMMMMCc
26|.................UUUUUOOOOOOOOOOO.Cc
27|.................UUUUUUmmmmmmmuu..cC
28|..............mmmmmmmmmmmmmuuu...c
29|..............mmmmmmmmmmmmuuuu
30|..............mmmmmmmmmmmuuuuu
31|.................UUUUUUUUUuuuuu
32|..................ZZGZZZZZZZZZZ
33|..................UUUZZZZZZZSSS
34|.................UUUU....UUSSSu
35|................UUUUU....UUSGSuu
36|................UUUUU.....UUuuuu
37|................UUUU......UUuuuuu
38|...............UUUU.......UUuuuuu
39|...............OOOO.......OOOOOOO
""")
VIAJANTE_PERNAS = grade(LV, """
  |01234567890123456789012345678901234567890123
34|...................PPPPPp
35|...................PPPPPPPPPPP
36|..................PPPPPPpppppp
37|.................PPPPPPP.pppppp
38|.................PPPPPP..pppppp
39|................PPPPPP....pppppp
40|................PPPPP......ppppp
41|................PPPPP......ppppp
42|...............PPPPPPP....ppppppp
43|...............PPPPPP......pppppp
""")
VIAJANTE_BOTAS = grade(LV, """
  |01234567890123456789012345678901234567890123
36|.................DDDDDDD.ddddddd
37|.................DDDDDDD.ddddddd
38|.................KKKKKK...kkkkkk
39|................KKKKKK....kkkkkk
40|................K^KKK......kkkkk
41|................KKKKK......kkkkk
42|...............KKKKKKK....kkkkkkk
43|...............KKKKKK......kkkkkk
44|..............KKKKKKK.....kkkkkkk
45|.............KKKKKKKK....kkkkkkkk
46|............KKKKKKKKK...kkkkkkkkk
47|............#########...#########
""")
VIAJANTE_LUVA = grade(LV, """
  |01234567890123456789012345678901234567890123
28|...........WWWWW
29|...........WWWWW
30|...........WWWWW
31|...........WWWW
""")
mat('t2_capa', 'feltro', 3, 'pregas'); mat('t2_capa2', 'anil', 2)
VIAJANTE_CAPA = grade({'K': 't2_capa', 'k': 't2_capa2', 'O': ('ouro', 3)}, """
  |01234567890123456789012345678901234567890123
20|.........................KKKK
21|..........................KKKKK
22|...........................KKKKKk
23|............................KKKKKk
24|.............................KKKKKk
25|.............................KKKKKKk
26|..............................KKKKKKk
27|..............................KKKKKKkk
28|..............................KKKKKKKk
29|..............................KKKKKKKkk
30|...............................KKKKKKKk
31|...............................KKKKKKKkk
32|...............................KKKKKKKKk
33|...............................KKKKKKKKkk
34|...............................KKKKKKKKKk
35|...............................KKKKKKKKKkk
36|..............................KKKKKKKKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KKKKKKKKKKKKk
39|..............................KKKKKKKKKKKKk
40|..............................OOOOOOOOOOOOO
""")
VIAJANTE = Conjunto('viajante', 'Viajante Arcano', 'tecido', 2, VIAJANTE_CABECA, VIAJANTE_TRONCO, VIAJANTE_PERNAS,
                    sapatos('t2_bota', 't2_bota2'), VIAJANTE_LUVA, VIAJANTE_BOTAS, VIAJANTE_CAPA, esconde_ate=13,
                    nomes={'cabeca': 'Chapéu de viajante', 'peito': 'Casaco anil', 'botas': 'Botas de viagem',
                           'capa': 'Capa de viagem'})

# =================================================================================================
# III · Sábio (seda): o conjunto que já existia
# =================================================================================================
mat('t3_sapato', 'purpura', 3); mat('t3_sapato2', 'purpura', 2); mat('t3_capa', 'purpura', 2, 'pregas')
mat('t3_capa2', 'purpura', 1, 'pregas')
LSb = {'S': 't3_sapato', 's': 't3_sapato2', 'K': 't3_capa', 'k': 't3_capa2', 'O': ('ouro', 3), 'o': ('ouro', 2),
       'r': ('ouro', 4), '#': ('purpura', 0)}
SABIO_BOTAS = grade(LSb, """
  |01234567890123456789012345678901234567890123
45|..........O..............o
46|..........SSSSSSSSS.....sssssss
47|...........#########....#######
""")
SABIO_CAPA = grade(LSb, """
  |01234567890123456789012345678901234567890123
20|.........................KKKK
21|..........................KKKKK
22|...........................KKKKKk
23|............................KKKKKk
24|.............................KKKKKk
25|.............................KKKKKKk
26|..............................KKKKKKk
27|..............................KKKKKKkk
28|..............................KKKKKKKk
29|..............................KKKKKKKkk
30|...............................KKKKKKKk
31|...............................KKKKKKKkk
32|...............................KKKKKKKKk
33|...............................KKKKKKKKkk
34|...............................KKKKKKKKKk
35|...............................KKKKKKKKKkk
36|..............................KKKKKKKKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KKKKKKKKKKKKk
39|..............................KKrKKrKKrKKKk
40|..............................KKKKKKKKKKKKKk
41|..............................OOOOOOOOOOOOOO
""")
SABIO = Conjunto('sabio', 'Sábio', 'tecido', 3, cj.CABECAS['sabio'].camada, cj.SABIO.tronco, None, cj.SABIO.pes,
                 None, SABIO_BOTAS, SABIO_CAPA, esconde_ate=cj.CABECAS['sabio'].esconde_ate,
                 nomes={'cabeca': 'Chapéu do sábio', 'peito': 'Manto roxo', 'botas': 'Sapatos de bico',
                        'capa': 'Capa das runas'})

# =================================================================================================
# IV · Oráculo Celeste (seda celeste)
# =================================================================================================
mat('t4_veu', 'celeste', 3, 'pregas'); mat('t4_veu2', 'celeste', 2, 'pregas'); mat('t4_seda', 'alvo', 3, 'pregas')
mat('t4_seda2', 'alvo', 2, 'pregas'); mat('t4_sobre', 'celeste', 2); mat('t4_sobre2', 'celeste', 1)
mat('t4_manga', 'celeste', 3); mat('t4_manga2', 'alvo', 2, contato=set()); mat('t4_ouro', 'ouro', 3)
mat('t4_estola', 'luar', 2); mat('t4_sandalia', 'ouro', 2, contato=set()); mat('t4_sapato', 'alvo', 2)
mat('t4_sapato2', 'alvo', 1); mat('t4_capa', 'celeste', 3, 'pregas'); mat('t4_capa2', 'celeste', 1)
LO = {'V': 't4_veu', 'v': 't4_veu2', 'W': 't4_seda', 'w': 't4_seda2', 'C': 't4_sobre', 'c': 't4_sobre2',
      'M': 't4_manga', 'm': 't4_manga2', 'O': 't4_ouro', 'E': 't4_estola', 'S': 't4_sandalia', 'K': 't4_capa',
      'k': 't4_capa2', 'F': 'pele',
      '*': ('ouro', 4), 'o': ('ouro', 1), 'G': ('cristal', 3), 'g': ('cristal', 4), 'e': ('ouro', 2),
      '#': ('ouro', 0), '+': ('alvo', 4)}

ORACULO_CABECA = grade(LO, """
  |01234567890123456789012345678901234567890123
 7|.....................VVVVVV
 8|...................VVVVVVVVVv
 9|.................VVV+VVVVVVVVv
10|................VV+VVVVVVVVVVVv
11|................V+VVVVVVVVVVVVVv
12|...............gOOO*OOOOVVVVVVVVv
13|...............GOOOOOOOOVVVVVVVVVv
14|.......................VVVVVVVVVVv
15|.......................VVVVVVVVVVVv
16|.......................VVVVVVVVVVVv
17|........................VVVVVVVVVVv
18|........................VVVVVVVVVVVv
19|.........................VVVVVVVVVVv
20|.........................VVVVVVVVVVVv
21|..........................VVVVVVVVVVv
22|..........................VVVVVVVVVVVv
23|...........................VVVVVVVVVVv
24|............................vVVVVVVVVv
25|.............................vVVVVVVv
26|..............................vvVVVv
27|................................vvv
""")
ORACULO_TRONCO = grade(LO, """
  |01234567890123456789012345678901234567890123
21|........................CCCC
22|...................EECCCCCCCCCC
23|..................EEeCCCCCCCCCCC
24|.................WEEeCCCCCCCCCCC
25|.................WEEeCCCCCCCCCCC
26|.................WEEWCCCCCCCCCCc
27|.................WEEWMMMMMMMMMMc
28|..............OmmmmmmMMMMMMMMCcc
29|..............OmmmmmmmMMMMMMMCcc
30|..............OmmmmmmmmMMMMMCccc
31|..............OMMMMMWEEWCCCCCccc
32|..............OOOO*OOOOOOOOOOOOO
33|.................WEEWCCCCCCCcccc
34|.................WEEWCCCCCCccccc
35|................WWEEWCCCCCCccccc
36|................WWEEWCCCCCcccccc
37|................WWE*WCCCCCcccccc
38|...............WWWEEWCCCCcccccccc
39|...............WWWEEWCCCCcccccccc
40|...............WWWEEWCCCccccccccc
41|..............WWWWOOWCCCcccccccccc
42|..............WWWWWWWCCCcccccccccc
43|.............WWWWWWWCCCccccccccccc
44|.............WWWWWWWCCCccccccccccc
45|.............O*OO*OO*OO*OO*OO*OO*O
""")
ORACULO_BOTAS = grade(LO, """
  |01234567890123456789012345678901234567890123
44|..............FSFFSFF.....FSFFSFF
45|.............FFSFFSFF....FFSFFSFF
46|............FFFFFFFFF...FFFFFFFFF
47|............SSSSSSSSS...SSSSSSSSS
""")
ORACULO_CAPA = grade(LO, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKKK
23|............................KKKKKKK
24|.............................KKKKKKK
25|.............................KKKKKKKk
26|..............................KKKKKKKk
27|..............................KKKKKKKKk
28|..............................KKKK*KKKk
29|..............................KKKKKKKKKk
30|...............................KKKKKKKKKk
31|...............................KKKKKKK*Kk
32|...............................KKKKKKKKKk
33|...............................KK*KKKKKKKk
34|...............................KKKKKKKKKKk
35|...............................KKKKKK*KKKk
36|..............................KKKKKKKKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KKKK*KKKKKKk
39|..............................KKKKKKKKKKKKk
40|.............................KKKKKKKKK*KKKk
41|.............................KKKKKKKKKKKKKk
42|.............................KKKKKKKKKKKKKKk
43|............................KKKKKKKKKKKKKKKk
44|............................KKKKKKKKKKKKKKKKk
45|...........................KKKKKKKKKKKKKKKKKk
46|...........................OO*OO*OO*OO*OO*OOO
""")
ORACULO = Conjunto('oraculo', 'Oráculo Celeste', 'tecido', 4, ORACULO_CABECA, ORACULO_TRONCO, None,
                   sapatos('t4_sapato', 't4_sapato2', ('alvo', 0)), None, ORACULO_BOTAS, ORACULO_CAPA,
                   nomes={'cabeca': 'Véu do oráculo', 'peito': 'Túnica celeste', 'botas': 'Sandálias de ouro',
                          'capa': 'Manto do céu'})

# =================================================================================================
# V · Arquimago Estelar (tecido estelar)
# =================================================================================================
mat('t5_estelar', 'estelar', 3, 'estrelas'); mat('t5_estelar2', 'estelar', 2, 'estrelas')
mat('t5_manga', 'estelar', 3, 'estrelas'); mat('t5_manga2', 'estelar', 1, contato=set())
mat('t5_prata', 'prata', 3); mat('t5_gola', 'estelar', 2); mat('t5_gola2', 'membrana', 3, contato=set())
mat('t5_coroa', 'prata', 3, contato=set()); mat('t5_capa', 'estelar', 3, 'estrelas'); mat('t5_capa2', 'estelar', 1)
mat('t5_sapato', 'estelar', 3); mat('t5_sapato2', 'estelar', 2)
LE = {'N': 't5_estelar', 'n': 't5_estelar2', 'M': 't5_manga', 'm': 't5_manga2', 'O': 't5_prata', 'C': 't5_gola',
      'c': 't5_gola2', 'R': 't5_coroa', 'K': 't5_capa', 'k': 't5_capa2', 'S': 't5_sapato', 's': 't5_sapato2',
      '*': ('cristal', 4), '+': ('cristal', 2), 'G': ('cristal', 3), 'g': ('cristal', 4), 'o': ('prata', 4),
      '#': ('estelar', 0)}

ARQUIMAGO_CABECA = grade(LE, """
  |01234567890123456789012345678901234567890123
 2|.........................g
 3|........................gGg
 4|....................g....R.....g
 5|...................gGg...R....gGg
 6|....................R....R.....R
 7|....................R..RRRRR..R
 8|..................RRRRRRRRRRRRRRRR
 9|.................RRGRRRRRGRRRRRRRR
""")
ARQUIMAGO_TRONCO = grade(LE, """
  |01234567890123456789012345678901234567890123
11|..............................OO
12|.............................cOO
13|............................ccCO
14|...........................ccCCO
15|...........................cCCCO
16|...........................cCCCO
17|...........................cCCCO
18|...........................cCCO
19|..........................ccCCO
20|.........................ccCCCO
21|........................cNNNNNO
22|...................OONNNNNNNNNNO
23|..................OONNNNNNNNNNNN
24|.................ONNNNNNNNNNNNNN
25|.................ONNNNNNNNNNNNNN
26|.................ONNNMMMMMMMMMNN
27|.................ONNNMMMMMMMMMNn
28|..............OOMMMMMMMMMMMMMNnn
29|..............OmMMMMMMMMMMMMMNnn
30|..............OmmMMMMMMMMMMMNnnn
31|..............OmmmmNNNNNNNNNNnnn
32|..............OmmmOOOOoOOOOOOOOO
33|..............OOO.ONNNNNNNNNnnnn
34|.................ONNNNNNNNNNnnnn
35|................ONNN+NNNNNNNnnnn
36|................ONN*NNNNNNNnnnnnn
37|................ONNN+NNNNNNnnnnnn
38|...............ONNNNN*NNNNnnnnnnn
39|...............ONNNNNNNNNnnnnnnnn
40|...............ONNNN*+NNNnnnnnnnn
41|..............ONNNNNNN*NNnnnnnnnnn
42|..............ONNNNNNNNNnnnnnnnnnn
43|.............ONNNNNNNNNnnnnnnnnnnnn
44|.............ONNNNNNNNNnnnnnnnnnnnn
45|.............OOOOOOOOOOOOOOOOOOOOO
""")
ARQUIMAGO_BOTAS = grade(LE, """
  |01234567890123456789012345678901234567890123
45|...........O.................O
46|..........OSSSSSSSSSS......OSSSSSSSS
47|...........#########.......#######
""")
ARQUIMAGO_CAPA = grade(LE, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKKK
23|............................KKKKKKK
24|.............................KKKKKKKK
25|.............................KKKKKKKKk
26|..............................KKKKKKKKk
27|..............................KKKKKKKKKk
28|..............................KKKKKKKKKk
29|..............................KKK*+KKKKKk
30|...............................KK+K+KKKKk
31|...............................KKKKK*KKKKk
32|...............................KKKKKK+KKKk
33|...............................KKKKKK+KKKKk
34|...............................KKKKK*KKKKKk
35|...............................KKKKKKKKKKKk
36|..............................KKKKKKKKKKKKKk
37|..............................KKKKKKKKKKKKKk
38|..............................KKKKKKKKKKKKKk
39|..............................KKKKKKKKKKKKKKk
40|.............................KKKKKKKKKKKKKKKk
41|.............................KKKKKKKKKKKKKKKk
42|.............................KKKKKKKKKKKKKKKKk
43|............................KKKKKKKKKKKKKKKKKk
44|............................KKKKKKKKKKKKKKKKKk
45|...........................KKKKKKKKKKKKKKKKKKk
46|...........................OOOOOOOOOOOOOOOOOOO
""")
ARQUIMAGO = Conjunto('arquimago', 'Arquimago Estelar', 'tecido', 5, ARQUIMAGO_CABECA, ARQUIMAGO_TRONCO, None,
                     sapatos('t5_sapato', 't5_sapato2', ('estelar', 0)), None, ARQUIMAGO_BOTAS, ARQUIMAGO_CAPA,
                     esconde_ate=0,
                     nomes={'cabeca': 'Coroa de estrelas', 'peito': 'Manto estelar', 'botas': 'Sapatilhas estelares',
                            'capa': 'Capa das constelações'})

# =================================================================================================
# Vigia do Crepúsculo (capuz de penas de corvo, máscara de bico de osso e runas violeta)
# =================================================================================================
mat('t6_capuz', 'carvao', 2, 'escamas'); mat('t6_capuz2', 'carvao', 1, 'escamas'); mat('t6_mascara', 'osso', 3)
mat('t6_mascara2', 'osso', 1); mat('t6_manto', 'membrana', 2, 'pregas'); mat('t6_manto2', 'membrana', 1, 'pregas')
mat('t6_penas', 'carvao', 3, 'escamas'); mat('t6_penas2', 'carvao', 2, 'escamas'); mat('t6_faixa', 'purpura', 3)
mat('t6_faixa2', 'purpura', 2); mat('t6_enfaixe', 'carvao', 2, 'fios'); mat('t6_bota', 'carvao', 2)
mat('t6_bota2', 'carvao', 1); mat('t6_capa', 'carvao', 2, 'escamas'); mat('t6_capa2', 'carvao', 1, 'escamas')
mat('t6_osso', 'osso', 2)
LCr = {'K': 't6_capuz', 'k': 't6_capuz2', 'M': 't6_mascara', 'm': 't6_mascara2', 'R': 't6_manto', 'r': 't6_manto2',
       'F': 't6_penas', 'f': 't6_penas2', 'V': 't6_faixa', 'v': 't6_faixa2', 'S': 't6_enfaixe', 'B': 't6_bota',
       'b': 't6_bota2', 'Q': 't6_capa', 'q': 't6_capa2', 'X': 't6_osso',
       'E': ('purpura', 4), 'O': ('prata', 3), 'o': ('prata', 4), 'u': ('purpura', 4), '#': ('carvao', 0)}

CREPUSCULO_CABECA = grade(LCr, """
  |01234567890123456789012345678901234567890123
 4|.......................KKKK
 5|.....................KKKKKKKk
 6|...................KKKKKKKKKKKk
 7|..................KKKKKKKKKKKKKk
 8|.................KKKKKKKKKKKKKKKk
 9|................KKKKKKKKKKKKKKKKKk
10|................KKKKKKKKKKKKKKKKKKk
11|...............KKKKKKKKKKKKKKKKKKKk
12|..............MMMMMMMMMKKKKKKKKKKKk
13|..............MMMMMMMMMMKKKKKKKKKKk
14|.........MMMMMMMEMMMMMMKKKKKKKKKKk
15|........MMMMMMMMMMMMMMKKKKKKKKKKKk
16|..........mmmmmmMMMMMMKKKKKKKKKKkk
17|................MMMMMKKKKKKKKKKkk
18|................mmmmKKKKKKKKKKkk
19|...................KKKKKKKKKKkk
20|..................KKKKKKKKKkk
21|.................KKKKKKKKKkk
""")
CREPUSCULO_TRONCO = grade(LCr, """
  |01234567890123456789012345678901234567890123
22|..................RRRRFFFFFFFFFf
23|.................RRRRFFFFFFFFFFFf
24|.................RRRFFFFFFFFFFFFFf
25|.................RRRRFFFFFFFFFFFFf
26|.................ROoRffffffffffff
27|.................RRRRRRRRRRRRRrr
28|..............SSSSRRRrrRRRRRRRr
29|..............SSSSRRRrrRRRRRRRr
30|..............SSSSRRRrrRRRRRRrr
31|.................VVVVVVVVVVVVV
32|.................VVEVVVVVVVVVVv
33|.................RRRRRRRRRRRRRr
34|................RRRRRRRRRRRRRRrr
35|................RRRRRRRRRRRRRRrr
36|...............RRRRRRRRRRRRRRRrr
37|...............RRRRRRRRRRRRRRRrr
38|...............RRRRRRRRRRRRRRRRrr
39|...............RRRRRRRRRRRRRRRRrr
40|...............RRRRRRRRRRRRRRRRRrr
41|..............RRRRuRRRRuRRRRuRRRrr
42|..............RRRRRRRRRRRRRRRRRRRr
43|.............RRRRRRRRRRRRRRRRRRRRr
44|.............RRRRRRRRRRRRRRRRRRRRr
45|.............rRr.rRr.rRr.rRr.rRrr
""")
CREPUSCULO_PES = grade(LCr, """
  |01234567890123456789012345678901234567890123
46|............BBBBBBB......bbbbbb
47|...........#########....#######
""")
CREPUSCULO_BOTAS = grade(LCr, """
  |01234567890123456789012345678901234567890123
45|..........O
46|..........OBBBBBBBB......bbbbbb
47|...........#########....#######
""")
CREPUSCULO_LUVA = grade(LCr, """
  |01234567890123456789012345678901234567890123
28|..........XSSS
29|.........XXSSS
30|..........XSSS
31|.........XXSSS
""")
CREPUSCULO_CAPA = grade(LCr, """
  |01234567890123456789012345678901234567890123
21|..........................QQQQ
22|...........................QQQQQ
23|............................QQQQQq
24|.............................QQQQQq
25|.............................QQQQQQq
26|..............................QQQQQQq
27|..............................QQQQQQqq
28|..............................QQQQQQQq
29|..............................QQQQQQQqq
30|...............................QQQQQQQq
31|...............................QQQQQQQqq
32|...............................QQQQQQQQq
33|...............................QQQQQQQQqq
34|...............................QQQQQQQQQq
35|...............................QQQQQQQQQqq
36|..............................QQQQQQQQQQQq
37|..............................QQQQQQQQQQQqq
38|..............................QQQQuQQQQuQQq
39|..............................QQQQQQQQQQQQq
40|..............................QqQ.QqQ.QqQ.q
41|..............................q...q...q
""")
CREPUSCULO = Conjunto('crepusculo', 'Vigia do Crepúsculo', 'tecido', 6, CREPUSCULO_CABECA, CREPUSCULO_TRONCO, None,
                      CREPUSCULO_PES, CREPUSCULO_LUVA, CREPUSCULO_BOTAS, CREPUSCULO_CAPA,
                      nomes={'cabeca': 'Capuz do corvo', 'peito': 'Manto do crepúsculo', 'botas': 'Sapatos de prata',
                             'capa': 'Capa de penas de corvo'})

# =================================================================================================
# Monge Peregrino (chapéu de palha, túnica açafrão, contas de madeira e manto de retalhos)
# =================================================================================================
mat('t7_chapeu', 'palha', 2, 'tranca'); mat('t7_chapeu2', 'palha', 1, 'tranca'); mat('t7_aba', 'palha', 0)
mat('t7_tunica', 'acafrao', 3, 'pregas'); mat('t7_tunica2', 'acafrao', 2, 'pregas'); mat('t7_gola', 'acafrao', 1)
mat('t7_faixa', 'feltro', 3, 'pregas'); mat('t7_faixa2', 'feltro', 2); mat('t7_enfaixe', 'linho', 2, 'fios')
mat('t7_calca', 'feltro', 2); mat('t7_calca2', 'feltro', 1); mat('t7_sandalia', 'palha', 2); mat('t7_conta', 'madeira', 3)
mat('t7_conta2', 'madeira', 1); mat('t7_capa', 'feltro', 2); mat('t7_capa2', 'feltro', 1); mat('t7_remendo', 'acafrao', 1)
mat('t7_fita', 'vermelho', 2, contato=set())
LMo = {'P': 't7_chapeu', 'p': 't7_chapeu2', 'a': 't7_aba', 'A': 't7_tunica', 'g': 't7_tunica2', 'G': 't7_gola',
       'B': 't7_faixa', 'b': 't7_faixa2', 'W': 't7_enfaixe', 'T': 't7_calca', 't': 't7_calca2', 'S': 't7_sandalia',
       'M': 't7_conta', 'm': 't7_conta2', 'K': 't7_capa', 'k': 't7_capa2', 'q': 't7_remendo', 'R': 't7_fita',
       'F': 'pele', 'f': 'mao', 'x': ('corda', 3), '#': ('couro_esc', 0)}

MONGE_CABECA = grade(LMo, """
  |01234567890123456789012345678901234567890123
 5|.......................PP
 6|.....................PPPPPP
 7|...................PPPPPPPPPP
 8|.................PPPPPPPPPPPPPP
 9|...............PPPPPPPPPPPPPPPPPP
10|.............PPPPPPPPPPPPPPPPPPPPPP
11|...........PPPPPPPPPPPPPPPPPPPPPPPPPP
12|..........aaaaaaaaaaaaaaaaaaaaaaaaaaaa
13|...............................RR
14|...............................RR
15|................................R
16|................................RR
17|.................................R
""")
MONGE_TRONCO = grade(LMo, """
  |01234567890123456789012345678901234567890123
21|...................AAA...AAAAA
22|..................AMAAGAAAAAAAAg
23|.................AMAAGAAAAAAAAAAg
24|.................AMAGAAAAAAAAAAAg
25|.................AAMGAAAAAAAAAAAg
26|.................AAGMAAAAAAAAAAAg
27|.................AGAAMAAAAAAAAAgg
28|..............WWWWAAAAAggAAAAAAg
29|..............WWWWAAAAAggAAAAAAg
30|..............WWWWAAAAAggAAAAAgg
31|.................BBBBBBBBBBBBB
32|.................BBBBBBBBBBBBBb
33|..................AAAAAAAAAAAA
34|.................AAAAAA...AAAAAA
35|................AAAAAAA....AAAAAA
36|................AAAAAA.....AAAAAAg
37|................AAAAA......AAAAAAg
38|...............AAAAA.......AAAAAgg
39|...............ggggg........ggggg
""")
MONGE_PERNAS = grade(LMo, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|................TTTTTT..tttttt
39|...............WWWWWW....tttttt
40|...............WWWWW......WWWWWW
41|................WWWW......WWWWW
42|...............WWWWWW.....WWWWWW
43|...............WWWWWW......WWWWWW
""")
MONGE_BOTAS = grade(LMo, """
  |01234567890123456789012345678901234567890123
44|..............FxFFxFF.....FxFFxFF
45|.............FFxFFxFF....FFxFFxFF
46|............FFFFFFFFF...FFFFFFFFF
47|............SSSSSSSSS...SSSSSSSSS
""")
MONGE_LUVA = grade(LMo, """
  |01234567890123456789012345678901234567890123
28|...........ffWW
29|...........ffWW
30|...........ffWW
31|...........ffWW
""")
MONGE_CAPA = grade(LMo, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKK
23|............................KKKKKk
24|.............................KKqqqk
25|.............................KKqqqKk
26|..............................KqqqKKk
27|..............................KKKKKKkk
28|..............................KKKKqqqk
29|..............................KKKKqqqkk
30|...............................KKKqqqKk
31|...............................KKKKKKKkk
32|...............................KqqqKKKKk
33|...............................KqqqKKKKkk
34|...............................KqqqKKKKKk
35|...............................KKKKKKKKKkk
36|..............................KKKKKKqqqKKk
37|..............................KKKKKKqqqKKk
38|..............................kkkkkkkkkkkk
""")
MONGE = Conjunto('monge', 'Monge Peregrino', 'tecido', 7, MONGE_CABECA, MONGE_TRONCO, MONGE_PERNAS,
                 sapatos('t7_sandalia', 't7_sandalia'), MONGE_LUVA, MONGE_BOTAS, MONGE_CAPA, esconde_ate=12,
                 nomes={'cabeca': 'Chapéu de palha', 'peito': 'Túnica açafrão', 'botas': 'Sandálias de palha',
                        'capa': 'Manto de retalhos'})

TECIDO = [ALQUIMISTA, VIAJANTE, SABIO, ORACULO, ARQUIMAGO, CREPUSCULO, MONGE]

if __name__ == '__main__':
    print(folha([completo(c) for c in TECIDO], caminho_previa('tecido.png'), zoom=6))
