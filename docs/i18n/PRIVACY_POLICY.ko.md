# 스풀레저 (SpoolLedger) — 개인정보 처리방침

**최종 업데이트:** 2026-12-03 · **패키지 ID:** `io.appfactory.spoolledger`

> **언어:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | 한국어 | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 로컬 우선 저장
필라멘트 스풀 재고, 출력 차감, 건조 주기 기록, 비용 견적은 기기의 오프라인 Room 데이터베이스에 로컬로 저장됩니다.

## 2. 광고 및 추적기 제로
SpoolLedger에는 **광고 SDK**, **행동 분석**, **추적 또는 데이터 판매 라이브러리**가 전혀 포함되어 있지 않습니다.

## 3. 오픈소스 오프라인 모드 (`foss` 버전)
`foss` 빌드는 **`INTERNET` 권한이 전혀 없으며** Google Play 서비스나 Firebase를 포함하지 않습니다. `foss` 버전(및 `play` 버전의 오프라인/미구성 폴백)에서는 모든 재고 관리와 AI 어드바이저 휴리스틱이 기기에서 100% 로컬로 실행됩니다.

## 4. 선택적 클라우드 동기화 및 AI 어드바이저 (`play` 버전)
계정 로그인은 완전히 선택 사항입니다. Google Play 버전에서 Google 또는 이메일로 로그인하면 데이터가 격리된 클라우드 공간(`spool-ledger`)에 동기화됩니다. **설정**에서 언제든 로그아웃하거나 클라우드 계정을 영구 삭제할 수 있습니다.

Google Play 버전에서 **AI 출력 어드바이저**를 실행하면 출력 견적 요약(작업 이름, 선택한 소재, 그램/비용/마진 지표, 선택적 질문)이 **Firebase AI Logic**을 통해 **Google Gemini**로 전송되어 추천을 생성합니다(오프라인 시 기기 내 휴리스틱으로 대체됨).

## 5. 데이터 이동성 및 제어
**설정**에서 JSON 또는 CSV로 재고를 내보내거나 가져오고, 임시 PDF 캐시를 비우거나 앱 내에서 직접 계정을 삭제할 수 있습니다.

## 6. 추정치 고지
비용 견적, 길이 계산, 건조 및 소재 권장 사항은 정보 제공용 공방 추정치입니다. 상업적 제작 전에 항상 노즐/베드 온도, 스풀 무게, 판매 가격을 확인하세요.
