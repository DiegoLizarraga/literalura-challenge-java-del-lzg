# 📚 LiterAlura - Catálogo de Libros

> Challenge Backend - Programa ONE (Oracle Next Education + Alura LATAM)

---

## 📋 Descripción

LiterAlura es una aplicación de consola desarrollada en **Java + Spring Boot** que permite buscar, almacenar y consultar libros obtenidos de la API pública **Gutendex** (catálogo de Project Gutenberg con más de 70.000 libros).

---

## 🛠 Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java | 17+ |
| Maven | 4+ |
| Spring Boot | 3.2.3 |
| Spring Data JPA | 3.2.3 |
| PostgreSQL | 16+ |
| Jackson Databind | 2.16.1 |
| Gutendex API | Pública |

---

## ⚙️ Configuración del proyecto

### 1. Requisitos previos
- JDK 17 o superior instalado
- Maven 4 o superior
- PostgreSQL 16 instalado y en ejecución
- (Opcional) IntelliJ IDEA

### 2. Base de datos
Crea la base de datos en PostgreSQL:
```sql
CREATE DATABASE literalura;
```

### 3. Variables de entorno / application.properties
Edita el archivo `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```

### 4. Ejecutar el proyecto
```bash
mvn spring-boot:run
```

---

## 🎯 Funcionalidades

### Obligatorias
| # | Funcionalidad |
|---|---|
| 1 | 🔍 Buscar libro por título (consulta API Gutendex y guarda en BD) |
| 2 | 📚 Listar todos los libros registrados |
| 3 | ✍ Listar todos los autores registrados |
| 4 | 📅 Listar autores vivos en un determinado año |
| 5 | 🌐 Listar libros por idioma (con cantidad) |

### Opcionales implementadas
| # | Funcionalidad |
|---|---|
| 6 | 🏆 Top 10 libros más descargados |
| 7 | 📊 Estadísticas de descargas (DoubleSummaryStatistics) |
| 8 | 🔎 Buscar autor por nombre en la BD |

---

## 🗄️ Modelo de datos

### Libro
- `id` (Long, PK)
- `titulo` (String, único)
- `autor` (Autor, FK)
- `idioma` (String)
- `numeroDescargas` (Double)

### Autor
- `id` (Long, PK)
- `nombre` (String, único)
- `anioNacimiento` (Integer)
- `anioFallecimiento` (Integer)
- `libros` (List<Libro>)

---

## 🌐 API utilizada

- **URL base:** `https://gutendex.com/books/`
- **Búsqueda por título:** `https://gutendex.com/books/?search=nombre+libro`
- **Documentación:** [gutendex.com](https://gutendex.com)
- **Repositorio API:** [github.com/garethbjohnson/gutendex](https://github.com/garethbjohnson/gutendex)

No se requiere API key.

---

## 📸 Ejemplo de uso

```
==============================
     LiterAlura - Menú
==============================
1  - Buscar libro por título
2  - Listar libros registrados
3  - Listar autores registrados
4  - Listar autores vivos en un determinado año
5  - Listar libros por idioma
6  - Top 10 libros más descargados
7  - Estadísticas de descargas
8  - Buscar autor por nombre
0  - Salir
==============================
```

---

## 👤 Autor

Desarrollado como parte del **Challenge de Backend** del programa **ONE (Oracle Next Education)** en colaboración con **Alura LATAM**.
