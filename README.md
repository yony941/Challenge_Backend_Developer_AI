
# Item Comparison API – Spring Boot

## 📄 Descripción
API REST en **Java 21** con **Spring Boot 3.2.5** para:
- CRUD básico de `Model`.
- Comparación de múltiples productos por **IDs** (`GET /model/compare/{ids}`), entregando `name`, `imageUrl`, `description`, `price`, `rating`, `specifications`.

Persistencia simulada con **H2 en memoria** y datos precargados al iniciar.

## 🛠️ Tecnologías
- Java 21  
- Spring Boot 3.2.5  
- Spring Web, Spring Data JPA  
- H2 Database (in-memory)  
- JUnit 5 + MockMvc  
- Maven


## ▶️ Cómo ejecutar
```bash
# Pruebas
mvn clean test

# Aplicación
mvn spring-boot:run

#API BASE, en local 
API base: http://localhost:8080

```

## 🌐 Endpoints

```markdown
| Método  | Endpoint                | Descripción                               |
|---------|-------------------------|-------------------------------------------|
| POST    | `/model`                | Crear un nuevo modelo                     |
| GET     | `/model`                | Listar todos los modelos                  |
| GET     | `/model/{id}`           | Obtener un modelo por ID                  |
| GET     | `/model/compare/{ids}`  | Comparar múltiples modelos por IDs        |
| DELETE  | `/erase`                | Eliminar todos los modelos                |
| DELETE  | `/model/{id}`           | Eliminar un modelo por ID                 |
```
---
### 📄Crear modelo
**POST** `/model`  
Crea un nuevo modelo en la base de datos.

**Request:**
```http
POST /model
Content-Type: application/json
```
```JSON
{
  "id": 1,
  "name": "model-000-000-001"
}
```
**Response:**
* **HTTP Status Codes:**
    * 201 Created → Cuando el modelo se crea exitosamente (si tu controller retorna @ResponseStatus(HttpStatus.CREATED) o ResponseEntity.created()).
    * 200 OK → Si tu implementación actual devuelve el objeto sin cambiar el status (Spring por defecto).
    * 400 Bad Request → Si los datos son inválidos (p. ej., falta id o name).
    * 409 Conflict → Si el ID ya existe (si implementas validación de duplicados).
 
---
### 📄Listar Modelos
**GET** `/model`  
Consultar los modelos de la base de datos.

**Response:**
* **HTTP Status Codes:**
    * 200 OK → Lista de modelos retornada (puede estar vacía).
    * 500 Internal Server Error → Si ocurre un error inesperado (no implementado explícitamente, pero es el fallback).

    ```JSON
        [
            {
                "id": 1,
                "name": "model-000-000-001"
            },
            {
                "id": 2,
                "name": "model-000-000-001"
            }
        ]
    ```

---
### 📄Listar Modelos por ID
**GET** `/model/{id}`  
Consultar los modelos de la base de datos por ID.

**Response:**
* **HTTP Status Codes:**
    * 200 OK → Modelo encontrado.
    * 404 Not Found → Si el ID no existe (tu código lanza NoSuchResourceFoundException → mapeado a 404 por GlobalExceptionHandler).

    ```JSON
    200 OK
        [
            {
                "id": 1,
                "name": "model-000-000-001"
            }
        ]
    ```


---
### 📄Comparar modelos (IDs separados por coma)
**GET**  `/model/compare/1,2`  
Consultar los modelos de la base de datos por IDs para hacer la comparación.
**Response:**
* **HTTP Status Codes:**
    * 200 OK → Comparación exitosa (mínimo dos IDs válidos).
    * 400 Bad Request → Si la lista tiene menos de dos IDs (tu regla de negocio).
    * 404 Not Found → Si algún ID no existe (tu excepción NoSuchResourceFoundException)

     ```json
     200 OK
     [
        {
            "id": 1,
            "name": "Laptop Gamer",
            "imageUrl": "https://example.com/laptop.jpg",
            "description": "Laptop de alto rendimiento para gaming",
            "price": 4500.00,
            "rating": 4.8,
            "specifications": {
            "CPU": "Intel i7",
            "RAM": "16GB",
            "GPU": "RTX 3060"
            }
        },
        {
            "id": 2,
            "name": "Smartphone Pro",
            "imageUrl": "https://example.com/smartphone.jpg",
            "description": "Telefono inteligente con camara avanzada",
            "price": 1200.00,
            "rating": 4.6,
            "specifications": {
            "Pantalla": "6.5 pulgadas",
            "Camara": "108MP",
            "Bateria": "5000mAh"
            }
        }
    ]
    ```
---
### 📄Eliminar Modelos
**DELETE** `/erase`  
Elimina los modelos de la base de datos.

**Response:**
* **HTTP Status Codes:**
    * 204 No Content → Eliminación exitosa de todos los modelos.
    * 500 Internal Server Error → Si ocurre un error inesperado.
 
---
### 📄Eliminar Modelos por Id
**DELETE** `/erase/{id}`  
Elimina por ID modelos de la base de datos.

**Response:**
* **HTTP Status Codes:**
    * 204 No Content → Eliminación exitosa de todos los modelos.
    * 500 Internal Server Error → Si ocurre un error inesperado.


## ⚠️ Manejo de errores (formato unificado)

```JSON
{
  "status": 400,
  "error": "Bad Request",
  "message": "At least two ids are required for comparison.",
  "timestamp": "2026-01-07T20:38:30"
}


{
  "status": 404,
  "error": "Not Found",
  "message": "Model with ID 999 was not found.",
  "timestamp": "2026-01-07T20:38:30"
}
```

## Diagrama arquitectura
<img src="image.png" alt="alt text" width="600" />

**Capas y roles:**
* Controller: expone endpoints REST (incluye /model/compare/{ids}).
* Service: reglas de negocio (mínimo 2 IDs, orden, búsqueda por ID).
* Repository: acceso a datos con JPA.
* Config/DataLoader: datos semilla para pruebas de comparación.
* GlobalExceptionHandler: errores claros y consistentes (400/404).
* Tests: validación dinámica con MockMvc y archivo JSON Lines.


## 🧪 Pruebas
* Clase: HttpJsonDynamicUnitCompareTest
* Casos (http02.json):
    * GET /model/compare/1 → 400 (mínimo dos IDs).
    * GET /model/compare/1,2 → 200 (comparación válida).
    * GET /model/compare/1,999 → 404 (ID inexistente).

* Ejecución:
    * mvn test


## ✅ Decisiones técnicas
* No se tocó lo existente: la nueva funcionalidad se agregó en clases nuevas.
* Persistencia simulada: H2 en memoria para cumplir el alcance del ejercicio.
* Entity expuesto directamente: sin DTO/mappers (simplicidad y velocidad).
* Mensajes de error: en inglés estándar para consistencia.
* Especificaciones técnicas: LinkedHashMap para conservar orden en la salida JSON.



## 🔍 Notas
* Uso de IDs en path: GET /model/compare/1,2 convierte a List<Long> automáticamente en Spring.
* Formato de decimales (Double): aceptado para el ejercicio; si se requiriera precisión monetaria, se preferiría BigDecimal.
* Logs en pruebas: se emplea SLF4J/Logback a través del stack de Spring Boot; los mensajes están estructurados para facilitar diagnóstico local.


## 👤 Autor / Contacto
* Autor: Yony Arley Escobar Ceballos
* LinkedIn: https://www.linkedin.com/in/yonny941/    
