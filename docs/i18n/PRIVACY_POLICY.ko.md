# 개인정보 처리방침 — TonPave

**시행일:** 2026년 12월 28일  
**개발자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** maanindersinghsidhu@gmail.com

## 1. 로컬 우선 데이터 저장
TonPave는 Android Room 및 DataStore를 사용하여 진입로 견적, 플랜트 혼합물 프리셋, 시공사 프로필 설정을 기기에 로컬로 저장합니다. 핵심 아스팔트, 골재, 운송 계산은 계정 없이 100% 오프라인으로 실행됩니다.

## 2. 선택적 클라우드 동기화 및 Google 로그인
설정에서 Google 로그인을 선택하면, TonPave는 저장된 포장 견적을 기기 간에 동기화할 목적으로만 Firebase 인증(Identity Platform 테넌트 `ton-pave-kgnan`) 및 Cloud Firestore (`ton-pave`)를 사용합니다. 데이터는 인증된 사용자 ID에 엄격히 제한됩니다.

## 3. 선택적 AI 계량표 스캐너
Android 사진 Picker를 통해 플랜트 계량표나 진입로 스케치를 파싱하기 위해 사진을 선택하면, 선택된 이미지는 혼합물 밀도, 플랜트 단가, 치수를 추출할 목적으로만 Firebase AI Logic (`gemini-2.5-flash`)으로 전송됩니다. 백그라운드 저장소나 카메라 권한을 절대 요청하지 않습니다.

## 4. 구독 및 결제
인앱 구매 및 구독 (`tonpave_pro_monthly`, `tonpave_pro_yearly`, `tonpave_pro_lifetime`)은 Google Play Billing을 통해 안전하게 처리됩니다. 결제 카드 정보는 수집되거나 저장되지 않습니다.

## 5. 데이터 삭제
앱 내에서 언제든지 저장된 견적을 삭제할 수 있으며, `maanindersinghsidhu@gmail.com`으로 이메일을 보내 클라우드에 동기화된 레코드의 삭제를 요청할 수 있습니다.