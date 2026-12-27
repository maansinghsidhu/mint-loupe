# 개인정보 처리방침 — MintLoupe

**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**연락처 이메일:** maanindersinghsidhu@gmail.com  
**시행일:** 2026년 12월 27일

## 1. 오프라인 우선 아키텍처 및 강제 로그인 없음
MintLoupe의 핵심 광학 루페, 쉘돈 1–70 평가 기준, 귀금속 녹임 계산기, 로컬 Room 표본 앨범은 기기에서 100% 오프라인으로 작동합니다. 계정 가입이 필요하지 않으며 앱에는 타사 광고 SDK가 포함되어 있지 않습니다.

## 2. 카메라 권한
`android.permission.CAMERA`는 라이브 매크로 루페 피드를 표시하고 요청 시 검사 프레임을 캡처하는 데만 배타적으로 사용됩니다. 사용자가 선택적 Pro AI 품종 검사를 명시적으로 트리거하지 않는 한 카메라 프레임은 절대 업로드되지 않습니다.

## 3. 선택적 Pro 클라우드 기능
- **Firebase AI Logic (Gemini 2.5 Flash):** *AI 품종 및 민트마크 확인*을 명시적으로 탭하면 검사 프레임과 선택한 동전 시리즈 매개변수가 Gemini 2.5 Flash로 전송되어 구조화된 민트마크 및 마모점 진단을 반환합니다.
- **선택적 Google 로그인 및 Cloud Firestore 동기화:** 소유자 범위 보안 규칙으로 보호되는 Cloud Firestore(`mint-loupe`) 내의 테넌트 격리 계정(`mint-loupe-vec36`) 아래에 저장됩니다.
- **Google Play Billing:** 구독 및 평생 구매는 Google Play에서 직접 처리됩니다.

## 4. 데이터 삭제 및 연락처
앨범 탭에서 언제든지 로컬 표본을 삭제하거나, 설정에서 로그아웃하거나, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 완전한 클라우드 데이터 삭제를 요청할 수 있습니다.
