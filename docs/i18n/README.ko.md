# 스풀레저 (SpoolLedger)

> **오프라인 우선 3D 필라멘트 스풀 보관함, 미터 물리 계산기 & 출력 비용 견적기 — 광고 없음, 필수 가입 없음.**

> **언어:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | 한국어 | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

**SpoolLedger** (`io.appfactory.spoolledger`)는 3D 프린팅 취미 사용자, 메이커, 프린트 팜을 위한 오프라인 우선 Android 앱으로 정밀한 필라멘트 재고 추적, 그램-미터 변환, FDM/레진 출력 비용 견적을 제공합니다.

## 기능 및 플랜

### 무료 기능 (100% 오프라인, 광고 제로)
- **무제한 스풀 보관함**: 브랜드, 소재(PLA, PETG, ABS, TPU, ASA), 색상 견본, 노즐/베드 온도 및 잔량 추적.
- **테어 차감 미터 계산기**: 총 중량에서 빈 스풀 무게를 빼서 남은 길이와 시간 계산.
- **출력 비용 & 전기 요금 계산기**: 그램, kWh 요율, 시간, 실패 여유분 기반 원가 산출.
- **자동 그램 차감**: 완료된 출력 작업을 기록해 활성 스풀에서 즉시 차감.
- **JSON/CSV 내보내기 & 가져오기**: 로컬 백업 및 복원.
- **홈 화면 위젯**: 부족 스풀 알림과 최신 견적 확인.

### Pro 공방 기능
- **상업용 견적 빌더**: 시간당 감가상각, 인건비, 인서트 부자재, 마켓 수수료, 이익 마진 포함.
- **멀티 스풀 할당**: 다중 소재 출력 작업 관리.
- **대량 할인 매트릭스**: 대량 주문용 구간별 단가 계산.
- **습도 & 건조 로그**: 습기에 민감한 소재(나일론, PETG, TPU) 관리.
- **브랜드 PDF & Markdown 견적서**: 고객용 전문 문서 내보내기.
- **AI 출력 단가 어드바이저**: 마진 및 소재 교체 추천.

## 프라이버시 및 듀얼 플레이버 구조
- **`foss`**: 100% 오픈소스, 인터넷 권한 없음, 추적기 없음, GMS/Firebase 미포함.
- **`play`**: 선택적 Google/이메일 로그인 및 격리된 클라우드 동기화 지원.

## 소스에서 빌드하기
JDK 17 및 Android SDK (API 35) 필요:
```bash
./gradlew assembleFossDebug
```
MIT 라이선스로 배포됩니다 ([LICENSE](../../LICENSE)).
