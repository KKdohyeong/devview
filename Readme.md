# DevView - MSA 기반 CS 게시판 프로젝트

## 📋 프로젝트 개요

DevView는 기존의 이력서 기반 모의 면접 웹사이트를 MSA(Microservice Architecture) 구조로 리팩토링한 개인 프로젝트입니다. 
컴퓨터 과학 관련 질문과 답변을 관리하는 게시판 시스템으로, 각 마이크로서비스가 독립적인 책임을 가지도록 설계되었습니다.

## 🏗️ 아키텍처

### MSA 구조
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   CS-Article    │    │     View        │    │      Like       │
│   Service       │    │    Service      │    │    Service      │
│   (Port: 9000)  │    │   (Port: 9003)  │    │   (Port: 9002)  │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         └───────────────────────┼───────────────────────┘
                                 │
                    ┌─────────────────┐
                    │   Common        │
                    │   Modules       │
                    └─────────────────┘
```

### 서비스 구성

#### 1. CS-Article Service (Port: 9000)
- **기능**: CS 관련 게시글 CRUD 관리
- **데이터베이스**: `cs_article`
- **주요 기능**:
  - 게시글 생성, 조회, 수정, 삭제
  - 필드별 게시글 조회 (OS, DATABASE, NETWORK, JAVA, ALGORITHM, DATASTRUCTURE, SW, WEB)
  - 페이지네이션 지원
  - 필드별 게시글 수 카운트 관리

#### 2. View Service (Port: 9003)
- **기능**: 게시글 조회수 관리
- **데이터베이스**: `article_view`
- **주요 기능**:
  - 게시글 조회수 증가
  - 조회수 집계 및 백업
  - Redis를 활용한 고성능 조회수 처리

#### 3. Like Service (Port: 9002)
- **기능**: 게시글 좋아요 관리
- **데이터베이스**: `article_like`
- **주요 기능**:
  - 좋아요/좋아요 취소
  - 좋아요 수 집계
  - 중복 좋아요 방지

### 공통 모듈 (Common Modules)

#### 1. Snowflake
- **기능**: 분산 환경에서 고유 ID 생성
- **특징**: Twitter Snowflake 알고리즘 구현

#### 2. Event
- **기능**: 서비스 간 이벤트 통신 관리
- **이벤트 타입**:
  - `ARTICLE_CREATED`, `ARTICLE_UPDATED`, `ARTICLE_DELETED`
  - `ARTICLE_LIKED`, `ARTICLE_UNLIKED`
  - `ARTICLE_VIEWED`

#### 3. Outbox Message Relay
- **기능**: Outbox Pattern을 통한 이벤트 전달 보장
- **특징**:
  - 트랜잭션 안전성 보장
  - Kafka를 통한 비동기 메시지 전달
  - 샤딩을 통한 확장성 지원

#### 4. Data Serializer
- **기능**: JSON 직렬화/역직렬화
- **특징**: Jackson 기반, JavaTime 모듈 지원

## 🛠️ 기술 스택

### Backend
- **Java 21**
- **Spring Boot 3.3.2**
- **Spring Data JPA**
- **MySQL 8.0.38**
- **Redis**
- **Apache Kafka**
- **Gradle**

### Infrastructure
- **Docker**
- **MySQL 8.0.38**

## 📊 데이터베이스 스키마

### CS-Article Service
```sql
-- 게시글 테이블
CREATE TABLE csarticle (
    csarticle_id BIGINT PRIMARY KEY,
    title VARCHAR(255),
    field VARCHAR(20) NOT NULL,
    question VARCHAR(3600) NOT NULL,
    answer VARCHAR(3600) NOT NULL,
    writer_id BIGINT,
    created_at DATETIME,
    modified_at DATETIME
);

-- 필드별 게시글 수 카운트
CREATE TABLE field_cs_article_count (
    field VARCHAR(20) PRIMARY KEY,
    csarticle_count BIGINT
);
```

### View Service
```sql
-- 조회수 집계 테이블
CREATE TABLE article_view_count (
    article_id BIGINT PRIMARY KEY,
    view_count BIGINT NOT NULL
);

-- 조회수 백업 테이블
CREATE TABLE article_view_count_backup (
    article_id BIGINT PRIMARY KEY,
    view_count BIGINT NOT NULL,
    created_at DATETIME NOT NULL
);
```

### Like Service
```sql
-- 좋아요 테이블
CREATE TABLE article_like (
    article_like_id BIGINT PRIMARY KEY,
    article_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    UNIQUE KEY idx_article_id_user_id (article_id, user_id)
);

-- 좋아요 수 집계
CREATE TABLE article_like_count (
    article_id BIGINT PRIMARY KEY,
    like_count BIGINT NOT NULL,
    version BIGINT NOT NULL
);
```

## 🚀 실행 방법

### 1. Docker 설치 및 MySQL 실행
```bash
# MySQL 8.0.38 이미지 다운로드
docker pull mysql:8.0.38

# MySQL 컨테이너 실행
docker run --name devview-mysql \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_ROOT_HOST=% \
  -d -p 3307:3306 mysql:8.0.38
```

### 2. 데이터베이스 설정
```bash
# MySQL 컨테이너 접속
docker exec -it devview-mysql bash

# MySQL 접속
mysql -u root -p

# 데이터베이스 생성
CREATE DATABASE cs_article;
CREATE DATABASE article_view;
CREATE DATABASE article_like;

# 각 서비스의 스키마 파일 실행
# service/cs-article/src/main/resources/db/rdb-schema.sql
# service/view/src/main/resources/db/rdb-schema.sql
# service/like/src/main/resources/db/rdb-schema.sql
```

### 3. Redis 및 Kafka 실행
```bash
# Redis 실행 (기본 포트 6379)
redis-server

# Kafka 실행 (기본 포트 9092)
# Kafka와 Zookeeper 설치 및 실행 필요
```

### 4. 서비스 실행
```bash
# 프로젝트 루트에서
./gradlew build

# 각 서비스별 실행
./gradlew :service:cs-article:bootRun
./gradlew :service:view:bootRun
./gradlew :service:like:bootRun
```

## 📡 API 엔드포인트

### CS-Article Service (Port: 9000)
```
GET    /v1/cs-articles/{csArticleId}           # 게시글 조회
GET    /v1/cs-articles                         # 필드별 게시글 목록 조회
POST   /v1/cs-articles                         # 게시글 생성
PUT    /v1/cs-articles/{csArticleId}           # 게시글 수정
DELETE /v1/cs-articles/{csArticleId}           # 게시글 삭제
GET    /v1/cs-articles/fields/{fieldName}/count # 필드별 게시글 수 조회
```

### View Service (Port: 9003)
```
POST   /v1/article-views/articles/{articleId}/users/{userId} # 조회수 증가
GET    /v1/article-views/articles/{articleId}/count          # 조회수 조회
```

### Like Service (Port: 9002)
```
POST   /v1/article-likes/articles/{articleId}/users/{userId} # 좋아요
DELETE /v1/article-likes/articles/{articleId}/users/{userId} # 좋아요 취소
GET    /v1/article-likes/articles/{articleId}/count          # 좋아요 수 조회
```

## 🧪 테스트

### 성능 테스트
- **View Service**: 10,000개 동시 요청으로 조회수 처리 성능 검증
- **CS-Article Service**: 대량 데이터 삽입 테스트 (1천만 건)

### 테스트 실행
```bash
# 전체 테스트 실행
./gradlew test

# 특정 서비스 테스트 실행
./gradlew :service:cs-article:test
./gradlew :service:view:test
./gradlew :service:like:test
```

## 🔧 주요 설계 패턴

### 1. Outbox Pattern
- 트랜잭션 안전성을 보장하면서 이벤트 발행
- 서비스 간 데이터 일관성 보장

### 2. Event-Driven Architecture
- 서비스 간 느슨한 결합
- Kafka를 통한 비동기 통신

### 3. CQRS (Command Query Responsibility Segregation)
- 조회수, 좋아요 수 등은 별도 집계 테이블에서 관리
- 읽기 성능 최적화

### 4. Sharding
- Outbox 메시지 릴레이에서 샤딩을 통한 확장성 확보

## 📈 성능 최적화

### 1. Redis 활용
- 조회수 증가 시 Redis를 통한 고성능 처리
- 주기적으로 DB에 백업

### 2. 인덱스 최적화
- 필드별 게시글 조회를 위한 복합 인덱스
- Outbox 테이블의 샤드키/생성일시 인덱스

### 3. 배치 처리
- 조회수 백업을 100건 단위로 배치 처리
- 대량 데이터 삽입 시 멀티스레드 활용

## 🔄 이벤트 플로우

```
CS-Article Service → Outbox → Kafka → View/Like Services
     ↓
  Database Commit
     ↓
  Event Published
```

## 📝 개발 환경

- **JDK**: 21
- **IDE**: IntelliJ IDEA (권장)
- **Build Tool**: Gradle
- **Version Control**: Git

## 🤝 기여 방법

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 라이선스

이 프로젝트는 개인 학습 목적으로 개발되었습니다.

## 📞 연락처

프로젝트에 대한 문의사항이 있으시면 이슈를 생성해 주세요.