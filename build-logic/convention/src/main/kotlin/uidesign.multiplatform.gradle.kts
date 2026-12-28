import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import io.github.nakulov.uidesign.buildlogic.libs

// KMP-модуль библиотеки: цели Android и десктоп, тесты Kotest на JUnit Platform, detekt с правилами проекта
// (detekt-project.yml). Порог покрытия `standards { coverageMinBound }` задаёт модуль (KT-TEST-7).
plugins {
    id(/* id = */ "org.jetbrains.kotlin.multiplatform")
    id(/* id = */ "com.android.kotlin.multiplatform.library")
    id(/* id = */ "standards.kotlin")
}

// Пакет модуля: uidesign-compose-scroll-list → io.github.nakulov.uidesign.compose.scrolllist (KT-NAME-2).
val packageSuffix = name.removePrefix(prefix = "uidesign-compose-")
    .replace(oldValue = "-", newValue = "")

kotlin {
    val jvmVersion = libs.versions.jvm.get()
        .toInt()
    jvmToolchain(jvmVersion)
    jvm(name = "desktop")
    extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        namespace = "io.github.nakulov.uidesign.compose.$packageSuffix"
        compileSdk {
            val apiLevel = libs.versions.android.compileSdk.get()
                .toInt()
            version = release(apiLevel) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get()
                    .toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get()
            .toInt()
        // commonTest идёт и на Android JVM: код androidMain выполняется в тестах и входит в порог покрытия.
        withHostTest {
            // Неподменённый вызов Android API в тесте падает, а не возвращает молча null или 0.
            isReturnDefaultValues = false
        }
    }
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotestkit)
            implementation(libs.mockk)
        }
    }
}

// Kotest — на JUnit Platform: и тесты десктопа, и host-тесты Android.
tasks.withType<Test>()
    .configureEach {
        useJUnitPlatform()
    }

// Правила проекта поверх стандарта: имена @Composable с заглавной буквы.
detekt {
    config.from(rootProject.file(/* path = */ "detekt-project.yml"))
}
