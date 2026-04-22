-- Подтягиваем цены к реалистичным BYN (если V2 уже применялся со старыми значениями)

UPDATE rooms SET base_price = 129.00 WHERE number IN ('101', '102');
UPDATE rooms SET base_price = 189.00 WHERE number IN ('201', '202');
UPDATE rooms SET base_price = 259.00 WHERE number IN ('301', '302');
UPDATE rooms SET base_price = 399.00 WHERE number = '401';
UPDATE rooms SET base_price = 379.00 WHERE number = '402';
UPDATE rooms SET base_price = 119.00 WHERE number IN ('501', '502');

UPDATE services SET base_price = 35.00  WHERE code = 'SVC-FOOD-001';
UPDATE services SET base_price = 52.00  WHERE code = 'SVC-FOOD-002';
UPDATE services SET base_price = 68.00  WHERE code = 'SVC-FOOD-003';
UPDATE services SET base_price = 22.00  WHERE code = 'SVC-CLEAN-001';
UPDATE services SET base_price = 14.00  WHERE code = 'SVC-CLEAN-002';
UPDATE services SET base_price = 110.00 WHERE code = 'SVC-SPA-001';
UPDATE services SET base_price = 220.00 WHERE code = 'SVC-SPA-002';
UPDATE services SET base_price = 85.00  WHERE code IN ('SVC-TRANS-001', 'SVC-TRANS-002');
UPDATE services SET base_price = 48.00  WHERE code = 'SVC-ENT-001';
UPDATE services SET base_price = 35.00  WHERE code = 'SVC-ENT-002';
UPDATE services SET base_price = 26.00  WHERE code = 'SVC-OTHER-001';
UPDATE services SET base_price = 22.00  WHERE code = 'SVC-OTHER-003';

-- Демо-заказы: пересчёт сумм под новые цены (только если строки есть)
UPDATE orders SET total_amount = 35.00
WHERE id IN (
  SELECT o.id FROM orders o
  JOIN guests g ON o.guest_id = g.id
  JOIN users u ON g.user_id = u.id
  WHERE u.email = 'guest1@hotel.com' AND o.status = 'CREATED'
);

UPDATE order_items SET unit_price = 35.00, total_price = 35.00
WHERE order_id IN (
  SELECT o.id FROM orders o
  JOIN guests g ON o.guest_id = g.id
  JOIN users u ON g.user_id = u.id
  WHERE u.email = 'guest1@hotel.com' AND o.status = 'CREATED'
);

UPDATE orders SET total_amount = 162.00
WHERE id IN (
  SELECT o.id FROM orders o
  JOIN guests g ON o.guest_id = g.id
  JOIN users u ON g.user_id = u.id
  WHERE u.email = 'guest2@hotel.com' AND o.status = 'IN_PROGRESS'
);

UPDATE order_items oi
SET unit_price = s.base_price, total_price = s.base_price * oi.quantity
FROM services s
WHERE oi.service_id = s.id
  AND oi.order_id IN (
    SELECT o.id FROM orders o
    JOIN guests g ON o.guest_id = g.id
    JOIN users u ON g.user_id = u.id
    WHERE u.email = 'guest2@hotel.com' AND o.status = 'IN_PROGRESS'
  );

UPDATE orders SET total_amount = 22.00
WHERE id IN (
  SELECT o.id FROM orders o
  JOIN guests g ON o.guest_id = g.id
  JOIN users u ON g.user_id = u.id
  WHERE u.email = 'guest3@hotel.com' AND o.status = 'COMPLETED'
);

UPDATE order_items SET unit_price = 22.00, total_price = 22.00
WHERE order_id IN (
  SELECT o.id FROM orders o
  JOIN guests g ON o.guest_id = g.id
  JOIN users u ON g.user_id = u.id
  WHERE u.email = 'guest3@hotel.com' AND o.status = 'COMPLETED'
);
