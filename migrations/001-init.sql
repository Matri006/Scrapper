--liquibase formatted sql

--changeset maria:1
create table users(
    id BIGSERIAL primary key,
    registered_at TIMESTAMP
);

create table links(
    id BIGSERIAL primary key,
    url TEXT not null unique,
    chat_id BIGINT references users(id) on delete cascade,
    last_updated TIMESTAMP,
    last_checked TIMESTAMP,
    type TEXT
);

create table tags (
    id BIGSERIAL primary key,
    link_id BIGINT references links(id) on delete cascade,
    tag TEXT
);
