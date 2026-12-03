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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * Emulador nativo (LibretroDroid) que se dibuja encima de la pantalla de la TV.
 * Los botones llegan desde el celular (joystick virtual) por [pad].
 * [onStatus] avisa en qué paso va (se muestra en el celular).
 */
class RetroPlayer(
    private val act: Activity,
    private val root: FrameLayout,
    private val onReady: () -> Unit,
    private val onEnd: (String?) -> Unit,
    private val onStatus: (String) -> Unit
) : LifecycleOwner {

    private var reg = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = reg

    private var view: GLRetroView? = null
    private var saveFile: File? = null
    private var scope: CoroutineScope? = null
    private var jobs = ArrayList<Job>()
    private var userPaused = false
    private var gotFrame = false
    private var session = 0
    @Volatile var active = false
        private set

    companion object {
        private const val TAG = "RetroPlayer"

        private val ROM_EXT = setOf(
            "nes", "fds", "unf", "unif",
            "sfc", "smc", "swc", "fig",
            "md", "gen", "smd", "bin", "sms", "gg", "sg", "32x"
        )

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

    /** Los emuladores no abren .zip por sí solos: se saca la ROM del zip a una carpeta temporal. */
    private fun resolveRom(rom: File): File? {
        val ext = rom.extension.lowercase()
        if (ext != "zip") return rom
        val base = File(act.cacheDir, "roms")
        val key = rom.nameWithoutExtension.replace(Regex("[^A-Za-z0-9._-]"), "_") + "_" + rom.length() + "_" + rom.lastModified()
        val out = File(base, key)
        // Solo se conserva un juego extraído a la vez para no llenar la memoria
        base.listFiles()?.forEach { if (it.name != key) it.deleteRecursively() }
        out.listFiles()?.firstOrNull { it.isFile && it.length() > 0 && it.extension.lowercase() in ROM_EXT }?.let { return it }
        out.mkdirs()
        return java.util.zip.ZipFile(rom).use { zf ->
            var found: java.util.zip.ZipEntry? = null
            val en = zf.entries()
            while (en.hasMoreElements()) {
                val e = en.nextElement()
                if (!e.isDirectory && File(e.name).extension.lowercase() in ROM_EXT) { found = e; break }
            }
            val ent = found
            if (ent == null) {
                null
            } else {
                val dest = File(out, File(ent.name).name)
                zf.getInputStream(ent).use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
                dest
            }
        }
    }

    fun start(core: String, gamePath: String): Boolean {
        if (active) stop(true)
        if (coreLib(core) == null) return false
        val rom = File(gamePath)
        if (!rom.isFile) return false
        val my = ++session
        active = true
        userPaused = false
        gotFrame = false
        onStatus("Preparando " + rom.name)

        // La extracción del zip se hace fuera del hilo principal
        Thread {
            var real: File? = null
            var err: String? = null
            try {
                if (rom.extension.equals("7z", true)) err = "Los .7z no se pueden abrir: descomprimilo o usá .zip"
                else {
                    real = resolveRom(rom)
                    if (real == null) err = "No encontré un juego dentro del zip (" + rom.name + ")"
                }
            } catch (e: Throwable) {
                Log.e(TAG, "Error al preparar la ROM", e)
                err = "No se pudo abrir el zip: " + e.message
            }
            act.runOnUiThread {
                if (my != session || !active) return@runOnUiThread
                if (real == null) {
                    active = false
                    onEnd(err ?: "No se pudo preparar el juego")
                } else {
                    launchGame(core, rom, real!!, my)
                }
            }
        }.start()
        return true
    }

    private fun launchGame(core: String, original: File, rom: File, my: Int) {
        try {
            val lib = coreLib(core) ?: return
            onStatus("Abriendo " + rom.name + " (" + (rom.length() / 1024) + " KB)")
            val data = GLRetroViewData(act)
            data.coreFilePath = lib
            data.gameFilePath = rom.absolutePath
            data.systemDirectory = act.filesDir.absolutePath
            data.savesDirectory = act.filesDir.absolutePath

            // Partidas guardadas dentro del juego (SRAM)
            val sf = File(File(act.filesDir, "saves"), core + "_" + original.name + ".srm")
            saveFile = sf
            try {
                if (sf.isFile && sf.length() > 0) data.saveRAMState = sf.readBytes()
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo leer el guardado", e)
            }

            val v = GLRetroView(act, data)
            view = v
            // La imagen del juego va por encima de todo (si no, puede quedar tapada por la pantalla web)
            v.setZOrderOnTop(true)
            v.isFocusable = true
            v.isFocusableInTouchMode = true
            reg = LifecycleRegistry(this)
            reg.addObserver(v)
            root.addView(v, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            v.requestFocus()

            val sc = CoroutineScope(SupervisorJob() + Dispatchers.Main)
            scope = sc
            jobs.add(sc.launch {
                v.getGLRetroErrors().collect { code ->
                    Log.e(TAG, "Error del emulador: $code")
                    if (my == session && active) {
                        stop(false)
                        onEnd("El emulador no pudo abrir este juego (código $code)")
                    }
                }
            })
            jobs.add(sc.launch {
                v.getGLRetroEvents().collect { ev ->
                    if (ev is GLRetroView.GLRetroEvents.SurfaceCreated) {
                        onStatus("Pantalla lista, iniciando el emulador…")
                    } else if (ev is GLRetroView.GLRetroEvents.FrameRendered && !gotFrame) {
                        gotFrame = true
                        onReady()
                    }
                }
            })
            jobs.add(sc.launch {
                delay(12000)
                if (my == session && active && !gotFrame) {
                    onStatus("Sin imagen después de 12 s: el emulador no está dibujando (" + core + ")")
                }
            })

            reg.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            reg.handleLifecycleEvent(Lifecycle.Event.ON_START)
            reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        } catch (e: Throwable) {
            Log.e(TAG, "No se pudo iniciar el emulador", e)
            val m = e.message ?: e.javaClass.simpleName
            stop(false)
            onEnd("No se pudo iniciar el emulador: " + m)
        }
    }

    /** Un botón del joystick del celular (slot = jugador 0..3). */
    fun pad(slot: Int, button: Int, down: Boolean) {
        val v = view ?: return
        if (button < 0 || button >= KEYS.size) return
        val port = if (slot < 0) 0 else if (slot > 3) 3 else slot
        v.sendKeyEvent(if (down) KeyEvent.ACTION_DOWN else KeyEvent.ACTION_UP, KEYS[button], port)
    }

    fun togglePause(): Boolean {
        if (!active || view == null) return false
        userPaused = !userPaused
        if (userPaused) reg.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        else reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        return userPaused
    }

    /** La app pasa a segundo plano / vuelve. */
    fun onHostPause() {
        if (active && view != null && !userPaused) reg.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }

    fun onHostResume() {
        if (active && view != null && !userPaused) reg.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun stop(save: Boolean) {
        val wasActive = active
        active = false
        session++
        for (j in jobs) j.cancel()
        jobs.clear()
        scope?.cancel()
        scope = null
        val v = view ?: return
        if (save && wasActive && gotFrame) {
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
