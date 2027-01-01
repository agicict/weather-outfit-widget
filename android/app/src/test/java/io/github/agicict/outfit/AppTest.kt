// Runs the app on the computer with Android's own drawing code, and saves pictures of it.
package io.github.agicict.outfit

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.ImageView
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ko-rKR-w411dp-h891dp-xhdpi")
class AppTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    private fun save(name: String, bitmap: Bitmap) {
        val dir = File(System.getProperty("renders")!!).apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun draw(name: String, look: Look, width: Float, height: Float, age: String = "") {
        val bitmap = Render.picture(context, Sheet(look, age), width, height)
        assertTrue(bitmap.width > 0)
        save(name, bitmap)
    }

    private val dust = listOf(Dust("미세 24", "미세 24 좋음", false), Dust("초미세 14", "초미세 14 좋음", false))
    private val badDust = listOf(Dust("미세 95", "미세 95 나쁨", true), Dust("초미세 52", "초미세 52 나쁨", true))
    private val parts = listOf(Part("아침", "−3°"), Part("낮", "2°"), Part("저녁", "−1°"))

    private val snow = Look("서울", "−2°", "C", "따뜻한 코트", "13시부터 눈", "coat", listOf("umbrella", "scarf", "beanie"), snow = true, warmth = 0.05, parts = parts, dust = dust)
    private val rain = Look("서울", "14°", "C", "레인코트", "하루 종일 비", "raincoat", listOf("umbrella"), rain = true, warmth = 0.45, parts = parts, dust = dust)
    private val sunny = Look("서울", "27°", "C", "반팔 티셔츠", "맑음 · 눈비 없음", "tee", listOf("sunglasses"), warmth = 0.95, parts = parts, dust = dust)
    private val masked = Look("서울", "10°", "C", "가벼운 재킷", "대체로 눈비 없음", "jacket", emptyList(), mask = true, warmth = 0.35, parts = parts, dust = badDust)
    private val mixed = Look("서울", "1°", "C", "내일: 스웨터", "눈이 오락가락", "sweater", listOf("umbrella", "scarf"), snow = true, rain = true, warmth = 0.2, parts = parts, dust = dust)

    @Test
    fun picturesOfEveryFrame() {
        draw("snow-small", snow, 180f, 200f)
        draw("rain-wide", rain, 374f, 200f, "2시간 전")
        draw("sunny-tall", sunny, 180f, 400f)
        draw("dust-large", masked, 374f, 420f)
        draw("mixed-large", mixed, 374f, 420f)
        draw("sunny-flat", sunny, 320f, 90f)
        draw("nodata-small", Look("서울"), 180f, 200f)
        draw("jacket-wide-odd-cell", masked, 500f, 180f)
    }

    /** A made-up forecast in the form that Open-Meteo answers: cold and snowing from noon. */
    private fun keepForecast() {
        val zone = ZoneId.of("Asia/Seoul")
        val start = LocalDate.now(zone).minusDays(1).atStartOfDay(zone).toEpochSecond()
        fun column(value: (Int) -> Any) = JSONArray().apply { for (i in 0 until 72) put(value(i)) }
        val hourly = JSONObject()
            .put("time", column { start + it * 3600L })
            .put("temperature_2m", column { -2.0 })
            .put("apparent_temperature", column { -6.0 })
            .put("precipitation_probability", column { if (it % 24 >= 13) 80 else 0 })
            .put("weather_code", column { if (it % 24 >= 12) 73 else 3 })
            .put("wind_speed_10m", column { 10.0 })
            .put("wind_gusts_10m", column { 20.0 })
            .put("uv_index", column { 1.0 })
        val reply = JSONObject().put("timezone", "Asia/Seoul").put("utc_offset_seconds", 32400).put("hourly", hourly)
        Store(context).apply { keep(key, reply.toString(), null, System.currentTimeMillis()) }
    }

    @Test
    fun keptForecastBecomesAdvice() {
        keepForecast()
        val look = Render.current(context)
        assertEquals("coat", look.main)
        assertEquals("C", look.unit)
        assertTrue(look.advice, look.advice.endsWith("따뜻한 코트"))
        assertTrue(Render.spoken(context, look).contains("따뜻한 코트"))
    }

    @Test
    fun widgetGetsAPicture() {
        keepForecast()
        val manager = AppWidgetManager.getInstance(context)
        val id = shadowOf(manager).createWidget(OutfitWidget::class.java, R.layout.widget)
        // onUpdate draws on a thread of its own. Wait, so that 2 threads don't fill the test's view at once
        Thread.sleep(3000)
        assertNotNull(shadowOf(manager).getViewFor(id).findViewById<ImageView>(R.id.picture).drawable)
        Refresh.draw(context, intArrayOf(id))
        val picture = shadowOf(manager).getViewFor(id).findViewById<ImageView>(R.id.picture)
        assertNotNull(picture.drawable)
    }

    private fun screen(name: String) {
        keepForecast()
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        shadowOf(android.os.Looper.getMainLooper()).idle()
        val root = activity.window.decorView
        root.measure(
            View.MeasureSpec.makeMeasureSpec(822, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1782, View.MeasureSpec.EXACTLY),
        )
        root.layout(0, 0, 822, 1782)
        val bitmap = Bitmap.createBitmap(822, 1782, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        save(name, bitmap)
    }

    @Test
    fun screenOpensInKorean() = screen("screen-ko")

    @Test
    @Config(qualifiers = "en-rUS-w411dp-h891dp-xhdpi")
    fun screenOpensInEnglish() {
        screen("screen-en")
        val look = Render.current(context)
        assertEquals("F", look.unit)
        assertEquals("Warm coat", look.advice.removePrefix("Tmrw: "))
        draw("english-wide", look, 374f, 200f)
    }

    /** Asks the real weather services. Runs only where LIVE is set. */
    @Test
    fun realForecast() {
        assumeTrue(System.getenv("LIVE") == "1")
        assertTrue(Refresh.load(context))
        val look = Render.current(context)
        assertTrue(look.toString(), look.main.isNotEmpty())
        println(look)
        draw("live-large", look, 374f, 420f)
    }

    /** The city search of Open-Meteo, for phones without a geocoder. */
    @Test
    fun realCitySearch() {
        assumeTrue(System.getenv("LIVE") == "1")
        assertTrue(Place.search(context, "Busan").isNotEmpty())
    }
}
