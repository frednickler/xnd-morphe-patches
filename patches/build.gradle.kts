group = "okish"

patches {
    about {
        name = "frednickler Patches"
        description = "Patches for apps I like"
        source = "https://github.com/frednickler/xnd-morphe-patches"
        author = "frednickler"
        contact = "na"
        website = "https://github.com/frednickler/xnd-morphe-patches"
        license = "GPLv3"
    }
}

dependencies {
    // Used by JsonGenerator.
    implementation(libs.gson)
    implementation("app.morphe:morphe-patcher:1.5.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")

    implementation(libs.morphe.patches.library)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn("buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }

    register<JavaExec>("runPatchRunner") {
        description = "Run Patch Runner"
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.truesurf.PatchRunnerKt")
    }

    register<JavaExec>("runSwellnetPatchRunner") {
        description = "Run Swellnet Patch Runner"
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.swellnet.PatchRunnerKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs = listOf("-Xcontext-parameters")
    }
}
