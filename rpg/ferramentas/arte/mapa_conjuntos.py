"""As peças dos 21 conjuntos no herói do mapa (16x20, de frente).

Cada conjunto tem a sua legenda: 'X': 'rampa:base' (sombreado), 'rampa:base:textura' ou
'rampa=i' (tom fixo). As letras 's' (pele) e 'k' (o tom mais escuro) valem em todos.
'esconde' é a linha acima da qual a cabeça esconde o cabelo.
"""

# Moldes das linhas (o peito vai da linha 11 à 18; as botas, da 18 à 19).
PLACAS = """
11|....PPPPPPPP....
12|.PPPPSSSSSSPPPP.
13|.pOOPSSSSSSPOOp.
14|..PPPSSSSSSPPP..
15|..PPCCCOOCCCPP..
16|....PPSSSSPP....
17|....PPP..PPP....
"""

COURO = """
11|....SSSSSSSS....
12|..PPPPSSSSPPPP..
13|..PPPPPSSPPPPP..
14|..PPPPPPPPPPPP..
15|..ssCCCOOCCCss..
16|....KKKKKKKK....
17|....KKK..KKK....
"""

TECIDO = """
11|....OOOOOOOO....
12|..PPPPPSSPPPPP..
13|.PPPPPPOOPPPPPP.
14|.PPPPPPPPPPPPPP.
15|..ssCCCOOCCCss..
16|...PPPPPPPPPP...
17|...PPPPPPPPPP...
18|...PPPPPPPPPP...
"""

BOTAS = """
18|....BBB..BBB....
19|...BBBB..BBBB...
"""

CAPA = """
11|...QQQQQQQQQQ...
12|..QQQQQQQQQQQQ..
13|.QQQQQQQQQQQQQQ.
14|.QQQQQQQQQQQQQQ.
15|.QQQQQQQQQQQQQQ.
16|.QQQQQQQQQQQQQQ.
17|.QQQQQQQQQQQQQQ.
18|..qqqqqqqqqqqq..
"""

CONJUNTOS = {
    # ---- Placas ---------------------------------------------------------------------------
    'vanguarda': dict(
        cores={'P': 'ferro:2', 'p': 'ferro=1', 'S': 'gambao:2', 'O': 'ouro:2', 'C': 'couro:2', 'M': 'malha:2:aneis',
               'F': 'palha:3', 'B': 'couro:2', 'b': 'ferro:3', 'Q': 'verde:2:pregas', 'q': 'palha:2'},
        esconde=5,
        cabeca="""
 0|...........FF...
 1|....PPPPPPPF....
 2|...PPPPPPPPPF...
 3|..PPPPPPPPPPPP..
 4|..OOOOOOOOOOOO..
 5|.PPPPPPPPPPPPPP.
""",
        peito="""
11|....MMMMMMMM....
12|.PPPPSSSSSSPPPP.
13|.pOOPSOSSOSPOOp.
14|..MMPSSSSSSPMM..
15|..PPCCCOOCCCPP..
16|....MMSSSSMM....
17|....MMM..MMM....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'cavaleiro': dict(
        cores={'P': 'aco:2', 'p': 'aco=1', 'k': 'aco=0', 'S': 'tabardo:2', 'O': 'ouro:2', 'C': 'couro:2',
               'R': 'vermelho:2', 'B': 'aco:2', 'b': 'ouro:2', 'Q': 'vermelho:2:pregas', 'q': 'ouro:2'},
        esconde=11,
        cabeca="""
 0|......RRR.......
 1|....PPRRRPPP....
 2|...PPPPPPPPPP...
 3|..PPPPPPPPPPPP..
 4|..PPPPPPPPPPPP..
 5|..PPPPPPPPPPPP..
 6|..PPOOOOOOOOPP..
 7|..PPkkkkkkkkPP..
 8|..PPPPPkPPPPPP..
 9|...PPPPkPPPPP...
10|....PPPPPPPP....
""",
        peito="""
11|....PPPPPPPP....
12|.PPPPSSSSSSPPPP.
13|.pOOPSSOOSSPOOp.
14|..PPPSSOOSSPPP..
15|..PPCCCOOCCCPP..
16|....PPSSSSPP....
17|....PPP..PPP....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'lunar': dict(
        cores={'P': 'prata:2', 'p': 'prata=1', 'k': 'noite=0', 'S': 'noite:2', 'O': 'luar:2', 'L': 'luar:2',
               'C': 'couro_esc:2', 'B': 'prata:2', 'b': 'luar:2', 'Q': 'noite:2:pregas', 'q': 'prata:3'},
        esconde=11,
        cabeca="""
 0|..L..........L..
 1|..LL.PPPPPP.LL..
 2|...LPPPPPPPPL...
 3|..PPPPPPPPPPPP..
 4|..PPPPPPPPPPPP..
 5|..PPPPPLLPPPPP..
 6|..PPPPPPPPPPPP..
 7|..PPkkkkkkkkPP..
 8|..PPPPPkkPPPPP..
 9|...PPPPkkPPPP...
10|....PPPPPPPP....
""",
        peito="""
11|....PPPPPPPP....
12|.PPPPSSSSSSPPPP.
13|.pOOPSSLLSSPOOp.
14|..PPPSLSSSSPPP..
15|..PPCCCOOCCCPP..
16|....PPSSSSPP....
17|....PPP..PPP....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'solar': dict(
        cores={'P': 'ouro:2', 'p': 'ouro=1', 'k': 'carvao=1', 'S': 'alvo:2', 'O': 'ouro:3', 'R': 'vermelho:2',
               'C': 'vermelho:1', 'B': 'ouro:2', 'b': 'alvo:2', 'Q': 'alvo:2:pregas', 'q': 'vermelho:2'},
        esconde=11,
        cabeca="""
 0|....O..OO..O....
 1|...OOPPPPPPOO...
 2|...PPPPPPPPPP...
 3|..PPPPPPPPPPPP..
 4|..PPPPPPPPPPPP..
 5|..PPPPPkkPPPPP..
 6|..PPPPPkkPPPPP..
 7|..PPkkkkkkkkPP..
 8|..PPPPPkkPPPPP..
 9|...PPPPPPPPPP...
10|....PPPPPPPP....
""",
        peito="""
11|....PPPPPPPP....
12|.PPPPSSSSSSPPPP.
13|.pOOPSSRRSSPOOp.
14|..PPPSRRRRSPPP..
15|..PPCCCRRCCCPP..
16|....PPSRRSPP....
17|....PPP..PPP....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'dragonario': dict(
        cores={'P': 'dragao:3:escamas', 'p': 'dragao=1', 'k': 'carvao=0', 'S': 'carvao:2', 'O': 'osso:2',
               'D': 'dragao:2', 'C': 'carvao:3', 'E': 'brasa:2', 'B': 'dragao:2', 'b': 'osso:2',
               'Q': 'dragao:2:pregas', 'q': 'osso:1'},
        esconde=7,
        cabeca="""
 0|.D............D.
 1|.DD..OOOOOO..DD.
 2|..DDOOOOOOOODD..
 3|..OOkkOOOOkkOO..
 4|..OOOOOOOOOOOO..
 5|..OOOOOOOOOOOO..
 6|..OkOkOkOkOkOO..
 7|..OO........OO..
 8|..DD........DD..
 9|...D........D...
""",
        peito="""
11|....PPPPPPPP....
12|OPPPPPSSSSPPPPPO
13|.pPPPSSSSSSPPPp.
14|..PPPPSEESPPPP..
15|..PPCCCOOCCCPP..
16|....PPPPPPPP....
17|....PPP..PPP....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'bosque': dict(
        cores={'P': 'bronze:2', 'p': 'bronze=1', 'A': 'osso:2', 'S': 'musgo:3', 'O': 'folha:3', 'L': 'folha:3',
               'C': 'couro:2', 'B': 'bronze:2', 'b': 'madeira:3', 'Q': 'folha:2:pregas', 'q': 'folha:3'},
        esconde=6,
        cabeca="""
 0|.A..A......A..A.
 1|.AA.A......A.AA.
 2|..AAAPPPPPPAAA..
 3|..PPPPPPPPPPPP..
 4|..PPPPPPPPPPPP..
 5|..PPLLPPPPLLPP..
 6|..PP........PP..
 7|..PP........PP..
 8|...P........P...
""",
        peito="""
11|....SSSSSSSS....
12|.LPPPSSSSSSPPPL.
13|.pLLPPSSSSPPLLp.
14|..PPPPPSSPPPPP..
15|..PPCCCOOCCCPP..
16|....LSSSSSSL....
17|....PPP..PPP....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'obsidiana': dict(
        cores={'P': 'obsidiana:3', 'p': 'obsidiana=1', 'k': 'obsidiana=0', 'S': 'couro_esc:2', 'E': 'brasa:2',
               'O': 'osso:2', 'C': 'carvao:2', 'B': 'obsidiana:3', 'b': 'brasa:1', 'Q': 'carvao:2:pregas',
               'q': 'brasa:1'},
        esconde=11,
        cabeca="""
 0|..P..........P..
 1|..PP.PPPPPP.PP..
 2|...PPPPPPPPPP...
 3|..PPPPPPPPPPPP..
 4|..PPPPPPPPPPPP..
 5|..PPPPPPPPPPPP..
 6|..PPPPPPPPPPPP..
 7|..PPEEPPPPEEPP..
 8|..PPPPPPPPPPPP..
 9|...PPkPkkPkPP...
10|....PPPPPPPP....
""",
        peito="""
11|....PPPPPPPP....
12|.PPPPPEPPPPPPPP.
13|.pPPPPPEPPPPPPp.
14|..PPPPEPPEPPPP..
15|..PPCCCEECCCPP..
16|....PPPEPPPP....
17|....PPP..PEP....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),

    # ---- Couro ----------------------------------------------------------------------------
    'batedor': dict(
        cores={'B': 'ferrugem:2', 'k': 'ferrugem=0', 'W': 'alvo:2', 'T': 'ferrugem:1', 'P': 'cru:2',
               'S': 'linho:2', 'O': 'ouro:3', 'C': 'couro:2', 'K': 'calca:3', 'b': 'linho:2', 'V': 'couro:2',
               'Q': 'couro:2:pregas', 'q': 'cru:2'},
        esconde=5,
        cabeca="""
 1|....BBBBBBBB....
 2|...BBBBBBBBBB.W.
 3|..BBBBBBBBBBBWW.
 4|..BkBBkBBkBBBBT.
 5|.............TT.
""",
        peito="""
11|....PPPPPPPP....
12|..PPPPSSSSCPPP..
13|..PPPPPSSCPPPP..
14|..PPPPPPCPPPPP..
15|..ssCCCCOCCCss..
16|....KKKKKKKK....
17|....KKK..KKK....
""",
        botas="""
18|....bbb..bbb....
19|...VVVV..VVVV...
""",
    ),
    'rastreador': dict(
        cores={'V': 'musgo:3', 'M': 'couro_esc:3', 'P': 'couro:2', 'S': 'couro_esc:2', 'O': 'ferro:3',
               'C': 'couro_esc:3', 'K': 'couro_esc:2', 'B': 'couro_esc:3', 'b': 'couro:2', 'Q': 'musgo:2:pregas',
               'q': 'musgo:3'},
        esconde=11,
        cabeca="""
 1|.....VVVVVV.....
 2|....VVVVVVVV....
 3|...VVVVVVVVVV...
 4|..VVVVVVVVVVVV..
 5|..VVVVVVVVVVVV..
 6|..VVV......VVV..
 7|..VV........VV..
 8|..VV........VV..
 9|..VVMMMMMMMMVV..
10|..VVMMMMMMMMVV..
11|...VV......VV...
""",
        peito="""
11|....SSSSSSSS....
12|..PPPPSSSSPPPP..
13|..PPCPPSSPPCPP..
14|..PPPPPPPPPPPP..
15|..ssCCCOOCCCss..
16|....KKKKKKKK....
17|....KKK..KKK....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'lobo': dict(
        cores={'W': 'lobo:3:pelo', 'w': 'osso:3', 'n': 'carvao=1', 'k': 'carvao=0', 'P': 'couro_esc:3',
               'm': 'lobo:4', 'Y': 'brasa:2', 'r': 'coral=2',
               'L': 'lobo:3:pelo', 'S': 'carvao:2', 'O': 'osso:2', 'C': 'carvao:3', 'K': 'couro_esc:2',
               'B': 'couro_esc:3', 'b': 'lobo:3', 'Q': 'lobo:2:pelo', 'q': 'lobo:3'},
        esconde=11,
        cabeca="""
 0|..W..........W..
 1|..WrW......WrW..
 2|..WWWWWWWWWWWW..
 3|..WYWWWWWWWWYW..
 4|..WWWWWmmWWWWW..
 5|..WWWWmnnmWWWW..
 6|..WWwWWmmWWwWW..
 7|..WW........WW..
 8|..WW........WW..
 9|..WW........WW..
10|...W........W...
""",
        peito="""
11|...LLLLLLLLLL...
12|.LLLLLLLLLLLLLL.
13|.LLLLPSSSSPLLLL.
14|..PPPPPSSPPPPP..
15|..ssCCCOOCCCss..
16|....KKKKKKKK....
17|....KKK..KKK....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'serpe': dict(
        cores={'S': 'serpe:3:escamas', 'F': 'membrana:3', 'o': 'ouro:3', 'P': 'serpe:3:escamas',
               'D': 'couro_esc:2', 'O': 'ouro:3', 'C': 'couro:2', 'K': 'couro_esc:2', 'B': 'couro_esc:3',
               'b': 'serpe:2', 'Q': 'membrana:2:pregas', 'q': 'membrana:3'},
        esconde=11,
        cabeca="""
 0|......F.F.......
 1|.....FSFSFS.....
 2|....SSSSSSSS....
 3|...SSSSSSSSSS...
 4|..SSSSSSSSSSSS..
 5|..SSoSSSSSSoSS..
 6|..SSS......SSS..
 7|..SS........SS..
 8|..SS........SS..
 9|...S........S...
""",
        peito="""
11|....DDDDDDDD....
12|..PPPPDDDDPPPP..
13|..PPPPPDDPPPPP..
14|..DDPPPPPPPPDD..
15|..ssCCCOOCCCss..
16|....KKKKKKKK....
17|....KKK..KKK....
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'cacador': dict(
        cores={'C': 'carvao:3', 'O': 'osso:2', 'P': 'dragao:3:escamas', 'S': 'carvao:2', 'G': 'ouro:3',
               'K': 'carvao:2', 'B': 'dragao:2', 'b': 'ouro:2', 'Q': 'dragao:2:pregas', 'q': 'ouro:2'},
        esconde=11,
        cabeca="""
 0|..O..........O..
 1|..OO.CCCCCC.OO..
 2|...OCCCCCCCCO...
 3|..CCCCCCCCCCCC..
 4|..CCCCCCCCCCCC..
 5|..CCCCCCCCCCCC..
 6|..CCC......CCC..
 7|..CC........CC..
 8|..CC........CC..
 9|..CC........CC..
10|...CC......CC...
""",
        peito="""
11|....SSSSSSSS....
12|..PPPPSSSSPPPP..
13|..PPPPPSSPPPPP..
14|..PPPPPPPPPPPP..
15|..ssSSSGGSSSss..
16|...PPPKKKKPPP...
17|...PPKK..KKPP...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'corsario': dict(
        cores={'C': 'carvao:3', 'O': 'ouro:3', 'R': 'vermelho:3', 'P': 'vinho:3', 'S': 'linho:2',
               'G': 'ouro:3', 'K': 'carvao:2', 'L': 'couro:2', 'B': 'carvao:3', 'b': 'couro:2',
               'Q': 'carvao:2:pregas', 'q': 'vinho:3'},
        esconde=5,
        cabeca="""
 1|.....CCCCCC.R...
 2|....CCCCCCCCRR..
 3|..CCCCCCCCCCCCR.
 4|.OCCCCCCCCCCCCO.
 5|..OOOOCCCCOOOO..
 6|......OOOO......
""",
        peito="""
11|....PPPPPPPP....
12|..PPPPSSSSPPPP..
13|..PPPGSSSSGPPP..
14|..PPPPSSSSPPPP..
15|..ssPLLGGLLPss..
16|...PPPKKKKPPP...
17|...PPKK..KKPP...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'nomade': dict(
        cores={'A': 'areia:2', 'a': 'areia=1', 'T': 'serpe:3', 'P': 'areia:2:pregas', 'S': 'serpe:3',
               'O': 'ouro:3', 'C': 'serpe:2', 'K': 'areia:2', 'B': 'couro:2', 'b': 'linho:2',
               'Q': 'areia:2:pregas', 'q': 'serpe:3'},
        esconde=11,
        cabeca="""
 0|.....AAAAAA.....
 1|....AAAAAAAA....
 2|...AaAAAAaAAA...
 3|..AAAaAAAAaAAA..
 4|..AAAAaAAAAaAA..
 5|..AAAAAAAAAAAA..
 6|..AAA......AAA..
 7|..AA........AA..
 8|..AA........AA..
 9|..AATTTTTTTTAA..
10|...ATTTTTTTTA...
""",
        peito="""
11|....SSSSSSSS....
12|..PPPPPSSPPPPP..
13|.PPPPPPPPPPPPPP.
14|.PPPPPPPPPPPPPP.
15|..ssCCCOOCCCss..
16|...PPPPPPPPPP...
17|...PPPP..PPPP...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),

    # ---- Tecido ---------------------------------------------------------------------------
    'alquimista': dict(
        cores={'C': 'carvao:3', 'G': 'couro:2', 'c': 'cristal:3', 'P': 'serpe:3', 'S': 'couro:3',
               'O': 'ouro:3', 'K': 'couro_esc:2', 'L': 'couro_esc:3', 'B': 'couro:2', 'b': 'couro_esc:3',
               'Q': 'couro:2:pregas', 'q': 'couro:3'},
        esconde=4,
        cabeca="""
 0|.....CCCCCC.....
 1|.....CCCCCC.....
 2|.....CCCCCC.....
 3|.....GcGGcG.....
 4|..CCCCCCCCCCCC..
""",
        peito="""
11|....PPPPPPPP....
12|..PPPPSSSSPPPP..
13|.PPPPPSSSSPPPPP.
14|.PPPPPSSSSPPPPP.
15|..ssLLSSSSLLss..
16|...PPPSSSSPPP...
17|...PPKK..KKPP...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'viajante': dict(
        cores={'F': 'feltro:3', 'R': 'vermelho:3', 'A': 'couro:2', 'P': 'anil:3', 'S': 'palha:3',
               'O': 'ouro:3', 'C': 'couro:2', 'K': 'couro_esc:2', 'B': 'couro:2', 'b': 'couro:3',
               'Q': 'feltro:2:pregas', 'q': 'anil:3'},
        esconde=5,
        cabeca="""
 1|......FFFF..R...
 2|.....FFFFFF.R...
 3|....AAAAAAAAR...
 4|.FFFFFFFFFFFFFF.
 5|..FFFFFFFFFFFF..
""",
        peito="""
11|....SSSSSSSS....
12|..PPPPOSSOPPPP..
13|.PPPPPOSSOPPPPP.
14|.PPPPPOPPOPPPPP.
15|..ssCCCOOCCCss..
16|...PPPOPPOPPP...
17|...PPKK..KKPP...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'sabio': dict(
        cores={'P': 'purpura:2', 'O': 'ouro:3', 'S': 'linho:2', 'C': 'ouro:2', 'B': 'purpura:2',
               'b': 'ouro:2', 'Q': 'purpura:2:pregas', 'q': 'ouro:2', 'R': 'purpura:2:pregas'},
        esconde=5,
        cabeca="""
 0|..........PP....
 1|.........PPP....
 2|.......PPPP.....
 3|.....PPPPPPP....
 4|....OOOOOOOO....
 5|.PPPPPPPPPPPPPP.
""",
        peito="""
11|....OOOOOOOO....
12|..PPPPOSSOPPPP..
13|.PPPPPOSSOPPPPP.
14|.PPPPPOSSOPPPPP.
15|..ssCCCOOCCCss..
16|...RRRRSSRRRR...
17|...RRRRSSRRRR...
18|...RRRRSSRRRR...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'oraculo': dict(
        cores={'V': 'celeste:3', 'O': 'ouro:3', 'P': 'celeste:3', 'S': 'alvo:3', 'C': 'ouro:2',
               'R': 'celeste:3:pregas', 'B': 'ouro:2', 'Q': 'celeste:2:pregas', 'q': 'ouro:2'},
        esconde=11,
        cabeca="""
 1|.....VVVVVV.....
 2|....VVVVVVVV....
 3|...VVVVVVVVVV...
 4|..VVOOOOOOOOVV..
 5|..VVVVVVVVVVVV..
 6|..VVV......VVV..
 7|..VV........VV..
 8|..VV........VV..
 9|.VVV........VVV.
10|.VV..........VV.
11|.VV..........VV.
12|.V............V.
""",
        peito="""
11|....OOOOOOOO....
12|..PPPPSSSSPPPP..
13|.PPPPPSSSSPPPPP.
14|.PPPPPSSSSPPPPP.
15|..ssCCCOOCCCss..
16|...RRRSSSSRRR...
17|...RRRSSSSRRR...
18|...RRRSSSSRRR...
""",
        botas="""
19|...sBss..ssBs...
""",
    ),
    'arquimago': dict(
        cores={'P': 'prata:3', 'c': 'cristal:3', 'E': 'estelar:2:estrelas', 'S': 'prata:3', 'O': 'prata:3',
               'C': 'membrana:3', 'B': 'estelar:3', 'b': 'prata:2', 'Q': 'estelar:2:estrelas', 'q': 'prata:3'},
        esconde=2,
        cabeca="""
 0|....P..PP..P....
 1|....PcPPPPcP....
 2|....PPPPPPPP....
""",
        peito="""
11|....EEEEEEEE....
12|..EEEEOSSOEEEE..
13|.EEEEEOSSOEEEEE.
14|.EEEEEOSSOEEEEE.
15|..ssCCCOOCCCss..
16|...EEEEOOEEEE...
17|...EEEEOOEEEE...
18|...EEEEOOEEEE...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'crepusculo': dict(
        cores={'C': 'carvao:3', 'M': 'osso:2', 'k': 'carvao=0', 'P': 'membrana:3', 'S': 'carvao:2',
               'O': 'prata:3', 'G': 'purpura:3', 'R': 'membrana:2:pregas', 'B': 'carvao:3', 'b': 'prata:2',
               'Q': 'carvao:2:pregas', 'q': 'purpura:3'},
        esconde=11,
        cabeca="""
 1|.....CCCCCC.....
 2|....CCCCCCCC....
 3|...CCCCCCCCCC...
 4|..CCCCCCCCCCCC..
 5|..CCCCCCCCCCCC..
 6|..CCMMMMMMMMCC..
 7|..CCMkkMMkkMCC..
 8|..CCMMMMMMMMCC..
 9|..CCCMMMMMMCCC..
10|...CCCMMMMCCC...
11|......MMMM......
12|.......MM.......
""",
        peito="""
11|....SSSSSSSS....
12|..PPPPSSSSPPPP..
13|.PPPPPPSSPPPPPP.
14|.PPPPPPSSPPPPPP.
15|..ssGGGOOGGGss..
16|...RRRRRRRRRR...
17|...RRRRRRRRRR...
18|...RRRRRRRRRR...
""",
        botas="""
18|....bbb..bbb....
19|...BBBB..BBBB...
""",
    ),
    'monge': dict(
        cores={'P': 'palha:2', 'p': 'palha=1', 'R': 'vermelho:2', 'A': 'acafrao:3', 'S': 'feltro:3',
               'O': 'linho:2', 'C': 'feltro:3', 'K': 'linho:2', 'B': 'palha:2', 'b': 'corda:2',
               'Q': 'feltro:2:pregas', 'q': 'acafrao:3'},
        esconde=5,
        cabeca="""
 1|.......RR.......
 2|......PPPP......
 3|....PPPPPPPP....
 4|..PPPPPPPPPPPP..
 5|.pppppppppppppp.
""",
        peito="""
11|....AAAAAAAA....
12|..AAAASSAAAAAA..
13|.AAAAAASSAAAAAA.
14|.AAAAAAASSAAAAA.
15|..ssCCCCCCCCss..
16|...AAAAAAAAAA...
17|....KKK..KKK....
""",
        botas="""
18|....bbb..bbb....
19|...sBss..ssBs...
""",
    ),
}

# As armas, na grade da tela inteira (20x22; o corpo começa em x=2, y=2): nas costas, com a ponta
# para cima à esquerda da cabeça; as adagas aparecem sobre os dois ombros e o grimório pende do cinto.
ARMAS = {
    'forcado': dict(cores={'Y': 'ferro:3', 'X': 'madeira:2'}, atras="""
 0|Y.Y.Y
 1|Y.Y.Y
 2|YYYYY
 3|..X
 4|..X
 5|..X
 6|..X
 7|..X
 8|..X
 9|..X
10|..X
11|..X
12|..X
13|..X
14|..X
15|..X
16|..X
17|..X
18|..X
"""),
    'espada': dict(cores={'Q': 'ouro:3', 'Z': 'couro:2', 'Y': 'aco:3'}, atras="""
 1|..Q
 2|..Z
 3|..Z
 4|.QQQ
 5|..Y
 6|..Y
 7|..YY
 8|...Y
 9|...Y
10|...Y
"""),
    'lanca': dict(cores={'Y': 'aco:3', 'R': 'vermelho:2', 'X': 'madeira:2'}, atras="""
 0|..Y
 1|.YYY
 2|.YYY
 3|..Y
 4|.RRR
 5|..X
 6|..X
 7|..X
 8|..X
 9|..X
10|..X
11|..X
12|..X
13|..X
14|..X
15|..X
16|..X
17|..X
18|..X
"""),
    'machado': dict(cores={'Y': 'ferro:3', 'X': 'madeira:2'}, atras="""
 0|...X
 1|.YYX
 2|YYYX
 3|YYYX
 4|.YYX
 5|...X
 6|...X
 7|...X
 8|...X
 9|...X
10|...X
"""),
    'martelo': dict(cores={'Y': 'ferro:2', 'O': 'ouro:3', 'X': 'madeira:2'}, atras="""
 0|YYYYY
 1|YOOOY
 2|YYYYY
 3|...X
 4|...X
 5|...X
 6|...X
 7|...X
 8|...X
 9|...X
10|...X
"""),
    'arco': dict(cores={'X': 'madeira:3', 'c': 'linho=3'}, atras="""
 2|...X
 3|..Xc
 4|.X.c
 5|.X.c
 6|.X.c
 7|.X.c
 8|.X.c
 9|.X.c
10|.X.c
11|.X.c
12|.X.c
13|.X.c
14|.X.c
15|.X.c
16|..Xc
17|...X
"""),
    'besta': dict(cores={'Y': 'ferro:3', 'X': 'madeira:2', 'c': 'linho=3'}, atras="""
 1|YY.YY
 2|.YYY
 3|.cXc
 4|..X
 5|..X
 6|..X
 7|..X
 8|..X
 9|..X
"""),
    'adagas': dict(cores={'Y': 'aco:3', 'Q': 'ouro:3', 'Z': 'couro_esc:2'}, atras="""
 9|...Q............Q
10|...Z............Z
11|...Z............Z
12|..QQQ..........QQQ
"""),
    'cajado': dict(cores={'c': 'cristal:3', 'X': 'madeira:2', 'Q': 'ouro:3'}, atras="""
 0|.ccc
 1|.ccc
 2|.ccc
 3|.QXQ
 4|..X
 5|..X
 6|..X
 7|..X
 8|..X
 9|..X
10|..X
11|..X
12|..X
13|..X
14|..X
15|..X
16|..X
17|..X
18|..X
19|..X
"""),
    'cetro': dict(cores={'Q': 'ouro:3', 'c': 'gema:3', 'Y': 'ouro:2'}, atras="""
 1|.QQQ
 2|.QcQ
 3|.QQQ
 4|..Q
 5|..Y
 6|..Y
 7|..Y
 8|...Y
 9|...Y
10|...Y
"""),
    'grimorio': dict(cores={'L': 'purpura:2', 'O': 'ouro:3', 'p': 'linho=3', 'C': 'ferro=3'}, frente="""
15|...............C
16|...............CLLL
17|................LOL
18|................LLL
19|................ppp
"""),
}
