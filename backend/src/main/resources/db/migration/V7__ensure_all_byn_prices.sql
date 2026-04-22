-- Принудительно выставляем реалистичные BYN для всех услуг и номеров.
-- Нужно, если V3 не выполнялся (сбой Flyway), база со старым V2, или данные правили вручную.
-- Идемпотентно: можно применять повторно.

UPDATE rooms SET base_price = 129.00 WHERE number IN ('101', '102');
UPDATE rooms SET base_price = 189.00 WHERE number IN ('201', '202');
UPDATE rooms SET base_price = 259.00 WHERE number IN ('301', '302');
UPDATE rooms SET base_price = 399.00 WHERE number = '401';
UPDATE rooms SET base_price = 379.00 WHERE number = '402';
UPDATE rooms SET base_price = 119.00 WHERE number IN ('501', '502');

UPDATE services SET base_price = 35.00  WHERE code = 'SVC-FOOD-001';
UPDATE services SET base_price = 52.00  WHERE code = 'SVC-FOOD-002';
UPDATE services SET base_price = 68.00  WHERE code = 'SVC-FOOD-003';
UPDATE services SET base_price = 38.00  WHERE code = 'SVC-FOOD-004';
UPDATE services SET base_price = 32.00  WHERE code = 'SVC-FOOD-005';
UPDATE services SET base_price = 22.00  WHERE code = 'SVC-CLEAN-001';
UPDATE services SET base_price = 14.00  WHERE code = 'SVC-CLEAN-002';
UPDATE services SET base_price = 28.00  WHERE code = 'SVC-CLEAN-003';
UPDATE services SET base_price = 110.00 WHERE code = 'SVC-SPA-001';
UPDATE services SET base_price = 220.00 WHERE code = 'SVC-SPA-002';
UPDATE services SET base_price = 68.00  WHERE code = 'SVC-SPA-003';
UPDATE services SET base_price = 85.00  WHERE code IN ('SVC-TRANS-001', 'SVC-TRANS-002');
UPDATE services SET base_price = 135.00 WHERE code = 'SVC-TRANS-003';
UPDATE services SET base_price = 48.00  WHERE code = 'SVC-ENT-001';
UPDATE services SET base_price = 35.00  WHERE code = 'SVC-ENT-002';
UPDATE services SET base_price = 58.00  WHERE code = 'SVC-ENT-003';
UPDATE services SET base_price = 26.00  WHERE code = 'SVC-OTHER-001';
UPDATE services SET base_price = 0.00   WHERE code = 'SVC-OTHER-002';
UPDATE services SET base_price = 22.00  WHERE code = 'SVC-OTHER-003';
