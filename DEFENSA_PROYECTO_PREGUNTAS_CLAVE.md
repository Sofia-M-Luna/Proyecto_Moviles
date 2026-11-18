# 🎓 Guía Pedagógica para Defensa del Proyecto: Arquitectura, Estados y Sistema Android

> **Proyecto:** Sistema de Control de Inventario Automotriz (`DSY1105-006D-LC7`)  
> **Objetivo del documento:** Explicar de forma clara, pedagógica y con evidencia exacta de código los 5 pilares clave requeridos para defender el proyecto ante el docente o evaluador.

---

## 📌 Mapa Rápido de Contenidos

| # | Pregunta Clave | Dónde está en el proyecto | Concepto Central |
|---|---|---|---|
| **1** | [Manejo de Estados y Errores](#1-dónde-y-cómo-se-manejan-los-estados-y-errores) | `ui/screens/.../*ViewModel.kt` y `*Screen.kt` | `StateFlow`, `UiState`, bloques `try/catch`, `.catch {}` reactivo y recomposición en Compose |
| **2** | [Arquitectura MVVM](#2-mostrar-y-explicar-el-patrón-mvvm) | `ui/` (View), `ui/.../*ViewModel.kt` (ViewModel), `domain/` y `data/` (Model) | Separación de responsabilidades: Vista pasiva, ViewModel con estado superviviente y Modelo desacoplado |
| **3** | [Persistencia de Datos](#3-persistencia-de-datos) | `data/local/` (Room: Database, DAOs, Entities) y `di/DatabaseModule.kt` | Base de datos SQLite local mediante **Room**, reactiva con `Flow` y precarga de datos semilla |
| **4** | [Para qué sirve el AndroidManifest.xml](#4-para-qué-sirve-el-androidmanifestxml) | `app/src/main/AndroidManifest.xml` | Declaración de identidad, permisos de hardware (Cámara), notificaciones, clase Application y Activity principal |
| **5** | [Qué se hace en el Gradle](#5-qué-se-hace-en-el-gradle) | `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `libs.versions.toml` | Automatización de compilación, gestión de dependencias (Version Catalog), configuración de SDKs y empaquetado del APK |

---

## 1. Dónde y cómo se manejan los estados y errores

### 💡 Explicación Pedagógica (Para responder al profesor)
> *"En Android moderno con Jetpack Compose, **el Estado es el valor que describe lo que el usuario ve en la pantalla en cualquier instante** (por ejemplo: si está cargando, si la lista tiene 8 repuestos, o si falló la operación).  
> La interfaz es declarativa: **UI = f(Estado)**. La vista no modifica elementos directamente; simplemente se 'recompone' cuando el estado cambia.  
> Los **estados y errores** los manejamos de forma centralizada en los **ViewModels** utilizando **Data Classes (`UiState`)** y flujos reactivos **`StateFlow`**, garantizando que los datos no se pierdan al girar la pantalla."*

---

### 📍 ¿Dónde está ubicado en el proyecto?
1. **Modelado del Estado:** [ProductListViewModel.kt](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListViewModel.kt#L17-L25) y [AddEditProductViewModel.kt](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_entry/AddEditProductViewModel.kt#L22-L45).
2. **Emisión y Control del Estado:** Dentro del ViewModel mediante `MutableStateFlow` (privado) y `asStateFlow()` (público de solo lectura).
3. **Consumo en la Vista:** En [ProductListScreen.kt](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListScreen.kt#L35) con `collectAsStateWithLifecycle()`.

---

### 💻 Evidencia en Código del Proyecto

#### A. Definición del Estado (`UiState`)
En [`ProductListViewModel.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListViewModel.kt#L17-L25):
```kotlin
data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val totalProducts: Int = 0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val error: String? = null // <- Si es null no hay error; si tiene texto, se muestra al usuario
)
```

#### B. Manejo de Errores Reactivos (`.catch`) en Corrutinas
En [`ProductListViewModel.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListViewModel.kt#L48-L65):
```kotlin
private fun observeProducts() {
    viewModelScope.launch {
        _searchQuery
            .debounce(300) // Espera 300ms tras teclear
            .flatMapLatest { query -> searchProductsUseCase(query) }
            .catch { e ->
                // Captura reactiva de errores del flujo y actualiza el estado
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
            .collect { products ->
                _uiState.update {
                    it.copy(
                        products = products,
                        isLoading = false,
                        error = null // Limpia cualquier error anterior si la carga fue exitosa
                    )
                }
            }
    }
}
```

#### C. Manejo de Errores en Operaciones de Escritura (`try/catch` y validaciones previas)
En [`AddEditProductViewModel.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_entry/AddEditProductViewModel.kt#L210-L293):
```kotlin
fun saveProduct(onSuccess: () -> Unit) {
    val state = _uiState.value

    // 1. Validación defensiva de negocio previa:
    if (state.code.isBlank()) {
        _uiState.update { it.copy(errorMessage = "El código es obligatorio") }
        return
    }
    if (state.name.isBlank()) {
        _uiState.update { it.copy(errorMessage = "El nombre del producto es obligatorio") }
        return
    }

    // 2. Control de excepciones al persistir en Room:
    viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            productRepository.insertProduct(newProduct)
            _uiState.update { it.copy(isLoading = false, isSaved = true) }
            onSuccess()
        } catch (e: Exception) {
            _uiState.update { 
                it.copy(isLoading = false, errorMessage = "Error al guardar: ${e.localizedMessage}") 
            }
        }
    }
}
```

#### D. Cómo reacciona la UI ante el Estado y el Error
En [`ProductListScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListScreen.kt):
```kotlin
val state by viewModel.uiState.collectAsStateWithLifecycle()

when {
    state.isLoading -> {
        CircularProgressIndicator() // Muestra rueda de carga
    }
    state.error != null -> {
        Text(text = "Ocurrió un problema: ${state.error}", color = MaterialTheme.colorScheme.error)
    }
    state.products.isEmpty() -> {
        Text("No hay repuestos registrados")
    }
    else -> {
        ProductList(products = state.products) // Muestra la lista de repuestos
    }
}
```

---

## 2. Mostrar y explicar el patrón MVVM

### 💡 Explicación Pedagógica (Para responder al profesor)
> *"MVVM significa **Model - View - ViewModel**. Es el patrón arquitectónico estándar recomendado por Google para Android.  
> Su objetivo principal es la **Separación de Responsabilidades**:
> - **View (Vista):** Es puramente visual. No calcula nada ni consulta bases de datos. Solo dibuja componentes y notifica eventos (clicks, texto).
> - **ViewModel:** Actúa como mediador inteligente. Mantiene el estado de la pantalla vivo aunque el usuario rote el teléfono (sobrevive al ciclo de vida), ejecuta la lógica de presentación y transforma los datos del Modelo en un estado consumible por la Vista.
> - **Model (Modelo):** Contiene las reglas del negocio, entidades de dominio y el acceso a los datos (Room local y APIs remotas)."*

---

### 🗺️ Diagrama del Flujo de Datos en el Proyecto

```
┌────────────────────────────────────────────────────────┐
│                   VIEW (VISTA)                         │
│  ProductListScreen.kt / AddEditProductScreen.kt        │
│  - Dibuja la UI con Jetpack Compose                    │
│  - Observa StateFlow con collectAsStateWithLifecycle() │
└───────────────────────▲───────────────┬────────────────┘
                        │               │ Eventos de usuario
             Emite      │               │ (onSearchQueryChange,
            UiState     │               │  deleteProduct)
┌───────────────────────┴───────────────▼────────────────┐
│                   VIEWMODEL                            │
│  ProductListViewModel.kt / AddEditProductViewModel.kt  │
│  - Contiene _uiState = MutableStateFlow(...)           │
│  - Sobrevive a rotaciones de pantalla                  │
│  - Inyectado con @HiltViewModel                        │
└───────────────────────▲───────────────┬────────────────┘
                        │               │ Llama métodos
             Retorna    │               │ (execute(),
            Flow/Data   │               │  getProducts())
┌───────────────────────┴───────────────▼────────────────┐
│               MODEL (MODELO / DATOS)                   │
│  • Domain (SearchProductsUseCase.kt, Product.kt)       │
│  • Data Repository (ProductRepositoryImpl.kt)          │
│  • Data Local Room (ProductDao.kt, AppDatabase.kt)     │
└────────────────────────────────────────────────────────┘
```

---

### 📍 Dónde está cada capa en tu estructura de paquetes:

```
app/src/main/java/com/example/dsy1105_006d_lc7/
│
├── ui/                     <── [VIEW + VIEWMODEL]
│   ├── screens/
│   │   ├── product_list/
│   │   │   ├── ProductListScreen.kt     (VIEW: Composables visuales)
│   │   │   └── ProductListViewModel.kt  (VIEWMODEL: Estado y eventos)
│   │   ├── product_entry/
│   │   │   ├── AddEditProductScreen.kt  (VIEW)
│   │   │   └── AddEditProductViewModel.kt (VIEWMODEL)
│   │   └── auth/
│   │       ├── LoginScreen.kt           (VIEW)
│   │       └── LoginViewModel.kt        (VIEWMODEL)
│
├── domain/                 <── [MODEL: Capa de Dominio independiente de Android]
│   ├── model/
│   │   └── Product.kt                   (Entidad pura de negocio)
│   ├── repository/
│   │   └── ProductRepository.kt         (Contrato/Interfaz del repositorio)
│   └── usecase/
│       └── SearchProductsUseCase.kt     (Caso de uso de búsqueda)
│
└── data/                   <── [MODEL: Capa de Datos e Implementación]
    ├── local/
    │   ├── AppDatabase.kt               (Definición Room Database)
    │   ├── dao/ProductDao.kt            (Acceso a SQLite)
    │   └── entities/ProductEntity.kt    (Tabla en SQLite)
    └── repository/
        └── ProductRepositoryImpl.kt     (Implementa la interfaz del dominio)
```

---

## 3. Persistencia de datos

### 💡 Explicación Pedagógica (Para responder al profesor)
> *"Para que la información de los repuestos, proveedores, ubicaciones físicas y movimientos no se borre al cerrar la app o al apagar el celular, implementamos **Persistencia Local con Room Database**.  
> Room es el ORM oficial de Android sobre SQLite. Permite trabajar con objetos tipados en Kotlin en lugar de escribir consultas SQL manuales propensas a errores.  
> Además, seguimos el principio **Offline-First**: la aplicación funciona 100% sin conexión a Internet, y los datos persisten en el almacenamiento del dispositivo."*

---

### 📍 Componentes de Room y dónde encontrarlos:

#### 1. Entidad (`@Entity` - La Tabla)
Define la estructura de la tabla en SQLite.  
Ubicación: [`ProductEntity.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/data/local/entities/ProductEntity.kt#L10-L29):
```kotlin
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String,
    val name: String,
    val category: String,
    val currentStock: Int,
    val minStock: Int,
    val referenceCostPrice: Double,
    val referenceSalePrice: Double,
    val status: ProductStatus,
    val supplierId: Long,
    val locationId: Long?
)
```

#### 2. DAO (`@Dao` - Data Access Object)
Define las operaciones CRUD de base de datos.  
Ubicación: [`ProductDao.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/data/local/dao/ProductDao.kt):
```kotlin
@Dao
interface ProductDao {
    // Al retornar Flow, Room notifica en tiempo real a la UI ante cualquier cambio
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)
}
```

#### 3. Base de Datos Central (`@Database`)
Declara las entidades, la versión del esquema y expone los DAOs.  
Ubicación: [`AppDatabase.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/data/local/AppDatabase.kt#L20-L36):
```kotlin
@Database(
    entities = [
        ProductEntity::class,
        InventoryMovementEntity::class,
        LocationEntity::class,
        SupplierEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun movementDao(): MovementDao
    abstract fun locationDao(): LocationDao
    abstract fun supplierDao(): SupplierDao
}
```

#### 4. Creación e Inserción de Datos Iniciales (Prepopulation)
Para que la app no empiece vacía la primera vez que se abre, usamos un callback de Room en [`DatabaseModule.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/di/DatabaseModule.kt#L38-L55):
```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "taller_automotriz_db")
    .addCallback(object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Se ejecuta en segundo plano solo la primera vez que se crea la BD:
            CoroutineScope(Dispatchers.IO).launch {
                prepopulateDatabase(dbInstance) // Carga 8 repuestos, 3 proveedores y 6 ubicaciones
            }
        }
    })
    .build()
```

---

## 4. Para qué sirve el Manifest

### 💡 Explicación Pedagógica (Para responder al profesor)
> *"El archivo `AndroidManifest.xml` es el **documento de identidad y contrato fundamental** de la aplicación ante el sistema operativo Android.  
> Sin este archivo, Android no sabe:
> 1. Qué permisos necesita pedirle al usuario (como usar la cámara o enviar notificaciones).
> 2. Qué características de hardware son obligatorias u opcionales.
> 3. Cuál es la pantalla inicial que debe abrirse cuando el usuario toca el icono de la aplicación en su teléfono.
> 4. Cuál es la clase raíz (`Application`) que inicializa librerías como Hilt."*

---

### 📍 Ubicación en el proyecto
Archivo: [`app/src/main/AndroidManifest.xml`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/AndroidManifest.xml)

### 💻 Evidencia y Análisis Línea por Línea de tu Manifest

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- 1. PERMISOS: El sistema operativo protege recursos sensibles -->
    <!-- Permiso para escanear códigos QR y códigos de barra de repuestos con CameraX y ML Kit -->
    <uses-permission android:name="android.permission.CAMERA" />
    
    <!-- Permiso para notificar al usuario sobre alertas de Stock Crítico (requerido desde Android 13 / Tiramisu) -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <!-- 2. DECLARACIÓN DE HARDWARE: android:required="false" -->
    <!-- Permite que la app pueda instalarse y funcionar en emuladores o dispositivos sin cámara física -->
    <uses-feature android:name="android.hardware.camera" android:required="false" />

    <!-- 3. CONFIGURACIÓN GLOBAL DE LA APLICACIÓN -->
    <application
        android:name=".InventoryApp"  <!-- Apunta a InventoryApp.kt (@HiltAndroidApp) para iniciar Hilt -->
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.DSY1105006DLC7">

        <!-- 4. ACTIVIDAD PRINCIPAL (Single Activity Architecture) -->
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.DSY1105006DLC7">
            
            <!-- 5. INTENT FILTER: Indica que esta es la pantalla de arranque -->
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

---

## 5. Qué se hace en el Gradle

### 💡 Explicación Pedagógica (Para responder al profesor)
> *"Gradle es el **sistema automatizado de construcción (Build System)** de Android.  
> Su trabajo consiste en:
> 1. **Compilar el código fuente:** Traduce el código Kotlin a bytecode ejecutable por la máquina virtual de Android (ART/DVM).
> 2. **Procesar y empaquetar recursos:** Empaqueta imágenes, textos (`strings.xml`), layouts y archivos vectoriales.
> 3. **Gestionar dependencias externas:** Descarga automáticamente desde internet librerías de terceros (Room, Hilt, CameraX, Retrofit) sin que tengamos que copiar archivos `.jar` o `.aar` manualmente.
> 4. **Definir configuraciones del SDK y versiones:** Establece la versión mínima de Android donde correrá la app y la versión objetivo.
> 5. **Generar el ejecutable final:** Empaqueta todo en un archivo `.apk` o `.aab` listo para instalarse en el dispositivo."*

---

### 📍 Los 4 Archivos de Gradle en tu Proyecto

En los proyectos modernos de Android (como el tuyo), Gradle se organiza con **Kotlin DSL (`.gradle.kts`)** y un **Version Catalog (`libs.versions.toml`)**:

```
Proyecto_Moviles/
├── settings.gradle.kts          <── 1. Orígenes de descarga y módulos del proyecto
├── build.gradle.kts             <── 2. Configuración global (plugins compartidos)
├── gradle/libs.versions.toml    <── 3. Catálogo central de versiones y librerías
└── app/build.gradle.kts         <── 4. Configuración del módulo de la aplicación
```

---

### 🔍 Detalle de lo que hace cada archivo:

#### 1. [`settings.gradle.kts`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/settings.gradle.kts)
- Define los **repositorios** de donde se descargan las librerías: `google()` (librerías oficiales de Google/Android) y `mavenCentral()` (librerías open-source de Java/Kotlin).
- Nombra el proyecto (`rootProject.name = "DSY1105-006D-LC7"`) y registra los módulos hijos (`include(":app")`).

#### 2. [`gradle/libs.versions.toml` (Version Catalog)](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/gradle/libs.versions.toml)
Centraliza en un solo lugar todas las versiones para evitar inconsistencias:
```toml
[versions]
agp = "8.12.3"             # Android Gradle Plugin
kotlin = "2.0.21"          # Lenguaje Kotlin
room = "2.6.1"             # Base de datos Room
hilt = "2.51.1"            # Inyección de dependencias
camerax = "1.4.1"          # Cámara para QR

[libraries]
# Mapea un alias amigable a cada dependencia
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
```

#### 3. [`build.gradle.kts` (Nivel Raíz)](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/build.gradle.kts)
Declara los plugins disponibles a nivel general con `apply false`, indicando que estarán listos para que los submódulos los utilicen.

#### 4. [`app/build.gradle.kts` (Nivel Módulo App)](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/build.gradle.kts)
Es el archivo más importante de compilación. Se divide en tres bloques esenciales:

##### A. Plugins aplicados:
```kotlin
plugins {
    alias(libs.plugins.android.application) // Convierte este módulo en una app instalable
    alias(libs.plugins.kotlin.android)      // Soporte de Kotlin en Android
    alias(libs.plugins.kotlin.compose)      // Compilador oficial de Jetpack Compose
    alias(libs.plugins.ksp)                 // Procesador de anotaciones rápido (usado por Room y Hilt)
    alias(libs.plugins.hilt.android)        // Generador de código para inyección de dependencias
}
```

##### B. Configuración de Android (`android { ... }`):
```kotlin
android {
    namespace = "com.example.dsy1105_006d_lc7"
    compileSdk = 36 // Versión del SDK de Android contra la que se compila el código

    defaultConfig {
        applicationId = "com.example.dsy1105_006d_lc7" // Identificador único de la app en Google Play
        minSdk = 24    // Android 7.0 Nougat (dispositivos más antiguos soportados)
        targetSdk = 36 // Versión de Android para la que se optimizó el comportamiento
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true // Habilita la interfaz declarativa moderna Jetpack Compose
    }
}
```

##### C. Bloque de Dependencias (`dependencies { ... }`):
Aquí se declaran qué librerías se integran al proyecto:
- **UI:** Jetpack Compose, Material 3, Navigation Compose.
- **Base de Datos:** `room.runtime`, `room.ktx`, `ksp(libs.room.compiler)`.
- **Inyección de Dependencias:** `hilt.android`, `ksp(libs.hilt.android.compiler)`.
- **Cámara y Escaneo QR:** `camera.core`, `camera.camera2`, `mlkit.barcode.scanning`.
- **Red y JSON:** `retrofit`, `moshi`, `okhttp`.

---

## 🎤 Resumen Ejecutivo: ¿Cómo responder en 30 segundos cada una?

1. **Estados y Errores:**  
   *"Los estados los modelamos con Data Classes (`UiState`) y los exponemos mediante `StateFlow` desde el ViewModel. Los errores se controlan con bloques `try/catch` para operaciones de guardado y con el operador `.catch {}` de Coroutines en flujos reactivos, mostrándose en Compose según el valor de `state.error`."*

2. **MVVM:**  
   *"Dividimos el proyecto en tres capas: la **Vista** en Jetpack Compose que solo renderiza; el **ViewModel** que retiene el estado y maneja la interacción; y el **Modelo**, compuesto por Dominio (casos de uso) y Datos (Room y repositorios), logrando código desacoplado y fácil de testear."*

3. **Persistencia de Datos:**  
   *"Usamos **Room** (abstracción sobre SQLite). Consta de Entidades (`ProductEntity`), DAOs (`ProductDao`) que retornan `Flow` para actualizaciones automáticas en tiempo real, y `AppDatabase` con precarga de datos iniciales en `DatabaseModule`."*

4. **AndroidManifest:**  
   *"Es el carnet de identidad de la app frente a Android. Declara los permisos requeridos (Cámara y Notificaciones), la clase raíz `InventoryApp` que inicializa Hilt, y la `MainActivity` configurada con el `intent-filter` de inicio."*

5. **Gradle:**  
   *"Es el sistema de automatización de compilación. Define la versión mínima y objetivo de Android (`minSdk 24`, `targetSdk 36`), descarga las dependencias externas (Compose, Room, Hilt, CameraX) mediante `libs.versions.toml`, y compila todo el código en el ejecutable final."*
