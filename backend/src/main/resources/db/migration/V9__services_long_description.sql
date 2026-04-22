ALTER TABLE services
    ADD COLUMN long_description TEXT;

UPDATE services
SET long_description = COALESCE(description, '')
    || E'\n\nКак заказать: оформите услугу в приложении или по телефону ресепшн (+375 17) 123-45-67, доб. 9. Время указано по Минску. Стоимость — в белорусских рублях (BYN). Отмена без штрафа возможна до начала оказания услуги, если иное не оговорено отдельно.'
WHERE long_description IS NULL;
