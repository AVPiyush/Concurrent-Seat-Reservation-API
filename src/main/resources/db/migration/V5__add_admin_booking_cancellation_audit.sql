ALTER TABLE bookings
ADD COLUMN cancelled_by VARCHAR(100),
ADD COLUMN cancellation_reason VARCHAR(500);