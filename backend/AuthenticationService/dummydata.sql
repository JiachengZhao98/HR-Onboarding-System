-- 1) Insert Users
--    user #1: John (Employee)
--    user #2: Sara (HR)
--    user #3: Emma (Employee)

INSERT INTO `user` (
    user_id,
    username,
    email,
    password,
    active_flag,
    create_date,
    last_modification_date
) VALUES
      (1, 'john', 'john@company.com',
       '123', -- BCrypt for "password"
       1,
       '2025-03-13 12:00:00',
       '2025-03-13 12:00:00'),

      (2, 'sara', 'sara@company.com',
       '123', -- BCrypt for "password"
       1,
       '2025-03-13 12:00:00',
       '2025-03-13 12:00:00'),

      (3, 'emma', 'emma@company.com',
       '123', -- BCrypt for "password"
       1,
       '2025-03-13 12:00:00',
       '2025-03-13 12:00:00');


-- 2) Insert Roles
--    role #1: EMPLOYEE
--    role #2: HR

INSERT INTO `role` (
    role_id,
    role_name,
    role_description,
    create_date,
    last_modification_date
) VALUES
      (1, 'EMPLOYEE', 'Employee Role', '2025-03-13 12:00:00', '2025-03-13 12:00:00'),
      (2, 'HR',       'HR Role',       '2025-03-13 12:00:00', '2025-03-13 12:00:00');


-- 3) Insert User-Role Bridging
--    John -> EMPLOYEE
--    Sara -> HR
--    Emma -> EMPLOYEE

INSERT INTO `user_role` (
    ur_id,
    user_id,
    role_id,
    active_flag,
    create_date
) VALUES
      (1, 1, 1, 1, '2025-03-13 12:00:00'),
      (2, 2, 2, 1, '2025-03-13 12:00:00'),
      (3, 2, 1, 1, '2025-03-13 12:00:00'),
      (4, 3, 1, 1, '2025-03-13 12:00:00');


-- 4) Insert a Sample Registration Token
--    For example, Sara (the HR) created a token for a new hire's email: newHire@company.com

INSERT INTO `registration_token` (
    registration_token_id,
    token,
    email,
    expiration_date,
    create_by
) VALUES
    (1, 'sample-uuid-token-123', 'newHire@company.com', '2025-03-15 12:00:00', 2);
