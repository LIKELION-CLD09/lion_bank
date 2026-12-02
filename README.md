# 🦁 Lion Bank

**현재 계좌 잔액과 예정 지출을 한 화면에서 확인하는 모의 금융 서비스**

Lion Bank는 계좌 관리, 입출금, 송금과 같은 기본 금융 기능에 정기 구독·할부 관리를 결합합니다. 모든 계좌의 잔액에서 예정 지출을 차감한 예상 가용 금액을 대시보드에서 확인할 수 있습니다.

### 개발 기간
- 2026.11.27 ~ 2026.12.03
### 팀원 및 역할

| 구분 | 이름 | 담당 업무 | GitHub |
| --- | --- | --- | --- |
| **팀장** | **강동현** | 프론트엔드 및 개발 총괄 | [@crc1217dev](https://github.com/crc1217dev) |
| 팀원 | 김광수 | 백엔드 개발 · 정기 구독 및 할부 등록 | [@kwang0923](https://github.com/kwang0923) |
| 팀원 | 이준경 | 백엔드 개발 · 로그인, 회원가입, 인증 | [@ljk-1670](https://github.com/ljk-1670) |
| 팀원 | 김효중 | 백엔드 개발 · 계좌 관리, 거래내역, 송금 | [@ab3631](https://github.com/ab3631) |
| 팀원 | 최우람 | 백엔드 개발 · 입금 및 출금 | [@xxxvxxx11](https://github.com/xxxvxxx11) |


## 프로젝트 개요

멋쟁이사자처럼 클라우드 엔지니어링 9기 1차 팀 프로젝트입니다.

### 🏸 주제 선정 배경

계좌 잔액만 보고 소비하면 정기 구독료나 할부금처럼 앞으로 결제될 금액을 놓쳐 월말에 사용할 수 있는 돈이 부족해질 수 있습니다. 조회일로부터 1개월 이내에 결제될 예정 지출을 보여주고 이를 현재 잔액에서 차감하면, 사용자가 앞으로의 지출을 고려해 소비를 계획할 수 있습니다.

### 🎯 목표

회원가입·로그인, 계좌 조회, 입출금, 송금, 거래내역 조회 기능을 갖춘 모의 금융 서비스에 예정 지출 관리를 결합합니다.

### 💡 기대 효과

- 현재 계좌 잔액과 향후 지출을 함께 확인해 소비 계획과 자금 관리에 활용할 수 있습니다.
- Spring 기반 금융 기능을 구현하며 인증, 데이터 관리, 트랜잭션 처리 역량을 기릅니다.
- VMware 기반 가상 머신과 Docker 컨테이너 환경을 구축하며 개발부터 배포·실행·검증까지 경험합니다. GitHub 기반 협업과 통합 테스트를 통해 역할 분담과 문제 해결 역량을 기릅니다.

## 주요 기능

| 기능 | 설명 |
| --- | --- |
| 회원 관리 | 회원가입, 세션 기반 로그인·로그아웃, 회원 정보 조회·수정 및 탈퇴 |
| 계좌 관리 | 모의 계좌 개설, 계좌번호 자동 발급, 잔액·계좌 조회, 계좌명 변경 및 해지 |
| 입출금·송금 | 본인 계좌 입출금, 서비스에 등록된 계좌로 송금, 잔액 변경과 거래내역 기록 |
| 거래내역 조회 | 거래내역 목록·상세 조회 API, 대시보드의 계좌번호·거래 유형 필터와 메모 검색 |
| 정기 구독 | 결제 계좌, 월 구독료, 매월 결제일 등록·조회·수정·해지 |
| 할부 | 결제 계좌, 할부 총액·개월 수, 납부 완료 회차, 매월 결제일 등록·조회·수정·삭제 |
| 대시보드 | 전체 계좌 잔액, 예정 지출 합계, 예상 가용 금액 표시 |

### 예상 가용 금액 계산

**예상 가용 금액 = 전체 계좌 잔액 − (활성 구독의 월 구독료 합계 + 미완납 할부의 월 납부액 합계)**

예를 들어 전체 잔액이 500,000원이고 월 구독료가 15,000원, 미완납 할부의 월 납부액이 50,000원이면 예상 가용 금액은 435,000원입니다.

현재 [대시보드 계산 코드](frontend/src/hooks/useBanking.ts)는 각 대상 항목의 월 납부액을 한 번씩 합산합니다. 결제일은 등록하고 화면에 표시하며, 조회일 기준 1개월 범위에 해당하는지 판정하는 로직은 후속 구현 과제입니다.

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| 프론트엔드 | React 19, TypeScript, Vite 8, Tailwind CSS 4 |
| 백엔드 | Java 21, Spring Boot 4.2.0, Spring MVC, Spring Security, Spring Data JPA, Hibernate |
| 데이터베이스 | MySQL 8.4 |
| 빌드 | Gradle Wrapper, npm, MockMvc |
| 실행·배포 | Docker, Docker Compose, VMware Ubuntu VM 실습 환경 |
| API 문서·협업 | Swagger UI, OpenAPI, Git, GitHub Pull Request |

## 시스템 아키텍처

```mermaid
flowchart LR
    browser["웹 브라우저"]
    subgraph compose["Docker Compose"]
        app["app · Spring Boot JAR<br/>React 정적 파일 + REST API"]
        db[("db · MySQL 8.4")]
        volume[("mysql_data 볼륨")]
        app -->|"JPA / JDBC · db:3306"| db
        db --- volume
    end
    browser -->|"HTTP · 포트 8080"| app
```

[Dockerfile](Dockerfile)은 React를 빌드하고 그 결과물을 Spring Boot JAR에 포함합니다. 브라우저는 같은 서버에서 화면을 로드하고 `/api`를 호출합니다. [Docker Compose](compose.yaml)는 MySQL 연결 상태를 확인한 뒤 앱을 시작하며, DB 데이터는 `mysql_data` 볼륨에 저장합니다.

### 데이터 모델

```mermaid
erDiagram
    users ||--o{ accounts : owns
    accounts ||--o{ subscriptions : pays
    accounts ||--o{ installments : pays
    accounts o|--o{ account_transactions : sends
    accounts o|--o{ account_transactions : receives
```

- 구독과 할부는 각각 하나의 결제 계좌에 연결됩니다.
- 입금 거래에는 수취 계좌, 출금 거래에는 출금 계좌를 기록합니다. 송금은 두 계좌의 잔액을 갱신하고, 동일한 `transferId`로 송금·수취 기록을 연결합니다.
- 입출금 시 같은 계좌에 대한 동시 요청은 계좌 행의 쓰기 잠금으로 순차 처리합니다. 잔액 변경과 거래내역 저장은 하나의 트랜잭션에서 처리합니다.

## 주요 API

| 구분 | 메서드 | 경로 |
| --- | --- | --- |
| 회원가입 | POST | `/api/users` |
| 로그인·로그아웃 | POST | `/api/users/login`, `/api/users/logout` |
| 회원 정보 조회·수정 및 탈퇴 | GET, PATCH, DELETE | `/api/users/info` |
| 계좌 목록 조회·개설 | GET, POST | `/api/accounts` |
| 계좌 상세 조회·이름 수정·해지 | GET, POST, DELETE | `/api/accounts/{accountId}` |
| 입금·출금·송금 | POST | `/api/accounts/{accountId}/deposit`, `/api/accounts/{accountId}/withdraw`, `/api/accounts/{accountId}/transfer` |
| 거래내역 목록·상세 | GET | `/api/account_transactions`, `/api/account_transactions/{transactionId}` |
| 구독 목록 조회·등록 | GET, POST | `/api/subscriptions` |
| 구독 수정·해지 | PATCH, DELETE | `/api/subscriptions/{subscriptionId}` |
| 할부 목록 조회·등록 | GET, POST | `/api/installments` |
| 할부 수정·삭제 | PATCH, DELETE | `/api/installments/{installmentId}` |

계좌·거래·예정 지출 API는 로그인 세션을 사용합니다. 실행 후 [Swagger UI](http://localhost:8080/swagger-ui.html)에서 요청·응답 필드를 확인할 수 있습니다.

## 실행 방법

### Docker Compose로 실행

Docker와 Docker Compose가 실행 중인 환경에서 `release` 브랜치를 가져옵니다.

```bash
git clone -b release https://github.com/LIKELION-CLD09/lion_bank.git
cd lion_bank
```

저장소 루트에 `.env` 파일을 만들고 예시 값을 사용할 비밀번호로 바꿉니다. `DB_PASSWORD`는 앱이 사용하는 MySQL 계정 `lionbank`의 비밀번호입니다.

```dotenv
DB_PASSWORD=replace-with-app-db-password
DB_ROOT_PASSWORD=replace-with-root-db-password
```

```bash
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

DB가 `healthy` 상태이고 앱 시작이 완료되면 [http://localhost:8080](http://localhost:8080)에서 회원가입 후 로그인합니다. 실행 로그는 `docker compose logs --tail=100 app db`로 확인합니다.

종료할 때는 `docker compose down`을 실행합니다. 컨테이너를 다시 올려도 기존 DB 데이터는 볼륨에 남습니다.

### VMware Ubuntu VM에서 실행

Ubuntu VM에 Git, Docker Engine, Compose 플러그인을 준비한 뒤 위 절차를 VM에서 실행합니다. 기본 설정은 포트 8080을 VM의 루프백 주소에 바인딩합니다. Windows 호스트에서 접속하려면 아래와 같이 `app` 서비스 설정을 실제 VM 주소에 맞게 수정하고, `docker compose up -d`로 반영합니다.

| 설정 | 예시 |
| --- | --- |
| `ports`의 앱 포트 매핑 | `"192.168.100.128:8080:8080"` |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:8080,http://192.168.100.128:8080` |
| Windows 브라우저 접속 주소 | `http://192.168.100.128:8080` |

예시의 `192.168.100.128`은 Ubuntu VM의 실제 IP로 바꿉니다. 앱은 Compose 네트워크에서 계속 `db:3306`으로 MySQL에 연결합니다.

### 로컬 개발

JDK 21과 Node.js 22.12 이상을 준비합니다. 로컬 서버 실행에는 MySQL도 필요합니다. [백엔드 설정](src/main/resources/application.yaml)의 DB 접속 정보에 맞추거나, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` 환경 변수로 덮어씁니다.

| 작업 | macOS·Linux | Windows PowerShell |
| --- | --- | --- |
| 앱 실행 | `./gradlew bootRun` | `.\gradlew.bat bootRun` |

Gradle은 실행·테스트 시 리소스 처리 단계에서 React 빌드도 수행합니다. UI를 개발할 때는 백엔드를 실행한 상태에서 `frontend/`에서 `npm install`, `npm run dev`를 실행합니다. Vite 개발 서버는 [http://localhost:3000](http://localhost:3000)에서 열리며, `/api` 요청을 로컬 백엔드의 포트 8080으로 전달합니다.

## 문제 해결

| 상황 | 확인할 사항 |
| --- | --- |
| VM에서는 접속되지만 호스트에서는 접속되지 않음 | VM의 IP와 VMware 네트워크 연결 상태, Compose의 앱 포트 바인딩을 확인합니다. |
| 컨테이너가 실행 중인데 화면이 열리지 않음 | `docker compose ps`로 DB 상태를, `docker compose logs --tail=100 app db`로 애플리케이션 초기화와 DB 연결 상태를 확인합니다. |
| 기존 DB 볼륨을 사용한 상태에서 비밀번호를 바꾼 뒤 인증 실패 | MySQL 초기화 시 설정한 계정과 비밀번호가 볼륨에 저장됩니다. 앱이 사용하는 비밀번호와 기존 MySQL 계정의 비밀번호가 일치하는지 확인합니다. |

## 저장소 구조

| 경로 | 역할 |
| --- | --- |
| [`frontend/src/`](frontend/src/) | React 화면·컴포넌트, API 클라이언트, 대시보드 상태 및 금액 계산 |
| [`src/main/java/`](src/main/java/) | REST 컨트롤러, 서비스, 도메인, JPA 저장소, Spring Security 설정 |
| [`src/main/resources/`](src/main/resources/) | Spring Boot 애플리케이션 설정 |
| [`build.gradle`](build.gradle) | 백엔드 의존성 관리, React 빌드 및 정적 리소스 패키징 |
| [`Dockerfile`](Dockerfile), [`compose.yaml`](compose.yaml) | 앱 이미지 빌드 및 앱·DB 실행 구성 |

## 팀과 협업

기능별 브랜치에서 개발하고 Pull Request로 `develop`에 통합했습니다. 통합된 실행 구성은 `release` 브랜치에 반영했습니다. 커밋 유형과 작성 예시는 [커밋 메시지 템플릿](.gitmessage.txt)에서 확인할 수 있습니다.