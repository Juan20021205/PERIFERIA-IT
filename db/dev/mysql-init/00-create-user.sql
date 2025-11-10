-- ===============================================
--  CREDIBANCO PROJECT - DATABASE SETUP (DEV)
-- ===============================================
CREATE DATABASE IF NOT EXISTS credibanco_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

CREATE ROLE IF NOT EXISTS 'credibanco_dev_role';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER
ON credibanco_db.* TO 'credibanco_dev_role';

CREATE USER IF NOT EXISTS 'credibanco_dev_user'@'%'
IDENTIFIED BY 'credibancoDev123*';

GRANT 'credibanco_dev_role' TO 'credibanco_dev_user'@'%';
SET DEFAULT ROLE 'credibanco_dev_role' TO 'credibanco_dev_user'@'%';

FLUSH PRIVILEGES;
