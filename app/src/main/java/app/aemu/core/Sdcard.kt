package app.aemu.core

import android.content.Context
import android.os.Environment
import android.system.Os
import java.io.File
import java.nio.file.Files


object Sdcard {
    private val LAYOUT = listOf("DCIM", "Download", "Music", "Movies", "Pictures", "Android/data", "Android/obb", "LOST.DIR")
    private val GUEST_PATHS = listOf(
        "mnt/sdcard", "sdcard", "storage/emulated/legacy", "storage/emulated/0",
        "storage/sdcard0", "storage/sdcard", "mnt/shell/emulated/0", "mnt/emmc", "storage/extSdCard",
    )

    fun setup(ctx: Context, paths: VmPaths, img: GuestImage, log: (String) -> Unit): File? {
        val d = choose(ctx, img, log) ?: return null
        setupImageBacking(paths, img, d, log)
        LAYOUT.forEach { File(d, it).mkdirs() }
        
        
        img.sdcardPath.trim('/').takeIf { it.startsWith("mnt/sdcard/") }?.let { File(d, it.removePrefix("mnt/sdcard/")).mkdirs() }
        val readme = File(d, "README-AEmulator.txt")
        if (!readme.isFile) runCatching {
            readme.writeText(
                "Shared folder of image \"${img.name}\".\n" +
                    "On the phone: ${d.absolutePath}\n" +
                    "Inside the firmware: ${img.sdcardPath} (and /sdcard)\n\n" +
                    "Put APKs, music and photos here, the guest sees them immediately.\n"
            )
        }
        val all = (GUEST_PATHS + img.sdcardPath.trimStart('/')).distinct()
        
        for (rel in all + listOf("storage/self/primary", "mnt/user/0/primary")) placeholder(File(paths.root, rel))
        for (rel in listOf("mnt/asec", "mnt/obb", "mnt/secure/asec")) File(paths.root, rel).mkdirs()
        runCatching { File(paths.bin, "sdcard.path").writeText(d.absolutePath + "\n") }
        runCatching {
            val s = img.settings
            if (s.sdcardBrand.isNotBlank()) File(paths.bin, "sdcard.brand").writeText(s.sdcardBrand.trim() + "\n")
            if (s.sdcardType.isNotBlank()) File(paths.bin, "sdcard.type").writeText(s.sdcardType.trim() + "\n")
            if (s.sdcardSizeGb.isNotBlank()) File(paths.bin, "sdcard.size_gb").writeText(s.sdcardSizeGb.trim() + "\n")
        }
        log("sdcard: ${d.absolutePath} → guest sees ${img.sdcardPath}")
        return d
    }

    
    fun guestPaths(img: GuestImage) = (GUEST_PATHS + img.sdcardPath.trimStart('/')).distinct()

    fun hostDir(paths: VmPaths): File? =
        runCatching { File(File(paths.bin, "sdcard.path").readText().trim()) }.getOrNull()?.takeIf { it.isDirectory }

    private fun setupImageBacking(paths: VmPaths, img: GuestImage, contents: File, log: (String) -> Unit): File? {
        val p = img.settings.sdcardImage.trim()
        if (p.isEmpty()) return null
        val f = File(p)
        val gb = img.settings.sdcardSizeGb.toIntOrNull() ?: 0
        return runCatching {
            f.parentFile?.mkdirs()
            if (!f.exists()) f.createNewFile()
            require(f.isFile) { "not a file" }
            if (gb > 0) {
                val want = gb.toLong() * 1024 * 1024 * 1024
                if (f.length() < want) java.io.RandomAccessFile(f, "rw").use { it.setLength(want) }
            }
            File(paths.bin, "sdcard.img.path").writeText(f.absolutePath + "\n")
            log("sdcard: .img backing ${f.absolutePath} (${if (gb > 0) "$gb GB reserved" else "${f.length()} bytes"}); contents exposed from ${contents.absolutePath} (the image itself is not loop-mounted in-process, the folder beside it is what the guest sees)")
            f
        }.getOrElse { e ->
            log("sdcard: .img backing $p unavailable (${e.message}), using folder only")
            null
        }
    }

    private fun choose(ctx: Context, img: GuestImage, log: (String) -> Unit): File? {
        val customFolder = img.settings.sdcardFolder.trim()
        if (customFolder.isNotEmpty()) {
            val cf = File(customFolder)
            if (writable(cf)) return cf
            log("sdcard: custom folder $customFolder not writable, trying automatic locations")
        }
        val safe = img.name.replace(Regex("[^\\p{L}\\p{N} ._-]"), "_").take(40).ifBlank { img.id }
        val tries = ArrayList<File>()
        runCatching {
            if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                tries.add(File(File(Environment.getExternalStorageDirectory(), "AEmulator"), "$safe (${img.id})"))
            }
        }
        ctx.getExternalFilesDir(null)?.let { tries.add(File(it, "sdcard-${img.id}")) }
        tries.add(File(ctx.filesDir.canonicalFile, "sdcard-${img.id}"))   
        for (t in tries) if (writable(t)) return t else log("sdcard: ${t.absolutePath} not writable, trying next")
        log("sdcard: no writable location")
        return null
    }

    private fun writable(d: File): Boolean = runCatching {
        d.mkdirs()
        if (!d.isDirectory) return false
        val p = File(d, ".aemu-probe")
        p.writeText("ok")
        val ok = p.length() > 0
        p.delete()
        ok
    }.getOrDefault(false)

    
    private fun link(f: File, target: File) {
        val p = f.toPath()
        if (Files.isSymbolicLink(p)) {
            if (runCatching { Os.readlink(f.absolutePath) }.getOrNull() == target.absolutePath) return
            runCatching { Os.remove(f.absolutePath) }
        } else if (f.isDirectory && f.list().isNullOrEmpty()) f.delete()      
        else if (f.exists()) return                                           
        f.parentFile?.mkdirs()
        runCatching { Os.symlink(target.absolutePath, f.absolutePath) }
    }

    private fun placeholder(f: File) {
        if (runCatching { Files.isSymbolicLink(f.toPath()) }.getOrDefault(false)) runCatching { Os.remove(f.absolutePath) }
        else if (f.isFile) f.delete()
        f.mkdirs()
    }
}
