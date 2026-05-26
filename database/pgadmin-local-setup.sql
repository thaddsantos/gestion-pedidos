-- Ejecutar en pgAdmin Query Tool sobre la base postgres
-- Paso 1: crear el usuario local

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pedidos_local_user') THEN
        CREATE ROLE pedidos_local_user WITH LOGIN PASSWORD 'pedidos_local_pass';
    END IF;
END $$;
