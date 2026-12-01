-- V7: el correo de contacto es opcional (DT-15)
-- El formulario permite enviar el mensaje sin correo; se guarda NULL en vez de cadena vacía.

ALTER TABLE mensaje_contacto
    MODIFY COLUMN correo VARCHAR(100) NULL;
