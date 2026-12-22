# FACET

> 주얼리 실시간 경매와 프리오더 펀딩을 함께 제공하는 서비스

## 프로젝트 링크

- 팀 저장소: [프론트엔드](https://github.com/beyond-sw-camp/be24-2nd-fisher-Facet) · [백엔드](https://github.com/beyond-sw-camp/be24-3rd-fisher-Facet) · [배포](https://github.com/beyond-sw-camp/be24-4th-fisher-Facet)
- API 테스트 결과: [Swagger 문서 PDF](docs/facet-swagger-ui.pdf)
- 요구사항 정의서: [PDF](docs/3팀%20요구사항%20정의서.pdf)
- 발표 자료: [PDF](docs/Facet_발표.pdf)

## 팀원

| 이름 | GitHub |
|:---|:---|
| 이후경 | [@sarapoba](https://github.com/sarapoba) |
| 전민주 | [@minju0077](https://github.com/minju0077) |
| 이지희 | [@dwg0245](https://github.com/dwg0245) |

## 기술 스택

| 구분 | 사용 기술 |
|:---|:---|
| 백엔드 | Java 17, Spring Boot 3.5, Spring Security, Spring Data JPA, MariaDB |
| 프론트엔드 | Vue 3, Vite |
| 외부 연동 | PortOne V2, Google·Kakao OAuth 2.0, AWS S3 |
| 배포 | AWS EC2, Jenkins, Ansible |

---

<a id="system-architecture"></a>
## 시스템 아키텍처

<img src="docs/3팀%20시스템%20아키텍처%20수정본.png" width="85%" alt="FACET 시스템 아키텍처">

프론트엔드와 백엔드는 팀에서 블루-그린 방식으로 배포했습니다.

- [프론트엔드 배포 시연](docs/무중단배포테스트/%E1%84%91%E1%85%B3%E1%84%85%E1%85%A9%E1%86%AB%E1%84%90%E1%85%B3%E1%84%86%E1%85%AE%E1%84%8C%E1%85%AE%E1%86%BC%E1%84%83%E1%85%A1%E1%86%AB%E1%84%87%E1%85%A2%E1%84%91%E1%85%A9.gif)
- [백엔드 배포 시연](docs/무중단배포테스트/백엔드무중단배포테스트.gif)

---

<a id="toc"></a>
## 담당 역할 및 구현 내용

- [1. 포인트 충전과 결제 확인](#point-charge)
  - [주문서 생성](#point-order)
  - [PortOne 결제 확인](#point-verify)
- [2. 구글 로그인](#google-login)
- [3. 회원 정보 관리](#user-info)
  - [정보 수정과 비밀번호 변경](#user-update)
  - [경매·펀딩 참여 내역 조회](#user-history)

---

<a id="point-charge"></a>
## 1. 포인트 충전과 결제 확인

경매에 쓰는 포인트를 카드나 간편결제로 충전하는 기능입니다. 서버 API와 충전 화면의 결제창 연결을 맡았습니다.

| API | 하는 일 |
|:---|:---|
| `POST /point/create` | 충전할 금액으로 주문서를 만들고 주문 번호를 돌려줌 |
| `POST /point/verify` | PortOne에서 결제 결과를 조회해 확인한 뒤 포인트를 더함 |
| `GET /point/current` | 로그인한 회원의 현재 포인트를 조회 |

<img src="docs/프론트%20기능%20테스트/포인트%20충전.gif" width="480" alt="포인트 충전 화면">

<a id="point-order"></a>
### 주문서 생성

결제창을 열기 전에 충전할 금액을 결제 대기 상태로 DB에 저장합니다. 결제가 끝난 뒤 실제로 결제된 금액과 비교할 기준값을 서버에 남겨 두기 위해서입니다.

<a id="point-verify"></a>
### PortOne 결제 확인

브라우저가 보낸 "결제 완료"만으로 포인트를 더하면 금액을 바꿔 보내는 요청을 걸러낼 수 없습니다. 그래서 서버가 결제 번호로 PortOne에 직접 조회하고, 실제 결제 금액이 주문서 금액과 같을 때만 포인트를 더합니다.

```text
충전 금액 선택
  ↓
/point/create: 주문서를 결제 대기 상태로 저장
  ↓
PortOne 결제창에서 결제
  ↓
/point/verify: 결제 번호와 주문 번호 전달
  ↓
서버가 PortOne에서 결제 결과 조회
  ↓
결제 완료 여부와 금액 비교
  ↓
주문서를 결제 완료로 바꾸고 포인트 추가
```

| 확인 항목 | 확인에 실패했을 때 |
|:---|:---|
| PortOne 조회 결과가 결제 완료인지 | 4100, 결제 실패 |
| 주문 번호에 해당하는 주문서가 있는지 | 4102, 존재하지 않는 주문 번호 |
| 실제 결제 금액이 주문서 금액과 같은지 | 4107, 결제 금액 불일치 |

PortOne 연결에 쓰는 `PaymentClient`는 `PortoneConfig`에서 Bean으로 등록하고, API 비밀 키는 환경변수로 받습니다.

[목차로 돌아가기](#toc)

---

<a id="google-login"></a>
## 2. 구글 로그인

팀원이 만든 카카오 로그인에 구글 로그인을 추가했습니다. 카카오와 구글은 회원 정보를 돌려주는 형식이 달라서, 어느 서비스로 로그인했는지에 따라 값을 다르게 꺼내도록 했습니다.

| 구분 | 이메일 | 이름 |
|:---|:---|:---|
| 구글 | 응답의 `email` | 응답의 `name` |
| 카카오 | `회원 번호@kakao.social` | 응답의 `properties.nickname` |

꺼낸 값은 `UserDto.OAuth` 하나로 맞춰서, 그 뒤의 회원 조회와 저장은 두 서비스가 같은 코드를 씁니다.

[목차로 돌아가기](#toc)

---

<a id="user-info"></a>
## 3. 회원 정보 관리

<a id="user-update"></a>
### 정보 수정과 비밀번호 변경

전화번호, 주소, 생일을 조회하고 수정하는 기능과 비밀번호 변경 기능을 만들었습니다. 수정할 회원은 요청에 담긴 값이 아니라 로그인 토큰에서 찾으므로, 다른 회원의 번호를 넣어 보내도 그 회원의 정보가 바뀌지 않습니다.

비밀번호를 바꿀 때는 현재 비밀번호가 맞는지 먼저 확인하고, 새 비밀번호는 암호화해서 저장합니다.

<img src="docs/프론트%20기능%20테스트/유저%20정보%20입력,%20수정.gif" width="720" alt="회원 정보 수정 화면">

<a id="user-history"></a>
### 경매·펀딩 참여 내역 조회

회원이 입찰한 경매와 결제한 펀딩을 한 목록으로 보여 줍니다. 두 기능의 테이블이 서로 다르므로 `HistoryDto` 하나로 형식을 맞췄습니다.

| 구분 | 담는 정보 |
|:---|:---|
| 경매 | 상품 이름과 사진, 내 입찰가, 현재가, 진행 여부 |
| 펀딩 | 상품 이름과 사진, 결제 금액, 결제 상태 |

[목차로 돌아가기](#toc)
