docker exec -it devview-mysql bash
mysql -u root -p
create database cs_article;
use cs_article;

-- CSArticle 테이블 생성
create table csarticle (
    csarticle_id bigint not null primary key,
    title varchar(255),
    field varchar(20) not null,
    question varchar(3600) not null,
    answer varchar(3600) not null,
    writer_id bigint,
    created_at datetime,
    modified_at datetime
);

-- field_cs_article_count 테이블 생성
create table field_cs_article_count (
    field varchar(20) not null primary key,
    csarticle_count bigint
);

-- 인덱스 생성
create index idx_field_csarticle_id on csarticle(field asc, csarticle_id desc);

-- Field enum 초기 데이터 삽입
insert into field_cs_article_count (field, csarticle_count) values 
('OS', 0),
('DATABASE', 0),
('NETWORK', 0),
('JAVA', 0),
('ALGORITHM', 0),
('DATASTRUCTURE', 0),
('SW', 0),
('WEB', 0);

-- outbox 테이블 생성 (Outbox Message Pattern)
create table if not exists outbox (
    outbox_id bigint not null primary key,
    shard_key bigint not null,
    event_type varchar(100) not null,
    payload varchar(5000) not null,
    created_at datetime not null
);

-- outbox 인덱스 (샤드키/생성일시로 전달 순서 보장 및 범위 조회 최적화)
create index if not exists idx_shard_key_created_at on outbox(shard_key asc, created_at asc);