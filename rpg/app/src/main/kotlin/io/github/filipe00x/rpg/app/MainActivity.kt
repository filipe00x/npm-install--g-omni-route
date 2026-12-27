package io.github.filipe00x.rpg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.window.OnBackInvokedDispatcher
import io.github.filipe00x.rpg.jogo.Evento
import java.io.File
import java.util.concurrent.Executors

/**
 * O app inteiro: uma atividade com a [TelaDoJogo]. Aqui ficam só as coisas do Android: guardar a partida
 * num arquivo, vibrar, pedir o nome com o teclado do sistema e o voltar.
 */
class MainActivity : Activity() {
    private lateinit var tela: TelaDoJogo

    private val arquivo: File by lazy { File(filesDir, ARQUIVO_DA_PARTIDA) }

    /** A partida é gravada fora da linha da tela, uma de cada vez, na ordem em que foi salva. */
    private val gravador = Executors.newSingleThreadExecutor()

    private val vibrador: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= 31) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Vibrator::class.java)
        }
    }

    /** Quando foi o último voltar: o gesto do relógio e o voltar do sistema não podem contar duas vezes. */
    private var ultimoVoltar = -INTERVALO_DO_VOLTAR

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val relogio = packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH) || resources.configuration.isScreenRound
        desenharAtrasDasBarras()
        tela = TelaDoJogo(this, relogio, lerPartida(), ::atender, ::voltar)
        setContentView(tela)
        tela.requestFocus()
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { voltar() }
        }
    }

    /**
     * No celular, o jogo vai de ponta a ponta da tela; as margens das barras ficam por conta dele. Do
     * Android 15 em diante, isso já é o padrão.
     */
    private fun desenharAtrasDasBarras() {
        if (Build.VERSION.SDK_INT >= 35) return
        if (Build.VERSION.SDK_INT >= 30) {
            @Suppress("DEPRECATION")
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
    }

    override fun onResume() {
        super.onResume()
        tela.continuar()
    }

    override fun onPause() {
        tela.pausar()
        super.onPause()
    }

    override fun onDestroy() {
        gravador.shutdown()
        super.onDestroy()
    }

    override fun onWindowFocusChanged(temFoco: Boolean) {
        super.onWindowFocusChanged(temFoco)
        if (temFoco) tela.requestFocus()
    }

    /** O voltar do Android 12 para trás (no 13 em diante, vem pelo [OnBackInvokedDispatcher]). */
    @Deprecated("Usado só até o Android 12")
    override fun onBackPressed() {
        voltar()
    }

    private fun voltar() {
        val agora = SystemClock.uptimeMillis()
        if (agora - ultimoVoltar < INTERVALO_DO_VOLTAR) return
        ultimoVoltar = agora
        val jogo = tela.jogo ?: return finish()
        if (!jogo.voltar()) finish()
        tela.invalidate()
    }

    // ---- O que o jogo pede ------------------------------------------------------------------------

    private fun atender(e: Evento) {
        when (e) {
            is Evento.Salvar -> salvar(e.texto)
            is Evento.Vibrar -> vibrar(e.ms)
            is Evento.PedirNome -> pedirNome(e.atual, e.maximo)
        }
    }

    private fun lerPartida(): String? = try {
        arquivo.takeIf { it.exists() }?.readText()
    } catch (_: Exception) {
        null
    }

    /** Grava num arquivo novo e troca de nome: se o app morrer no meio, a partida antiga continua inteira. */
    private fun salvar(texto: String) {
        tela.salvou(texto)
        gravador.execute {
            try {
                val novo = File(filesDir, "$ARQUIVO_DA_PARTIDA.novo")
                novo.writeText(texto)
                if (!novo.renameTo(arquivo)) {
                    arquivo.writeText(texto)
                    novo.delete()
                }
            } catch (_: Exception) {
                // Sem espaço ou sem permissão: o jogo continua, e a próxima vez tenta de novo.
            }
        }
    }

    private fun vibrar(ms: Int) {
        val v = vibrador ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
    }

    /** O teclado do sistema para o nome do herói (no relógio, o teclado ou a voz do Wear OS). */
    private fun pedirNome(atual: String, maximo: Int) {
        val campo = EditText(this).apply {
            setText(atual)
            setSelection(text.length)
            filters = arrayOf(InputFilter.LengthFilter(maximo))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            imeOptions = EditorInfo.IME_ACTION_DONE
            isSingleLine = true
        }
        val dialogo = AlertDialog.Builder(this)
            .setTitle(R.string.nome_do_heroi)
            .setView(campo)
            .setPositiveButton(R.string.ok) { _, _ -> tela.definirNome(campo.text.toString()) }
            .setNegativeButton(R.string.cancelar, null)
            .create()
        campo.setOnEditorActionListener { _, acao, _ ->
            if (acao == EditorInfo.IME_ACTION_DONE) {
                tela.definirNome(campo.text.toString())
                dialogo.dismiss()
                true
            } else {
                false
            }
        }
        dialogo.show()
        campo.requestFocus()
    }

    companion object {
        const val ARQUIVO_DA_PARTIDA = "partida.txt"
        private const val INTERVALO_DO_VOLTAR = 350L
    }
}
