-- Вставка ролей
INSERT INTO roles (name, description) VALUES
    ('GUEST', 'Гость отеля'),
    ('ADMIN', 'Администратор системы'),
    ('STAFF', 'Персонал отеля')
ON CONFLICT (name) DO NOTHING;

-- Вставка пользователей (пароли: все "password123" хэшированы через BCrypt)
-- BCrypt хэш для "password123": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO users (email, password_hash, full_name, is_active) VALUES
    ('guest1@hotel.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Иван Иванов', TRUE),
    ('guest2@hotel.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Мария Петрова', TRUE),
    ('guest3@hotel.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Алексей Смирнов', TRUE),
    ('admin@hotel.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Администратор Системы', TRUE),
    ('staff@hotel.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Сотрудник Отеля', TRUE)
ON CONFLICT (email) DO NOTHING;

-- Назначение ролей пользователям
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE (u.email = 'guest1@hotel.com' AND r.name = 'GUEST')
   OR (u.email = 'guest2@hotel.com' AND r.name = 'GUEST')
   OR (u.email = 'guest3@hotel.com' AND r.name = 'GUEST')
   OR (u.email = 'admin@hotel.com' AND r.name = 'ADMIN')
   OR (u.email = 'staff@hotel.com' AND r.name = 'STAFF')
ON CONFLICT DO NOTHING;

-- Вставка профилей гостей
INSERT INTO guests (user_id, phone, preferred_locale, notes)
SELECT u.id, '+375 (29) 123-45-67', 'be_BY', 'Предпочитает тихие номера'
FROM users u
WHERE u.email = 'guest1@hotel.com'
ON CONFLICT DO NOTHING;

INSERT INTO guests (user_id, phone, preferred_locale, notes)
SELECT u.id, '+375 (29) 234-56-78', 'be_BY', 'VIP клиент'
FROM users u
WHERE u.email = 'guest2@hotel.com'
ON CONFLICT DO NOTHING;

INSERT INTO guests (user_id, phone, preferred_locale, notes)
SELECT u.id, '+375 (29) 345-67-89', 'be_BY', 'Частый гость'
FROM users u
WHERE u.email = 'guest3@hotel.com'
ON CONFLICT DO NOTHING;

-- Вставка номеров отеля (base_price — ориентир ночи в BYN, сопоставимо с категориями гостиниц РБ 2025–2026)
INSERT INTO rooms (number, floor, type, status, base_price, description) VALUES
    ('101', 1, 'STANDARD', 'OCCUPIED', 129.00, 'Стандартный номер с видом на сад'),
    ('102', 1, 'STANDARD', 'AVAILABLE', 129.00, 'Стандартный номер'),
    ('201', 2, 'SUPERIOR', 'OCCUPIED', 189.00, 'Улучшенный номер с балконом'),
    ('202', 2, 'SUPERIOR', 'AVAILABLE', 189.00, 'Улучшенный номер'),
    ('301', 3, 'DELUXE', 'OCCUPIED', 259.00, 'Номер люкс с панорамным видом'),
    ('302', 3, 'DELUXE', 'AVAILABLE', 259.00, 'Номер люкс'),
    ('401', 4, 'SUITE', 'OCCUPIED', 399.00, 'Президентский люкс'),
    ('402', 4, 'SUITE', 'AVAILABLE', 379.00, 'Президентский люкс'),
    ('501', 5, 'STANDARD', 'MAINTENANCE', 119.00, 'Номер на ремонте'),
    ('502', 5, 'STANDARD', 'AVAILABLE', 119.00, 'Стандартный номер')
ON CONFLICT (number) DO NOTHING;

-- Вставка настроек номеров (для занятых номеров)
INSERT INTO room_settings (room_id, temperature_c, lighting_level, do_not_disturb, curtains_open, fan_speed)
SELECT r.id, 22.5, 70, FALSE, TRUE, 2
FROM rooms r
WHERE r.number = '101'
ON CONFLICT (room_id) DO NOTHING;

INSERT INTO room_settings (room_id, temperature_c, lighting_level, do_not_disturb, curtains_open, fan_speed)
SELECT r.id, 24.0, 50, TRUE, FALSE, 1
FROM rooms r
WHERE r.number = '201'
ON CONFLICT (room_id) DO NOTHING;

INSERT INTO room_settings (room_id, temperature_c, lighting_level, do_not_disturb, curtains_open, fan_speed)
SELECT r.id, 21.0, 80, FALSE, TRUE, 3
FROM rooms r
WHERE r.number = '301'
ON CONFLICT (room_id) DO NOTHING;

INSERT INTO room_settings (room_id, temperature_c, lighting_level, do_not_disturb, curtains_open, fan_speed)
SELECT r.id, 23.0, 60, FALSE, TRUE, 2
FROM rooms r
WHERE r.number = '401'
ON CONFLICT (room_id) DO NOTHING;

-- Вставка услуг отеля (base_price в BYN — ориентиры по доп. услугам гостиниц РБ)
INSERT INTO services (code, name, description, category, base_price, is_active, available_from, available_to) VALUES
    ('SVC-FOOD-001', 'Завтрак в номер', 'Континентальный завтрак с доставкой в номер', 'FOOD', 35.00, TRUE, '07:00:00', '11:00:00'),
    ('SVC-FOOD-002', 'Обед в номер', 'Полноценный обед с доставкой в номер', 'FOOD', 52.00, TRUE, '12:00:00', '16:00:00'),
    ('SVC-FOOD-003', 'Ужин в номер', 'Романтический ужин с доставкой в номер', 'FOOD', 68.00, TRUE, '18:00:00', '22:00:00'),
    ('SVC-CLEAN-001', 'Уборка номера', 'Ежедневная уборка номера', 'CLEANING', 22.00, TRUE, '09:00:00', '18:00:00'),
    ('SVC-CLEAN-002', 'Смена постельного белья', 'Замена постельного белья и полотенец', 'CLEANING', 14.00, TRUE, '08:00:00', '20:00:00'),
    ('SVC-SPA-001', 'Массаж', 'Расслабляющий массаж в номере', 'SPA', 110.00, TRUE, '10:00:00', '22:00:00'),
    ('SVC-SPA-002', 'SPA-процедуры', 'Комплекс SPA-процедур', 'SPA', 220.00, TRUE, '10:00:00', '20:00:00'),
    ('SVC-TRANS-001', 'Трансфер из аэропорта', 'Трансфер на комфортабельном автомобиле', 'TRANSPORT', 85.00, TRUE, '00:00:00', '23:59:59'),
    ('SVC-TRANS-002', 'Трансфер в аэропорт', 'Трансфер на комфортабельном автомобиле', 'TRANSPORT', 85.00, TRUE, '00:00:00', '23:59:59'),
    ('SVC-ENT-001', 'Экскурсия по городу', 'Обзорная экскурсия с гидом', 'ENTERTAINMENT', 48.00, TRUE, '09:00:00', '18:00:00'),
    ('SVC-ENT-002', 'Билеты в театр', 'Бронирование и доставка билетов', 'ENTERTAINMENT', 35.00, TRUE, '10:00:00', '20:00:00'),
    ('SVC-OTHER-001', 'Прачечная', 'Стирка и глажка одежды', 'OTHER', 26.00, TRUE, '08:00:00', '18:00:00'),
    ('SVC-OTHER-002', 'Дополнительные подушки', 'Доставка дополнительных подушек в номер', 'OTHER', 0.00, TRUE, '00:00:00', '23:59:59'),
    ('SVC-OTHER-003', 'Холодильник', 'Аренда мини-холодильника', 'OTHER', 22.00, TRUE, '00:00:00', '23:59:59')
ON CONFLICT (code) DO NOTHING;

-- Вставка тестовых заказов (суммы в BYN, согласованы с base_price услуг выше)
INSERT INTO orders (guest_id, room_id, status, total_amount, scheduled_for, created_at)
SELECT g.id, r.id, 'CREATED', 35.00, NOW() + INTERVAL '2 hours', NOW()
FROM guests g, rooms r
WHERE g.user_id = (SELECT id FROM users WHERE email = 'guest1@hotel.com')
  AND r.number = '101'
ON CONFLICT DO NOTHING;

INSERT INTO order_items (order_id, service_id, quantity, unit_price, total_price)
SELECT o.id, s.id, 1, 35.00, 35.00
FROM orders o
JOIN services s ON s.name = 'Завтрак в номер'
WHERE o.guest_id = (SELECT g.id FROM guests g JOIN users u ON g.user_id = u.id WHERE u.email = 'guest1@hotel.com' LIMIT 1)
  AND o.status = 'CREATED'
  AND o.room_id = (SELECT id FROM rooms WHERE number = '101' LIMIT 1)
LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO orders (guest_id, room_id, status, total_amount, scheduled_for, created_at)
SELECT g.id, r.id, 'IN_PROGRESS', 162.00, NOW() + INTERVAL '1 hour', NOW() - INTERVAL '30 minutes'
FROM guests g, rooms r
WHERE g.user_id = (SELECT id FROM users WHERE email = 'guest2@hotel.com')
  AND r.number = '201'
ON CONFLICT DO NOTHING;

INSERT INTO order_items (order_id, service_id, quantity, unit_price, total_price)
SELECT o.id, s.id, 1, 52.00, 52.00
FROM orders o
JOIN services s ON s.name = 'Обед в номер'
WHERE o.guest_id = (SELECT g.id FROM guests g JOIN users u ON g.user_id = u.id WHERE u.email = 'guest2@hotel.com' LIMIT 1)
  AND o.status = 'IN_PROGRESS'
  AND o.room_id = (SELECT id FROM rooms WHERE number = '201' LIMIT 1)
LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO order_items (order_id, service_id, quantity, unit_price, total_price)
SELECT o.id, s.id, 1, 110.00, 110.00
FROM orders o
JOIN services s ON s.name = 'Массаж'
WHERE o.guest_id = (SELECT g.id FROM guests g JOIN users u ON g.user_id = u.id WHERE u.email = 'guest2@hotel.com' LIMIT 1)
  AND o.status = 'IN_PROGRESS'
  AND o.room_id = (SELECT id FROM rooms WHERE number = '201' LIMIT 1)
LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO orders (guest_id, room_id, status, total_amount, scheduled_for, created_at)
SELECT g.id, r.id, 'COMPLETED', 22.00, NOW() - INTERVAL '3 hours', NOW() - INTERVAL '4 hours'
FROM guests g, rooms r
WHERE g.user_id = (SELECT id FROM users WHERE email = 'guest3@hotel.com')
  AND r.number = '301'
ON CONFLICT DO NOTHING;

INSERT INTO order_items (order_id, service_id, quantity, unit_price, total_price)
SELECT o.id, s.id, 1, 22.00, 22.00
FROM orders o
JOIN services s ON s.name = 'Уборка номера'
WHERE o.guest_id = (SELECT g.id FROM guests g JOIN users u ON g.user_id = u.id WHERE u.email = 'guest3@hotel.com' LIMIT 1)
  AND o.status = 'COMPLETED'
  AND o.room_id = (SELECT id FROM rooms WHERE number = '301' LIMIT 1)
LIMIT 1
ON CONFLICT DO NOTHING;

-- Вставка токенов интеграции (пример для OAuth)
INSERT INTO integration_tokens (guest_id, provider, access_token, refresh_token, expires_at)
SELECT g.id, 'GOOGLE', 'sample_access_token', 'sample_refresh_token', NOW() + INTERVAL '1 hour'
FROM guests g, users u
WHERE g.user_id = u.id AND u.email = 'guest1@hotel.com'
ON CONFLICT DO NOTHING;

-- Вставка заявок в службу поддержки
INSERT INTO support_requests (guest_id, room_id, subject, message, status, created_at)
SELECT g.id, r.id, 'Техническая проблема', 'Не работает кондиционер в номере', 'OPEN', NOW() - INTERVAL '1 hour'
FROM guests g, rooms r
WHERE g.user_id = (SELECT id FROM users WHERE email = 'guest1@hotel.com')
  AND r.number = '101'
ON CONFLICT DO NOTHING;

INSERT INTO support_requests (guest_id, room_id, subject, message, status, created_at)
SELECT g.id, r.id, 'Дополнительные услуги', 'Нужны дополнительные полотенца', 'RESOLVED', NOW() - INTERVAL '2 hours'
FROM guests g, rooms r
WHERE g.user_id = (SELECT id FROM users WHERE email = 'guest2@hotel.com')
  AND r.number = '201'
ON CONFLICT DO NOTHING;
