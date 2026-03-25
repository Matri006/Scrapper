--liquibase formatted sql

--changeset maria:2
CREATE INDEX IF NOT EXISTS idx_links_chat_id ON links(chat_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_links_url_chat ON links(url, chat_id);
CREATE INDEX IF NOT EXISTS idx_tags_link_id ON tags(link_id);
CREATE INDEX IF NOT EXISTS idx_tags_tag ON tags(tag);
