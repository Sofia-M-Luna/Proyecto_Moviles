# Guía para solucionar errores de pruebas en Android Studio

Si ves errores en rojo en Android Studio en:
- `UbicacionesViewModelTest.kt`
- `HistorialMovimientosViewModelTest.kt`
- `TarjetaProductoTest.kt`
- `BarraBusquedaInventarioTest.kt`

pero por consola las pruebas compilan y pasan, es porque **Android Studio aún no ha sincronizado los cambios hechos en `gradle/libs.versions.toml` y `app/build.gradle.kts`** (se agregó `kotlinx-coroutines-test` y se actualizó `espresso-core` a `3.7.0` y `androidx-junit` a `1.2.1`).

---

## Paso 1: Sincronizar Gradle en Android Studio
1. Haz clic en **File → Sync Project with Gradle Files** (o en el ícono del **elefante con una flecha** en la barra superior derecha).
2. Espera a que termine la barra de progreso inferior (*Gradle sync*).

---

## Paso 2: Verificar que la variante sea `debug`
Las pruebas de `src/test` y `src/androidTest` (junto con `ui-test-manifest`) solo están activas en la variante `debug`:
1. Abre la pestaña **Build Variants** (en el borde inferior izquierdo de Android Studio).
2. En el módulo `:app`, verifica que **Active Build Variant** esté en **`debug`**.

---

## Paso 3: Verificar el JDK de Gradle (Importante)
Este proyecto usa **Gradle 8.13**, que no es compatible con Java 25. Si Gradle falla al sincronizar en Android Studio:
1. Ve a **File → Settings → Build, Execution, Deployment → Build Tools → Gradle**.
2. En **Gradle JDK**, selecciona **Java 21** (por ejemplo `ms-21.0.12.1` en `C:\Users\Gamer\.jdks\ms-21.0.12.1`).
3. Haz clic en **Apply → OK** y vuelve a ejecutar **Sync Project with Gradle Files**.

---

## Paso 4: Limpiar caché si el editor sigue marcando rojo
Si después de sincronizar Gradle el editor sigue mostrando subrayados rojos:
1. Ejecuta **Build → Clean Project** y luego **Build → Rebuild Project**.
2. Si persiste, ve a **File → Invalidate Caches...**, marca **Clear file system cache and Local History** y presiona **Invalidate and Restart**.

---

## Paso 5: Ejecutar las pruebas desde terminal (opcional)
Si quieres volver a ejecutar todas las pruebas desde la terminal de Android Studio o PowerShell (dentro de la carpeta `Proyecto_Moviles`):

### Pruebas unitarias de ViewModel (`src/test`)
```powershell
.\gradlew.bat "-Dorg.gradle.java.home=C:\Users\Gamer\.jdks\ms-21.0.12.1" :app:testDebugUnitTest --rerun-tasks
```

### Pruebas de Vista / Compose UI (`src/androidTest`, requiere emulador abierto)
```powershell
.\gradlew.bat "-Dorg.gradle.java.home=C:\Users\Gamer\.jdks\ms-21.0.12.1" :app:connectedDebugAndroidTest
```
