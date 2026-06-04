# Dragon Ball Z — Proyecto XML (Views Tradicionales)

Aplicación Android que consulta la Dragon Ball API con autenticación Firebase, construida con el sistema de vistas clásico de Android (XML + Activities).

---

## Requisitos previos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Android SDK mínimo: API 24 (Android 7.0)
- Cuenta en Firebase

---
<img width="441" height="972" alt="image" src="https://github.com/user-attachments/assets/bd9d56be-1b53-4e6e-a09a-98d34dc8701b" />
<img width="441" height="972" alt="image" src="https://github.com/user-attachments/assets/9dffe7a6-d0d4-4d4e-92cd-71e50172cc8d" />
<img width="441" height="972" alt="image" src="https://github.com/user-attachments/assets/b601e225-ac29-4081-ad93-78e07ebfaedd" />
<img width="441" height="972" alt="image" src="https://github.com/user-attachments/assets/08e7bcd3-a07b-401b-a40e-502b6a56b0af" />





## Configuración Firebase

### Paso 1 — Crear proyecto en Firebase
1. Ve a https://console.firebase.google.com
2. Clic en "Agregar proyecto" → nombra el proyecto
3. Acepta y crea el proyecto

### Paso 2 — Registrar la app
1. En Firebase Console, clic en el ícono Android
2. Package name: `com.example.dragonballxml`
3. Descarga el archivo `google-services.json`
4. Colócalo en: `DragonBallXML/app/google-services.json`

### Paso 3 — Habilitar Authentication
1. Firebase Console → Authentication → Sign-in method
2. Habilitar: Email/Password

### Paso 4 — Crear Firestore
1. Firebase Console → Firestore Database
2. Crear base de datos en modo de prueba

---

## Ejecutar el proyecto

1. Abrir la carpeta `DragonBallXML` en Android Studio
2. Colocar `google-services.json` en `app/`
3. File → Sync Project with Gradle Files
4. Run → Run 'app'

---

## Estructura del proyecto

```
DragonBallXML/
├── app/
│   ├── google-services.json        ← descargar de Firebase
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/dragonballxml/
│       │   ├── activities/
│       │   │   ├── SplashActivity.kt       ← verifica sesión activa
│       │   │   ├── LoginActivity.kt        ← login con Firebase
│       │   │   ├── RegisterActivity.kt     ← registro de usuario
│       │   │   ├── SearchActivity.kt       ← búsqueda de personajes
│       │   │   └── DetailActivity.kt       ← detalle del personaje
│       │   ├── adapters/
│       │   │   └── CharacterAdapter.kt     ← RecyclerView adapter
│       │   ├── models/
│       │   │   └── Models.kt               ← Character, Planet, UserProfile
│       │   ├── network/
│       │   │   ├── DragonBallApiService.kt ← endpoints Retrofit
│       │   │   └── RetrofitClient.kt       ← configuración Retrofit
│       │   ├── repository/
│       │   │   └── DragonBallRepository.kt ← lógica de datos
│       │   └── viewmodel/
│       │       ├── SearchViewModel.kt      ← LiveData de búsqueda
│       │       └── DetailViewModel.kt      ← LiveData de detalle
│       └── res/
│           ├── layout/
│           │   ├── activity_login.xml
│           │   ├── activity_register.xml
│           │   ├── activity_search.xml
│           │   ├── activity_detail.xml
│           │   └── item_character.xml      ← item del RecyclerView
│           ├── drawable/
│           │   ├── ic_dragon_ball.xml
│           │   └── ic_arrow_right.xml
│           ├── menu/
│           │   └── menu_search.xml         ← menú con cerrar sesión
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               └── themes.xml
├── build.gradle
├── settings.gradle
└── gradle/wrapper/gradle-wrapper.properties
```

---

## Arquitectura (MVVM)

```
LoginActivity / RegisterActivity / SearchActivity / DetailActivity
        ↕ ViewBinding + observe(LiveData)
SearchViewModel / DetailViewModel
        ↕ coroutines
DragonBallRepository
        ↕                    ↕
RetrofitClient          FirebaseAuth
(Dragon Ball API)       (Firestore)
```

---

## Pantallas

| Pantalla | Archivo | Descripción |
|---|---|---|
| Splash | SplashActivity.kt | Verifica si hay sesión activa |
| Login | LoginActivity.kt + activity_login.xml | Email + Password con Firebase |
| Registro | RegisterActivity.kt + activity_register.xml | 6 campos guardados en Firestore |
| Búsqueda | SearchActivity.kt + activity_search.xml | Buscar personaje por nombre |
| Detalle | DetailActivity.kt + activity_detail.xml | Imagen + datos completos |

---

## API Dragon Ball

**Base URL:** `https://dragonball-api.com/api/`

| Endpoint | Tipo de respuesta |
|---|---|
| `GET /characters?name=Goku` | Array directo `[...]` |
| `GET /characters/{id}` | Objeto `Character` |

**Nota importante:** El filtro por nombre devuelve un array directo, no un objeto paginado.

---

## Datos del personaje mostrados

- Imagen
- Nombre
- Raza
- Género
- Ki / Ki Máximo
- Afiliación
- Planeta de origen
- Descripción
- Transformaciones (cantidad)

---

## Dependencias principales

| Librería | Versión |
|---|---|
| Firebase BOM | 32.7.0 |
| Retrofit 2 | 2.9.0 |
| Glide | 4.16.0 |
| Coroutines | 1.7.3 |
| ViewModel + LiveData | 2.7.0 |
| Activity KTX | 1.8.2 |

---

## Datos de usuario en Firestore

Colección: `/users/{uid}`

```json
{
  "uid": "string",
  "nombre": "string",
  "apellidoPaterno": "string",
  "apellidoMaterno": "string",
  "username": "string",
  "email": "string"
}
```
