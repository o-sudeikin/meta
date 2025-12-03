CREATE TABLE IF NOT EXISTS meta_message_rate
(
    message_id BIGINT PRIMARY KEY,
    rate DECIMAL(10,4),
    CONSTRAINT fk_meta_message_rate_message FOREIGN KEY (message_id) REFERENCES meta_message(id)
);