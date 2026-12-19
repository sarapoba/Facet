# FACET

하이엔드 주얼리 실시간 경매와 1인 메이커 프리오더 펀딩을 결합한 플랫폼

한화시스템 BEYOND SW 캠프 24기 2~4차 프로젝트 (2026.01 ~ 2026.04), 팀 3명

## 내가 맡은 일

이후경([@sarapoba](https://github.com/sarapoba)). 회원과 포인트 충전을 맡았다.

| 영역 | 내용 |
|---|---|
| 소셜 로그인 | Google OAuth 2.0 로그인 |
| 포인트 충전 | PortOne 결제. 결제 전에 주문을 저장하고, 결제 뒤 서버가 PortOne에 다시 조회해 금액이 같을 때만 충전 |
| 회원 | 회원 정보 수정, 비밀번호 변경, 주문·경매 참여 내역 조회 |
| 문서 | Swagger API 문서, 시스템 구조 설명 |

## 폴더

| 폴더 | 내용 | 원본 레포 |
|---|---|---|
| [backend/](backend/) | Spring Boot API 서버 | [be24-3rd-fisher-Facet](https://github.com/beyond-sw-camp/be24-3rd-fisher-Facet) |
| [frontend/](frontend/) | Vue 3 클라이언트 (`frontend/vue/`) | [be24-2nd-fisher-Facet](https://github.com/beyond-sw-camp/be24-2nd-fisher-Facet) |
| [deploy/](deploy/) | Kubernetes Blue/Green 무중단 배포, Jenkins, Ansible 구성과 테스트 기록 | [be24-4th-fisher-Facet](https://github.com/beyond-sw-camp/be24-4th-fisher-Facet) |

세 조직 레포를 커밋 이력을 보존한 채 한 레포로 합쳤습니다. 각 폴더의 README에 상세 내용이 있습니다.
