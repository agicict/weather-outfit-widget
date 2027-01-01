// The settings screen: where, which unit, refresh, and adding the widget.
package io.github.agicict.outfit

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.util.Date
import kotlin.concurrent.thread
import kotlin.math.min

private const val ASK_LOCATION = 1
private const val ASK_ALWAYS = 2

class MainActivity : Activity() {
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private lateinit var follow: Switch
    private lateinit var always: LinearLayout
    private lateinit var results: LinearLayout
    private lateinit var city: EditText

    private val store get() = Store(this)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun LinearLayout.add(view: View, top: Int = 8, width: Int = MATCH_PARENT) =
        addView(view, LinearLayout.LayoutParams(width, WRAP_CONTENT).apply { topMargin = dp(top) })

    private fun text(value: CharSequence, size: Float = 15f, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun button(label: Int, click: () -> Unit) = Button(this).apply {
        setText(label)
        isAllCaps = false
        setOnClickListener { click() }
    }

    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        val page = column().apply { setPadding(dp(20), dp(20), dp(20), dp(32)) }

        page.add(text(getString(R.string.app_name), 24f, true), 0)
        preview = ImageView(this).apply { adjustViewBounds = true }
        page.add(preview, 16, WRAP_CONTENT)
        status = text("", 13f)
        page.add(status)
        page.add(button(R.string.add_widget) { pin() }, 12)

        page.add(text(getString(R.string.section_place), 18f, true), 24)
        follow = Switch(this).apply {
            setText(R.string.use_location)
            textSize = 15f
            isChecked = store.follow
            setOnCheckedChangeListener { _, on -> following(on) }
        }
        page.add(follow)
        always = column().apply {
            add(text(getString(R.string.allow_always_why), 13f), 0)
            add(button(R.string.allow_always) { askAlways() }, 4)
        }
        page.add(always)
        city = EditText(this).apply {
            setHint(R.string.city_hint)
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setOnEditorActionListener { _, _, _ -> search(); true }
        }
        page.add(city, 12)
        page.add(button(R.string.search) { search() }, 4)
        results = column()
        page.add(results, 4)

        page.add(text(getString(R.string.section_unit), 18f, true), 24)
        val units = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        for ((value, label) in listOf("auto" to getString(R.string.unit_auto), "c" to "°C", "f" to "°F")) {
            val choice = RadioButton(this).apply {
                id = View.generateViewId()
                text = label
                tag = value
                setPadding(0, 0, dp(20), 0)
            }
            units.addView(choice)
            if (store.unit == value) units.check(choice.id)
        }
        units.setOnCheckedChangeListener { group, id ->
            store.unit = group.findViewById<RadioButton>(id).tag as String
            show()
            redraw()
        }
        page.add(units)

        page.add(button(R.string.refresh_now) { reload(force = true) }, 24)
        val credits = text(getString(R.string.credits), 13f)
        Linkify.addLinks(credits, Linkify.WEB_URLS)
        credits.movementMethod = LinkMovementMethod.getInstance()
        page.add(credits, 24)

        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            addView(page)
        })
    }

    override fun onResume() {
        super.onResume()
        show()
        reload(force = false)
    }

    private fun redraw() {
        val app = applicationContext
        thread { Refresh.draw(app) }
    }

    private fun show() {
        val width = min(360, resources.configuration.screenWidthDp - 40).toFloat()
        val look = Render.current(this)
        preview.setImageBitmap(Render.picture(this, Render.sheet(this, look), width, 190f))
        preview.contentDescription = Render.spoken(this, look)
        val loaded = store.loaded
        status.text = if (loaded == 0L || store.here != store.key) getString(R.string.waiting_first, store.name)
        else getString(R.string.updated_at, store.name, android.text.format.DateFormat.getTimeFormat(this).format(Date(loaded)))
        always.visibility = if (store.follow && Build.VERSION.SDK_INT >= 29 && !Place.allowedAlways(this)) View.VISIBLE else View.GONE
    }

    private fun reload(force: Boolean) {
        val app = applicationContext
        thread {
            val located = !Store(app).follow || Place.update(app, foreground = true)
            val ok = if (force || Refresh.stale(app)) Refresh.load(app) else true
            Refresh.draw(app)
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                show()
                if (!located) toast(R.string.location_failed)
                if (!ok) toast(R.string.refresh_failed) else if (force) toast(R.string.refreshed)
            }
        }
    }

    private fun toast(message: Int) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    private fun following(on: Boolean) {
        if (on == store.follow) return
        if (on && !Place.allowed(this)) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), ASK_LOCATION)
            return
        }
        store.follow = on
        show()
        if (on) reload(force = false)
    }

    private fun askAlways() {
        if (Build.VERSION.SDK_INT >= 29) requestPermissions(arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION), ASK_ALWAYS)
    }

    override fun onRequestPermissionsResult(code: Int, permissions: Array<out String>, grants: IntArray) {
        val granted = grants.firstOrNull() == PackageManager.PERMISSION_GRANTED
        if (code == ASK_LOCATION) {
            if (granted) {
                store.follow = true
                reload(force = false)
            } else {
                follow.isChecked = false
                toast(R.string.location_denied)
            }
        }
        show()
    }

    private fun search() {
        val query = city.text.toString().trim()
        if (query.isEmpty()) return
        getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(city.windowToken, 0)
        val app = applicationContext
        thread {
            val found = Place.search(app, query)
            runOnUiThread {
                results.removeAllViews()
                if (found.isEmpty()) results.add(text(getString(R.string.no_result)))
                for (place in found) {
                    val choice = Button(this).apply {
                        text = if (place.detail.isEmpty()) place.name else "${place.name} (${place.detail})"
                        isAllCaps = false
                        setOnClickListener { choose(place) }
                    }
                    results.add(choice, 0)
                }
            }
        }
    }

    private fun choose(place: Found) {
        store.follow = false
        follow.isChecked = false
        store.setPlace(place.name, place.lat, place.lon)
        results.removeAllViews()
        city.text.clear()
        show()
        reload(force = true)
    }

    private fun pin() {
        val manager = getSystemService(AppWidgetManager::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(ComponentName(this, OutfitWidget::class.java), null, null)
        } else {
            toast(R.string.add_widget_manual)
        }
    }
}
