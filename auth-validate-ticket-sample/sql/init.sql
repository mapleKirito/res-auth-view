CREATE TABLE ticket_log (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            type VARCHAR(16) NOT NULL,
                            ticket VARCHAR(64) NOT NULL,
                            result VARCHAR(16),
                            client_ip VARCHAR(64),
                            create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            KEY idx_ticket (ticket),
                            KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
