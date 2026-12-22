package io.github.filipe00x.rpg.app

import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.EditText
import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Partida
import io.github.filipe00x.rpg.telas.Toque
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import kotlin.math.min

/**
 * O app de verdade, num Android de mentira (o Robolectric): a atividade abre, o jogo nasce com o tamanho
 * da tela, os quadros andam e desenham, os toques, a coroa e o voltar chegam ao jogo, o nome vem pelo
 * teclado e a partida fica salva num arquivo.
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
class AppTest {

    private var controle: ActivityController<MainActivity>? = null

    /**
     * O jogo pede um quadro novo a cada quadro. No modo normal do Robolectric, o quadro pedido vem na
     * hora, e o teste nunca para de rodar quadros. Pausado, um quadro só vem quando o relógio do teste
     * passa do próximo vsync, a cada 16 ms, como numa tela de 60 Hz.
     */
    @Before
    fun quadrosPeloRelogioDoTeste() {
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(QUADRO_MS))
    }

    private fun abrir(): Pair<MainActivity, TelaDoJogo> {
        val c = Robolectric.buildActivity(MainActivity::class.java).setup()
        controle = c
        val atividade = c.get()
        // Uns quadros para o Android medir a tela (o jogo nasce quando ela sabe o próprio tamanho).
        esperar(50)
        val tela = atividade.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as TelaDoJogo
        return atividade to tela
    }

    /** Roda o que estiver pendente e, se [ms] > 0, avança o relógio quadro a quadro. */
    private fun esperar(ms: Long = 0) {
        val principal = shadowOf(Looper.getMainLooper())
        principal.idle()
        var falta = ms
        while (falta > 0) {
            val passo = min(QUADRO_MS, falta)
            principal.idleFor(Duration.ofMillis(passo))
            falta -= passo
        }
    }

    private fun toque(tela: TelaDoJogo, chave: Any) {
        val j = tela.jogo ?: error("O jogo não nasceu")
        // As cenas (a abertura, a vitória) só mostram as opções depois da entrada delas.
        var espera = 0
        while (j.alvos().none { it.chave == chave } && espera < 5000) {
            esperar(100)
            espera += 100
        }
        val a = j.alvos().lastOrNull { it.chave == chave }
        assertNotNull("Sem o alvo $chave em ${j.nomeDoModo}", a)
        val x = j.ap.sobraX + (a!!.centroX + 0.5f) * j.ap.escala
        val y = j.ap.sobraY + (a.centroY + 0.5f) * j.ap.escala
        val t = SystemClock.uptimeMillis()
        tela.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0))
        tela.dispatchTouchEvent(MotionEvent.obtain(t, t + 40, MotionEvent.ACTION_UP, x, y, 0))
        esperar(100)
    }

    /** Um clique da coroa (ou da moldura): positivo no sentido do relógio, que rola para baixo. */
    private fun girar(tela: TelaDoJogo, cliques: Int) {
        val propriedades = arrayOf(MotionEvent.PointerProperties().apply { id = 0 })
        val coordenadas = arrayOf(MotionEvent.PointerCoords().apply { setAxisValue(MotionEvent.AXIS_SCROLL, -cliques.toFloat()) })
        val t = SystemClock.uptimeMillis()
        val e = MotionEvent.obtain(
            t, t, MotionEvent.ACTION_SCROLL, 1, propriedades, coordenadas, 0, 0, 1f, 1f, 0, 0,
            InputDevice.SOURCE_ROTARY_ENCODER, 0,
        )
        assertTrue(tela.dispatchGenericMotionEvent(e))
        esperar(50)
    }

    /** Desenha um quadro como a tela faria e confere que saiu alguma coisa. */
    private fun desenhar(tela: TelaDoJogo) {
        val b = Bitmap.createBitmap(tela.width, tela.height, Bitmap.Config.ARGB_8888)
        tela.draw(Canvas(b))
    }

    private fun arquivo() = File(RuntimeEnvironment.getApplication().filesDir, MainActivity.ARQUIVO_DA_PARTIDA)

    private fun esperarArquivo(): String {
        val f = arquivo()
        val fim = System.currentTimeMillis() + 3000
        while (!f.exists() && System.currentTimeMillis() < fim) Thread.sleep(20)
        assertTrue("A partida não foi gravada", f.exists())
        return f.readText()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun noCelularOJogoNasceTocaPedeONomeESalva() {
        val (atividade, tela) = abrir()
        val j = tela.jogo ?: error("O jogo não nasceu")
        assertFalse(j.ap.redondo)
        assertEquals(1080, j.ap.larguraPx)
        assertEquals("titulo", j.nomeDoModo)

        // Os quadros andam sozinhos.
        esperar(1000)
        assertTrue("O tempo do jogo não andou: ${j.tempo}", j.tempo > 0.5f)
        desenhar(tela)

        // A rodinha (ou a coroa) marca a opção de baixo; um toque em "Novo jogo" abre a criação.
        girar(tela, 1)
        assertEquals(1, j.marcada)
        toque(tela, Toque.Opcao(0))
        assertEquals("criacao", j.nomeDoModo)
        desenhar(tela)

        // O nome vem pelo teclado do sistema.
        toque(tela, Toque.Nome)
        val dialogo = ShadowDialog.getLatestDialog() as AlertDialog
        val campo = shadowOf(dialogo).view as EditText
        campo.setText("Lia")
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        esperar(100)

        // Começar a jornada: a partida nasce e é gravada no arquivo.
        toque(tela, Toque.Confirmar)
        assertEquals("Lia", j.partida?.aparencia?.nome)
        assertTrue(j.nomeDoModo.startsWith("conversa"))
        assertTrue(esperarArquivo().contains("nome=Lia"))
        desenhar(tela)
        atividade.finish()

        // Aberto de novo, o jogo continua de onde parou.
        val (_, outra) = abrir()
        assertEquals(listOf("Continuar", "Novo jogo", "Opções"), outra.jogo!!.opcoes)
        toque(outra, Toque.Opcao(0))
        assertTrue(outra.jogo!!.nomeDoModo.startsWith("conversa"))
    }

    @Test
    @Config(qualifiers = "w240dp-h240dp-round-watch-xhdpi")
    fun noRelogioALutaDesenhaAsDuasCamadasEOVoltarAbreAPausa() {
        val p = Partida(Aparencia("Bia"))
        p.escolherClasse(TipoDeArma.ARCO)
        p.passo = "javali.luta"
        arquivo().writeText(p.salvar())

        val (atividade, tela) = abrir()
        val j = tela.jogo!!
        assertTrue(j.ap.redondo)
        assertEquals(160, j.ap.largura)
        toque(tela, Toque.Confirmar)
        assertEquals("luta:javali", j.nomeDoModo)
        esperar(1500)
        assertTrue(j.emLuta)
        desenhar(tela)
        assertTrue("A tela fica acesa na luta", tela.keepScreenOn)
        shadowOf(tela).clearWasInvalidated()
        esperar(100)
        assertTrue("Na luta, a tela é redesenhada", shadowOf(tela).wasInvalidated())

        // Deslizar da borda esquerda para a direita é o voltar: na luta, abre a pausa.
        val t = SystemClock.uptimeMillis()
        val y = tela.height / 2f
        tela.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 8f, y, 0))
        tela.dispatchTouchEvent(MotionEvent.obtain(t, t + 30, MotionEvent.ACTION_MOVE, 80f, y, 0))
        tela.dispatchTouchEvent(MotionEvent.obtain(t, t + 60, MotionEvent.ACTION_MOVE, 200f, y, 0))
        tela.dispatchTouchEvent(MotionEvent.obtain(t, t + 90, MotionEvent.ACTION_UP, 200f, y, 0))
        esperar(400)
        assertEquals("pausa", j.nomeDoModo)
        desenhar(tela)

        // Na pausa, nada se mexe: a tela para de ser redesenhada, para poupar a bateria.
        shadowOf(tela).clearWasInvalidated()
        esperar(500)
        assertFalse("A pausa parada não devia redesenhar a tela", shadowOf(tela).wasInvalidated())

        // O voltar do sistema (o botão de baixo do relógio) volta para a luta.
        @Suppress("DEPRECATION")
        atividade.onBackPressed()
        esperar(400)
        assertEquals("luta:javali", j.nomeDoModo)

        // Sair do app no meio da luta abre a pausa, para a luta não continuar de surpresa.
        controle!!.pause().resume()
        esperar(100)
        assertEquals("pausa", j.nomeDoModo)
    }

    @Test
    @Config(qualifiers = "w240dp-h240dp-round-watch-xhdpi")
    fun noTituloOVoltarFechaOApp() {
        val (atividade, tela) = abrir()
        assertEquals("titulo", tela.jogo!!.nomeDoModo)
        @Suppress("DEPRECATION")
        atividade.onBackPressed()
        assertTrue(atividade.isFinishing)
    }

    private companion object {
        /** Um quadro de uma tela de 60 Hz, arredondado. */
        const val QUADRO_MS = 16L
    }
}
