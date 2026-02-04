-- Fix role for user '17' (Removed by V22 update, keeping file for version continuity)
-- Keeping 'teacher' fix

-- Also ensure 'teacher' account is a Tutor (healing self)
DELETE FROM user_roles 
WHERE user_id = (SELECT id FROM users WHERE username = 'teacher');

INSERT INTO user_roles (user_id, role_id, scope_type, scope_id)
SELECT u.id, r.id, 'GLOBAL', 0
FROM users u
JOIN roles r ON r.code = 'ROLE_TUTOR'
WHERE u.username = 'teacher';
