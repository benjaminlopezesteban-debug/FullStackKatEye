ALTER TABLE transaccion_pago
    ADD COLUMN fecha DATETIME(6) NULL AFTER estado;

UPDATE transaccion_pago t
LEFT JOIN pedido p ON p.id = t.pedido_id
SET t.fecha = COALESCE(p.creado_en, CURRENT_TIMESTAMP(6));

ALTER TABLE transaccion_pago
    MODIFY COLUMN fecha DATETIME(6) NOT NULL;

CREATE INDEX idx_transaccion_fecha ON transaccion_pago (fecha);
