ALTER TABLE client_config
    ADD COLUMN IF NOT EXISTS document_print_mode VARCHAR(20);

UPDATE client_config
SET document_print_mode = 'PRINT'
WHERE document_print_mode IS NULL;

ALTER TABLE client_config
    ALTER COLUMN document_print_mode SET DEFAULT 'PRINT',
    ALTER COLUMN document_print_mode SET NOT NULL;
