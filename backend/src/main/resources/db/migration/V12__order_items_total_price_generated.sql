-- total_price is fully determined by quantity * unit_price (3NF): store as generated column.
ALTER TABLE order_items
    DROP COLUMN total_price;

ALTER TABLE order_items
    ADD COLUMN total_price NUMERIC(10, 2) NOT NULL
        GENERATED ALWAYS AS ((quantity::numeric * unit_price)::numeric(10, 2)) STORED;
