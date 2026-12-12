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
# I · Aprendiz (linho)
# =================================================================================================
mat('t1_manto', 'aniagem', 3, 'fios'); mat('t1_manto2', 'aniagem', 2, 'fios'); mat('t1_manga', 'aniagem', 3)
mat('t1_dobra', 'aniagem', 2); mat('t1_capuz', 'aniagem', 2); mat('t1_capuz2', 'aniagem', 1)
mat('t1_remendo', 'ferrugem', 2); mat('t1_corda', 'corda', 2, 'tranca'); mat('t1_gorro', 'ferrugem', 2)
mat('t1_gorro2', 'ferrugem', 1); mat('t1_aba', 'aniagem', 3); mat('t1_sapato', 'aniagem', 1)
mat('t1_sapato2', 'aniagem', 0); mat('t1_tira', 'couro', 2, contato=set())
LA = {'A': 't1_manto', 'a': 't1_manto2', 'M': 't1_manga', 'r': 't1_dobra', 'C': 't1_capuz', 'c': 't1_capuz2',
      'P': 't1_remendo', 'R': 't1_corda', 'H': 't1_gorro', 'h': 't1_gorro2', 'B': 't1_aba', 'O': 't1_sapato',
      'o': 't1_sapato2', 'Z': 't1_tira', 'F': 'pele', 'f': 'mao',
      'p': ('ferrugem', 3), 'T': ('palha', 3), 't': ('palha', 1), 'S': ('linho', 3), 's': ('linho', 1),
      'v': ('vermelho', 2), '^': ('ferrugem', 3), '#': ('couro_esc', 0), 'x': ('corda', 3)}

APRENDIZ_CABECA = grade(LA, """
  |01234567890123456789012345678901234567890123
 3|............................HHH
 4|..........................HHHHHh
 5|........................HHHHHh.hT
 6|......................HHHHHHh...TT
 7|...................HHHHHHHHh.....t
 8|..................HH^HHHHHHHh
 9|.................HH^HHHHHHHHHh
10|.................H^HHHHHHHHHHHh
11|................HHHHHHHHHHHHHHHh
12|................BBBBBBBBBBBBBBBBB
""")
APRENDIZ_TRONCO = grade(LA, """
  |01234567890123456789012345678901234567890123
19|..........................CCC
20|........................CCCCCc
21|.......................CCCCCCCc
22|...................AAAAMCCCCCCCc
23|..................AAAAAMMMcccccc
24|.................AAAAAMMMMMMMMAc
25|.................AAAAAMMMMMMMMAA
26|.................AAAAAAMMMMMMMAA
27|.................AAAAAAMMMMMMAaa
28|..............FFFFFrrMMMMMMMAaa
29|..............FFFFFrrMMMMMMMAaa
30|..............FFFFFrrMMMMMMAaSa
31|.................AAAAAAAAAAAaSa
32|..................RRxRRRRRRRRSv
33|.................AARRAAAAAAaaSa
34|.................AAARAAAAAAAaaa
35|................AAAARAAAAAAaaaa
36|................AAAARAPPPAAaaaa
37|................AAAAxAPpPAaaaaa
38|...............AAAAAAAPPPAaaaaa
39|...............AAAAAAAAAAaaaaaa
40|...............AAAAAAAAAaaaaaaa
41|..............AAAAAAAAAAaaaaaaa
42|..............AAAAAAAAAaaaaaaaa
43|..............aaaaaaaaaaaaaaaaa
""")
APRENDIZ_BOTAS = grade(LA, """
  |01234567890123456789012345678901234567890123
43|................Z.Z........Z.Z
44|..............FZFFZFF.....FZFFZFF
45|.............FFZFFZFF....FFZFFZFF
46|............FFFFFFFFF...FFFFFFFFF
47|............#########...#########
""")
APRENDIZ = Conjunto('tecido1', 'Aprendiz', 'tecido', 1, APRENDIZ_CABECA, APRENDIZ_TRONCO, None,
                    sapatos('t1_sapato', 't1_sapato2'), None, APRENDIZ_BOTAS, None, esconde_ate=13,
                    nomes={'cabeca': 'Gorro de aprendiz', 'peito': 'Túnica de aniagem', 'botas': 'Sandálias de corda'})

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
VIAJANTE = Conjunto('tecido2', 'Viajante Arcano', 'tecido', 2, VIAJANTE_CABECA, VIAJANTE_TRONCO, VIAJANTE_PERNAS,
                    sapatos('t2_bota', 't2_bota2'), VIAJANTE_LUVA, VIAJANTE_BOTAS, None, esconde_ate=13,
                    nomes={'cabeca': 'Chapéu de viajante', 'peito': 'Casaco anil', 'botas': 'Botas de viagem'})

# =================================================================================================
# III · Sábio (seda): o conjunto que já existia
# =================================================================================================
SABIO = Conjunto('tecido3', 'Sábio', 'tecido', 3, cj.CABECAS['sabio'].camada, cj.SABIO.tronco, None, cj.SABIO.pes,
                 None, None, None, esconde_ate=cj.CABECAS['sabio'].esconde_ate,
                 nomes={'cabeca': 'Chapéu do sábio', 'peito': 'Manto roxo'})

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
ORACULO = Conjunto('tecido4', 'Oráculo Celeste', 'tecido', 4, ORACULO_CABECA, ORACULO_TRONCO, None,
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
ARQUIMAGO = Conjunto('tecido5', 'Arquimago Estelar', 'tecido', 5, ARQUIMAGO_CABECA, ARQUIMAGO_TRONCO, None,
                     sapatos('t5_sapato', 't5_sapato2', ('estelar', 0)), None, ARQUIMAGO_BOTAS, ARQUIMAGO_CAPA,
                     esconde_ate=0,
                     nomes={'cabeca': 'Coroa de estrelas', 'peito': 'Manto estelar', 'botas': 'Sapatilhas estelares',
                            'capa': 'Capa das constelações'})

TECIDO = [APRENDIZ, VIAJANTE, SABIO, ORACULO, ARQUIMAGO]

if __name__ == '__main__':
    print(folha([completo(c) for c in TECIDO], caminho_previa('tecido.png'), zoom=6))
