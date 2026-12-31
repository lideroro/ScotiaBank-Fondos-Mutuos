# Microservicio de Gestión de Fondos Mutuos - Scotiabank

Microservicio RESTful reactivo desarrollado en **Java 17** con **Spring Boot WebFlux** y **R2DBC (H2)**, implementado bajo los principios de **Arquitectura Hexagonal (Ports & Adapters)**. Este proyecto permite realizar operaciones CRUD completas sobre productos de fondos mutuos de manera no bloqueante.

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 17
* **Framework:** Spring Boot 3.2.5 (Spring WebFlux)
* **Persistencia Reactiva:** Spring Data R2DBC
* **Base de Datos:** H2 Database (en memoria persistente durante la ejecución)
* **Gestor de Dependencias:** Gradle
* **Testing:** JUnit 5, Mockito & Reactor Test (`StepVerifier`)
* **Utilidades:** Lombok, Jakarta Bean Validation

---

## 🏗️ Arquitectura del Proyecto

El proyecto sigue el patrón de **Arquitectura Hexagonal** para garantizar el desacoplamiento entre la lógica de negocio y las tecnologías externas (web y base de datos):

```text
src/main/java/com/scotiabank/products/
├── domain/                          # Núcleo del negocio (sin dependencias externas)
│   ├── model/
│   │   └── Product.java             # Entidad pura de dominio
│   └── port/
│       ├── in/
│       │   └── ProductUseCase.java  # Puerto de entrada (definición de casos de uso)
│       └── out/
│           └── ProductRepositoryPort.java # Puerto de salida (contrato de persistencia)
├── application/                     # Orquestación de casos de uso
│   └── service/
│       └── ProductService.java      # Lógica de negocio y reglas reactivas
└── infrastructure/                  # Adaptadores técnicos y configuración
    ├── adapter/
    │   ├── in/web/                  # Adaptador de entrada REST
    │   │   ├── ProductController.java
    │   │   └── dto/
    │   │       └── ProductRequest.java
    │   └── out/persistence/         # Adaptador de salida R2DBC
    │       ├── ProductPersistenceAdapter.java
    │       ├── entity/
    │       │   └── ProductEntity.java
    │       ├── mapper/
    │       │   └── ProductMapper.java
    │       └── repository/
    │           └── SpringDataProductRepository.java
    └── config/
        └── GlobalExceptionHandler.java # Manejo centralizado de errores HTTP
```

### Decisiones Técnicas Clave
1. **Flujo 100% Reactivo:** Se utiliza **R2DBC** en lugar de JDBC/JPA tradicional para evitar bloqueos en los hilos de ejecución y aprovechar el modelo basado en eventos de Netty.
2. **Aislamiento del Dominio:** La clase `Product` en `domain.model` carece de anotaciones de infraestructura (`@Table`, `@Column`), permitiendo cambiar el motor de base de datos sin alterar las reglas de negocio.
3. **Carga Inicial Automática:** Al arrancar la aplicación, `schema.sql` crea la tabla `products` y `data.sql` inserta dos fondos mutuos iniciales para pruebas inmediatas.

---

## 🚀 Requisitos e Instalación

### Prerrequisitos
* **JDK 17** instalado y configurado en `JAVA_HOME`.
* **Gradle** (o utilizar el wrapper incluido `./gradlew`).

### Clonar y Ejecutar Localmente

```bash
# 1. Clonar el repositorio
git clone < xxxxxxxxxx URL_DEL_REPOSITORIO>
cd scotiabank-mutual-funds

# 2. Compilar el proyecto
./gradlew clean build

# 3. Ejecutar la aplicación
./gradlew bootRun
```

El servicio quedará disponible en: `http://localhost:8080`

---

## 🧪 Ejecución de Pruebas Unitarias

Para ejecutar la suite de pruebas con **JUnit 5**, **Mockito** y **StepVerifier**:

```bash
./gradlew test
```

Los reportes detallados de ejecución se generan en `build/reports/tests/test/index.html`.

---

## 📡 Documentación de Endpoints y Ejemplos `cURL`

### 1. Listar todos los productos
* **Endpoint:** `GET /api/products`
* **Respuesta esperada:** `200 OK`

```bash
curl -X GET http://localhost:8080/api/products \
  -H "Accept: application/json"
```

### 2. Obtener producto por ID
* **Endpoint:** `GET /api/products/{id}`
* **Respuesta esperada:** `200 OK` (o `404 Not Found` si no existe)

```bash
curl -X GET http://localhost:8080/api/products/1 \
  -H "Accept: application/json"
```

### 3. Crear un nuevo producto
* **Endpoint:** `POST /api/products`
* **Respuesta esperada:** `201 Created`

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "code": "FM-003",
    "name": "Fondo Estrategia Moderada",
    "description": "Fondo mutuo balanceado de renta fija y variable",
    "price": 175.80,
    "category": "Mixto"
  }'
```

### 4. Actualizar un producto existente
* **Endpoint:** `PUT /api/products/{id}`
* **Respuesta esperada:** `200 OK`

```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "code": "FM-001",
    "name": "Fondo Conservador Soles Plus",
    "description": "Fondo mutuo actualizado de renta fija",
    "price": 105.25,
    "category": "Renta Fija",
    "state": true
  }'
```

### 5. Eliminar un producto
* **Endpoint:** `DELETE /api/products/{id}`
* **Respuesta esperada:** `204 No Content`

```bash
curl -X DELETE http://localhost:8080/api/products/2
```

---

## 🗄️ Modelo de Base de Datos (`products`)

| Campo | Tipo | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PK, AUTO_INCREMENT` | Identificador único del producto |
| `code` | `VARCHAR(10)` | `NOT NULL` | Código interno del fondo mutuo |
| `name` | `VARCHAR(100)` | `NOT NULL` | Nombre comercial del fondo |
| `description` | `VARCHAR(200)` | `NULL` | Descripción detallada |
| `price` | `DECIMAL(10,2)` | `NOT NULL` | Valor cuota o precio inicial |
| `category` | `VARCHAR(100)` | `NOT NULL` | Categoría (ej. Renta Fija, Renta Variable) |
| `reg_date` | `TIMESTAMP` | `NOT NULL` | Fecha y hora de creación |
| `mod_date` | `TIMESTAMP` | `NULL` | Fecha y hora de última modificación |
| `state` | `BOOLEAN` | `NOT NULL` | Estado activo/inactivo del producto |
