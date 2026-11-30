# VoluntariST

Aplicación Android desarrollada en Java para estudiantes de la Universidad Santo Tomás, permitiendo explorar actividades de voluntariado, inscribirse, registrar horas acumuladas, gestionar perfiles con sincronización en la nube (Firebase) y SQLite local, además de integración con sensores de hardware y geolocalización.

Proyecto académico de la asignatura **Programación Android**.

**Autor:** Matias Andres Moreno Caamaño

## Características Principales

- **Autenticación Dual (Firebase Auth & SQLite):** Registro y inicio de sesión seguro en la nube con respaldo en base de datos local SQLite y hash PBKDF2.
- **Backend Cloud (Realtime Database & Storage):** Sincronización reactiva en tiempo real (`ValueEventListener`) de inscripciones y perfil, con almacenamiento de fotos en Firebase Storage (y respaldo automático en Base64 en Realtime DB).
- **Persistencia de Sesión:** Verificación automática de sesión activa mediante `FirebaseAuth.getInstance().getCurrentUser()`.
- **Gestión de Actividades y Cupos:** Listado en tarjetas (RecyclerView y CardView) con control transaccional de cupos en tiempo real.
- **Mapa Interactivo (Google Maps & GPS):** Visualización de las actividades geolocalizadas y posición actual del usuario mediante Fused Location Provider.
- **Sensores de Hardware:** Uso del acelerómetro para refrescar la lista de actividades mediante sacudidas (*shake*).
- **Sistema de Recordatorios:** Alarmas automáticas (`AlarmManager`) programadas 24 horas antes de cada actividad.
- **Diseño Institucional:** Interfaz responsive basada en Material 3 con la paleta de colores oficial Verde Santo Tomás (`#0B4A2D`).

## Tecnologías y Stack

- **Lenguaje:** Java 11.
- **UI:** XML Layouts, ConstraintLayout, Material Components (Material 3).
- **SDKs:** Min SDK 29, Target/Compile SDK 37.
- **Base de Datos Local:** SQLite con clase contrato (`BaseColumns`) y `SQLiteOpenHelper`.
- **Cloud Backend:** Google Firebase (BoM, Auth, Realtime Database, Storage).
- **Ubicación y Mapas:** Google Maps SDK y Fused Location Provider.
- **Asincronía y Concurrencia:** `ExecutorService`, `Handler` y hilos secundarios.

## Estructura del Proyecto

```
com.example.proyecto
├─ adapter      ActividadAdapter, InscripcionAdapter
├─ data         VoluntariadoContract, VoluntariadoDbHelper, InscripcionesNube
├─ model        Actividad, Inscripcion, InscripcionNube
├─ util         EjecutorBd, SeguridadUtil, RecordatorioHelper, RecordatorioReceiver
└─ ui
   ├─ auth         MainActivity, LoginAlumnoActivity, RegistroAlumnoActivity
   ├─ menu         MenuPrincipalActivity, PerfilActivity, AcercaActivity
   └─ actividades  ListaActividadesActivity, DetalleActividadActivity,
                   MisInscripcionesActivity, HistorialHorasActivity, MapaActivity
```

## Documentación (Carpeta `docs`)

Los diagramas visuales detallados del proyecto se encuentran en la carpeta `docs/`

- `Diagrama_erdActualizado.png`: Modelo Entidad-Relación y Arquitectura Cloud de SQLite y Firebase.
- `Diagrama_Flujo_VoluntariST.png`: Diagrama visual de flujo de pantallas e Intents.
- `Diagrama_Ciclo_Vida_VoluntariST.png`: Diagrama visual del ciclo de vida de las activities.

## Seguridad y Buenas Prácticas

- Consultas SQL parametrizadas (`selectionArgs` y `ContentValues`) para prevenir inyección SQL.
- Contraseñas cifradas con hash PBKDF2WithHmacSHA256 y sal aleatoria.
- `FLAG_SECURE` activado para proteger vistas sensibles de captura de pantalla.
- Componentes privados con `android:exported="false"`.
- FileProvider seguro (`content://`) para la cámara y fotos de perfil.
- Operaciones de base de datos y red ejecutándose estrictamente en hilos secundarios.

## Cómo Ejecutar el Proyecto

1. Clonar el repositorio y abrir el proyecto en Android Studio.
2. Esperar a que Gradle sincronice las dependencias del proyecto.
3. Para habilitar el mapa de Google Maps, añadir en `local.properties` (archivo local protegido por Git):
   `MAPS_API_KEY=tu_clave_de_google_maps`
4. Ejecutar la aplicación en un dispositivo físico o emulador con soporte para Google Play Services.
5. Registrar una cuenta nueva (or iniciar sesión).
