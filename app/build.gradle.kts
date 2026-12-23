import com.android.build.api.instrumentation.AsmClassVisitorFactory
import com.android.build.api.instrumentation.ClassContext
import com.android.build.api.instrumentation.ClassData
import com.android.build.api.instrumentation.InstrumentationParameters
import com.android.build.api.instrumentation.InstrumentationScope
import com.example.gradle.PreparePackagedSoloistRuntimeAssetsTask
import org.gradle.api.tasks.Sync
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

plugins {
    alias(libs.plugins.android.application)
}

// A legacy32 process can never execute the ARM64 runtime.  Keeping both complete
// Linux layers in that APK made the old-device build almost the same size as the
// universal build.  Materialise an asset tree containing only the ARMv7 payload.
val backupAssets = rootProject.file(
    "runtime/base-assets"
)
val runtimePackageSource = rootProject.file(
    "runtime/offline-assets"
)
val slimRuntimeAssets = layout.buildDirectory.dir("generated/slimRuntimeAssets/main")
val prepareSlimRuntimeAssets = tasks.register<PreparePackagedSoloistRuntimeAssetsTask>(
    "prepareSlimRuntimeAssets"
) {
    sourceDirectory.set(runtimePackageSource)
    if (providers.gradleProperty("includeLocalSoloist").orNull == "true") {
        localSoloistDirectory.set(rootProject.layout.projectDirectory.dir("local-soloist"))
    }
    outputDirectory.set(slimRuntimeAssets)
}
val legacy32Assets = layout.buildDirectory.dir("generated/legacy32Assets/main")
val prepareLegacy32Assets = tasks.register<Sync>("prepareLegacy32Assets") {
    dependsOn(prepareSlimRuntimeAssets)
    from(backupAssets) {
        exclude("rootfs-arm64.tar")
        exclude("arm64-runtime/**")
        exclude("soloist/soloist-arm64")
        exclude("soloist/THIRD_PARTY_LICENSES_ARM64.txt")
    }
    from(slimRuntimeAssets.get().asFile) {
        exclude("soloist-runtime/ubuntu/arm64/**")
        exclude("soloist-runtime/alpine/arm64/**")
    }
    into(legacy32Assets)
}

val signingDirectory = file("${System.getProperty("user.home")}/.android/SpotifyConnectOnLegacy-signing")
val useLocalSigning = signingDirectory.isDirectory

android {
    namespace = "com.example.spotifyconnectonlegacy"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.spotifyconnectonlegacy"
        minSdk = 8
        targetSdk = 36
        versionCode = 27
        versionName = "0.27 Beta"
    }

    if (useLocalSigning) {
        val releaseStorePassword = providers.gradleProperty("spotifyLegacyReleaseStorePassword").orElse("")
        signingConfigs {
            getByName("debug") {
                storeFile = signingDirectory.resolve("debug.keystore")
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
                enableV1Signing = true
            }
            create("release") {
                storeFile = signingDirectory.resolve("Machoco")
                storePassword = releaseStorePassword.get()
                keyAlias = "key0"
                keyPassword = providers.gradleProperty("spotifyLegacyReleaseKeyPassword")
                    .orElse(releaseStorePassword).get()
                enableV1Signing = true
            }
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
    }

    // A 64-bit APK cannot safely launch a separately unpacked 32-bit PRoot tracer.
    // Keep the old-device route as a genuine 32-bit process instead. This is the build
    // for OMAP4430-era ARMv7 devices and for the Snapdragon 820 fallback path.
    flavorDimensions += "runtime"
    productFlavors {
        create("legacy32") {
            dimension = "runtime"
            applicationIdSuffix = ".legacy32"
            ndk {
                abiFilters += "armeabi-v7a"
            }
        }
        create("universal") {
            dimension = "runtime"
            ndk {
                abiFilters += setOf("armeabi-v7a", "arm64-v8a")
            }
        }
    }

    sourceSets {
        getByName("main").apply {
            java.setSrcDirs(listOf("soloist-src"))
            jniLibs.srcDir(rootProject.file(
                "runtime/jniLibs"
            ))
            jniLibs.srcDir(rootProject.file(
                "runtime/termux-proot"
            ))
        }
        getByName("universal").assets.srcDirs(
            "src/universal/assets", backupAssets, slimRuntimeAssets.get().asFile
        )
        getByName("legacy32").assets.srcDir(legacy32Assets.get().asFile)
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
            keepDebugSymbols += setOf("**/libproot.so", "**/libproot_termux.so")
            // The bundled TLS provider is used only below API 21, which is ARM32-only.
            excludes += setOf("**/libgo-librespot.so", "**/arm64-v8a/libconscrypt_jni.so")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

// Commons Compress 1.18 initializes the TAR filename decoder through this ZIP helper.
// StandardCharsets is only available from Android 4.4, so retain the same charset via the API 1 lookup.
abstract class LegacyTarCharsetVisitor : AsmClassVisitorFactory<InstrumentationParameters.None> {
    override fun isInstrumentable(classData: ClassData) =
        classData.className == "org.apache.commons.compress.archivers.zip.ZipEncodingHelper"

    override fun createClassVisitor(classContext: ClassContext, nextClassVisitor: ClassVisitor): ClassVisitor =
        object : ClassVisitor(Opcodes.ASM9, nextClassVisitor) {
            override fun visitMethod(
                access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?
            ): MethodVisitor? {
                val method = super.visitMethod(access, name, descriptor, signature, exceptions)
                if (method == null || name != "isUTF8") return method
                return object : MethodVisitor(Opcodes.ASM9, method) {
                    override fun visitFieldInsn(opcode: Int, owner: String, name: String, descriptor: String) {
                        if (opcode == Opcodes.GETSTATIC && owner == "java/nio/charset/StandardCharsets"
                            && name == "UTF_8" && descriptor == "Ljava/nio/charset/Charset;"
                        ) {
                            visitLdcInsn("UTF-8")
                            visitMethodInsn(
                                Opcodes.INVOKESTATIC, "java/nio/charset/Charset", "forName",
                                "(Ljava/lang/String;)Ljava/nio/charset/Charset;", false
                            )
                        } else {
                            super.visitFieldInsn(opcode, owner, name, descriptor)
                        }
                    }
                }
            }
        }
}

androidComponents {
    onVariants { variant ->
        variant.instrumentation.transformClassesWith(
            LegacyTarCharsetVisitor::class.java, InstrumentationScope.ALL
        ) { }
    }
}

tasks.configureEach {
    // Lint model generation also reads the variant's asset source folder.
    // Make every legacy32 consumer wait for the generated filtered tree.
    if (name != "prepareSlimRuntimeAssets"
        && (name.contains("Universal") || name.contains("Legacy32"))) {
        dependsOn(prepareSlimRuntimeAssets)
    }
    if (name != "prepareLegacy32Assets" && name.contains("Legacy32")) {
        dependsOn(prepareLegacy32Assets)
    }
}

dependencies {
    implementation("org.apache.commons:commons-compress:1.18")
    implementation("com.squareup.okhttp3:okhttp:3.12.13")
    // The last ZXing core release built for Java 7 keeps the QR decoder compatible with API 14.
    implementation("com.google.zxing:core:3.3.3")
    implementation("org.conscrypt:conscrypt-android:2.5.2")
    implementation("app.cash.quickjs:quickjs-android:0.9.2")
}
