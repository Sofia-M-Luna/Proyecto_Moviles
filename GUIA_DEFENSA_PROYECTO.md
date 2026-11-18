# 🛡️ Guía Rápida para Defensa de Proyecto (Preguntas y Respuestas)

Este documento contiene las respuestas directas, explicaciones sencillas (para decirlas con tus propias palabras frente al docente/evaluador) y la **evidencia exacta de código** dentro de tu proyecto `Proyecto_Moviles`.

---

## 📋 Índice de Preguntas
1. [¿Dónde se manejan los estados y un ejemplo de ello?](#1-dónde-se-manejan-los-estados-y-un-ejemplo-de-ello)
2. [Cambiar el color de algún segmento de la interfaz: ¿Dónde y cómo hacerlo?](#2-cambiar-el-color-de-algún-segmento-de-la-interfaz-dónde-y-cómo-hacerlo)
3. [¿Qué es Compose?](#3-qué-es-compose)
4. [¿Qué es Preview?](#4-qué-es-preview)
5. [¿Qué es Scaffold?](#5-qué-es-scaffold)
6. [¿Qué es el NavController?](#6-qué-es-el-navcontroller)
7. [¿Qué es onCreate?](#7-qué-es-oncreate)
8. [¿Qué es el AppNav?](#8-qué-es-el-appnav)

---

## 1. ¿Dónde se manejan los estados y un ejemplo de ello?

### 🗣️ Explicación Simple (Para responder al profesor)
> *"Un **estado** es cualquier dato que puede cambiar en el tiempo y hace que la interfaz se vuelva a dibujar (recomposición). En nuestro proyecto manejamos los estados en dos lugares según su responsabilidad:*
> 1. ***En el ViewModel (Estado de Negocio / Arquitectura):*** *Usamos `StateFlow` o `mutableStateOf` dentro del ViewModel para no perder los datos si la pantalla se gira o se recrea, desacoplando la lógica de la vista.*
> 2. ***En la UI local (Estado de Pantalla):*** *Usamos `remember { mutableStateOf(...) }` para estados efímeros visuales, como mostrar/ocultar contraseñas o abrir un cuadro de diálogo (modal)."*

---

### 💻 Evidencia en Código del Proyecto

#### Ejemplo 1: En el ViewModel con `StateFlow` (Capa de Productos)
En el archivo [`app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListViewModel.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListViewModel.kt#L17-L41):

```kotlin
// 1. Data class que agrupa todo el estado de la pantalla
data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val totalProducts: Int = 0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val error: String? = null
)

@HiltViewModel
class ProductListViewModel @Inject constructor(...) : ViewModel() {
    // 2. MutableStateFlow privado (solo modificable dentro del ViewModel)
    private val _uiState = MutableStateFlow(ProductListUiState())

    // 3. StateFlow público de solo lectura expuesto a la UI
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()
}
```

Y cómo lo consume la pantalla en [`ProductListScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListScreen.kt#L35):
```kotlin
@Composable
fun ProductListScreen(..., viewModel: ProductListViewModel = hiltViewModel()) {
    // Se suscribe al estado reactivo del ViewModel
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    
    if (state.isLoading) {
        CircularProgressIndicator()
    } else {
        // Muestra la lista de state.products
    }
}
```

#### Ejemplo 2: Estado local en la UI con `remember { mutableStateOf(...) }`
En [`AppNavigation.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/navigation/AppNavigation.kt#L30-L43):
```kotlin
// Guarda la sesión activa y el estado del modal de confirmación
var currentSession by remember { mutableStateOf<UserSession?>(null) }
var showLogoutDialog by remember { mutableStateOf(false) }
```
O en [`HomeScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/login/HomeScreen.kt#L91):
```kotlin
var showPass by remember { mutableStateOf(false) } // Controla visibilidad de contraseña
```

---

## 2. Cambiar el color de algún segmento de la interfaz: ¿Dónde y cómo hacerlo?

Si el docente te dice: *"Cámbiame el color del botón, del fondo o de la barra superior ahora mismo"*:

### 📍 Dónde se hace:
Existen dos formas principales en el proyecto:

1. **A nivel Global (Tema Material 3 - Recomendado):**
   - En [`app/src/main/java/com/example/dsy1105_006d_lc7/ui/theme/Color.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/theme/Color.kt)
   - En [`app/src/main/java/com/example/dsy1105_006d_lc7/ui/theme/Theme.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/theme/Theme.kt)

2. **A nivel Local (Directamente en un componente Composable):**
   - En el archivo de la pantalla específica (ej. `TopAppBar`, `Button`, `Box`, `Card`).

---

### 🛠️ Cómo hacerlo (Paso a paso en vivo):

#### Caso A: Cambiar el color corporativo/primario de toda la app
Abres [`Color.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/theme/Color.kt#L8-L10):
```kotlin
// Original: Azul oscuro
val PrimaryDark = Color(0xFF1A237E)
val PrimaryLight = Color(0xFF3F51B5)

// Si te piden cambiarlo a ROJO o VERDE:
val PrimaryLight = Color(0xFFD32F2F) // Rojo
// o
val PrimaryLight = Color(0xFF2E7D32) // Verde
```
*Automáticamente todos los botones, barras y títulos configurados con `MaterialTheme.colorScheme.primary` cambiarán.*

---

#### Caso B: Cambiar el color de un segmento específico (Ej: Barra superior TopAppBar)
En [`AppNavigation.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/navigation/AppNavigation.kt#L68-L70):
```kotlin
// Código original:
colors = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.surface
)

// Cambio en vivo a un color específico:
colors = TopAppBarDefaults.topAppBarColors(
    containerColor = Color(0xFFE65100), // Naranja taller
    titleContentColor = Color.White
)
```

---

#### Caso C: Cambiar el color de un Botón o Fondo (`HomeScreen.kt`)
En [`HomeScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/login/HomeScreen.kt#L95-L103):
```kotlin
// Posee su propia definición local de esquema:
val ColorScheme = darkColorScheme(
    primary = Color(0xFF98222E), // Cambiar este código hexadecimal
    onPrimary = Color.White,
    onSurface = Color(0xFF333333)
)
```
O directamente en un modificador:
```kotlin
Modifier.background(Color.Yellow) // Cambia el color de cualquier contenedor
```

---

## 3. ¿Qué es Compose?

### 🗣️ Explicación Simple
> *"Jetpack Compose es el kit de herramientas (toolkit) moderno y declarativo de Android para crear interfaces de usuario nativas usando exclusivamente código **Kotlin**, eliminando la necesidad de archivos XML (`findViewById`).*
> 
> *Es **declarativo** porque nosotros solo describimos **cómo debe verse la interfaz** según el estado actual; cuando el estado cambia, Compose se encarga de redibujar automáticamente solo los elementos afectados (proceso llamado **Recomposición**)."*

### 💻 Evidencia en el Proyecto
- Todas las vistas del proyecto son funciones anotadas con `@Composable`.
- No hay un solo layout `.xml` en `res/layout/`.
- En [`MainActivity.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/MainActivity.kt#L16-L20):
```kotlin
setContent {
    DSY1105006DLC7Theme {
        AppNavigation() // Toda la interfaz arranca desde una función Composable
    }
}
```
- En [`ProductListScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListScreen.kt#L28):
```kotlin
@Composable
fun ProductListScreen(...) {
    // Declaración de UI usando Column, Text, Card, LazyColumn
}
```

---

## 4. ¿Qué es Preview?

### 🗣️ Explicación Simple
> *"**`@Preview`** es una anotación de Compose que le indica a Android Studio que genere una **vista previa visual e interactiva** de un Composable en el panel de diseño (`Design` o `Split`), sin necesidad de compilar toda la app ni instalarla en un emulador o teléfono real. Permite diseñar y probar rápidamente con datos de prueba simulados (mock data)."*

### 💻 Evidencia en el Proyecto

En [`HomeScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/login/HomeScreen.kt#L373-L386):
```kotlin
@Preview(showBackground = true) // Genera la vista previa con fondo visible
@Composable
fun HomeScreenPreview(){
    // Creamos dependencias simuladas para la vista previa
    val navController = rememberNavController()
    val vm = LoginViewModel()
    HomeScreen(navController = navController, vm = vm)
}
```

También se encuentra implementado en:
- [`ProductoFormScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/view/ProductoFormScreen.kt#L31-L40):
  ```kotlin
  @Preview(showBackground = true)
  @Composable
  fun PreviewProductoFormScreen(){
      ProductoFormScreen(
          navController = rememberNavController(),
          nombre = "Producto Ejemplo",
          precio = "$10.000"
      )
  }
  ```
- [`DrawerMenu.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/view/DrawerMenu.kt#L113-L119)

---

## 5. ¿Qué es Scaffold?

### 🗣️ Explicación Simple
> *"**`Scaffold`** (en español: 'andamio') es un componente de Material Design que implementa la estructura visual estándar de una pantalla Android. Proporciona espacios ('slots') preparados para colocar elementos comunes como:*
> - *`topBar`: Barra superior con títulos y acciones.*
> - *`bottomBar`: Barra inferior de navegación.*
> - *`floatingActionButton`: Botón flotante de acción principal.*
> 
> *Además, entrega el parámetro **`innerPadding`**, que calcula los márgenes exactos para que el contenido de la pantalla no quede tapado detrás de las barras superior o inferior."*

### 💻 Evidencia en el Proyecto

En [`AppNavigation.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/navigation/AppNavigation.kt#L45-L75):
```kotlin
Scaffold(
    topBar = {
        if (currentSession != null && isTopLevelDestination) {
            TopAppBar(
                title = { Text("Taller Puente Alto") },
                actions = { IconButton(...) { Icon(Icons.Default.ExitToApp, ...) } }
            )
        }
    },
    bottomBar = {
        if (currentSession != null && isTopLevelDestination) {
            NavigationBar {
                // Pestañas: Inventario, Movimiento, Reposición, Bodega
            }
        }
    }
) { innerPadding ->
    // El NavHost recibe innerPadding para no solapar la barra superior e inferior
    NavHost(
        navController = navController,
        modifier = Modifier.padding(innerPadding)
    ) { ... }
}
```

También en [`ProductListScreen.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/screens/product_list/ProductListScreen.kt#L38-L52) donde usa el slot `floatingActionButton` para el botón de agregar producto (`+`).

---

## 6. ¿Qué es el NavController?

### 🗣️ Explicación Simple
> *"El **`NavController`** es el 'controlador de tráfico' o motor central de navegación en Jetpack Compose. Sus responsabilidades son:*
> 1. *Llevar el registro de la pila de pantallas visitadas (**back stack**).*
> 2. *Saber exactamente cuál es la pantalla activa actual.*
> 3. *Ejecutar los saltos entre pantallas mediante `.navigate("ruta")`.*
> 4. *Volver a la pantalla anterior mediante `.popBackStack()`.*
> 
> *Se crea una sola instancia en el nivel superior con `rememberNavController()` y se comparte con las pantallas."*

### 💻 Evidencia en el Proyecto

En [`AppNavigation.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/navigation/AppNavigation.kt):

1. **Creación del controlador (línea 29):**
   ```kotlin
   val navController = rememberNavController()
   ```

2. **Navegar hacia una pantalla (línea 146):**
   ```kotlin
   // Al iniciar sesión exitosa, navega a la lista de productos
   navController.navigate(Screen.ProductList.route) {
       popUpTo(Screen.Login.route) { inclusive = true }
   }
   ```

3. **Navegar con parámetros (línea 159):**
   ```kotlin
   // Navega pasando el ID del producto seleccionado
   navController.navigate(Screen.ProductDetail.createRoute(productId))
   ```

4. **Regresar a la pantalla anterior (línea 177):**
   ```kotlin
   onNavigateBack = { navController.popBackStack() }
   ```

5. **Leer la ruta actual para iluminar el icono correcto en el menú (líneas 34-35):**
   ```kotlin
   val currentBackStackEntry by navController.currentBackStackEntryAsState()
   val currentRoute = currentBackStackEntry?.destination?.route
   ```

---

## 7. ¿Qué es onCreate?

### 🗣️ Explicación Simple
> *"**`onCreate()`** es el primer y más importante método del ciclo de vida de una `Activity` en Android. El sistema operativo lo ejecuta una sola vez cuando la aplicación se inicia o la actividad es creada en memoria.*
> 
> *En una aplicación con Compose, `onCreate()` cumple tres funciones cruciales:*
> 1. *Llamar a `super.onCreate(savedInstanceState)` para restaurar el estado base de Android.*
> 2. *Configurar la ventana (como `enableEdgeToEdge()` para abarcar la pantalla completa).*
> 3. *Ejecutar `setContent { ... }`, que es el puente donde Android infla y arranca el árbol de componentes Compose aplicando el tema de la aplicación."*

### 💻 Evidencia en el Proyecto

En [`MainActivity.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/MainActivity.kt#L12-L22):
```kotlin
package com.example.dsy1105_006d_lc7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.dsy1105_006d_lc7.ui.navigation.AppNavigation
import com.example.dsy1105_006d_lc7.ui.theme.DSY1105006DLC7Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Habilita diseño de borde a borde
        setContent {      // Punto de entrada de Compose
            DSY1105006DLC7Theme {
                AppNavigation() // Carga el grafo principal
            }
        }
    }
}
```

---

## 8. ¿Qué es el AppNav?

### 🗣️ Explicación Simple
> *"**`AppNav`** (o `AppNavigation` en nuestro proyecto) es la función Composable que define el **Grafo de Navegación** (`NavHost`).*
> 
> *Es el mapa que le dice a la aplicación:*
> 1. *Cuál es el `NavController` que gobernará los saltos.*
> 2. *Cuál es la pantalla inicial (`startDestination`).*
> 3. *Cuáles son todas las rutas válidas (`composable("ruta") { Pantalla() }`).*
> 4. *Qué argumentos recibe cada pantalla (por ejemplo `{productId}` o `{username}`)."*

### 💻 Evidencia en el Proyecto

En el proyecto existen dos referencias:

#### 1. Archivo [`AppNav.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/navigation/AppNav.kt#L13-L40) (Estructura base de clase):
```kotlin
@Composable
fun AppNav(){
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        
        // Ruta 1: Pantalla de Login
        composable("login") {
            HomeScreen(navController = navController)
        }

        // Ruta 2: Menú con argumento de usuario
        composable(
            route = "DrawerMenu/{username}",
            arguments = listOf(
                navArgument("username") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val username = backStackEntry.arguments?.getString("username").orEmpty()
            DrawerMenu(username = username, navController = navController)
        }
    }
}
```

#### 2. Archivo [`AppNavigation.kt`](file:///c:/Users/Gamer/Downloads/Proyecto_Moviles/app/src/main/java/com/example/dsy1105_006d_lc7/ui/navigation/AppNavigation.kt#L27-L42) (Grafo completo del sistema del taller):
Conecta el flujo completo de la aplicación:
- `Screen.Login.route` ➔ `LoginScreen`
- `Screen.ProductList.route` ➔ `ProductListScreen` (Inventario)
- `Screen.ProductDetail.route` ➔ `ProductDetailScreen` (Detalle con argumento `productId`)
- `Screen.AddEditProduct.route` ➔ `AddEditProductScreen` (Agregar o editar producto)
- `Screen.RegisterMovement.route` ➔ `RegisterMovementScreen` (Entradas / Salidas de repuestos)
- `Screen.Replenishment.route` ➔ `ReplenishmentScreen` (Alertas de stock bajo y pedido a proveedor)
- `Screen.Location.route` ➔ `LocationScreen` (Estantes y pasillos de bodega)

---

## 🎯 Resumen "Machete" para memorizar en 1 minuto:

| Concepto | ¿Qué es en una sola frase? | ¿Dónde está en el código? |
| :--- | :--- | :--- |
| **Estado** | El dato reactivo que cambia y redibuja la pantalla. | `ProductListViewModel.kt` (`_uiState`), `AppNavigation.kt` (`remember { mutableStateOf }`) |
| **Cambio de Color** | Modificar colores semánticos o parámetros `colors` en componentes. | `Color.kt`, `Theme.kt`, o `HomeScreen.kt` |
| **Compose** | El framework declarativo en Kotlin para hacer interfaces sin XML. | `@Composable` en `MainActivity.kt` y todas las pantallas |
| **@Preview** | Anotación para previsualizar el diseño en Android Studio sin ejecutar la app. | `HomeScreen.kt:373`, `ProductoFormScreen.kt:31` |
| **Scaffold** | El andamio estructural para TopAppBar, BottomBar y FloatingActionButton con padding automático. | `AppNavigation.kt:45`, `ProductListScreen.kt:38` |
| **NavController** | El objeto que ejecuta `navigate()` y `popBackStack()`, controlando la pila de vistas. | `AppNavigation.kt:29`, `AppNav.kt:15` |
| **onCreate** | El método del ciclo de vida de la Activity donde arranca la app y se llama `setContent`. | `MainActivity.kt:13` |
| **AppNav** | La función Composable que define el mapa/grafo (`NavHost`) y sus rutas (`composable`). | `AppNav.kt:14` y `AppNavigation.kt:28` |
