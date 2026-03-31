# Captura de Firmas para Documentos y Actas

Aplicación Android diseñada para agilizar la recolección de firmas en reuniones, clases o entregas de equipos. Permite seleccionar una sesión específica, elegir al firmante de una lista predefinida y guardar su firma como un archivo `.png` limpio y con el nombre exacto, listo para ser procesado.

## Estado del Proyecto

Este proyecto se divide en dos componentes principales:

- ✅ **Fase 1: Aplicación Android (Completado)**
  La aplicación móvil es completamente funcional. Escanea un directorio en busca de sesiones, lee los archivos de texto con los nombres, proporciona un lienzo de dibujo y exporta las firmas en formato `.png`. Además, incluye un indicador visual (✅) en tiempo real para los usuarios que ya han firmado.
  
- 🚧 **Fase 2: Generación Automática de Actas (En desarrollo)**
  El componente de escritorio. Un script automatizado que tomará la lista de nombres y las imágenes `.png` generadas por la app para componer y compilar un acta final en PDF haciendo uso de `pdflatex`.

## Arquitectura y Flujo de Uso

La aplicación está diseñada para trabajar en conjunto con la terminal (ej. Termux) mediante un sistema de carpetas.

### 1. Preparar la Sesión (Desde la terminal del celular)
La aplicación lee los datos directamente del almacenamiento del dispositivo. Crea una carpeta para tu evento dentro de `Documentos/Firmas_Documentos/` y añade un archivo llamado `firmantes.txt` con un nombre por línea.

```bash
# Ejemplo de creación de una sesión
mkdir -p ~/storage/shared/Documents/Firmas_Documentos/Reunion_Marzo
echo -e "Nombre Uno\nNombre Dos" > ~/storage/shared/Documents/Firmas_Documentos/Reunion_Marzo/firmantes.txt

2. Captura en la App

    Otorga el permiso de manejo de archivos al abrir la app por primera vez.

    En el primer menú, selecciona la carpeta de tu sesión (ej. Reunion_Marzo).

    En el segundo menú, selecciona al firmante.

    Captura la firma. El archivo se guardará automáticamente como Nombre_Uno.png en la carpeta de la sesión, sobreescribiendo cualquier intento anterior si hubo un error.

Compilación local

El proyecto se compila mediante Gradle Wrapper:
Bash

./gradlew clean assembleDebug

El APK resultante se ubicará en app/build/outputs/apk/debug/app-debug.apk.
