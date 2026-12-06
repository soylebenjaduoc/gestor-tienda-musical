# 🎵 Arriendos Fusa — Sistema de Gestión de Inventario y Arriendo de Instrumentos

Aplicación de escritorio desarrollada en **Java y JavaFX** con persistencia en **MySQL** para la gestión de inventario, cálculo de tarifas y arriendo de instrumentos musicales. Proyecto desarrollado para la **Evaluación Final Transversal (EFT)** de la asignatura **DSY1102 – Programación Orientada a Objetos**.

---

## 👥 Integrantes

* **Renato Leyton**
* **Benjamin Soto**
* **Michael Jaque**
---

## ✨ Funcionalidades principales

* **Gestión de instrumentos (CRUD completo):** registro, listado en tabla, edición (manteniendo bloqueados el código identificador y el tipo) y eliminación previa confirmación del usuario.
* **Subtipos con formulario dinámico:** al seleccionar el tipo (**Cuerda**, **Viento** o **Teclado**), la vista habilita únicamente los atributos propios de esa subclase y aplica su regla polimórfica de cálculo de tarifa diaria.
* **Flujo de arriendos y clientes:** selección de un cliente existente o registro de uno nuevo en el momento, permitiendo asociar uno o más instrumentos disponibles en stock.
* **Búsqueda en tiempo real:** filtrado dinámico sobre la tabla principal por código de instrumento o datos del cliente asociado sin requerir confirmación manual.
* **Validaciones y manejo de excepciones:** verificación de campos obligatorios, formatos (código único, RUT, teléfono) y rangos numéricos con mensajes descriptivos en pantalla.
* **Variantes implementadas:**
  * **[Regla sorteada, ej. R4]:** descuento automático del 10 % por cantidad cuando un cliente mantiene 3 o más instrumentos asociados, recalculado ante cada cambio.
  * **[Interfaz sorteada, ej. I4]:** indicadores permanentes en la vista principal con el total de instrumentos y la suma de tarifas calculadas.
* **Persistencia relacional:** almacenamiento íntegro en MySQL mediante sentencias SQL parametrizadas (`PreparedStatement`), conservando los datos entre ejecuciones.

---

## 🏗️ Arquitectura y diseño

El proyecto integra los contenidos de las tres experiencias del módulo:

* **Programación Orientada a Objetos (POO):** clase abstracta `Instrumento` con subclases derivadas (`Cuerda`, `Viento`, `Teclado`), interfaz de comportamiento común, polimorfismo para el cálculo de tarifas, encapsulamiento y relación uno a muchos con `Cliente`.
* **Arquitectura MVC (JavaFX):** separación entre vistas declarativas (`.fxml` + hoja de estilos `styles.css`), controladores encargados de eventos y validaciones, y la capa de modelo.
* **Patrón DAO / Repository:** interfaz DAO como contrato de acceso a datos, implementación concreta con JDBC para MySQL y capa `Repository` como único punto de comunicación para los controladores.

---

## 🗄️ Base de datos (`arriendos_fusa`)

El esquema relacional está normalizado en 3FN mediante herencia por subtablas:

* `cliente`: datos de clientes registrados (`PK: rut`).
* `instrumento`: atributos comunes e inventario general (`PK: codigo`, `FK nullable: rut_cliente` con `ON UPDATE CASCADE` y `ON DELETE SET NULL`).
* `instrumento_cuerda`, `instrumento_viento` e `instrumento_teclado`: atributos específicos por subtipo (`PK = FK: codigo_instrumento` con `ON DELETE CASCADE`).

> 📄 **Script SQL:** `[ruta/al/script.sql]`  
> 🗺️ **Modelo Entidad-Relación (MER):** `[ruta/al/MER_Examen.png]`

---

## 🛠️ Tecnologías utilizadas

* **Lenguaje:** Java `[ej. 21]`
* **Interfaz gráfica:** JavaFX + Scene Builder + CSS
* **Base de datos:** MySQL `[ej. 8.x]` + MySQL Connector/J (JDBC)
* **Gestor de dependencias:** `[Maven / Gradle]`
* **Control de versiones:** Git y GitHub

---

## 🚀 Instalación y ejecución

### 1. Requisitos previos
* JDK instalado.
* MySQL Server en ejecución.
* IDE con soporte para `Maven` y JavaFX (IntelliJ IDEA, NetBeans o Eclipse).

### 2. Clonar el repositorio

### 3. Crear la base de datos
Ejecuta el script de creación incluido en el repositorio desde MySQL Workbench o consola:

### 4. Configurar la conexión
Actualiza los parámetros de conexión (`URL`, `USER`, `PASSWORD`) en la clase `[ej. ConexionBD.java]` según tu entorno local de MySQL.

### 5. Ejecutar la aplicación

## 📁 Estructura del proyecto

```text
arriendos-fusa/
├── database/                 # Script SQL y diagrama MER
├── src/
│   └── main/
│       ├── java/com/example/arriendos_fusa/
│       │   ├── controller/   # Controladores JavaFX (MVC)
│       │   ├── dao/          # Interfaces e implementaciones JDBC
│       │   ├── model/        # Entidades del dominio (Instrumento, subclases, Cliente)
│       │   ├── repository/   # Capa Repository
│       │   └── util/         # Clase de conexión y utilidades
│       └── resources/com/example/arriendos_fusa/
│           ├── *.fxml        # Vistas FXML
│           └── styles.css    # Hoja de estilos de la aplicación
├── pom.xml
└── README.md
```
