-- ===============================================
--  CREDIBANCO PROJECT - DATABASE SETUP (DEV)
-- ===============================================
CREATE DATABASE IF NOT EXISTS credibanco_db_dev
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

CREATE ROLE IF NOT EXISTS 'credibanco_dev_role';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER 
ON credibanco_db_dev.* TO 'credibanco_dev_role';

CREATE USER IF NOT EXISTS 'credibanco_dev_user'@'localhost'
IDENTIFIED BY 'credibancoDev123*';

GRANT 'credibanco_dev_role' TO 'credibanco_dev_user'@'localhost';
SET DEFAULT ROLE 'credibanco_dev_role' TO 'credibanco_dev_user'@'localhost';

FLUSH PRIVILEGES;
USE credibanco_db_dev;


-- ===========================================
-- TABLA DE AUDITORÍA
-- ===========================================
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_name VARCHAR(50) NOT NULL,
    entity_id VARCHAR(50) NOT NULL,
    operation VARCHAR(10) NOT NULL,
    user_name VARCHAR(50),
    old_data JSON,
    new_data JSON,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===========================================
-- TRIGGERS PARA CARD
-- ===========================================

DELIMITER //

-- INSERT
CREATE TRIGGER card_after_insert
AFTER INSERT ON card
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(entity_name, entity_id, operation, new_data, description)
    VALUES (
        'CARD',
        NEW.identifier,
        'INSERT',
        JSON_OBJECT(
            'id', NEW.id,
            'pan', NEW.pan,
            'panMasked', NEW.panMasked,
            'holder', NEW.holder,
            'cc', NEW.cc,
            'type', NEW.type,
            'phone', NEW.phone,
            'status', NEW.status,
            'validationStatus', NEW.validationStatus,
            'createdAt', NEW.createdAt
        ),
        'Se creó una nueva tarjeta'
    );
END;
//

-- UPDATE
CREATE TRIGGER card_after_update
AFTER UPDATE ON card
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(entity_name, entity_id, operation, old_data, new_data, description)
    VALUES (
        'CARD',
        NEW.identifier,
        'UPDATE',
        JSON_OBJECT(
            'id', OLD.id,
            'pan', OLD.pan,
            'panMasked', OLD.panMasked,
            'holder', OLD.holder,
            'cc', OLD.cc,
            'type', OLD.type,
            'phone', OLD.phone,
            'status', OLD.status,
            'validationStatus', OLD.validationStatus,
            'createdAt', OLD.createdAt
        ),
        JSON_OBJECT(
            'id', NEW.id,
            'pan', NEW.pan,
            'panMasked', NEW.panMasked,
            'holder', NEW.holder,
            'cc', NEW.cc,
            'type', NEW.type,
            'phone', NEW.phone,
            'status', NEW.status,
            'validationStatus', NEW.validationStatus,
            'createdAt', NEW.createdAt
        ),
        'Se actualizó la tarjeta'
    );
END;
//

-- DELETE
CREATE TRIGGER card_after_delete
AFTER DELETE ON card
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(entity_name, entity_id, operation, old_data, description)
    VALUES (
        'CARD',
        OLD.identifier,
        'DELETE',
        JSON_OBJECT(
            'id', OLD.id,
            'pan', OLD.pan,
            'panMasked', OLD.panMasked,
            'holder', OLD.holder,
            'cc', OLD.cc,
            'type', OLD.type,
            'phone', OLD.phone,
            'status', OLD.status,
            'validationStatus', OLD.validationStatus,
            'createdAt', OLD.createdAt
        ),
        'Se eliminó la tarjeta'
    );
END;
//

-- ===========================================
-- TRIGGERS PARA TRANSACTIONS
-- ===========================================

-- INSERT
CREATE TRIGGER transaction_after_insert
AFTER INSERT ON transactions
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(entity_name, entity_id, operation, new_data, description)
    VALUES (
        'TRANSACTION',
        NEW.transactionRef,
        'INSERT',
        JSON_OBJECT(
            'id', NEW.id,
            'cardIdentifier', NEW.cardIdentifier,
            'cardId', NEW.card_id,
            'totalAmount', NEW.totalAmount,
            'purchaseAddress', NEW.purchaseAddress,
            'status', NEW.status,
            'createdAt', NEW.createdAt
        ),
        'Se creó una nueva transacción'
    );
END;
//

-- UPDATE
CREATE TRIGGER transaction_after_update
AFTER UPDATE ON transactions
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(entity_name, entity_id, operation, old_data, new_data, description)
    VALUES (
        'TRANSACTION',
        NEW.transactionRef,
        'UPDATE',
        JSON_OBJECT(
            'id', OLD.id,
            'cardIdentifier', OLD.cardIdentifier,
            'cardId', OLD.card_id,
            'totalAmount', OLD.totalAmount,
            'purchaseAddress', OLD.purchaseAddress,
            'status', OLD.status,
            'createdAt', OLD.createdAt
        ),
        JSON_OBJECT(
            'id', NEW.id,
            'cardIdentifier', NEW.cardIdentifier,
            'cardId', NEW.card_id,
            'totalAmount', NEW.totalAmount,
            'purchaseAddress', NEW.purchaseAddress,
            'status', NEW.status,
            'createdAt', NEW.createdAt
        ),
        'Se actualizó la transacción'
    );
END;
//

-- DELETE
CREATE TRIGGER transaction_after_delete
AFTER DELETE ON transactions
FOR EACH ROW
BEGIN
    INSERT INTO audit_log(entity_name, entity_id, operation, old_data, description)
    VALUES (
        'TRANSACTION',
        OLD.transactionRef,
        'DELETE',
        JSON_OBJECT(
            'id', OLD.id,
            'cardIdentifier', OLD.cardIdentifier,
            'cardId', OLD.card_id,
            'totalAmount', OLD.totalAmount,
            'purchaseAddress', OLD.purchaseAddress,
            'status', OLD.status,
            'createdAt', OLD.createdAt
        ),
        'Se eliminó la transacción'
    );
END;
//

DELIMITER ;
