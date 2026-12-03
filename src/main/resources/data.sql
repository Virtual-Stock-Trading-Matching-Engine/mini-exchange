UPDATE USERS
SET password_hash = '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    role = 'ADMIN',
    status = 'ACTIVE'
WHERE login_id = 'admin';