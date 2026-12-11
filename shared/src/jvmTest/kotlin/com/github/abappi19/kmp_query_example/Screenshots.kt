package com.github.abappi19.kmp_query_example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test

/**
 * Renders the real app offscreen (live dummyjson data and all) into PNGs under /tmp/kmpq-shots,
 * so you can check a layout at phone and desktop sizes without opening a window.
 * It needs the network, so it only runs when asked:
 *
 *     SCREENSHOTS=1 ./gradlew :shared:jvmTest --tests '*Screenshots*'
 */
class Screenshots {
    private val owner = object : LifecycleOwner, ViewModelStoreOwner {
        val registry = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
        override val lifecycle: Lifecycle get() = registry
        override val viewModelStore = ViewModelStore()
    }

    private fun shoot(name: String, widthDp: Int, heightDp: Int, seconds: Int = 12, content: @Composable () -> Unit = { App() }) {
        if (System.getenv("SCREENSHOTS") == null) return
        val density = 1.5f
        lateinit var scene: ImageComposeScene
        onMain { scene = ImageComposeScene((widthDp * density).toInt(), (heightDp * density).toInt(), Density(density)) {
            CompositionLocalProvider(LocalLifecycleOwner provides owner, LocalViewModelStoreOwner provides owner) {
                content()
            }
        } }
        val start = System.nanoTime()
        repeat(seconds * 5) {
            onMain { scene.render(System.nanoTime() - start) }
            Thread.sleep(200)
        }
        onMain {
            val image = scene.render(System.nanoTime() - start)
            File("/tmp/kmpq-shots").mkdirs()
            File("/tmp/kmpq-shots/$name.png").writeBytes(image.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            scene.close()
        }
    }

    // Lifecycle and navigation insist on the main thread, which on the JVM is the Swing event thread.
    private fun onMain(block: () -> Unit) = javax.swing.SwingUtilities.invokeAndWait(block)

    @Test fun phone() = shoot("phone", 412, 900)

    @Test fun tablet() = shoot("tablet", 900, 1200)

    @Test fun desktop() = shoot("desktop", 1440, 900)
}
