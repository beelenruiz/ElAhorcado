# <div align="center"> ✧ El Ahorcado ✧ </div>
### <div align="center"> - Belén Ruiz Morales - </div>


## 📝 Descripción del Proyecto
Aplicación Android del clásico juego El Ahorcado, desarrollada en Kotlin con Jetpack Compose. El jugador escribe su nombre, elige una categoría y una dificultad, y debe adivinar palabras letra a letra antes de quedarse sin intentos. Al terminar la partida ve su puntuación, un resumen de las palabras jugadas y puede compartir el resultado con otras aplicaciones.


## 📱 Pantallas
La aplicación usa una única `MainActivity` con un `Scaffold`, una barra superior y una barra de navegación inferior con dos secciones: **Jugar** y **Ajustes**.
 
| Pantalla | Función |
|---|---|
| **Inicio** | Nombre del jugador, categoría y dificultad |
| **Juego** | Palabra oculta, dibujo del ahorcado, intentos restantes, letras usadas, pista y puntuación |
| **Resultado** | Puntuación final, resumen de palabras, compartir resultado y jugar otra vez |
| **Ajustes** | Tema claro/oscuro, palabras por partida, uso de pistas y mostrar la categoría durante la partida |


## 🛠️ Lenguajes y Tecnologías
* **Kotlin**: Lenguaje principal.
* **Jetpack Compose**: Interfaz declarativa, sin layouts XML.
* **Material 3**: Componentes y tema de la aplicación (paleta en granate, claro y oscuro).
* **Navigation Compose**: Navegación entre pantallas con argumentos de ruta.
* **ViewModel + StateFlow**: Estado de la partida y de los ajustes, que no se pierde al rotar la pantalla.
* **Intent implícito (`ACTION_SEND`)**: Para compartir la puntuación.
* **Recursos**: Textos en `strings.xml` en **español e inglés**, imágenes del ahorcado en `res/drawable`.

## 🧱 Arquitectura
```
com.dam.ahorcado
├── data/model        → Category, Difficulty
├── data/words        → palabras de cada categoría (Set<String>)
├── data              → GameConstants.kt, GameUiState
├── ui/navigation     → rutas y AppNavHost
├── ui/screens        → HomeScreen, GameScreen, ResultScreen, SettingsScreen
├── ui/theme          → Color, Type, Shape, Theme
└── viewmodel         → GameViewModel, SettingsViewModel
```


## 📖 Instalación y Configuración
```
# Clonar el repositorio
git clone https://github.com/beelenruiz/ElAhorcado.git
 
# Abrir el proyecto con Android Studio
File → Open → carpeta ElAhorcado
 
# Esperar a que termine la sincronización de Gradle
 
# Ejecutar
Elegir un emulador o un móvil con depuración USB y pulsar Run ▶
```


## 📸 Imágenes
<img width="355" height="768" alt="image" src="https://github.com/user-attachments/assets/e1fb78ca-2e09-4c1c-a93c-bd5a20b87bd6" />
<img width="357" height="767" alt="image" src="https://github.com/user-attachments/assets/8af9d565-eb64-489c-802e-dc85078c72f0" />


© 2026 beelenruiz

## 👥 Autora
Belén Ruiz Morales, Estudiante de 2º DAM.

✉ Contacto
belenrumo2005@gmail.com
[LinkedIn](https://www.linkedin.com/in/bel%C3%A9n-ruiz-morales/) 
