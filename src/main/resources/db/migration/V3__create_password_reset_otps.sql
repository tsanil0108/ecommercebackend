CREATE TABLE password_reset_otps (
                                     id BIGSERIAL PRIMARY KEY,

                                     user_id BIGINT NOT NULL,

                                     identifier VARCHAR(150) NOT NULL,

                                     delivery_method VARCHAR(20) NOT NULL,

                                     otp_hash VARCHAR(255) NOT NULL,

                                     expires_at TIMESTAMP NOT NULL,

                                     attempts INTEGER NOT NULL DEFAULT 0,

                                     verified BOOLEAN NOT NULL DEFAULT FALSE,

                                     used BOOLEAN NOT NULL DEFAULT FALSE,

                                     reset_token VARCHAR(255),

                                     reset_token_expires_at TIMESTAMP,

                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT fk_password_reset_user
                                         FOREIGN KEY (user_id)
                                             REFERENCES users(id)
                                             ON DELETE CASCADE
);

CREATE INDEX idx_password_reset_identifier
    ON password_reset_otps(identifier);

CREATE INDEX idx_password_reset_token
    ON password_reset_otps(reset_token);

CREATE INDEX idx_password_reset_user
    ON password_reset_otps(user_id);