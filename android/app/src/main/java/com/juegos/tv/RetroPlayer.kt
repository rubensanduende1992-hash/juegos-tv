package com.juegos.tv

import android.app.Activity
import android.util.Log
import android.view.KeyEvent
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.swordfish.libretrodroid.GLRetroView
import com.swordfish.libretrodroid.GLRetroViewData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

/**
 * Emulador nativo (LibretroDroid) que se dibuja encima de la pantalla de la TV.
 * Los botones llegan desde el celular (joystick virtual) por [pad].
 */
class RetroPlayer(
    private val act: Activity,
    private val root: FrameLayout,
    private val onReady: () -> Unit,
    private val onEnd: (String?) -> Unit
) : LifecycleOwner {

    private var reg = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = reg

    private var view: GLRetroView? = null
    private var saveFile: File? = null
    private var scope: CoroutineScope? = null
    private var jobs = ArrayList<Job>()
    private var userPaused = false
    @Volatile var active = false
        private set

    companion object {
        private const val TAG = "RetroPlayer"

        fun coreLib(core: String): String? = when (core) {
            "nes" -> "libfceumm_libretro_android.so"
            "snes" -> "libsnes9x_libretro_android.so"
            "sega" -> "libgenesis_plus_gx_libretro_android.so"
            else -> null
        }

        // Índice del botón del celular (orden RetroPad) -> tecla de Android
        private val KEYS = intArrayOf(
            KeyEvent.KEYCODE_BUTTON_B,      // 0  B
            KeyEvent.KEYCODE_BUTTON_Y,      // 1  Y
            KeyEvent.KEYCODE_BUTTON_SELECT, // 2  SELECT
            KeyEvent.KEYCODE_BUTTON_START,  // 3  START
            KeyEvent.KEYCODE_DPAD_UP,       // 4  arriba
            KeyEvent.KEYCODE_DPAD_DOWN,     // 5  abajo
            KeyEvent.KEYCODE_DPAD_LEFT,     // 6  izquierda
            KeyEvent.KEYCODE_DPAD_RIGHT,    // 7  derecha
            KeyEvent.KEYCODE_BUTTON_A,      // 8  A
            KeyEvent.KEYCODE_BUTTON_X,      // 9  X
            KeyEvent.KEYCODE_BUTTON_L1,     // 10 L
            KeyEvent.KEYCODE_BUTTON_R1      // 11 R
        )
    }

    fun start(core: String, gamePath: String): Boolean {
        if (active) stop(true)
        val lib = coreLib(core) ?: return false
        val rom = File(gamePath)
        if (!rom.isFile) return false

        val data = GLRetroViewData(act)
        data.coreFilePath = lib
        data.gameFilePath = rom.absolutePath
        data.systemDirectory = act.filesDir.absolutePath
        data.savesDirectory = act.filesDir.absolutePath

        // Partidas guardadas dentro del juego (SRAM)
        val sf = File(File(act.filesDir, "saves"), core + "_" + rom.name + ".srm")
        saveFile = sf
        try {
            if (sf.isFile && sf.length() > 0) data.saveRAMState = sf.readBytes()
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo leer el guardado", e)
        }

        val v = GLRetroView(act, data)
        view = v
        reg = LifecycleRegistry(this)
        reg.addObserver(v)
        v.isFocusable = true
        v.isFocusableInTouchMode = true
        root.addView(v, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        v.requestFocus()

        val sc = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        scope = sc
        jobs.add(sc.launch {
            v.getGLRetroErrors().collect { code ->
                Log.e(TAG, "Error del emulador: $code")
                stop(false)
                onEnd("El emulador no pudo abrir este juego (código $code)")
            }
        })
        jobs.add(sc.launch {
            v.getGLRetroEvents().first { it is GLRetroView.GLRetroEvents.FrameRendered }
            onReady()
        })

        active = true
        userPaused = false
        reg.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        reg.handleLifecycleEvent(Lifecycle.Event.ON_START)
        reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        return true
    }

    /** Un botón del joystick del celular (slot = jugador 0..3). */
    fun pad(slot: Int, button: Int, down: Boolean) {
        val v = view ?: return
        if (button < 0 || button >= KEYS.size) return
        val port = if (slot < 0) 0 else if (slot > 3) 3 else slot
        v.sendKeyEvent(if (down) KeyEvent.ACTION_DOWN else KeyEvent.ACTION_UP, KEYS[button], port)
    }

    fun togglePause(): Boolean {
        if (!active) return false
        userPaused = !userPaused
        if (userPaused) reg.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        else reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        return userPaused
    }

    /** La app pasa a segundo plano / vuelve. */
    fun onHostPause() {
        if (active && !userPaused) reg.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }

    fun onHostResume() {
        if (active && !userPaused) reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun stop(save: Boolean) {
        val v = view ?: return
        val wasActive = active
        active = false
        for (j in jobs) j.cancel()
        jobs.clear()
        scope?.cancel()
        scope = null
        if (save && wasActive) {
            try {
                // Si estaba en pausa, hay que despertar el emulador para poder leer el guardado
                if (userPaused) { reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME); userPaused = false }
                var bytes: ByteArray? = null
                val t = Thread {
                    try { bytes = v.serializeSRAM() } catch (e: Exception) { }
                }
                t.start()
                t.join(1500)
                val sf = saveFile
                val b = bytes
                if (sf != null && b != null && b.isNotEmpty()) {
                    sf.parentFile?.mkdirs()
                    sf.writeBytes(b)
                }
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo guardar la partida", e)
            }
        }
        try {
            reg.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            reg.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            reg.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        } catch (e: Exception) {
            Log.w(TAG, "Error al cerrar el emulador", e)
        }
        try { root.removeView(v) } catch (e: Exception) { }
        view = null
    }
}
