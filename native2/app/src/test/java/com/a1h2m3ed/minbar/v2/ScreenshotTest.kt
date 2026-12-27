package com.a1h2m3ed.minbar.v2

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w411dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotTest {

    private fun capture(name: String, clazz: Class<out Activity>) {
        Ticker.instant = true
        val activity = Robolectric.buildActivity(clazz).setup().get()
        val view: View = activity.window.decorView
        view.measure(
            View.MeasureSpec.makeMeasureSpec(1236, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2745, View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, 1236, 2745)
        val bmp = Bitmap.createBitmap(1236, 2745, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bmp))
        val out = File("build/screenshots").apply { mkdirs() }
        File(out, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("wrote build/screenshots/$name.png")
    }

    @Test fun splash() = capture("01-splash", SplashActivity::class.java)
    @Test fun home() = capture("02-home", HomeActivity::class.java)
    @Test fun homeMenu() {
        Ticker.instant = true
        val a = Robolectric.buildActivity(HomeActivity::class.java).setup().get()
        a.findViewById<View>(R.id.home_menu_btn)?.performClick()
        val view = a.window.decorView
        view.measure(View.MeasureSpec.makeMeasureSpec(1236, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2745, View.MeasureSpec.EXACTLY))
        view.layout(0, 0, 1236, 2745)
        val bmp = Bitmap.createBitmap(1236, 2745, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bmp))
        val out = File("build/screenshots").apply { mkdirs() }
        File(out, "03-home-menu.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    @Test fun search() = capture("13-search", SearchActivity::class.java)
    @Test fun sheikhs() = capture("04-sheikhs-list", SheikhsActivity::class.java)
    @Test fun sheikh() = capture("05-sheikh-sharaawi", SheikhActivity::class.java)
    @Test fun sermonsChooser() = capture("10-sermons-chooser", SermonsSheikhsActivity::class.java)
    @Test fun sermons() = capture("09-sermons-sheikhs", SermonsActivity::class.java)
    @Test fun sermonPlayer() {
        val i = android.content.Intent(Robolectric.buildActivity(SermonsActivity::class.java).setup().get(), SermonPlayerActivity::class.java)
        val a = Robolectric.buildActivity(SermonPlayerActivity::class.java, i).setup().get()
        val view = a.window.decorView
        view.measure(View.MeasureSpec.makeMeasureSpec(1236, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2745, View.MeasureSpec.EXACTLY))
        view.layout(0, 0, 1236, 2745)
        val bmp = Bitmap.createBitmap(1236, 2745, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bmp))
        val out = File("build/screenshots").apply { mkdirs() }
        File(out, "11-sermon-player.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    @Test fun about() = capture("12-about", AboutActivity::class.java)
}
