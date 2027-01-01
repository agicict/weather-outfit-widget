# Today's Outfit — weather widget

**English** | [한국어](README.ko.md)

An Android home screen widget that shows what to wear today as a garment on a hanger, based on the weather and fine dust. The widget's on-screen text is Korean.

**[How to install](#install)**

## Install

There is no APK. A widget made with Claude [can't be shared directly](https://support.claude.com/en/articles/18999073-make-your-own-home-screen-widgets-with-claude-for-android), so you ask Claude to make your own copy from this code.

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

## Usage

- This is source code for the Claude Android app's widget runtime. It is **not** a standalone Android app and does not build into an APK.
- The location is set to Seoul City Hall. To change it, tell Claude your city when you install it, or edit `PLACE` in `widget.js`.
- Text and thresholds are in `WORDS`, `LIMITS` and `TIMES` in `widget.js`.

| File | Content |
|---|---|
| `widget.js` | Drawing, data loading and outfit rules |
| `widget.json` | Widget metadata |
| `docs/images/` | Example renders |

## Data and attribution

- [Weather data by Open-Meteo.com](https://open-meteo.com/), licensed [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The widget converts the values into outfit advice.
- Air quality: Copernicus Atmosphere Monitoring Service (CAMS) data through the [Open-Meteo Air Quality API](https://open-meteo.com/en/docs/air-quality-api).
- The free Open-Meteo API is for non-commercial use ([terms](https://open-meteo.com/en/terms)).
- The widget screen itself shows no attribution. Add it if you distribute the widget to others.

## License

[MIT](LICENSE), with exclusions listed at the top of the license file (common widget wrapper and weather data). Created with Claude.
