WITH sample_event AS (
    INSERT INTO events (
        name,
        venue,
        starts_at,
        sales_open_at,
        sales_close_at,
        status
    )
    VALUES (
        'Spring Music Festival',
        'Chennai Convention Centre',
        '2027-01-15 19:00:00+05:30',
        '2026-11-30 00:00:00+05:30',
        '2027-01-15 18:00:00+05:30',
        'ON_SALE'
    )
    RETURNING id
),
seat_rows AS (
    SELECT
        row_data.row_label,
        seat_number
    FROM (VALUES ('A'), ('B')) AS row_data(row_label)
    CROSS JOIN generate_series(1, 10) AS seat_number
)
INSERT INTO seats (
    event_id,
    seat_label,
    section,
    row_label,
    seat_number
)
SELECT
    sample_event.id,
    seat_rows.row_label || seat_rows.seat_number,
    'GENERAL',
    seat_rows.row_label,
    seat_rows.seat_number
FROM sample_event
CROSS JOIN seat_rows;