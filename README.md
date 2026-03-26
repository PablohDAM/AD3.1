# 📚 Biblioteca Digital — AD3-1

Aplicación Java para la gestión de una biblioteca digital, desarrollada como actividad evaluable de la asignatura **Acceso a Datos** (2º DAM).

---

## 📋 Descripción

La aplicación permite gestionar libros, autores, usuarios y préstamos de una biblioteca digital, con persistencia en **MongoDB Atlas** (base de datos documental NoSQL). Implementa el patrón **DAO (Data Access Object)** simulando el comportamiento de **JPA (Jakarta Persistence API)** para bases de datos no relacionales.

La aplicación ofrece dos modos de uso:
- **Interfaz de consola** (menú interactivo por terminal)
- **Interfaz gráfica** con Swing (ventana con pestañas)

---

## 🛠️ Tecnologías utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17+ | Lenguaje principal |
| Maven | 3.9+ | Gestión de dependencias |
| MongoDB Atlas | Cloud | Base de datos NoSQL |
| MongoDB Java Driver | 5.1.0 | Conexión y operaciones con MongoDB |
| Swing (JDK) | — | Interfaz gráfica |
| Eclipse IDE | — | Entorno de desarrollo |

---

## 📁 Estructura del proyecto

```
src/main/java/com/biblioteca/
├── manager/
│   └── MongoDBManager.java       # Gestión de conexión (Singleton)
├── model/
│   ├── Autor.java                # Entidad Autor
│   ├── Libro.java                # Entidad Libro (referencia a Autor)
│   ├── Usuario.java              # Entidad Usuario
│   └── Prestamo.java             # Entidad Préstamo (referencia a Libro y Usuario)
├── DAO/
│   ├── AutorDAO.java             # CRUD de autores
│   ├── LibroDAO.java             # CRUD de libros + filtros
│   ├── UsuarioDAO.java           # CRUD de usuarios
│   └── PrestamoDAO.java          # CRUD de préstamos + devolución
├── view/
│   ├── MainWindow.java           # Ventana principal Swing (JTabbedPane)
│   ├── LibrosPanel.java          # Panel gestión de libros con filtros
│   ├── AutoresPanel.java         # Panel gestión de autores
│   ├── UsuariosPanel.java        # Panel gestión de usuarios
│   └── PrestamosPanel.java       # Panel gestión de préstamos
└── Main.java                     # Punto de entrada (consola + GUI)
```

---

## ⚙️ Configuración e instalación

### 1. Requisitos previos
- JDK 17 o superior
- Maven 3.9+
- Cuenta en [MongoDB Atlas](https://www.mongodb.com/atlas) (gratuita)

### 2. Configurar MongoDB Atlas
1. Crear cuenta en MongoDB Atlas
2. Crear clúster gratuito **M0 Sandbox**
3. Crear usuario de base de datos en **Database Access**
4. Añadir IP `0.0.0.0/0` en **Network Access**
5. Copiar el **Connection String** desde **Connect > Drivers**

### 3. Configurar la conexión
En `src/main/java/com/biblioteca/manager/MongoDBManager.java`, sustituir:

```java
private static final String CONNECTION_STRING = 
    "mongodb+srv://pablohego2002_db_user:461812Ph@biblioteca.8nse4xo.mongodb.net/?appName=biblioteca";
private static final String DATABASE_NAME = "biblioteca";
```

### 4. Compilar y ejecutar

```bash
# Compilar
mvn clean compile

# Ejecutar
mvn exec:java -Dexec.mainClass="com.biblioteca.Main"

# Generar JAR
mvn clean package
```

---

## 🗄️ Modelo de datos

```
┌─────────────┐       ┌─────────────┐
│   Autor     │──1:N──│    Libro    │
│  _id        │       │  _id        │
│  nombre     │       │  isbn       │
│  apellidos  │       │  titulo     │
│  nacionalid │       │  autorId ◄──┘
└─────────────┘       │  anio       │
                      │  genero     │
                      │  disponible │
                      └──────┬──────┘
                             │ 1:N
                      ┌──────▼──────┐
┌─────────────┐       │  Prestamo   │
│   Usuario   │──1:N──│  _id        │
│  _id        │       │  libroId ◄──┘
│  nombre     │       │  usuarioId◄─┘
│  apellidos  │       │  fechaInicio│
│  email      │       │  fechaFin   │
│  telefono   │       │  activo     │
└─────────────┘       └─────────────┘
```

Las relaciones entre documentos se representan mediante referencias de `ObjectId`, equivalentes a las claves foráneas de una base de datos relacional.

---

## 🔄 Simulación de JPA con DAO para MongoDB

### Contexto

**JPA (Jakarta Persistence API)** es una especificación Java para el mapeo objeto-relacional (ORM) diseñada para bases de datos **relacionales**. MongoDB, al ser una base de datos **documental NoSQL**, no es compatible de forma nativa con JPA.

Para resolver esta incompatibilidad, el proyecto implementa una **capa de acceso a datos que simula el comportamiento de JPA** utilizando el patrón DAO junto con el driver oficial de MongoDB para Java.

### Equivalencias JPA → DAO MongoDB

| Concepto JPA | Implementación en este proyecto |
|---|---|
| `@Entity` | Clases POJO: `Libro`, `Autor`, `Usuario`, `Prestamo` |
| `@Id` | Campo `ObjectId id` con getter/setter en cada modelo |
| `@Column` | Campos mapeados manualmente en `libroToDocument()` |
| `@ManyToOne` / `@OneToMany` | Referencias `ObjectId` entre documentos (ej: `autorId` en `Libro`) |
| `EntityManagerFactory` | `MongoDBManager` (patrón Singleton) |
| `EntityManager` | `MongoCollection<Document>` en cada DAO |
| `em.persist(obj)` | `coleccion.insertOne(document)` |
| `em.merge(obj)` | `coleccion.updateOne(filter, update)` |
| `em.remove(obj)` | `coleccion.deleteOne(filter)` |
| `em.find(Class, id)` | `coleccion.find(Filters.eq("_id", id)).first()` |
| JPQL `SELECT ... WHERE` | `coleccion.find(Filters.eq("campo", valor))` |
| `@Transactional` | Operaciones atómicas simuladas (ej: préstamo + cambio de disponibilidad) |
| `TypedQuery` | `MongoCursor<Document>` con iteración explícita |

### Ejemplo: Equivalencia persist / insertOne

**JPA estándar (BD relacional):**
```java
EntityManager em = emf.createEntityManager();
em.getTransaction().begin();
em.persist(libro);
em.getTransaction().commit();
```

**Simulación DAO MongoDB (este proyecto):**
```java
public void insertar(Libro libro) {
    try {
        Document doc = libroToDocument(libro);
        coleccion.insertOne(doc);
    } catch (Exception e) {
        throw new RuntimeException("❌ Error al insertar: " + e.getMessage());
    }
}
```

### Ejemplo: Equivalencia de relaciones

**JPA estándar:**
```java
@Entity
public class Libro {
    @ManyToOne
    @JoinColumn(name = "autor_id")
    private Autor autor;
}
```

**Simulación DAO MongoDB (este proyecto):**
```java
public class Libro {
    private ObjectId autorId; // referencia al _id del documento Autor
}
```

Para recuperar el autor asociado, el DAO resuelve la referencia manualmente:
```java
Autor autor = autorDAO.buscarPorId(libro.getAutorId());
```

### Transacciones simuladas

MongoDB Atlas M0 no soporta transacciones ACID multi-documento en la capa gratuita. Las operaciones que requieren consistencia entre dos documentos (como registrar un préstamo y marcar el libro como no disponible) se implementan como **operaciones secuenciales con manejo de excepciones**:

```java
// Transacción simulada: préstamo + disponibilidad
prestamoDAO.insertar(prestamo);
libroDAO.modificar(libro.getIsbn(), "disponible", false);
```

Si la segunda operación fallara, se captura la excepción e informa al usuario, garantizando trazabilidad del error.

---

## ✅ Requisitos funcionales implementados

### Gestión de Libros
- [x] Insertar libro (isbn, titulo, autorId, anioPublicacion, genero, disponible)
- [x] Listar todos los libros
- [x] Filtrar por género (desplegable)
- [x] Filtrar por autor (desplegable)
- [x] Modificar datos de un libro
- [x] Eliminar libro por ISBN

### Gestión de Autores
- [x] Insertar autor (nombre, apellidos, nacionalidad)
- [x] Listar todos los autores
- [x] Modificar datos de un autor
- [x] Eliminar autor

### Gestión de Usuarios
- [x] Registrar usuario (nombre, apellidos, email, telefono)
- [x] Listar todos los usuarios
- [x] Modificar datos de un usuario
- [x] Eliminar usuario

### Gestión de Préstamos
- [x] Registrar préstamo (libro, usuario, fechaInicio, fechaFin)
- [x] Listar todos los préstamos
- [x] Listar préstamos activos
- [x] Listar préstamos por usuario
- [x] Devolver libro (cierra préstamo + marca libro disponible)

---

## 🏗️ Decisiones de diseño

### Patrón Singleton en MongoDBManager
La conexión a MongoDB se gestiona mediante un Singleton para garantizar que solo existe **una instancia de `MongoClient`** durante toda la ejecución. Esto evita abrir múltiples conexiones innecesarias y centraliza el cierre de la conexión.

### Patrón DAO
Cada entidad tiene su propio DAO que encapsula toda la lógica de acceso a datos. La capa de presentación (consola o Swing) **nunca accede directamente a MongoDB**, siempre lo hace a través del DAO correspondiente.

### Mapeo objeto-documento manual
Dado que no se usa ningún ORM, el mapeo entre objetos Java y documentos BSON se realiza mediante métodos privados `libroToDocument()` y `documentToLibro()` en cada DAO, equivalentes a los mapeadores automáticos de JPA.

---

## 👨‍💻 Autor

Proyecto desarrollado por Pablo Herrero para la asignatura **Acceso a Datos** — 2º DAM  
Fecha de entrega: **10 de Abril de 2026**
