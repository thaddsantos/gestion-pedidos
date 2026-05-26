# Gestión de Pedidos

Aplicación full-stack para administrar pedidos con una API REST en Spring Boot y una interfaz web en Vue 3. El sistema centraliza el listado, la edición, el cambio de estado y la consulta del historial de cada pedido.

## Arquitectura

```mermaid
flowchart LR
	U[Usuario] --> F[Frontend Vue 3]
	F --> B[Backend Spring Boot]
	B --> DB[(PostgreSQL)]
	B --> M[Flyway]
```

- El frontend concentra la interacción con el usuario.
- El backend aplica reglas de negocio y expone la API REST.
- PostgreSQL persiste el estado actual y el historial.
- Flyway administra la evolución del esquema.

## Flujo principal

1. El usuario accede a la interfaz web.
2. El frontend consume la API REST del backend.
3. El backend valida la operación y aplica reglas de negocio.
4. PostgreSQL persiste el pedido y su estado actual.
5. Cada cambio de estado genera un registro en el historial. Además se crea una entrada inicial al crear el pedido.
6. La UI refresca la información mostrada.

## Módulos

| Módulo | Descripción | Puerto |
| --- | --- | --- |
| backend | API REST, validaciones, persistencia y migraciones | 8081 |
| frontend | Interfaz web de gestión | 5175 |
| database | Scripts SQL auxiliares | n/a |

## Tecnologías principales

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Flyway
- PostgreSQL
- Vue 3
- Vite
- TypeScript
- Maven
- JUnit 5

## Requisitos previos

Para ejecutar el proyecto en local necesitas:

- JDK 21 instalado.
- Maven disponible.
- Node.js y npm.
- PostgreSQL local en ejecución.
- VS Code, si quieres iniciar los módulos desde el editor.

## Estructura del repositorio

```text
gestion-pedidos/
├── backend/
│   ├── src/main/java/com/gestionpedidos/
│   │   ├── config/
│   │   ├── domain/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── service/
│   │   └── web/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/
│   └── src/test/
├── frontend/
│   ├── src/
│   │   ├── api.ts
│   │   ├── App.vue
│   │   ├── main.ts
│   │   ├── style.css
│   │   └── types.ts
│   └── src/__tests__/
├── database/
├── docs/
├── .env.example
├── package.json
└── README.md
```

## Estructura del backend

El backend está organizado por capas:

- `web`: expone los endpoints HTTP.
- `service`: concentra las reglas de negocio y validaciones.
- `repository`: acceso a datos con Spring Data JPA.
- `domain`: entidades y modelo persistente.
- `dto`: contratos de entrada y salida de la API.
- `config`: configuración transversal como CORS y datos iniciales.
- `exception`: manejo centralizado de errores.

## Estructura del frontend

El frontend concentra la experiencia de usuario en una sola pantalla operativa:

- `App.vue`: vista principal de pedidos.
- `api.ts`: capa de consumo HTTP.
- `types.ts`: tipos compartidos del dominio.
- `style.css`: estilos globales.
- `src/__tests__/`: pruebas básicas del frontend.

## Funcionalidad

El sistema permite:

- Crear pedidos.
- Editar pedidos.
- Eliminar pedidos.
- Listar pedidos en una tabla principal.
- Cambiar el estado de cada pedido.
- Consultar el historial de estados.

Campos principales del pedido:

- Número de pedido.
- Cliente.
- Descripción.
- Fecha de creación.
- Estado.

Estados disponibles:

- `PENDIENTE`
- `EN_ALMACEN`
- `EN_REPARTO`
- `ENTREGADO`

Transiciones válidas:

- `PENDIENTE` → `EN_ALMACEN`
- `EN_ALMACEN` → `EN_REPARTO`
- `EN_REPARTO` → `ENTREGADO`

El historial guarda:

- Estado.
- Fecha del cambio.

## API principal

Base: `/api/pedidos`

- `GET /api/pedidos`: listar pedidos.
- `POST /api/pedidos`: crear pedido.
- `PUT /api/pedidos/{id}`: editar pedido.
- `DELETE /api/pedidos/{id}`: eliminar pedido.
- `PATCH /api/pedidos/{id}/estado`: cambiar estado.
- `GET /api/pedidos/{id}/historial`: ver historial.
- `GET /api/pedidos/{id}/estados-siguientes`: consultar transiciones permitidas.

## Configuración local

### Variables de entorno

El proyecto usa variables locales para la conexión a base de datos y CORS.

Archivo recomendado en la raíz:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/pedidos_local_db
SPRING_DATASOURCE_USERNAME=pedidos_local_user
SPRING_DATASOURCE_PASSWORD=pedidos_local_pass
APP_CORS_ALLOWED_ORIGINS=http://localhost:5175

# Frontend (Vite) variables
VITE_API_URL=http://localhost:8081
VITE_WS_URL=ws://localhost:8081/ws/pedidos
```

Recomendación:

- Mantener `.env.example` como plantilla.
- Mantener `.env` solo en local.
- No subir secretos al repositorio.

### Base de datos

Se espera una instancia de PostgreSQL local en `localhost:5432`. Las migraciones de Flyway se aplican automáticamente al iniciar el backend.

## Cómo ejecutar el proyecto

### Backend

Desde la raíz del repositorio:

```powershell
cd backend
mvn spring-boot:run
```

Backend disponible en:

- `http://localhost:8081/api/pedidos`

### Frontend

Desde la raíz del repositorio:

```bash
cd frontend
npm install
npm run dev 
```

Frontend disponible en:

- `http://localhost:5175`

## Pruebas

Backend:

```bash
cd backend
mvn test
```

Frontend:

```bash
cd frontend
npm test
```

