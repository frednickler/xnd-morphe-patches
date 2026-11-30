package app.truesurf

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.dex.BytecodeMode
import app.morphe.patcher.dex.DexVerifier
import app.truesurf.patches.billing.trueSurfFreeIapPatch
import java.io.File
import java.io.FileOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.collect

fun main() {
    runBlocking {
        println("--- RUNNING TRUE SURF PATCHER ---")
        val baseApk = File("/Users/xande/Library/CloudStorage/GoogleDrive-alexcap@gmail.com/My Drive/Coding/Morphe/True Surf/decompiled/base.apk")
        val patchedApk = File("/Users/xande/Library/CloudStorage/GoogleDrive-alexcap@gmail.com/My Drive/Coding/Morphe/True Surf/base_patched.apk")
        val tempDir = File("/Users/xande/Library/CloudStorage/GoogleDrive-alexcap@gmail.com/My Drive/Coding/Morphe/True Surf/patch_temp")
        tempDir.mkdirs()

        val noopVerifier = object : DexVerifier {
            override fun verifyDexFile(dexFile: File) {}
            override fun verifyDexDirectory(dexDir: File) {}
            override fun verifyApkFile(apkFile: File) {}
        }

        val config = PatcherConfig(
            baseApk,
            tempDir,
            null,
            null,
            false,
            emptySet(),
            BytecodeMode.FULL,
            noopVerifier
        )

        val patcher = Patcher(config)
        patcher.plusAssign(setOf(trueSurfFreeIapPatch))

        println("Executing patcher.invoke()...")
        patcher.invoke().collect { progress ->
            println("Progress: $progress")
        }

        val result = patcher.get()
        println("SUCCESS! Dex files count: ${result.dexFiles.size}")

        val dexDir = File(tempDir, "patched/dex")
        println("Replacing DEX files in base.apk -> base_patched.apk...")

        val newDexFiles = dexDir.listFiles()?.associateBy { it.name } ?: emptyMap()

        ZipFile(baseApk).use { zipIn ->
            ZipOutputStream(FileOutputStream(patchedApk)).use { zipOut ->
                val entries = zipIn.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (name.startsWith("META-INF/") && (name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".MF"))) {
                        continue
                    }
                    if (newDexFiles.containsKey(name)) {
                        continue
                    }
                    if (name == "resources.arsc") {
                        val bytes = zipIn.getInputStream(entry).readBytes()
                        val newEntry = ZipEntry(name).apply {
                            method = ZipEntry.STORED
                            size = bytes.size.toLong()
                            compressedSize = bytes.size.toLong()
                            crc = CRC32().apply { update(bytes) }.value
                        }
                        zipOut.putNextEntry(newEntry)
                        zipOut.write(bytes)
                        zipOut.closeEntry()
                    } else {
                        zipOut.putNextEntry(ZipEntry(name))
                        zipIn.getInputStream(entry).copyTo(zipOut)
                        zipOut.closeEntry()
                    }
                }

                newDexFiles.forEach { (fileName, file) ->
                    zipOut.putNextEntry(ZipEntry(fileName))
                    file.inputStream().use { it.copyTo(zipOut) }
                    zipOut.closeEntry()
                }
            }
        }

        println("Base patched APK created at: ${patchedApk.absolutePath}")
    }
}
