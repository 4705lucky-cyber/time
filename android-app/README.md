# TIME Android 앱

TIME 학생 플래너를 Android WebView 앱으로 실행하는 네이티브 Android 프로젝트입니다. 기존 웹앱의 화면과 localStorage 데이터 구조를 유지하고, 앱에서 일정이 저장되면 Android 홈 화면 위젯용 SharedPreferences도 갱신합니다.

## 빌드
1. Android Studio에서 이 폴더(`android-app`)를 엽니다.
2. Android SDK 35 및 JDK 17을 설치하고 Gradle Sync를 진행합니다.
3. 에뮬레이터 또는 Android 기기를 연결한 뒤 Run을 누릅니다.
4. APK는 Android Studio의 Build > Build APK(s)에서 생성할 수 있습니다.

## 홈 화면 위젯
앱을 한 번 실행하고 시간표 일정을 저장한 다음, 런처의 위젯 메뉴에서 **TIME 오늘의 시간표**를 홈 화면에 추가하세요. 일정 저장 시 위젯 데이터가 갱신됩니다.

## 데이터
시간표와 할 일은 WebView의 앱 내부 localStorage에 저장됩니다. 시간표는 JavaScript bridge를 통해 Android SharedPreferences에도 전달되어 홈 화면 위젯에 표시됩니다. 웹 브라우저의 기존 데이터와 자동 동기화되지는 않습니다.

## 참고
이 저장소에는 Android Studio용 Gradle 프로젝트가 포함되어 있습니다. 실제 기기별 빌드·설치 검증과 서명된 배포용 APK 생성은 Android Studio 환경에서 별도로 수행해야 합니다.
