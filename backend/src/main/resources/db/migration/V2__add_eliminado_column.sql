alter table pedidos add column eliminado boolean not null default false;

-- Ensure existing rows are marked as not deleted
update pedidos set eliminado = false where eliminado is null;
