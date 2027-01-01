# Today's Outfit — weather widget

**English** | [한국어](README.ko.md)

An Android home screen widget that shows what to wear today as a garment on a hanger, based on the weather and fine dust. The Claude widget's text is Korean; the APK app shows Korean or English, following the phone.

**[How to install](#install)**

## Install

Choose one of the two.

| | APK app | Claude widget |
|---|---|---|
| Claude plan | Not needed | Pro, Max or Ultra |
| Android | 8 or later | 12 or later |
| Language | Korean or English, following the phone | Korean (ask Claude to change it) |
| Place | City search or current location, in the app | Tell Claude your city |

### APK (no Claude needed)

1. On your phone, open [Releases](https://github.com/agicict/weather-outfit-widget/releases) and download `outfit-today.apk`.
2. Open the file. If asked, allow installing **unknown apps**. Play Protect may show a warning.
3. Open **Outfit Today**, then search for a city or turn on **Use my location**. It starts with Seoul.
4. Tap **Add the widget to the home screen**. Resize it on the home screen.

- The forecast is fetched about every 30 minutes; battery saving can delay it.
- To have the widget follow you, also tap **Allow all the time** in the app. Without it, the location is updated only when you open the app.
- A release marked **Pre-release** is a test build signed with a temporary key: to install a newer version, remove the old app first.
- Drawing and behavior are checked by automated tests. It has **not yet been tried on a real phone**.

### With Claude

A widget made with Claude [can't be shared directly](https://support.claude.com/en/articles/18999073-make-your-own-home-screen-widgets-with-claude-for-android), so you ask Claude to make your own copy from this code.

**You need**

- A Claude Pro, Max or Ultra plan (home screen widgets are in beta)
- Android 12 or later, the latest Claude app, and Android System WebView 140 or later

**Steps**

1. Download [`widget.js`](widget.js) and [`widget.json`](widget.json): open each file and use **Download raw file**.
2. In the Claude app, start a new chat (not incognito). The newest Opus or Sonnet model works best.
3. Attach both files and send this message with your city:

   ```
   Make me an Android home screen widget from the attached widget.js and widget.json. Keep the design and rules as they are. My city: Busan
   ```

4. On the widget card, tap **Allow** if asked, pick a size, tap **Add to home screen**, and confirm.

To add it again later: touch and hold the home screen → **Widgets** → **Claude** → choose a size → pick this widget.

> These steps have not been tested from a second account. Claude builds the widget again from the code, so the result may differ slightly. If the app does not accept the `.js` file, rename it to `widget.js.txt`.

## How it looks

<table>
<tr>
<td align="center" valign="top"><img src="docs/images/freezing.png" width="240" alt="Freezing (−8°C): coat, scarf, beanie"><br><sub>Freezing (−8°C): coat, scarf, beanie</sub></td>
<td align="center" valign="top"><img src="docs/images/chilly.png" width="240" alt="Chilly (9°C): light jacket"><br><sub>Chilly (9°C): light jacket</sub></td>
<td align="center" valign="top"><img src="docs/images/mild.png" width="240" alt="Mild (15°C): sweater"><br><sub>Mild (15°C): sweater</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/images/hot.png" width="240" alt="Hot (26°C): T-shirt, sunglasses"><br><sub>Hot (26°C): T-shirt, sunglasses</sub></td>
<td align="center" valign="top"><img src="docs/images/rain.png" width="240" alt="Rain from 14:00: raincoat, umbrella"><br><sub>Rain from 14:00: raincoat, umbrella</sub></td>
<td align="center" valign="top"><img src="docs/images/snow.png" width="240" alt="Snow from 11:00: coat, scarf, beanie"><br><sub>Snow from 11:00: coat, scarf, beanie</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/images/mixed.png" width="240" alt="Rain and snow: drops and flakes"><br><sub>Rain and snow: drops and flakes</sub></td>
<td align="center" valign="top"><img src="docs/images/dust.png" width="240" alt="Bad fine dust: gas mask, red readings"><br><sub>Bad fine dust: gas mask, red readings</sub></td>
<td align="center" valign="top"><img src="docs/images/windy.png" width="240" alt="Strong wind (7°C): coat, scarf"><br><sub>Strong wind (7°C): coat, scarf</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/images/tomorrow.png" width="240" alt="After 20:00: advice for tomorrow"><br><sub>After 20:00: advice for tomorrow</sub></td>
<td align="center" valign="top"><img src="docs/images/nodata.png" width="240" alt="No forecast yet: bare hanger"><br><sub>No forecast yet: bare hanger</sub></td>
</tr>
</table>

> These images were rendered from the drawing code in `widget.js` in a desktop browser with made-up sample data. Fonts and shadows may differ on a phone.

## Sizes

**Small**<br>
<img src="docs/images/size-small.png" width="170" alt="Small">

**Wide**<br>
<img src="docs/images/size-wide.png" width="340" alt="Wide">

**Tall**<br>
<img src="docs/images/size-tall.png" width="170" alt="Tall">

**Large**<br>
<img src="docs/images/size-large.png" width="340" alt="Large">

**Flat**<br>
<img src="docs/images/size-flat.png" width="260" alt="Flat">

## Weather effects

| Forecast | Behind the garment |
|---|---|
| Rain | Raindrops and rain streaks |
| Snow | Snowflakes |
| Both | Raindrops and snowflakes, spread out |

The effects appear with any garment. On a day with both, the text line names only one of them.

## How the outfit is chosen

Based on the *feels-like* temperature, using the average of the 3 coldest hours from 07:00 to 21:00 (hours still to come). The large number on the widget is the current air temperature.

| Feels-like | Garment |
|---|---|
| below 6°C | Warm coat |
| 6 to below 13°C | Light jacket |
| 13 to below 19°C | Sweater |
| 19°C and above | T-shirt |

| Condition | Result |
|---|---|
| Warmest hour feels 24°C or more | One layer lighter (no T-shirt if any hour feels below 13°C) |
| 3+ rainy hours (1+ if windy), 6 to below 19°C | Raincoat |
| Rain expected | Umbrella (not with a raincoat in strong wind) |
| Below 4°C, or windy and below 10°C | Scarf |
| Below 1°C | Beanie |
| UV index 5+, no rain or snow, no mask | Sunglasses |
| PM10 ≥ 81 or PM2.5 ≥ 36 µg/m³ now | Gas mask |

"Windy" means gusts of 55 km/h or more. An hour counts as wet at 50% precipitation probability, or 25% when rain or snow is forecast.

## Code

- `widget.js` is source code for the Claude Android app's widget runtime. The location is set to Seoul City Hall; text and thresholds are in `WORDS`, `LIMITS` and `TIMES`.
- `android/` is a standalone app with the same drawing and rules ported to Kotlin. It uses no Play Services and no libraries beyond Kotlin's own.

| File | Content |
|---|---|
| `widget.js` | Drawing, data loading and outfit rules |
| `widget.json` | Widget metadata |
| `android/` | APK app source and tests |
| `.github/workflows/android.yml` | APK build and release |
| `docs/images/` | Example renders |

### Build the APK yourself

You need JDK 17, Android SDK 35 and Gradle 8.11.1.

```
gradle -p android testDebugUnitTest assembleRelease
```

To sign with your own key, set `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. For GitHub builds, put the key file as base64 in the `KEYSTORE_BASE64` secret instead of `KEYSTORE_FILE`. Never commit the key file.

## Data and attribution

- [Weather data by Open-Meteo.com](https://open-meteo.com/), licensed [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The widget converts the values into outfit advice.
- Air quality: Copernicus Atmosphere Monitoring Service (CAMS) data through the [Open-Meteo Air Quality API](https://open-meteo.com/en/docs/air-quality-api).
- The free Open-Meteo API is for non-commercial use ([terms](https://open-meteo.com/en/terms)).
- The APK app shows the attribution on its screen. The `widget.js` widget shows none; add it if you distribute that widget to others.
- The APK app sends the place's coordinates (rounded to about 1 km) to Open-Meteo, and uses the phone's geocoding service for city search and place names. It has no server, account, ads or tracking.

## License

[MIT](LICENSE), with exclusions listed at the top of the license file (common widget wrapper, the code that follows it, and weather data). Created with Claude.
