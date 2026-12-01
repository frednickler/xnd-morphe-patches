package app.swellnet

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.dex.BytecodeMode
import app.morphe.patcher.dex.DexVerifier
import app.swellnet.patches.premium.swellnetPremiumPatch
import java.io.File
import java.io.FileOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking

fun main() {
    runBlocking {
        println("--- RUNNING SWELLNET PATCHER ---")
        val baseApk = File("/Users/xande/Library/CloudStorage/GoogleDrive-alexcap@gmail.com/My Drive/Coding/Morphe/Swellnet/Original_APK_Swellnet/com.app.swellnet.apk")
        val patchedApk = File("/Users/xande/Library/CloudStorage/GoogleDrive-alexcap@gmail.com/My Drive/Coding/Morphe/Swellnet/com.app.swellnet_patched.apk")
        val tempDir = File("/Users/xande/Library/CloudStorage/GoogleDrive-alexcap@gmail.com/My Drive/Coding/Morphe/Swellnet/patch_temp")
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
            true, // ignoreCompatibility = true
            emptySet(),
            BytecodeMode.FULL,
            noopVerifier
        )

        val patcher = Patcher(config)
        patcher.plusAssign(setOf(swellnetPremiumPatch))

        println("Executing patcher.invoke()...")
        patcher.invoke().collect { progress ->
            println("Progress: $progress")
        }

        val result = patcher.get()
        println("SUCCESS! Dex files count: ${result.dexFiles.size}")

        val dexDir = File(tempDir, "patched/dex")
        println("Replacing DEX files in base.apk -> com.app.swellnet_patched.apk...")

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
