-- Исправление завышенных цен из старого V4 (ошибочно в масштабе не-BYN). Значения — BYN.
UPDATE services SET base_price = 38.00  WHERE code = 'SVC-FOOD-004';
UPDATE services SET base_price = 32.00  WHERE code = 'SVC-FOOD-005';
UPDATE services SET base_price = 28.00  WHERE code = 'SVC-CLEAN-003';
UPDATE services SET base_price = 68.00  WHERE code = 'SVC-SPA-003';
UPDATE services SET base_price = 135.00 WHERE code = 'SVC-TRANS-003';
UPDATE services SET base_price = 58.00  WHERE code = 'SVC-ENT-003';
