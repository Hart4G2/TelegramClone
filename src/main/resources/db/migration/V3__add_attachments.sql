CREATE TABLE attachments (
                             id BIGSERIAL PRIMARY KEY,
                             filename VARCHAR(255),
                             stored_name VARCHAR(255),
                             content_type VARCHAR(100),
                             size BIGINT,
                             url VARCHAR(500)
);

ALTER TABLE messages ADD COLUMN attachment_id BIGINT REFERENCES attachments(id);