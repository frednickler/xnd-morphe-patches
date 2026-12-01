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

        val origSplitApk = File(baseApk.parentFile, "split_config.arm64_v8a.apk")
        val patchedSplitApk = File(patchedApk.parentFile, "split_config.arm64_v8a_patched.apk")
        if (origSplitApk.exists()) {
            println("Patching native library from ${origSplitApk.name} -> ${patchedSplitApk.name}...")

            val patches = listOf(
                // IAPManager::Update(float) @ 0x3f6238..0x3f6258 (9 ARM64 instructions):
                //   0x3f6250: bl 0x3f5918 (B2FDFF97) -> IAPManager::VerifyIAPPurchaseSuccess
                //   0x3f6258: b  0x3f629c (11000014) -> shared cleanup (skips Branch 2's str w8, [x25] at 0x3f6298)
                "686A40F9E00314AAE10315AAE203162AE30317AAE4031F2AE503182AE80300F9B6720594" to
                "E00313AAE10317AAE2031FAAE3478852E301A07224008052B2FDFF971F2003D511000014",
                // PlayerProfile::IsSubscribedToPerfectStorm
                "FD7BBEA9F30B00F9FD030091F30300AAA8EB099468CA41F9F30300AA09A14429" to
                "20008052C0035FD6FD030091F30300AAA8EB099468CA41F9F30300AA09A14429",
                // PlayerProfile::IsSubscribedToFrequentFlyer
                "FD7BBEA9F30B00F9FD030091F30300AA6DEB099468BE41F9F30300AA09A14429" to
                "20008052C0035FD6FD030091F30300AA6DEB099468BE41F9F30300AA09A14429"
            )

            ZipFile(origSplitApk).use { zipIn ->
                ZipOutputStream(FileOutputStream(patchedSplitApk)).use { zipOut ->
                    val entries = zipIn.entries()
                    while (entries.hasMoreElements()) {
                        val entry = entries.nextElement()
                        val name = entry.name
                        if (name.startsWith("META-INF/") && (name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".MF"))) {
                            continue
                        }
                        if (name == "lib/arm64-v8a/libtrueaxis.so") {
                            val bytes = zipIn.getInputStream(entry).readBytes()
                            for ((verifyHex, replaceHex) in patches) {
                                val verifyBytes = hexToBytes(verifyHex)
                                val replaceBytes = hexToBytes(replaceHex)
                                val offset = indexOfPattern(bytes, verifyBytes)
                                if (offset != -1) {
                                    replaceBytes.copyInto(bytes, offset)
                                    println("Successfully patched $name at offset 0x${offset.toString(16)}")
                                } else {
                                    error("Native library pattern not found in $name: $verifyHex")
                                }
                            }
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
                }
            }
            println("Patched split APK created at: ${patchedSplitApk.absolutePath}")
        } else {
            println("Warning: Original split APK not found at ${origSplitApk.absolutePath}")
        }
    }
}

private fun hexToBytes(hex: String): ByteArray =
    ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }

private fun indexOfPattern(haystack: ByteArray, needle: ByteArray): Int {
    for (i in 0..haystack.size - needle.size) {
        var match = true
        for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) {
                match = false
                break
            }
        }
        if (match) return i
    }
    return -1
}
