-- Fix ownership using subqueries to be robust against variable evaluation order
-- Assume 'student' is the target real user to inherit legacy data

-- 1. Fix Teams Leadership
-- Transfer teams led by Mock ID (2) to real student ID
UPDATE teams 
SET leader_id = (SELECT id FROM users WHERE username = 'student' LIMIT 1)
WHERE leader_id = 2;

-- 2. Fix Team Memberships
-- Transfer membership from ID 2 to real student ID
-- Use UPDATE IGNORE to avoid duplicate primary keys if real student is already there
UPDATE IGNORE team_members 
SET user_id = (SELECT id FROM users WHERE username = 'student' LIMIT 1)
WHERE user_id = 2;

-- 3. Cleanup old Mock ID records if they still exist and conflict prevented update
-- (Optional: only if you want to aggressively clean up)
-- DELETE FROM team_members WHERE user_id = 2;

-- 4. Fix Team Requests
UPDATE IGNORE team_requests 
SET user_id = (SELECT id FROM users WHERE username = 'student' LIMIT 1)
WHERE user_id = 2;

-- 5. Fix Project Ownership (if projects are linked to users directly somewhere, but they seem to be linked to teams)
-- No changes needed for projects if they are team-based.
