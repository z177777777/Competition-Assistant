-- Clean up users as requested
-- Caution: Delete operations will cascade if constraints are set (e.g., to user_roles, user_profile)
-- If cascade is not set in DB, we need to delete children first. 
-- Based on DDL in V1 (user_profile has ON DELETE CASCADE), V13/V14, it should ideally cascade or we manually do it to be safe.

-- 1. Delete student1, student2
DELETE FROM user_roles WHERE user_id IN (SELECT id FROM users WHERE username IN ('student1', 'student2'));
DELETE FROM user_profile WHERE user_id IN (SELECT id FROM users WHERE username IN ('student1', 'student2'));
DELETE FROM users WHERE username IN ('student1', 'student2');

-- 2. Delete tutor_zhang, tutor_li, teacher1, teacher2
DELETE FROM user_roles WHERE user_id IN (SELECT id FROM users WHERE username IN ('tutor_zhang', 'tutor_li', 'teacher1', 'teacher2'));
DELETE FROM user_profile WHERE user_id IN (SELECT id FROM users WHERE username IN ('tutor_zhang', 'tutor_li', 'teacher1', 'teacher2'));
DELETE FROM users WHERE username IN ('tutor_zhang', 'tutor_li', 'teacher1', 'teacher2');

-- Note: The frontend uses /api/users/teachers to fetch mentor list.
-- This endpoint queries DB for users with ROLE_TUTOR/ROLE_TEACHER.
-- Since we delete them here, the frontend list will automatically update upon refresh.
