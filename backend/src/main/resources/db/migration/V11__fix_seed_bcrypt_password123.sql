-- В V2 в комментарии указан пароль password123, но сохранённый BCrypt-хеш ему не соответствовал.
-- Обновляем только строки с прежним неверным хешем (тестовые сиды).
UPDATE users
SET password_hash = '$2a$10$0ordy2nAH1.1GHlOXIhU9.IdfYidqVWa0O4vIFa422Hpe3zHYtETG'
WHERE password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy';
