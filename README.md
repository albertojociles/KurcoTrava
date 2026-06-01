# KurcoTrava 🐾🏃‍♂️

**KurcoTrava** es una aplicación nativa para Android diseñada para registrar, monitorizar y guardar el historial de actividades físicas y rutas deportivas. Inspirada en las grandes aplicaciones de tracking del mercado, pero con el toque personal y la energía de mi perro, Kurko.

Esta aplicación ha sido desarrollada como parte de mi portfolio profesional en el Grado Superior en Desarrollo de Aplicaciones Multiplataforma (DAM).

## 🚀 Características Principales

*   **Seguimiento de Rutas:** Visualización de mapas interactivos para seguir los recorridos deportivos.
*   **Registro de Entrenamientos:** Guardado del historial de carreras y actividades físicas.
*   **Interfaz Moderna:** Diseño de usuario fluido, reactivo y adaptado a los estándares actuales de Android.

## 🛠️ Tecnologías y Herramientas

El proyecto está construido bajo una arquitectura robusta utilizando el ecosistema moderno de Android:

*   **Lenguaje:** Kotlin
*   **Interfaz de Usuario:** Jetpack Compose
*   **Mapas y Geolocalización:** Mapbox API
*   **Persistencia de Datos:** Room (Base de datos local para funcionamiento *offline-first*)
*   **Entorno:** Android Studio

## ⚙️ Instalación y Uso Local

Si deseas clonar y probar este proyecto en tu propia máquina, sigue estos pasos:

1. **Clona este repositorio:**

        git clone https://github.com/albertojociles/KurcoTrava.git

2. **Abre el proyecto** en Android Studio.

3. **Configuración de la API de Mapbox (¡Importante!):**
   Por motivos de seguridad, los tokens de acceso a Mapbox no están en el código fuente público.
   * Consigue tus propias claves desde tu cuenta de Mapbox.
   * Crea el archivo `local.properties` en la raíz del proyecto y añade:

        MAPBOX_DOWNLOADS_TOKEN=tu_token_secreto_aqui

   * Añade tu token público en `app/src/main/res/values/strings.xml` sustituyendo el texto de relleno.

4. **Sincroniza** los archivos de Gradle y ejecuta la aplicación.

## 👨‍💻 Autor

**Alberto Jociles Ortega**
*   Estudiante de Técnico Superior en Desarrollo de Aplicaciones Multiplataforma (DAM) en el IES Castelar.
*   [Perfil de GitHub](https://github.com/albertojociles)
