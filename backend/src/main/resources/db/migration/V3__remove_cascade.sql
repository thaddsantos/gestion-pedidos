-- Attempt to drop the FK constraint if it exists, then recreate it without ON DELETE CASCADE.
-- Uses plain ALTER TABLE statements compatible with PostgreSQL and H2.

ALTER TABLE pedido_historial DROP CONSTRAINT IF EXISTS pedido_historial_pedido_id_fkey;

ALTER TABLE pedido_historial ADD CONSTRAINT pedido_historial_pedido_id_fkey FOREIGN KEY (pedido_id) REFERENCES pedidos(id);
