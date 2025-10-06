UPDATE game 
SET finished_date = NOW(),
    status = 'STOPPED'
WHERE created_date IS NOT NULL 
  AND created_date < NOW() - INTERVAL '1 hour'
  AND finished_date IS NULL;