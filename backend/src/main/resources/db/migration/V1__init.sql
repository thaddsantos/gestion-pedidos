create table pedidos (
    id bigserial primary key,
    numero_pedido varchar(50) not null unique,
    cliente varchar(120) not null,
    descripcion varchar(500) not null,
    fecha_creacion timestamp not null,
    estado varchar(30) not null
);

create table pedido_historial (
    id bigserial primary key,
    pedido_id bigint not null references pedidos(id) on delete cascade,
    estado varchar(30) not null,
    fecha_cambio timestamp not null
);

create index idx_pedido_historial_pedido_id on pedido_historial(pedido_id);
