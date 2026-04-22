ALTER TABLE guests
    ADD COLUMN room_id BIGINT REFERENCES rooms (id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_guests_room_id ON guests (room_id);
