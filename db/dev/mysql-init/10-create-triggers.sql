-- ===========================================
-- TRIGGERS PARA CARD
-- ===========================================

DELIMITER //

-- INSERT
DROP TRIGGER IF EXISTS card_after_insert;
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
DROP TRIGGER IF EXISTS card_after_update;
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
DROP TRIGGER IF EXISTS card_after_delete;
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
DROP TRIGGER IF EXISTS transaction_after_insert;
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
DROP TRIGGER IF EXISTS transaction_after_update;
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
DROP TRIGGER IF EXISTS transaction_after_delete;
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
