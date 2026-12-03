package com.juegos.tv

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.PipedInputStream
import java.io.PipedOutputStream
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Relé: sirve las páginas y pasa las acciones de los celulares al juego (que corre en la página de la TV). */
class Relay(private val ctx: Context, private val host: WebView) : NanoHTTPD(3000) {
    class Client(val id: String, val out: PipedOutputStream)

    private val clients = CopyOnWriteArrayList<Client>()
    private val ui = Handler(Looper.getMainLooper())
    private val ex = Executors.newSingleThreadExecutor()

    private fun js(code: String): String? {
        val latch = CountDownLatch(1)
        var res: String? = null
        ui.post { host.evaluateJavascript(code) { v -> res = v; latch.countDown() } }
        latch.await(3, TimeUnit.SECONDS)
        return res
    }

    private fun unq(v: String?): String? = try { JSONArray("[$v]").getString(0) } catch (e: Exception) { null }

    @Synchronized
    private fun push(c: Client) {
        val v = unq(js("hostView(${JSONObject.quote(c.id)})")) ?: return
        try { c.out.write("data: $v\n\n".toByteArray()); c.out.flush() } catch (e: IOException) { clients.remove(c) }
    }

    /** Se llama desde la página de la TV: vuelve enseguida y envía a los celulares en otro hilo (evita el bloqueo). */
    fun changed() { }


    // ---------- Retro: lee las ROMs de la carpeta "Juegos" (en la TV box o en un pendrive) ----------
    private fun norm(n: String) = n.lowercase().filter { it.isLetterOrDigit() }

    private fun sysByFolder(n: String): String? = when (norm(n)) {
        "nes", "family", "famicom", "nintendo", "familygame" -> "nes"
        "snes", "supernintendo", "superfamicom", "supernes" -> "snes"
        "sega", "mastersystem", "megadrive", "genesis", "segagenesis", "segamegadrive", "segamastersystem", "gamegear" -> "sega"
        "ps1", "psx", "psone", "playstation", "playstation1", "sonyplaystation", "ps" -> "ps1"
        else -> null
    }

    private fun sysByExt(e: String): String? = when (e.lowercase()) {
        "nes", "fds", "unf", "unif" -> "nes"
        "sfc", "smc", "fig", "swc" -> "snes"
        "sms", "md", "gen", "smd", "gg" -> "sega"
        "iso", "cue", "chd", "pbp", "m3u" -> "ps1"
        else -> null
    }

    /** Archivos que forman parte de otro juego (las pistas .bin de un .cue, los discos de un .m3u): no se listan solos. */
    private fun hiddenParts(kids: Array<File>): Set<String> {
        val out = HashSet<String>()
        for (f in kids) {
            if (!f.isFile) continue
            val e = f.extension.lowercase()
            if ((e != "cue" && e != "m3u") || f.length() > 262144) continue
            try {
                for (line in f.readLines()) {
                    val t = line.trim()
                    if (e == "cue") {
                        if (!t.startsWith("FILE", true)) continue
                        val a = t.indexOf('"'); val b = t.lastIndexOf('"')
                        val n = if (a >= 0 && b > a) t.substring(a + 1, b) else t.substring(4).trim().substringBeforeLast(' ')
                        if (n.isNotEmpty()) out.add(File(n.replace('\\', '/')).name.lowercase())
                    } else {
                        if (t.isEmpty() || t.startsWith("#")) continue
                        out.add(File(t.replace('\\', '/')).name.lowercase())
                    }
                }
            } catch (x: Exception) { }
        }
        return out
    }

    private fun juegosDirs(): List<File> {
        val out = ArrayList<File>()
        fun add(parent: File?) {
            val kids = try { parent?.listFiles() } catch (e: Exception) { null } ?: return
            kids.firstOrNull { it.isDirectory && it.name.equals("juegos", true) }?.let { out.add(it) }
        }
        try { add(android.os.Environment.getExternalStorageDirectory()) } catch (e: Exception) { }
        try { File("/storage").listFiles()?.forEach { if (it.name != "emulated" && it.name != "self") add(it) } } catch (e: Exception) { }
        try { ctx.getExternalFilesDir(null)?.let { val d = File(it, "Juegos"); if (d.isDirectory) out.add(d) } } catch (e: Exception) { }
        return out
    }

    private class Rom(val sys: String, val name: String, val file: File)

    private fun scanRoms(): List<Rom> {
        val res = ArrayList<Rom>()
        val seen = HashSet<String>()
        fun walk(dir: File, sys: String?, depth: Int) {
            val kids = try { dir.listFiles() } catch (e: Exception) { null } ?: return
            val hidden = hiddenParts(kids)
            for (f in kids.sortedBy { it.name.lowercase() }) {
                if (f.name.startsWith(".")) continue
                if (f.isDirectory) { if (depth < 3 && !f.name.equals("bios", true)) walk(f, sysByFolder(f.name) ?: sys, depth + 1); continue }
                val ext = f.name.substringAfterLast('.', "")
                val packed = ext.equals("zip", true) || ext.equals("7z", true)
                // Los juegos de PlayStation no se leen dentro de .zip / .7z: tienen que estar descomprimidos
                if (packed && sys == "ps1") continue
                if (sys == "ps1" && f.name.lowercase() in hidden) continue
                val s = if (packed) sys
                        else (sysByExt(ext) ?: if (ext.equals("bin", true)) (if (sys == "sega") "sega" else if (sys == "ps1" && f.length() != 524288L) "ps1" else null) else null)
                val sy = s ?: continue
                val key = sy + "/" + f.name.lowercase() + "/" + f.length()
                if (!seen.add(key)) continue
                res.add(Rom(sy, f.name.substringBeforeLast('.').replace('_', ' ').trim(), f))
            }
        }
        for (r in juegosDirs()) walk(r, null, 0)
        return res
    }

    private fun allowed(f: File): Boolean = try {
        val c = f.canonicalPath
        juegosDirs().any { c.startsWith(it.canonicalPath + File.separator) }
    } catch (e: Exception) { false }

    private fun retroList(): String {
        val a = JSONArray()
        for (r in scanRoms()) a.put(JSONObject().put("s", r.sys).put("n", r.name).put("f", r.file.name).put("p", r.file.absolutePath))
        return JSONObject().put("roms", a).put("dirs", JSONArray(juegosDirs().map { it.absolutePath })).toString()
    }


    // ---------- Subir juegos por Wi-Fi (desde el navegador del celular o la PC) ----------
    private fun retroUpload(s: IHTTPSession): Response {
        fun json(ok: Boolean, msg: String) = newFixedLengthResponse(
            if (ok) Response.Status.OK else Response.Status.BAD_REQUEST, "application/json; charset=utf-8",
            JSONObject().put("ok", ok).put("msg", msg).toString())
        val files = HashMap<String, String>()
        try { s.parseBody(files) } catch (e: Exception) { return json(false, "No se pudo recibir el archivo") }
        val tmp = files["f"] ?: return json(false, "No llegó ningún archivo")
        val orig = s.parameters["f"]?.firstOrNull() ?: "juego"
        val name = File(orig.replace('\\', '/')).name.replace(Regex("[^\\p{L}\\p{N} ._()\\[\\]'+,&!-]"), "_").trim().take(120)
        if (name.isEmpty() || name.startsWith(".")) return json(false, "Nombre de archivo no válido")
        val ext = name.substringAfterLast('.', "").lowercase()
        val pick = (s.parameters["sys"]?.firstOrNull() ?: "auto").lowercase()
        val sys = when (pick) { "nes", "snes", "sega", "ps1" -> pick; else -> sysByExt(ext) }
        val isImg = ext == "jpg" || ext == "jpeg" || ext == "png"
        val isPack = ext == "zip" || ext == "7z"
        if (sys == null) return json(false, if (isPack || isImg) "Elegí la consola para este archivo" else "Formato no reconocido: .$ext")
        if (sys == "ps1" && isPack) return json(false, "PlayStation: subí el juego descomprimido (.iso, .cue + .bin o .chd)")
        if (sysByExt(ext) == null && !isPack && !isImg && !(ext == "bin" && (sys == "sega" || sys == "ps1"))) return json(false, "Formato no válido: .$ext")
        val folder = when (sys) { "nes" -> "NES"; "snes" -> "SNES"; "ps1" -> "PS1"; else -> "Sega" }
        val base = ctx.getExternalFilesDir(null) ?: return json(false, "No hay almacenamiento disponible")
        val dir = File(base, "Juegos/$folder")
        dir.mkdirs()
        return try {
            File(tmp).copyTo(File(dir, name), overwrite = true)
            try { File(tmp).delete() } catch (e: Exception) { }
            json(true, "$folder/$name")
        } catch (e: Exception) { json(false, "No se pudo guardar: ${e.message}") }
    }

    private fun retroRom(s: IHTTPSession): Response {
        val p = s.parameters["p"]?.firstOrNull() ?: return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404")
        val f = File(p)
        if (!f.isFile || !allowed(f)) return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404")
        return newFixedLengthResponse(Response.Status.OK, "application/octet-stream", FileInputStream(f), f.length())
    }

    override fun serve(s: IHTTPSession): Response {
        val p = s.uri
        if (p == "/retro/list") {
            val r = newFixedLengthResponse(Response.Status.OK, "application/json; charset=utf-8", retroList())
            r.addHeader("Cache-Control", "no-store")
            return r
        }
        if (p.startsWith("/retro/rom/")) return retroRom(s)
        if (p == "/subir/up" && s.method == Method.POST) return retroUpload(s)
        if (p == "/state") {
            val id = s.parameters["id"]?.firstOrNull() ?: ""
            val v = unq(js("hostView(${JSONObject.quote(id)})"))
                ?: return newFixedLengthResponse(Response.Status.SERVICE_UNAVAILABLE, "text/plain", "sin estado")
            val r = newFixedLengthResponse(Response.Status.OK, "application/json", v)
            r.addHeader("Cache-Control", "no-store")
            return r
        }
        if (p == "/events") {
            val id = s.parameters["id"]?.firstOrNull() ?: ""
            val inp = PipedInputStream(65536)
            val c = Client(id, PipedOutputStream(inp))
            clients.add(c)
            push(c)
            val r = newChunkedResponse(Response.Status.OK, "text/event-stream", inp)
            r.addHeader("Cache-Control", "no-cache")
            return r
        }
        if (p == "/act" && s.method == Method.POST) {
            val m = HashMap<String, String>()
            s.parseBody(m)
            val body = m["postData"] ?: "{}"
            if (body.contains("\"t\":\"pad\"")) {
                // Botones del joystick Retro: se pasan al emulador sin esperar respuesta (menos retraso)
                ui.post { host.evaluateJavascript("hostAct(${JSONObject.quote(body)})", null) }
                return newFixedLengthResponse(Response.Status.OK, "application/json", "{}")
            }
            val r = unq(js("hostAct(${JSONObject.quote(body)})")) ?: "{\"err\":\"Error\"}"
            return newFixedLengthResponse(Response.Status.OK, "application/json", r)
        }
        val f = when (p) { "/" -> "home.html"; "/uno" -> "tv-app.html"; "/truco" -> "truco-tv.html"; "/domino" -> "domino-tv.html"; "/impostor" -> "impostor-tv.html"; "/retro" -> "retro-tv.html"; "/subir" -> "subir.html"; else -> p.trimStart('/') }
        if (f == "play.html") {
            val h = ctx.assets.open("www/$f").bufferedReader().readText().replace("</head>", "<link rel=\"stylesheet\" href=\"/skin.css\"></head>")
            return newFixedLengthResponse(Response.Status.OK, "text/html; charset=utf-8", h)
        }
        if (f in setOf("home.html", "tv-app.html", "truco-tv.html", "domino-tv.html", "impostor-tv.html", "retro-tv.html")) {
            // Páginas de la TV: se les agrega compat.js, que adapta el CSS para WebView viejos (Chrome < 88)
            val raw = ctx.assets.open("www/$f").bufferedReader().readText()
            val tag = "<script src=\"/compat.js\"></script>"
            val h = if (raw.contains("</head>")) raw.replaceFirst("</head>", tag + "</head>") else tag + raw
            return newFixedLengthResponse(Response.Status.OK, "text/html; charset=utf-8", h)
        }
        val mime = when (f.substringAfterLast('.')) { "html" -> "text/html"; "js" -> "text/javascript"; "css" -> "text/css"; "webp" -> "image/webp"; "jpg" -> "image/jpeg"; "png" -> "image/png"; "json" -> "application/json"; "wasm" -> "application/wasm"; "svg" -> "image/svg+xml"; else -> "application/octet-stream" }
        return try {
            newChunkedResponse(Response.Status.OK, "$mime; charset=utf-8", ctx.assets.open("www/$f"))
        } catch (e: Exception) {
            newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404")
        }
    }
}
