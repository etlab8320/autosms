# 자동문자 (AutoSMS)

전화 수신 시 발신자에게 사전 설정된 문자를 자동으로 발송하는 Android 앱.

## 기능
- 전화 수신 감지 (BroadcastReceiver, 백그라운드 상시 실행)
- 수신 즉시 발신자에게 자동 문자 발송
- 자동 발송 메시지 내용 설정/저장
- 자동 응답 ON/OFF 토글
- 특정 번호 제외 (화이트리스트)

## 스펙
- minSdk: 26 (Android 8.0)
- targetSdk: 34 (Android 14)
- 패키지명: com.etlab.autosms

## APK 빌드

### 방법 1: Android Studio
1. Android Studio에서 프로젝트 열기
2. Build > Build Bundle(s) / APK(s) > Build APK(s)
3. `app/build/outputs/apk/debug/app-debug.apk` 생성됨

### 방법 2: 커맨드라인
```bash
# Debug APK
./gradlew assembleDebug
# 결과: app/build/outputs/apk/debug/app-debug.apk

# Release APK (서명 필요)
./gradlew assembleRelease
```

## 필요 권한
- READ_PHONE_STATE: 전화 수신 감지
- SEND_SMS: 문자 발송
- READ_CALL_LOG: 발신자 번호 확인
- FOREGROUND_SERVICE: 백그라운드 실행
- POST_NOTIFICATIONS: 서비스 알림 (Android 13+)

## 설치 후 설정
1. 앱 실행 → 권한 허용
2. 자동 응답 토글 ON
3. 원하는 메시지 입력 후 저장
4. (선택) 제외 번호 등록
