ALTER TABLE pedido
    ADD COLUMN creado_en DATETIME(6) NULL AFTER numero;

UPDATE pedido p
LEFT JOIN (
    SELECT pedido_id, MIN(fecha) AS primera_fecha
    FROM historial_estado_pedido
    GROUP BY pedido_id
) h ON h.pedido_id = p.id
SET p.creado_en = COALESCE(h.primera_fecha, p.expira_en, CURRENT_TIMESTAMP(6));

ALTER TABLE pedido
    MODIFY COLUMN creado_en DATETIME(6) NOT NULL;

CREATE INDEX idx_pedido_creado_en ON pedido (creado_en);
