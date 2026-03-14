# 🎓 EstudiaFacil - Plataforma Educativa Pro

**EstudiaFacil** es una aplicación de vanguardia diseñada para estudiantes que buscan potenciar su aprendizaje y prepararse de manera efectiva para los retos académicos más exigentes, incluyendo los exámenes de admisión a las universidades más prestigiosas (UNI, UNMSM). 

La aplicación combina una interfaz moderna basada en **Material Design 3** con un sistema robusto de gestión de contenidos, permitiendo a los usuarios navegar por diversos cursos, realizar prácticas interactivas y ponerse a prueba con simulacros de alto nivel.

---

## 🚀 Características Principales

### 1. Gestión de Usuario y Autenticación
*   **Firebase Auth:** Integración segura para el registro e inicio de sesión.
*   **Perfil Personalizable:** Los usuarios pueden editar sus datos personales (nombre, fecha de nacimiento, sexo) y actualizar su foto de perfil utilizando el selector de medios moderno de Android.
*   **Sistema de Sabiduría (Puntos):** Cada práctica completada otorga puntos que reflejan el progreso y nivel del estudiante.

### 2. Catálogo de Cursos Inteligente
*   **Categorización:** Filtra cursos por Matemática, Letras, Ciencias o busca en el catálogo general.
*   **Detalle Premium:** Cada curso cuenta con una ventana dedicada que muestra:
    *   **Nombre en Grande:** Título impactante con diseño visual moderno.
    *   **Horarios:** Información clara sobre la disponibilidad de clases.
    *   **Costo:** Transparencia en el valor de los cursos.
    *   **Guía de Aprendizaje:** Resumen de lo que el estudiante aprenderá y descripción detallada del curso.

### 3. Sistema de Evaluación Dinámico
*   **Prácticas por Curso:** Exámenes rápidos de **10 preguntas** aleatorias seleccionadas de una base de datos específica para cada materia.
*   **Simulacros de Admisión (Mock Exams):** Secciones especializadas con **20 preguntas** de alto nivel para:
    *   **Examen Admisión UNMSM:** Enfoque en letras, humanidades y cultura general.
    *   **Simulacro UNI:** Enfoque en matemáticas avanzadas, física y química.
    *   **Prueba de Aptitud:** Enfoque en razonamiento lógico y psicotécnico.
*   **Feedback Inmediato:** Al finalizar, el sistema muestra el puntaje obtenido de manera clara.

---

## 🛠️ Stack Tecnológico

La aplicación ha sido construida utilizando las mejores prácticas de desarrollo moderno en Android:

*   **Lenguaje:** [Kotlin](https://kotlinlang.org/) (100%).
*   **Interfaz de Usuario:** [Jetpack Compose](https://developer.android.com/jetpack/compose) con **Material 3**.
*   **Base de Datos Local:** [Room Database](https://developer.android.com/training/data-storage/room) para la persistencia de cursos y preguntas.
*   **Backend:** [Firebase Authentication](https://firebase.google.com/products/auth) para la gestión de usuarios.
*   **Arquitectura:** MVVM (Model-View-ViewModel) para una separación de responsabilidades clara.
*   **Navegación:** Navigation Compose con rutas dinámicas.
*   **Carga de Imágenes:** [Coil](https://coil-kt.github.io/coil/) para el manejo eficiente de imágenes y fotos de perfil.
*   **Inyección de Dependencias/Fábricas:** Uso de `ViewModelProvider.Factory` para la gestión de ViewModels con Room DAO.

---

## 📁 Estructura del Proyecto

```text
app/src/main/java/com/tuplataforma/estudiafacil/
├── database/           # Configuración de Room (AppDatabase, DAOs)
├── model/              # Clases de datos (User, Course, Question)
├── ui/                 # Componentes de UI
│   ├── theme/          # Configuración de Colores y Tipografía (Material 3)
│   ├── screens/        # Pantallas (Login, Home, Quiz, Profile, etc.)
├── MainActivity.kt     # Punto de entrada y lógica de navegación
└── MainViewModel.kt    # Lógica de negocio principal y carga de datos
```

---

## 📦 Instalación y Configuración

1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/tu-usuario/AprendeFacil.git
    ```
2.  **Configurar Firebase:**
    *   Crea un proyecto en [Firebase Console](https://console.firebase.google.com/).
    *   Añade una aplicación Android con el nombre de paquete `com.tuplataforma.estudiafacil`.
    *   Descarga el archivo `google-services.json` y colócalo en la carpeta `app/`.
    *   Habilita "Email/Password" en los métodos de inicio de sesión de Firebase Auth.
3.  **Sincronizar Gradle:** Abre el proyecto en Android Studio y sincroniza los archivos de Gradle.
4.  **Ejecutar:** Conecta un dispositivo o emulador y presiona "Run".

---

## 🎨 Diseño Visual

*   **Logo:** Diseñado a medida con un gradiente vibrante que combina el aprendizaje clásico (libro y birrete) con la modernidad digital.
*   **Componentes:** Uso extensivo de `ElevatedCard`, `ListItem` y `LinearProgressIndicator` para una experiencia fluida.

---

## 📝 Notas de Versión

*   **v1.5:** Implementación de simulacros especializados y limpieza total de la base de datos de preguntas.
*   **v1.4:** Rediseño de la pantalla de detalles del curso con campos de costo y horario.
*   **v1.0:** Lanzamiento inicial con autenticación y cursos básicos.

---

## 📧 Contacto y Soporte

Si tienes dudas o sugerencias, puedes contactar al equipo de desarrollo a través de la sección de soporte en la web oficial o mediante el repositorio de GitHub.

**¡Estudia con nosotros y alcanza tus metas académicas!**
