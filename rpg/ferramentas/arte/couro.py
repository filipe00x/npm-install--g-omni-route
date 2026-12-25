"""Linha de couro: 5 conjuntos, cada um com um desenho próprio.

I   Batedor             couro cru       bandana, gibão de couro cru com cordões, braços enfaixados, faixas nas canelas
II  Rastreador          couro curtido   capuz verde com máscara, gola de pele, gibão de placas de couro e capa
III Lobo Sombrio        lobo sombrio    capuz de cabeça de lobo, manto de pele, colar de garras e a pele do lobo nas costas
IV  Serpe Alada         serpe           gorro com crista de serpe, couro de escamas verde-mar, fivelas de latão e capa de membrana
V   Caçador de Dragões  couro de dragão capuz com chifres, casaco de escamas com abas longas, garras e capa com barra de escamas
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pecas import *
import conjuntos as cj

# =================================================================================================
# Batedor (couro cru, franjas e penas)
# =================================================================================================
mat('c1_lenco', 'ferrugem', 2); mat('c1_lenco2', 'ferrugem', 1)
mat('c1_gibao', 'cru', 3); mat('c1_gibao2', 'cru', 2); mat('c1_manga', 'musgo', 3); mat('c1_ombro', 'couro', 2)
mat('c1_faixa', 'linho', 2, 'fios'); mat('c1_faixa2', 'linho', 1, 'fios')
mat('c1_cinto', 'couro', 1, 'tranca'); mat('c1_bolsa', 'couro', 2); mat('c1_alca', 'couro_esc', 2, contato=set())
mat('c1_calca', 'musgo', 3); mat('c1_calca2', 'musgo', 2); mat('c1_joelho', 'cru', 3)
mat('c1_sapato', 'couro', 2); mat('c1_sapato2', 'couro', 1)
mat('c1_capa', 'couro', 2, 'pregas'); mat('c1_capa2', 'couro', 1, 'pregas'); mat('c1_franja', 'cru', 3, contato=set())
mat('c1_pena', 'alvo', 3, contato=set()); mat('c1_pena2', 'ferrugem', 2, contato=set())
LB = {'Q': 'c1_lenco', 'q': 'c1_lenco2', 'J': 'c1_gibao', 'j': 'c1_gibao2', 'G': 'c1_manga', 'Z': 'c1_ombro',
      'W': 'c1_faixa', 'w': 'c1_faixa2', 'L': 'c1_cinto', 'P': 'c1_bolsa', 'T': 'c1_calca', 't': 'c1_calca2',
      'K': 'c1_joelho', 'O': 'c1_sapato', 'o': 'c1_sapato2', 'F': 'pele', 'f': 'mao', 'B': 'c1_alca',
      'C': 'c1_capa', 'c': 'c1_capa2', 'Y': 'c1_franja', 'E': 'c1_pena', 'e': 'c1_pena2',
      'l': ('corda', 3), 'S': ('ferro', 3), 's': ('ferro', 4), '^': ('ferrugem', 3), 'p': ('ferrugem', 3),
      '#': ('couro_esc', 0), 'x': ('cru', 4), 'k': ('ouro', 3)}

BATEDOR_CABECA = grade(LB, """
  |01234567890123456789012345678901234567890123
 3|.................................EE
 4|...............................eEEE
 5|..............................eEEe
 6|.....................QQQQQQ...eeEe
 7|...................QQQQQQQQQqeeE
 8|..................QQ^QQpQQQQQqe
 9|.................QQ^QQQQQQpQQQq
10|.................Q^QQpQQQQQQQQQq
11|................QQQQQQQQQQQQpQQqqq
12|................qqqqqqqqqqqqqqqqqQq
13|................................qQqq
14|................................qQqq
15|.................................QQqq
16|..................................QQqq
17|...................................Qq.q
18|....................................q
""")
BATEDOR_TRONCO = grade(LB, """
  |01234567890123456789012345678901234567890123
21|........................ZZZZ
22|...................JJlJZZZZZZZ
23|..................JJJlJBZ^ZZZZZ
24|.................JJlJlBBZZZZZZZZ
25|.................JJJlBSJGGGGGGGJ
26|.................JJlBBJGGGGGGGJJ
27|.................JJBSJJFFFFFjjJJ
28|..............WWWWWWWWFFFFjjjJ
29|..............WwWWwWWWFFFFjjjJ
30|..............WWWWWWWWFFFFjjjJ
31|.................JJJJJJJJJJJJJ
32|..................LLSLLLLLLLLL
33|..................LLLLLLLLLLLL
34|.................jjjjj...PPPPP
35|................jjjjjj...PSPPP
36|................jjjjj....PPPPP
""")
BATEDOR_PERNAS = grade(LB, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|................KKKKTT..tttttt
39|...............KKxKKT....tttttt
40|...............KKKKT......tttttt
41|................TTTT......ttttt
42|...............TTTTTT.....tttttt
43|...............TTTTTT......tttttt
""")
BATEDOR_BOTAS = grade(LB, """
  |01234567890123456789012345678901234567890123
38|.................WWWWWW..wwwwww
39|................WwWWwW....wwwwww
40|................WWWWW......wwwww
41|................WwWWw......wwwww
42|...............WWWWWWW....wwwwwww
43|...............WWwWWW......wwwwww
44|..............OOOOOOO.....ooooooo
45|.............OOOOOOOO....oooooooo
46|............OOOOOOOOO...ooooooooo
47|............#########...#########
""")
BATEDOR_LUVA = grade(LB, """
  |01234567890123456789012345678901234567890123
28|...........ffWW
29|...........ffwW
30|...........ffWW
31|...........ffWw
""")
BATEDOR_CAPA = grade(LB, """
  |01234567890123456789012345678901234567890123
21|..........................CCCC
22|...........................CCCCC
23|............................CCCCCc
24|.............................CCCCCc
25|.............................CCCCCCc
26|..............................CCCCCCc
27|..............................CCCCCCcc
28|..............................CCCCCCCc
29|..............................CCCCCCCcc
30|..............................CCCCCCCCc
31|..............................CCCCCCCCcc
32|..............................YYYYYYYYYYY
33|..............................Y.Y.Y.Y.Y.Y
34|...............................Y.Y.Y.Y.Y
""")
BATEDOR = Conjunto('batedor', 'Batedor', 'couro', 1, BATEDOR_CABECA, BATEDOR_TRONCO, BATEDOR_PERNAS,
                   sapatos('c1_sapato', 'c1_sapato2'), BATEDOR_LUVA, BATEDOR_BOTAS, BATEDOR_CAPA, esconde_ate=12,
                   nomes={'cabeca': 'Bandana de penas', 'peito': 'Gibão com bandoleira', 'botas': 'Faixas de caminhada',
                          'capa': 'Capa curta de franjas'})

# =================================================================================================
# II · Rastreador (couro curtido): o conjunto que já existia
# =================================================================================================
RASTREADOR = Conjunto('rastreador', 'Rastreador', 'couro', 2, cj.CABECAS['cacador'].camada, cj.CACADOR.tronco,
                      cj.CACADOR.pernas, cj.CACADOR.pes, cj.CACADOR.luva, cj.PES['cacador'], cj.CAPAS['cacador'],
                      nomes={'cabeca': 'Capuz do rastreador', 'peito': 'Gibão de placas de couro',
                             'botas': 'Botas dobradas', 'capa': 'Capa verde'})

# =================================================================================================
# III · Lobo Sombrio (couro de lobo sombrio)
# =================================================================================================
mat('c3_lobo', 'lobo', 3, 'pelo'); mat('c3_lobo2', 'lobo', 2, 'pelo'); mat('c3_focinho', 'lobo', 2)
mat('c3_couro', 'couro_esc', 3); mat('c3_couro2', 'couro_esc', 2); mat('c3_placa', 'carvao', 3)
mat('c3_tira', 'couro', 1); mat('c3_calca', 'carvao', 2); mat('c3_calca2', 'carvao', 1)
mat('c3_bota', 'couro_esc', 3); mat('c3_bota2', 'couro_esc', 2); mat('c3_pele', 'lobo', 3, 'pelo')
mat('c3_pele2', 'lobo', 2, 'pelo')
LL = {'W': 'c3_lobo', 'w': 'c3_lobo2', 'V': 'c3_focinho', 'J': 'c3_couro', 'j': 'c3_couro2', 'N': 'c3_placa',
      'L': 'c3_tira', 'T': 'c3_calca', 't': 'c3_calca2', 'O': 'c3_bota', 'o': 'c3_bota2', 'K': 'c3_pele',
      'k': 'c3_pele2',
      'y': ('palha', 3), 'e': ('carvao', 0), 'x': ('osso', 3), 'X': ('osso', 2), 'S': ('ferro', 3),
      '^': ('lobo', 4), '#': ('couro_esc', 0), 'r': ('vermelho', 2)}

LOBO_CABECA = grade(LL, """
  |01234567890123456789012345678901234567890123
 3|.......................W....WW
 4|......................WWw..WWWw
 5|......................WWWwWWWWw
 6|.....................WWWWWWWWWWw
 7|..................WWWWWWWWWWWWWWw
 8|...............WWWWWWWWWWWWWWWWWWw
 9|............VVVV^WWWWWWWWWWWWWWWWWw
10|...........VV^VVVWWWyWWWWWWWWWWWWWw
11|..........eVVVVVVVWWWWWWWWWWWWWWWWw
12|..........VVVVVVVVVVwwWWWWWWWWWWWWWw
13|...........xwxwxwxwxwwWWWWWWWWWWWWWw
14|.....................wWWWWWWWWWWWWw
15|.......................WWWWWWWWWWWw
16|.......................WWWWWWWWWWw
17|.......................WWWWWWWWWw
18|......................WWWWWWWWWWw
19|.....................WWWWWWWWWWWw
20|....................wWWWWWWWWWWWw
""")
LOBO_TRONCO = grade(LL, """
  |01234567890123456789012345678901234567890123
20|...................WWWWWWWWWWWw
21|..................WWWWWWWWWWWWWWw
22|.................WWWWWWWWWWWWWWWWw
23|..................wwXwwXwwwwwwwwww
24|.................JJXJJXJNNNNNNNNN
25|.................JJxJJxJNNNNNNNNN
26|.................JJJJJJJNNNNNNNJJ
27|.................JJJJJJJjjjjjjjJJ
28|..............WWNNNNNNNjjjjjjjJJ
29|..............WWNLNLNLNjjjjLjjJJ
30|..............WWNNNNNNNjjj#jLJJ
31|.................JJJJJJJJJJLJJ
32|..................LLSLLLLLLLLL
33|..................LLLLLLLLLLLL
34|.................NNNNN...JJJJJ
35|................NNNNNN...JSJJJ
36|................NNNNNN...JJJJJ
37|.................NNNN
""")
LOBO_PERNAS = grade(LL, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|.................TTTTTT..tttttt
39|................NNNNNN....tttttt
40|................NLNLN......NNNNN
41|................TTTTT......ttttt
42|...............TTTTTTT....ttttttt
43|...............TTTTTT......tttttt
""")
LOBO_BOTAS = grade(LL, """
  |01234567890123456789012345678901234567890123
38|................WWWWWWW.wwwwwww
39|................WWWWWWW..wwwwwww
40|................OOOOO......ooooo
41|................OLOLO......oLoLo
42|...............OOOOOOO....ooooooo
43|...............OOOOOO......oooooo
44|..............OLOLOLO.....oLoLoLo
45|.............OOOOOOOO....oooooooo
46|............OOOOOOOOO...ooooooooo
47|............#########...#########
""")
LOBO_LUVA = grade(LL, """
  |01234567890123456789012345678901234567890123
27|..............WW
28|...........JJJWW
29|...........JJJWW
30|...........jJJWW
31|...........JJJJ
""")
LOBO_CAPA = grade(LL, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKK
23|............................KKKKKk
24|.............................KKKKKk
25|.............................KKKKKKk
26|..............................KKKKKKk
27|..............................KKKKKKkk
28|..............................KKKKKKKk
29|..............................KKKKKKKk
30|...............................KKKKKKk
31|...............................KKKKKKkk
32|...............................KKKKKKKk
33|...............................KKKKKKKk
34|...............................kKKKKKKk
35|...............................kKKKKKKKk
36|................................kKKKKKKKk
37|.................................kKKKKKKKk
38|..................................kKKKKKKKk
39|...................................kKKK^KKk
40|....................................kKKKKKk
41|.....................................kkKKk
42|.......................................kk
""")
LOBO = Conjunto('lobo', 'Lobo Sombrio', 'couro', 3, LOBO_CABECA, LOBO_TRONCO, LOBO_PERNAS,
                sapatos('c3_bota', 'c3_bota2'), LOBO_LUVA, LOBO_BOTAS, LOBO_CAPA,
                nomes={'cabeca': 'Capuz de lobo', 'peito': 'Manto de pele de lobo', 'botas': 'Botas de pele',
                       'capa': 'Pele do lobo sombrio'})

# =================================================================================================
# IV · Serpe Alada (couro de serpe)
# =================================================================================================
mat('c4_escama', 'serpe', 3, 'escamas'); mat('c4_escama2', 'serpe', 2, 'escamas'); mat('c4_liso', 'serpe', 3)
mat('c4_membrana', 'membrana', 3); mat('c4_membrana2', 'membrana', 2); mat('c4_osso', 'osso', 2, contato=set())
mat('c4_couro', 'couro_esc', 3); mat('c4_couro2', 'couro_esc', 2); mat('c4_bolsa', 'couro', 2)
mat('c4_cinto', 'couro_esc', 2, 'tranca'); mat('c4_calca', 'couro_esc', 2); mat('c4_calca2', 'couro_esc', 1)
mat('c4_bota', 'couro_esc', 3); mat('c4_bota2', 'couro_esc', 2); mat('c4_tira', 'couro', 1)
L4 = {'S': 'c4_escama', 's': 'c4_escama2', 'Z': 'c4_liso', 'M': 'c4_membrana', 'm': 'c4_membrana2',
      'B': 'c4_osso', 'J': 'c4_couro', 'j': 'c4_couro2', 'P': 'c4_bolsa', 'L': 'c4_cinto', 'T': 'c4_calca',
      't': 'c4_calca2', 'O': 'c4_bota', 'o': 'c4_bota2', 'R': 'c4_tira',
      'G': ('ouro', 3), 'g': ('ouro', 1), '^': ('serpe', 4), '#': ('couro_esc', 0), 'y': ('brasa', 2),
      'c': ('cristal', 3)}

SERPE_CABECA = grade(L4, """
  |01234567890123456789012345678901234567890123
 1|..............................B
 2|.........................B...BMB
 3|.....................B..BMB.BMMB
 4|....................BMB.BMMBBMMMB
 5|...................BMMBBMMMBMMMMBB
 6|...................SSSSSSSSSSSSSSSB
 7|..................SS^SSSSSSSSSSSSSs
 8|.................SS^SSSSSSSSSSSSSSs
 9|................SS^SSSSSSSSSSSSSSSs
10|................S^SSSSSSSSSSSSSSSSs
11|................SSSSSSSSSSSSSSSSSSs
12|................ZGZZZZZZZcGSSSSSSSs
13|................ZZZZZZZZZSSSSSSSSSs
14|.......................SSSSSSSSSSs
15|.......................SGSSSSSSSs
16|.......................SSSSSSSSSs
17|........................SSSSSSSs
18|.........................sssss
19|.........................ss
""")
SERPE_TRONCO = grade(L4, """
  |01234567890123456789012345678901234567890123
21|........................SSSS
22|...................JJJGSSSSSSs
23|..................JJJGJSS^SSSSSs
24|.................JJJGJJSSSSSSSSs
25|.................JJGJJJZZZZZZZZZ
26|.................JGJJJJSSSSSSSSJ
27|.................GJJJJJSSSSSSSJJ
28|..............GRRRRRRRRSSSSjjJJ
29|..............GRRGRRRGRSSSSjjJJ
30|..............GRRRRRRRRSSSSjjJJ
31|.................JJJJJJJJJJJJJ
32|..................LGLLLLLLLLLL
33|..................LLLLLLLLLLLL
34|.................JJJJJ.PPPPPPP
35|................JJJJJJ.PGPPPGP
36|................JJJJJJ.PPPPPPP
37|.................JJJJ
""")
SERPE_PERNAS = grade(L4, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................SSSSSStttttt
37|.................SSSSSSS.tttttt
38|.................SSSSSS..tttttt
39|................TTTTTT....tttttt
40|................TTTTT......ttttt
41|................TTTTT......ttttt
42|...............TTTTTTT....ttttttt
43|...............TTTTTT......tttttt
""")
SERPE_BOTAS = grade(L4, """
  |01234567890123456789012345678901234567890123
37|.................OOOOOOO.ooooooo
38|.................OGRRRO...oGRRRo
39|................OOOOOO....oooooo
40|................OOOOO......ooooo
41|................OGRRR......oGRRR
42|...............OOOOOOO....ooooooo
43|...............OOOOOO......oooooo
44|..............OGRRRRO.....oGRRRRo
45|.............OOOOOOOO....oooooooo
46|............OOOOOOOOO...ooooooooo
47|............#########...#########
""")
SERPE_LUVA = grade(L4, """
  |01234567890123456789012345678901234567890123
28|...........SSSG
29|...........SSSG
30|...........sSSG
31|...........SSSS
""")
SERPE_CAPA = grade(L4, """
  |01234567890123456789012345678901234567890123
20|..........................BBB
21|.........................BMMMBB
22|...........................MMMMBB
23|............................MMMMMBB
24|.............................MMMMMMBB
25|.............................MMMMBMMMB
26|..............................MMMMBMMMB
27|..............................MMMMBMMMMB
28|..............................MMMMMBMMMm
29|...............................MMMMBMMMm
30|...............................MMMMBMMmm
31|...............................MMMMBMMm
32|...............................MMMMMBMm
33|...............................mMM.mBm
34|...............................m....m
""")
SERPE = Conjunto('serpe', 'Serpe Alada', 'couro', 4, SERPE_CABECA, SERPE_TRONCO, SERPE_PERNAS,
                 sapatos('c4_bota', 'c4_bota2'), SERPE_LUVA, SERPE_BOTAS, SERPE_CAPA,
                 nomes={'cabeca': 'Gorro de crista', 'peito': 'Gibão de escamas de serpe', 'botas': 'Botas altas de fivela',
                        'capa': 'Capa de membrana'})

# =================================================================================================
# V · Caçador de Dragões (couro de dragão)
# =================================================================================================
mat('c5_capuz', 'carvao', 3); mat('c5_capuz2', 'carvao', 2); mat('c5_forro', 'dragao', 2, contato=set())
mat('c5_chifre', 'osso', 2, contato=set()); mat('c5_escama', 'dragao', 3, 'escamas')
mat('c5_escama2', 'dragao', 2, 'escamas'); mat('c5_couro', 'carvao', 3); mat('c5_couro2', 'carvao', 2)
mat('c5_ouro', 'ouro', 3); mat('c5_cinto', 'carvao', 2, 'tranca'); mat('c5_calca', 'carvao', 2)
mat('c5_calca2', 'carvao', 1); mat('c5_capa', 'dragao', 3, 'pregas'); mat('c5_capa2', 'dragao', 1)
mat('c5_garra', 'osso', 2, contato=set())
L5 = {'V': 'c5_capuz', 'v': 'c5_capuz2', 'R': 'c5_forro', 'H': 'c5_chifre', 'E': 'c5_escama', 'e': 'c5_escama2',
      'K': 'c5_couro', 'k': 'c5_couro2', 'O': 'c5_ouro', 'L': 'c5_cinto', 'T': 'c5_calca', 't': 'c5_calca2',
      'C': 'c5_capa', 'c': 'c5_capa2', 'X': 'c5_garra',
      'h': ('osso', 3), 'Y': ('brasa', 2), 'y': ('brasa', 3), '^': ('dragao', 4), '#': ('carvao', 0),
      '*': ('ouro', 4), 'o': ('ouro', 1)}

CACADOR_CABECA = grade(L5, """
  |01234567890123456789012345678901234567890123
 1|...................................hH
 2|.................................HHH
 3|...............................HHHh
 4|.........................VVVVHHHh....hH
 5|......................VVVVVVVHHh..HHH
 6|....................VVVVVVVVVVVVHHHHh
 7|..................VVVVVVVVVVVVVVVHHh
 8|.................VVVVVVVVVVVVVVVVVv
 9|................VVVVVVVVVVVVVVVVVVvv
10|...............VVVVVVVVVVVVVVVVVVVvv
11|...............RRRRRRRRVVVVVVVVVVVvvv
12|...............RROOYOORRVVVVVVVVVVvvv
13|...............RRRRRRRRRRVVVVVVVVVvvv
14|...............R.......RRVVVVVVVVvvv
15|...............R.......RRVVVVVVVVvv
16|...............R.......RRVVVVVVVvvv
17|...............R.......RRVVVVVVVvv
18|................R.......RVVVVVVvvv
19|.................R......RVVVVVVvv
20|..................RR...RRVVVVVvvv
21|...................RRRRRVVVVVvv
""")
CACADOR_TRONCO = grade(L5, """
  |01234567890123456789012345678901234567890123
21|........................EEEE
22|...................EEEOEEEEEEe
23|..................KKOKEEE^EEEEEe
24|.................KKKOKEEEEEEEEEe
25|.................KK*KKOOOOOOOOOO
26|.................KKOKKKEEEEEEEEe
27|.................KKOKKKEEEEEEEKK
28|..............OEEEEEEEEEEEEkkKKK
29|..............OEeEeEeEeEEEEkkKKK
30|..............OEEEEEEEEEEEEkkKKKe
31|.................KKKKKKKKKKKKKee
32|..................LOLLLLLLLLLLLee
33|..................LLLLLLLLLLLLLeee
34|.................KKKKK....KKKKKeee
35|................KKKKKK....KKKKKKee
36|................KKKKK......KKKKKKee
37|................EEEEE.......KKKKKe
38|.................eee.........KKKKe
39|...............................KKe
40|................................ee
""")
CACADOR_PERNAS = grade(L5, """
  |01234567890123456789012345678901234567890123
34|...................TTTTTt
35|...................TTTTTTTTTTT
36|..................TTTTTTtttttt
37|.................TTTTTTT.tttttt
38|.................TTTTTT..tttttt
39|................EEEEEE....tttttt
40|................E^EEE......eeeee
41|................TTTTT......ttttt
42|...............TTTTTTT....ttttttt
43|...............TTTTTT......tttttt
""")
CACADOR_BOTAS = grade(L5, """
  |01234567890123456789012345678901234567890123
38|.................OOOOOO..oooooo
39|................EEEEEE....eeeeee
40|................E^EEE......eeeee
41|................EEEEE......eeeee
42|...............EEEEEEE....eeeeeee
43|...............EEEEEE......eeeeee
44|..............EEEEEEE.....eeeeeee
45|............XXEEEEEEE...XXeeeeeee
46|...........XXEEEEEEEE..XXeeeeeeee
47|...........X.#########X.#########
""")
CACADOR_LUVA = grade(L5, """
  |01234567890123456789012345678901234567890123
28|.........XXEEEO
29|..........EEEEO
30|.........XXeEEO
31|..........EEEEO
""")
CACADOR_CAPA = grade(L5, """
  |01234567890123456789012345678901234567890123
20|.........................OOO
21|.........................OyOCC
22|..........................OCCCCC
23|............................CCCCCC
24|.............................CCCCCCc
25|.............................CCCCCCCc
26|..............................CCCCCCCc
27|..............................CCCCCCCc
28|..............................CCCCCCCCc
29|..............................CCCCCCCCc
30|...............................CCCCCCCCc
31|...............................CCCCCCCCc
32|...............................CCCCCCCCCc
33|...............................CCCCCCCCCc
34|...............................CCCCCCCCCc
35|...............................CCCCCCCCCCc
36|..............................CCCCCCCCCCCc
37|..............................CCCCCCCCCCCc
38|..............................CCCCCCCCCCCc
39|..............................CCCCCCCCCCCc
40|.............................CCCCCCCCCCCCc
41|.............................CCCCCCCCCCCCc
42|.............................eEeEeEeEeEeEe
43|..............................e.e.e.e.e.e
""")
CACADOR = Conjunto('cacador', 'Caçador de Dragões', 'couro', 5, CACADOR_CABECA, CACADOR_TRONCO, CACADOR_PERNAS,
                   sapatos('c5_couro', 'c5_couro2', ('carvao', 0)), CACADOR_LUVA, CACADOR_BOTAS, CACADOR_CAPA,
                   nomes={'cabeca': 'Capuz com chifres', 'peito': 'Casaco de escamas de dragão',
                          'botas': 'Botas com garras', 'capa': 'Capa de escamas'})

# =================================================================================================
# Corsário (casaco vinho, tricórnio e botas de cano dobrado)
# =================================================================================================
mat('c6_chapeu', 'carvao', 2); mat('c6_aba', 'carvao', 1); mat('c6_casaco', 'vinho', 2); mat('c6_casaco2', 'vinho', 1)
mat('c6_punho', 'vinho', 3); mat('c6_camisa', 'linho', 3, 'pregas'); mat('c6_faixa', 'carvao', 2, 'pregas')
mat('c6_cinto', 'couro', 1); mat('c6_calca', 'creme', 2); mat('c6_calca2', 'creme', 1)
mat('c6_bota', 'carvao', 2); mat('c6_bota2', 'carvao', 1); mat('c6_dobra', 'couro', 3); mat('c6_dobra2', 'couro', 2)
mat('c6_capa', 'carvao', 2, 'pregas'); mat('c6_forro', 'vinho', 2); mat('c6_luva', 'couro_esc', 2)
mat('c6_luva2', 'couro_esc', 1); mat('c6_pena', 'vermelho', 3, contato=set()); mat('c6_pena2', 'vermelho', 2, contato=set())
LCo = {'H': 'c6_chapeu', 'h': 'c6_aba', 'O': ('ouro', 3), 'o': ('ouro', 2), 'u': ('ouro', 4), 'E': 'c6_pena',
       'e': 'c6_pena2', 'C': 'c6_casaco', 'c': 'c6_casaco2', 'V': 'c6_punho', 'W': 'c6_camisa', 'S': 'c6_faixa',
       'L': 'c6_cinto', 'T': 'c6_calca', 't': 'c6_calca2', 'B': 'c6_bota', 'n': 'c6_bota2', 'F': 'c6_dobra',
       'f': 'c6_dobra2', 'K': 'c6_capa', 'k': 'c6_forro', 'G': 'c6_luva', 'g': 'c6_luva2', '^': ('vinho', 4),
       '#': ('couro_esc', 0)}

CORSARIO_CABECA = grade(LCo, """
  |01234567890123456789012345678901234567890123
 3|................................EE
 4|..............................EEEe
 5|.............................EEee
 6|......................HHHHHEEe
 7|....................HHHHHHHHHe
 8|............O......HHHHHHHHHHH......O
 9|............hOO...HHHHHHHHHHHHH...OOh
10|............hhhOOOHHHHHHHHHHHHHOOOhhh
11|............hhhhhhOOOOOOOOOOOOOhhhhhh
12|.............hhhhhhhhhhhhhhhhhhhhhhh
""")
CORSARIO_TRONCO = grade(LCo, """
  |01234567890123456789012345678901234567890123
21|...................WW....CCCC
22|..................WWWWOCCCCCCCc
23|.................WWWWWOCC^CCCCCc
24|.................WWWWOuCCCCCCCCc
25|.................CWWWOCCCCCCCCCc
26|.................CCWWOuCCCCCCCCc
27|.................CCCWOCCCCCCCCcc
28|..............VVVVCCCCCCCCCCCCc
29|..............VOVVCCCCCCCCCCCCc
30|..............VVVVCCCCCCCCCCCcc
31|.................SSSSSSSSSSSSS
32|..................LLOOLLLLLLLL
33|..................LLOOLLLLLLLL
34|.................CCCCC....CCCCCC
35|................CCCCCC....CCCCCCC
36|................CCCCC.....CCCCCCCc
37|................CCCC......CCCCCCCc
38|................ccc.......CCCCCCCCc
39|..........................CCCCCCCCc
40|...........................cccccccc
""")
CORSARIO_PERNAS = grade(LCo, """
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
CORSARIO_BOTAS = grade(LCo, """
  |01234567890123456789012345678901234567890123
37|................FFFFFFF..ffffff
38|................FFFFFFF..ffffff
39|................BBBBBB....nnnnnn
40|................BBBBB......nnnnn
41|................BBBBB......nnnnn
42|...............BBBBBBB....nnnnnnn
43|...............BBOBBB......nnOnnn
44|..............BBBBBBB.....nnnnnnn
45|.............BBBBBBBB....nnnnnnnn
46|............BB^BBBBBB...nnnnnnnnn
47|............#########...#########
""")
CORSARIO_LUVA = grade(LCo, """
  |01234567890123456789012345678901234567890123
28|...........GGGV
29|...........GOGV
30|...........gGGV
31|...........GGgV
""")
CORSARIO_CAPA = grade(LCo, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKK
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
33|...............................KKKKKKKKk
34|...............................KKKKKKKKKk
35|...............................KKKKKKKKKk
36|..............................KKKKKKKKKKk
37|..............................KKKKKKKKKKKk
38|..............................KKKKKKKKKKKk
39|..............................OOOOOOOOOOOO
""")
CORSARIO = Conjunto('corsario', 'Corsário', 'couro', 6, CORSARIO_CABECA, CORSARIO_TRONCO, CORSARIO_PERNAS,
                    sapatos('c6_bota', 'c6_bota2', ('couro_esc', 0)), CORSARIO_LUVA, CORSARIO_BOTAS, CORSARIO_CAPA,
                    esconde_ate=13,
                    nomes={'cabeca': 'Tricórnio do corsário', 'peito': 'Casaco de capitão', 'botas': 'Botas de cano dobrado',
                           'capa': 'Capa do capitão'})

# =================================================================================================
# Nômade das Dunas (turbante, véu, mantos de areia e couro)
# =================================================================================================
mat('c7_turbante', 'areia', 3, 'fios'); mat('c7_turbante2', 'areia', 2, 'fios'); mat('c7_veu', 'serpe', 3)
mat('c7_veu2', 'serpe', 2); mat('c7_manto', 'areia', 3, 'pregas'); mat('c7_manto2', 'areia', 2, 'pregas')
mat('c7_couro', 'couro', 2); mat('c7_couro2', 'couro', 1); mat('c7_faixa', 'serpe', 3, 'pregas'); mat('c7_faixa2', 'serpe', 2)
mat('c7_enfaixe', 'linho', 2, 'fios'); mat('c7_calca', 'areia', 2, 'pregas'); mat('c7_calca2', 'areia', 1, 'pregas')
mat('c7_bota', 'couro', 2); mat('c7_bota2', 'couro', 1); mat('c7_capa', 'areia', 2, 'pregas')
mat('c7_capa2', 'areia', 1, 'pregas'); mat('c7_barra', 'serpe', 3, contato=set())
LN = {'T': 'c7_turbante', 't': 'c7_turbante2', 'V': 'c7_veu', 'v': 'c7_veu2', 'M': 'c7_manto', 'm': 'c7_manto2',
      'Z': 'c7_couro', 'z': 'c7_couro2', 'S': 'c7_faixa', 's': 'c7_faixa2', 'W': 'c7_enfaixe', 'P': 'c7_calca',
      'p': 'c7_calca2', 'B': 'c7_bota', 'b': 'c7_bota2', 'K': 'c7_capa', 'k': 'c7_capa2', 'Q': 'c7_barra',
      'G': ('cristal', 3), 'o': ('ouro', 3), 'f': 'mao', '^': ('areia', 4), '#': ('couro_esc', 0)}

NOMADE_CABECA = grade(LN, """
  |01234567890123456789012345678901234567890123
 5|......................TTTTT
 6|....................TTTTTTTTt
 7|..................TTTTTTTTTTTt
 8|.................TTTTTTTTTTTTTt
 9|................TTTTTTTTTTTTTTTt
10|................TTTTTTTTTTTTTTTTt
11|...............TTTTTTTTTTTTTTTTTt
12|...............TToGoTTTTTTTTTTTTt
13|...............tt.......TTTTTTTTt
14|.......................TTTTTTTTt
15|.......................TTTTTTTTTt
16|.......................TTTTTTTTTt
17|..............VVVVVVVVVTTTTTTTtt
18|..............VVVVVVVVVVTTTTTt.tt
19|...............VVVVVVVVVTTTTt..tt
20|................VVVVVVVVTTTt....t
21|.................vvvvvvv
""")
NOMADE_TRONCO = grade(LN, """
  |01234567890123456789012345678901234567890123
21|........................ZZZZZ
22|...................MMMZZZZZZZZ
23|..................MMMZZZ^ZZZZZZz
24|.................MMMMZZZZZZZZZZz
25|.................MMMMzZZZZZZZZZz
26|.................MMoMMzzzzzzzzzz
27|.................MMMMMMMMMMMMMmm
28|..............WWWWMMMMMMMMMMMmm
29|..............WWWWMMMMMMMMMMMmm
30|..............WWWWMMMMMMMMMMmm
31|.................SSSSSSSSSSSSS
32|.................SSoSSoSSSSSSs
33|..................SSSSSSSSSSSS
34|................MMMMMMM..MMMMMMm
35|...............MMMMMMMM...MMMMMMm
36|...............MMMMMMM....MMMMMMm
37|................MMMMMM.....MMMMMm
38|................mmmmm......mmmmm
""")
NOMADE_PERNAS = grade(LN, """
  |01234567890123456789012345678901234567890123
34|...................PPPPPp
35|...................PPPPPPPPPPP
36|..................PPPPPPpppppp
37|.................PPPPPPPP.pppppp
38|................PPPPPPPP..pppppp
39|...............PPPPPPPP...ppppppp
40|...............PPPPPPP.....pppppp
41|................PPPPP......pppppp
42|...............PPPPPP.....pppppp
43|...............PPPPPP......pppppp
""")
NOMADE_BOTAS = grade(LN, """
  |01234567890123456789012345678901234567890123
41|................BWBWB......bWbWb
42|...............BBWBWBB....bbWbWbb
43|...............BWBWBB......bWbWbb
44|..............BBBBBBB.....bbbbbbb
45|.............BBBBBBBB....bbbbbbbb
46|............BBBBBBBBB...bbbbbbbbb
47|............#########...#########
""")
NOMADE_LUVA = grade(LN, """
  |01234567890123456789012345678901234567890123
28|...........ffWW
29|...........ffWW
30|...........ffWW
31|...........ffWW
""")
NOMADE_CAPA = grade(LN, """
  |01234567890123456789012345678901234567890123
21|..........................KKKK
22|...........................KKKKK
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
37|..............................KKKKKKKKKKKkk
38|..............................KKKKKKKKKKKKk
39|..............................QQQQQQQQQQQQQ
40|..............................Q.Q.Q.Q.Q.Q.Q
""")
NOMADE = Conjunto('nomade', 'Nômade das Dunas', 'couro', 7, NOMADE_CABECA, NOMADE_TRONCO, NOMADE_PERNAS,
                  sapatos('c7_bota', 'c7_bota2'), NOMADE_LUVA, NOMADE_BOTAS, NOMADE_CAPA, esconde_ate=48,
                  nomes={'cabeca': 'Turbante com véu', 'peito': 'Mantos do deserto', 'botas': 'Botas enfaixadas',
                         'capa': 'Capa das dunas'})

COURO = [BATEDOR, RASTREADOR, LOBO, SERPE, CACADOR, CORSARIO, NOMADE]

if __name__ == '__main__':
    from armas import ARCO
    print(folha([completo(c) for c in COURO], caminho_previa('couro.png'), zoom=6))
