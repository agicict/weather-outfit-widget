# 오늘의 옷차림 — 날씨 위젯

[English](README.md) | **한국어**

날씨와 미세먼지에 따라 오늘 입을 옷을 옷걸이에 걸어 보여주는 안드로이드 홈 화면 위젯.

**[설치 방법 바로가기](#설치-방법)**

## 설치 방법

APK 파일은 없음. Claude로 만든 위젯은 [직접 공유할 수 없어서](https://support.claude.com/ko/articles/18999073), 각자 이 코드를 Claude에게 주고 자기 위젯을 만들어야 함.

**필요한 것**

- Claude Pro, Max 또는 Ultra 요금제 (홈 화면 위젯은 베타 기능)
- Android 12 이상, 최신 Claude 앱, Android System WebView 140 이상

**순서**

1. [`widget.js`](widget.js)와 [`widget.json`](widget.json) 내려받기: 각 파일을 열고 **Download raw file** 버튼을 누름.
2. Claude 앱에서 새 채팅 시작 (시크릿 채팅은 불가). 최신 Opus 또는 Sonnet 모델 권장.
3. 두 파일을 첨부하고 아래 문장을 자기 도시로 바꿔 전송.

   ```
   첨부한 widget.js와 widget.json으로 Android 홈 화면 위젯을 만들어 줘. 디자인과 규칙은 그대로 유지해 줘. 내 도시: 부산
   ```

4. 위젯 카드에서 **허용**이 나오면 누르고, 크기를 고른 뒤 **홈 화면에 추가**를 눌러 확인.

나중에 다시 추가하려면: 홈 화면 길게 누르기 → **위젯** → **Claude** → 크기 선택 → 이 위젯 선택.

> 이 순서는 다른 계정에서 시험해 보지 않았음. Claude가 코드를 바탕으로 다시 만들기 때문에 결과가 조금 다를 수 있음. 앱에서 `.js` 파일이 첨부되지 않으면 이름을 `widget.js.txt`로 바꿀 것.

## 화면 예시

<table>
<tr>
<td align="center" valign="top"><img src="docs/images/freezing.png" width="240" alt="한파 (−8°C): 코트 · 목도리 · 비니"><br><sub>한파 (−8°C): 코트 · 목도리 · 비니</sub></td>
<td align="center" valign="top"><img src="docs/images/chilly.png" width="240" alt="쌀쌀함 (9°C): 가벼운 재킷"><br><sub>쌀쌀함 (9°C): 가벼운 재킷</sub></td>
<td align="center" valign="top"><img src="docs/images/mild.png" width="240" alt="선선함 (15°C): 스웨터"><br><sub>선선함 (15°C): 스웨터</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/images/hot.png" width="240" alt="더위 (26°C): 반팔 · 선글라스"><br><sub>더위 (26°C): 반팔 · 선글라스</sub></td>
<td align="center" valign="top"><img src="docs/images/rain.png" width="240" alt="14시부터 비: 레인코트 · 우산"><br><sub>14시부터 비: 레인코트 · 우산</sub></td>
<td align="center" valign="top"><img src="docs/images/snow.png" width="240" alt="11시부터 눈: 코트 · 목도리 · 비니"><br><sub>11시부터 눈: 코트 · 목도리 · 비니</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/images/mixed.png" width="240" alt="비와 눈: 빗방울 · 눈송이"><br><sub>비와 눈: 빗방울 · 눈송이</sub></td>
<td align="center" valign="top"><img src="docs/images/dust.png" width="240" alt="미세먼지 나쁨: 방독면 · 빨간 수치"><br><sub>미세먼지 나쁨: 방독면 · 빨간 수치</sub></td>
<td align="center" valign="top"><img src="docs/images/windy.png" width="240" alt="강풍 (7°C): 코트 · 목도리"><br><sub>강풍 (7°C): 코트 · 목도리</sub></td>
</tr>
<tr>
<td align="center" valign="top"><img src="docs/images/tomorrow.png" width="240" alt="20시 이후: 내일 옷차림 안내"><br><sub>20시 이후: 내일 옷차림 안내</sub></td>
<td align="center" valign="top"><img src="docs/images/nodata.png" width="240" alt="예보 수신 전: 빈 옷걸이"><br><sub>예보 수신 전: 빈 옷걸이</sub></td>
</tr>
</table>

> `widget.js`의 그리기 코드를 데스크톱 브라우저에서 가상의 예시 데이터로 렌더링한 이미지. 휴대폰에서는 글꼴·그림자가 다를 수 있음.

## 크기별 화면

**작게**<br>
<img src="docs/images/size-small.png" width="170" alt="작게">

**가로형**<br>
<img src="docs/images/size-wide.png" width="340" alt="가로형">

**세로형**<br>
<img src="docs/images/size-tall.png" width="170" alt="세로형">

**크게**<br>
<img src="docs/images/size-large.png" width="340" alt="크게">

**납작형**<br>
<img src="docs/images/size-flat.png" width="260" alt="납작형">

## 날씨 효과

| 예보 | 옷 뒤 배경 |
|---|---|
| 비 | 빗방울과 빗줄기 |
| 눈 | 눈송이 |
| 비와 눈 | 빗방울과 눈송이를 나눠 배치 |

효과는 옷 종류와 상관없이 표시됨. 비와 눈이 섞인 날의 안내 문구에는 둘 중 하나만 적힘.

## 옷차림 결정 기준

07–21시 중 남은 시간 가운데 가장 추운 3시간의 **체감온도** 평균을 사용함. 위젯의 큰 숫자는 현재 기온임.

| 체감온도 | 옷 |
|---|---|
| 6°C 미만 | 따뜻한 코트 |
| 6°C 이상 13°C 미만 | 가벼운 재킷 |
| 13°C 이상 19°C 미만 | 스웨터 |
| 19°C 이상 | 반팔 티셔츠 |

| 조건 | 결과 |
|---|---|
| 가장 따뜻한 시간의 체감 24°C 이상 | 한 단계 가볍게 (체감 13°C 미만인 시간이 있으면 반팔은 제외) |
| 비 오는 시간 3시간 이상(강풍이면 1시간 이상), 6°C 이상 19°C 미만 | 레인코트 |
| 비 예보 | 우산 (강풍에 레인코트를 입으면 제외) |
| 4°C 미만, 또는 강풍이면서 10°C 미만 | 목도리 |
| 1°C 미만 | 비니 |
| 자외선 지수 5 이상, 눈비 없음, 마스크 없음 | 선글라스 |
| 현재 PM10 81 이상 또는 PM2.5 36 µg/m³ 이상 | 방독면 |

강풍은 돌풍 55 km/h 이상. 강수확률 50% 이상(비·눈 예보가 있으면 25% 이상)인 시간을 눈비 오는 시간으로 봄.

## 사용

- Claude 안드로이드 앱의 위젯 실행 환경용 소스 코드임. 단독 안드로이드 앱이 **아니며** APK로 빌드되지 않음.
- 위치는 서울 시청으로 설정돼 있음. 바꾸려면 설치할 때 Claude에게 도시를 말하거나 `widget.js`의 `PLACE`를 수정.
- 문구와 기준값은 `widget.js`의 `WORDS`, `LIMITS`, `TIMES`에 있음.

| 파일 | 내용 |
|---|---|
| `widget.js` | 그리기, 데이터 수신, 옷차림 규칙 |
| `widget.json` | 위젯 메타데이터 |
| `docs/images/` | 예시 이미지 |

## 데이터 출처

- [Weather data by Open-Meteo.com](https://open-meteo.com/), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). 위젯은 이 값을 옷차림 안내로 가공함.
- 대기질: [Open-Meteo Air Quality API](https://open-meteo.com/en/docs/air-quality-api)를 통한 Copernicus Atmosphere Monitoring Service (CAMS) 데이터.
- Open-Meteo 무료 API는 비상업 용도용임 ([약관](https://open-meteo.com/en/terms)).
- 위젯 화면에는 출처 표시가 없음. 다른 사람에게 배포하려면 추가해야 함.

## 라이선스

[MIT](LICENSE). 단, 라이선스 파일 맨 위에 적은 항목(위젯 공통 틀, 날씨 데이터)은 제외. Claude로 제작.
