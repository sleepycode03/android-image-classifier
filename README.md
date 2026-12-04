<div align="center">

# 📱 고독한 짤 분류기 (Android Image Classifier)
**Kotlin · Java · SQLite · ForegroundService 기반 Android 이미지 자동 분류 앱**

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Java](https://img.shields.io/badge/Java-Android-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/Database-SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white)
![MinSDK](https://img.shields.io/badge/MinSDK-16-3DDC84?style=flat-square&logo=android&logoColor=111827)

<p><strong>📅 <code>2020.01.26</code></strong></p>

</div>

---

## 📸 실행 화면

| 메인 · 필터 실행 화면 | 내장 파일 탐색기 (FileExplorer) |
| :---: | :---: |
| ![메인 · 필터 실행 화면](screenshots/main.png) | ![내장 파일 탐색기](screenshots/explorer.png) |

---

## 📌 프로젝트 소개

카카오톡 등에서 저장되는 이미지를 매번 갤러리에서 수동으로 정리해야 하는 불편을 줄이기 위해 제작한 **Android 네이티브 이미지 자동 분류 앱**입니다.

초기에는 **PhoneGap(Cordova)** 으로 프로토타입을 구현했으나, 로컬 저장소 탐색과 백그라운드 상단 알림바 제어 플러그인의 한계를 겪고 **Android 네이티브(`Kotlin` + `Java`)** 로 재설계하여 완성했습니다.

---

## 🛠 기술 스택

| 구분 | 기술 | 사용 목적 |
| :--- | :--- | :--- |
| **Language** | Kotlin, Java | 액티비티 · 백그라운드 서비스(Kotlin) 및 파일 탐색기 · DB 헬퍼(Java) |
| **UI** | AndroidX `RecyclerView`, Custom `RemoteViews` | 등록된 대상 폴더 목록 표시 및 상단 알림바 커스텀 UI |
| **Background** | `Service` (`startForeground`), `Thread`, `BroadcastReceiver` | 상시 폴더 감시 스레드 및 알림바 좌/우 버튼 폴더 전환 |
| **Storage** | `SQLiteOpenHelper`, Android `File` API | 사용자가 등록한 대상 폴더 목록 영속 저장 및 파일 이동 |

---

## ⚙️ 작동 흐름

1. **대상 폴더 등록 (`MainActivity.kt` → `FileExplorer.java` → `SQLiteControl.java`)**
   - 앱 내 파일 탐색기를 통해 이미지를 분류해 넣을 대상 폴더를 선택하면 `katalkimage.db`(SQLite)에 저장하고 가로 스크롤 `RecyclerView`로 표시합니다.
2. **상단 알림바 실행 (`NotiService.kt`)**
   - `START` 버튼을 누르면 `NotiService`가 포그라운드 서비스(`startForeground`)로 시작되며, 커스텀 알림바(`notibar_layout.xml`)에 현재 선택된 대상 폴더명을 표시합니다.
3. **알림바 내 즉시 폴더 전환 (`left_switch_listener`, `right_switch_listener`)**
   - 앱을 다시 열지 않고도 알림바의 좌/우 화살표 버튼(`BroadcastReceiver`)을 눌러 저장 대상 폴더를 즉시 전환할 수 있습니다.
4. **백그라운드 자동 분류 (`folder_filtering_thread`)**
   - 백그라운드 스레드가 `Pictures/KakaoTalk` 경로를 감시하며 새 이미지가 감지되면 현재 선택된 대상 폴더(`goal_folder_dir`)로 자동 이동시킵니다.

---

## 📂 프로젝트 구조

```text
app/src/main/
├── AndroidManifest.xml                # 권한(저장소·포그라운드 서비스), 액티비티·서비스·리시버 등록
├── java/com/example/katalkimage/
│   ├── MainActivity.kt                # 메인 화면, 폴더 목록 RecyclerView, 필터링 ON/OFF 제어
│   ├── NotiService.kt                 # 포그라운드 알림바, 좌/우 전환 리시버, 자동 분류 스레드
│   ├── ForegroundApp.kt               # NotificationChannel 초기화
│   ├── FileExplorer.java              # 내부 저장소 폴더 탐색 및 선택 액티비티
│   ├── MyAdapter.java                 # RecyclerView 폴더 카드 어댑터 (선택/삭제)
│   ├── SQLiteHelper.java              # katalkimage.db 스키마 정의
│   ├── SQLiteControl.java             # 폴더 목록 INSERT / SELECT / DELETE 제어
│   └── folder_info.java               # 폴더 정보 모델 클래스
└── res/layout/
    ├── activity_main.xml
    ├── fileexplorer.xml
    ├── folder_item.xml
    └── notibar_layout.xml             # 커스텀 상단 알림바 레이아웃
```

- `screenshots/`: 메인 필터 화면(`main.png`) 및 내장 파일 탐색기(`explorer.png`) 실행 캡처
