CREATE TABLE IF NOT EXISTS user_interests
(
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    keyword VARCHAR(255) NOT NULL,
    score DOUBLE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_user_interests_users
        FOREIGN KEY (user_id)
        REFERENCES users (id)
);
