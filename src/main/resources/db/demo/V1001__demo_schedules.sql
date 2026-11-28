-- Seed specialist schedules for next 14 days (except Sunday)
-- Idempotent: avoids duplicate rows for same specialist/date/time window

INSERT INTO schedule (date, start_time, end_time, specialist_id)
SELECT
    (CURRENT_DATE + gs.day_offset)::date,
    '10:00:00'::time,
    '18:00:00'::time,
    sp.id
FROM specialist sp
JOIN users u ON u.id = sp.id
CROSS JOIN generate_series(0, 13) AS gs(day_offset)
WHERE EXTRACT(ISODOW FROM (CURRENT_DATE + gs.day_offset)) <> 7
  AND u.email IN (
      'stefan.massage@spaservices.bg',
      'maria.skin@spaservices.bg',
      'nikolay.therapy@spaservices.bg',
      'elena.kinez@spaservices.bg'
  )
  AND NOT EXISTS (
      SELECT 1
      FROM schedule s
      WHERE s.specialist_id = sp.id
        AND s.date = (CURRENT_DATE + gs.day_offset)::date
        AND s.start_time = '10:00:00'::time
        AND s.end_time = '18:00:00'::time
  );
