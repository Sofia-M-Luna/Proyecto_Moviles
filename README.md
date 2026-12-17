Informe Técnico de Proyecto

Nombre del proyecto: Gestión móvil de inventario, ventas y reposición de productos automotrices

Integrantes: Nicolas Angulo y Sofía Muñoz

1. Resumen Ejecutivo
El sistema digitaliza la administración de repuestos e insumos para un taller mecánico automotriz mediante dos componentes integrados:

- Aplicación Móvil Android: Desarrollada en Kotlin con Jetpack Compose, arquitectura Clean Architecture + MVVM, inyección de dependencias con Hilt, persistencia local Offline-First con Room, lectura de códigos QR/barras mediante CameraX + Google ML Kit y cliente REST con Retrofit.
- Microservicio Backend (proveedores-service): API REST desarrollada en Spring Boot (Java 25) con Spring Data JPA, base de datos MySQL, migraciones automáticas con Flyway y documentación OpenAPI/Swagger.

Descripción de Funcionalidades
Aplicación Móvil Android
- Control de acceso por roles: Inicio de sesión diferenciado para Propietario (acceso total) y Operador (restringido frente a eliminación de productos, ajuste de stock mínimo y gestión de reposición/proveedores).
- Gestión de inventario (Offline-First): Catálogo con métricas en tiempo real (total, stock bajo y agotados), buscador reactivo, ficha de detalle con márgenes de precio e historial, y formulario CRUD de repuestos.
- Escaneo de códigos QR y de barras: Lectura en tiempo real con cámara (QR, Code 128 y EAN-13) o ingreso manual para identificar productos por ID o código de parte al registrar productos o movimientos.
- Movimientos de inventario: Registro de entradas, ventas, consumos en taller, ajustes físicos y devoluciones. Incluye validación estricta que impide stock negativo e historial con filtros, edición y eliminación con reversión automática de existencias.
- Alertas de stock crítico: Notificaciones locales de alta prioridad cuando un producto alcanza su stock mínimo o queda agotado.
- Módulo de reposición: Sincronización de proveedores desde el backend, cálculo automático de cantidades sugeridas y costos estimados, agrupación por proveedor y generación de borradores de correo mediante el cliente de correo del dispositivo (mailto:).
- Gestión de ubicaciones: Administración de estantes y repisas por zona (Bodega A, Bodega B, Taller) con visualización de los productos almacenados en cada ubicación.

Microservicio Backend (proveedores-service)
- Consulta de proveedores: Provee los datos maestros de proveedores automotrices (código, razón social, contacto, correo, teléfono, categorías suministradas y estado) con carga inicial automatizada mediante Flyway.

3. Endpoints Utilizados

Microservicio Propio (proveedores-service)

Consumido por la aplicación Android mediante Retrofit (puerto 8080, usando 10.0.2.2 en emulador).

Método  - 	Endpoint  - 	Descripción  -	Respuesta

GET	/api/v1/proveedores	Obtiene el listado completo de proveedores	200 OK (JSON Array)

GET	/api/v1/proveedores/{id}	Obtiene un proveedor según su ID	200 OK / 404 Not Found

- API Externa / General (Declarada en MVP)

Configurada bajo la URL base https://api.taller-automotriz.cl/ como interfaz ficticia de sincronización futura de inventario (actualmente la app opera 100% sobre Room sin invocar estos endpoints en ejecución):

Método  -  	Endpoint  -	Propósito declarado

GET	/api/products	Listar productos remotos

GET	/api/products/{id}	Consultar producto remoto por ID

POST	/api/products	Registrar producto remoto

PUT	/api/products/{id}	Actualizar producto remoto

DELETE	/api/products/{id}	Eliminar producto remoto

POST	/api/sync/products	Sincronizar lote de productos

Nota: El lector QR utiliza Google ML Kit de forma local en el dispositivo (sin endpoints externos) y el cliente Eureka del backend se encuentra deshabilitado por configuración.

4. Configuración y Ejecución

A. Backend (proveedores-service)

- Requisitos: JDK 25, MySQL Server en el puerto 3306 (o Docker).
- Base de datos: Por defecto se conecta a bd_proveedores en localhost:3306 con usuario root y sin contraseña (ajustable mediante SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD y PORT). Flyway crea las tablas y carga los datos iniciales automáticamente al iniciar.
- Ejecución local (Windows PowerShell): .\mvnw.cmd spring-boot:run

(Opcional con Docker: docker build -t proveedores-service . y ejecutar exponiendo el puerto 8080).
- Verificación: Abrir http://localhost:8080/api/v1/proveedores o http://localhost:8080/swagger-ui.html.
B. Aplicación Móvil Android

- Requisitos: Android Studio (AGP 8.12.3, Kotlin 2.0.21), JDK 11+ y Android SDK (API 24 mínimo / API 36 objetivo).
- Configuración de red:
Emulador Android: Funciona directamente con http://10.0.2.2:8080/.

Dispositivo físico: Reemplazar la URL base de proveedores por la IP local del servidor y habilitarla en la configuración de seguridad de red HTTP.

- Ejecución: Desde Android Studio: Abrir el proyecto móvil, sincronizar Gradle y presionar Run.

Desde terminal (Windows PowerShell): .\gradlew.bat assembleDebug

- Credenciales de prueba en la app:
Propietario: admin / admin123

Operador: operador / op123
