# LabPresta - Sistema de Préstamo de Equipos de Laboratorio

Aplicación de escritorio desarrollada en Java (Swing) con persistencia en archivos CSV para la gestión de inventario, usuarios y préstamos de equipos de laboratorio para la Lcda. Torres.

## Información del Equipo

* **Equipo:** Grupo 5
* **Escenario:** Escenario C — LabPresta (Préstamo de equipos del laboratorio)
* **Tablero de Trello:** [Ver tablero del Grupo 5](https://trello.com/invite/b/6b170c2270de437e4e57c24c/ATTI1b1f08dbfd6925ac9be40b12277e65eb98BA0A35/casos-de-prueba)

## Integrantes y Roles (Scrum)

| Integrante | Rol |
| :--- | :--- |
| **Ariel** | Scrum Master |
| **Carlos Cóndor** | Desarrollador |
| **Ángel Jaramillo** | Product Owner |

## Requisitos previos

Antes de ejecutar la aplicación, asegúrate de tener instalado lo siguiente:

* **Java Development Kit (JDK):** Versión 17 o superior, configurado en las variables de entorno del sistema (`JAVA_HOME` y `PATH`).
* **Apache NetBeans IDE** (recomendado si deseas abrir, modificar o ejecutar el proyecto sin `.jar`).
* **Apache Maven** (incluido por defecto dentro de Apache NetBeans; necesario si deseas compilar o ejecutar desde la terminal).
* **Git** (opcional, para clonar el repositorio desde la consola).

---

## Cómo Ejecutar la Aplicación

### Paso 1: Descargar o clonar el repositorio

1. Abre una terminal (**CMD**, **PowerShell** o **Git Bash**) en la carpeta donde quieras guardar el proyecto.
2. Ejecuta el siguiente comando para clonar el repositorio:
   ```bash
   git clone [https://github.com/Chichoplayer/ProyectoLapPresta.git](https://github.com/Chichoplayer/ProyectoLapPresta.git)
   ```
3. *(Alternativa sin Git)*: Entra a `https://github.com/Chichoplayer/ProyectoLapPresta`, haz clic en el botón verde **Code → Download ZIP** y descomprime la carpeta en tu computadora.

---

### Opción 1: Ejecutar CON el archivo `.jar`

Usa esta opción si solo deseas abrir y probar el sistema directamente sin abrir NetBeans ni compilar el código.

1. **Ubica el archivo `.jar`:** Entra a la carpeta `ProyectoLapPresta` y abre la subcarpeta **`dist`** (allí se encuentra el archivo ejecutable con extensión `.jar`).
2. **Abre una terminal en esa carpeta:**
   * *En Windows:* Haz clic en la barra de direcciones del Explorador de archivos dentro de la carpeta `dist`, escribe `cmd` y presiona **Enter**.
   * *O manualmente:* Abre CMD/PowerShell y navega con:
     ```bash
     cd ruta/a/ProyectoLapPresta/dist
     ```
3. **Verifica que Java esté instalado:** Escribe `java -version` y presiona **Enter**. Debe mostrarse la versión de Java (17 o superior).
4. **Ejecuta la aplicación:** Escribe el siguiente comando (reemplaza `nombre-del-archivo.jar` por el nombre exacto del archivo `.jar` que veas en la carpeta `dist`):
   ```bash
   java -jar nombre-del-archivo.jar
   ```
   *(Por ejemplo: `java -jar ProyectoLapPresta.jar` o `java -jar LapPresta-1.0-SNAPSHOT.jar`).*
5. **Verificación:** Se abrirá inmediatamente la ventana principal de **LabPresta** lista para usar.
   * *Alternativa rápida:* Si tienes Java asociado a archivos `.jar`, también puedes abrirla haciendo **doble clic** directamente sobre el archivo `.jar`.

---

### Opción 2: Ejecutar SIN el archivo `.jar` (desde el código fuente)

Usa esta opción si deseas compilar y ejecutar el proyecto directamente desde el código fuente.

#### Método A: Desde Apache NetBeans IDE (Recomendado)

1. **Abre Apache NetBeans IDE.**
2. En el menú superior, haz clic en **File → Open Project...**
3. Navega hasta la carpeta `ProyectoLapPresta` que descargaste o clonaste (debe aparecer con el ícono de proyecto Maven).
4. Selecciónala y haz clic en **Open Project**.
5. **Espera la sincronización:** NetBeans leerá el archivo `pom.xml` y descargará automáticamente las dependencias necesarias (esto solo ocurre la primera vez).
6. **Compila el proyecto:** En el panel izquierdo (**Projects**), haz clic derecho sobre **ProyectoLapPresta** y selecciona **Clean and Build**. Espera a que en la consola inferior (*Output*) aparezca `BUILD SUCCESS`.
7. **Ejecuta la aplicación:** Haz clic derecho nuevamente sobre **ProyectoLapPresta** y selecciona **Run** (o presiona la tecla **`F6`**).
8. **Verificación:** Se iniciará la interfaz gráfica de **LabPresta**.

#### Método B: Desde la terminal usando Maven

1. Abre una terminal (**CMD**, **PowerShell** o **Bash**) dentro de la carpeta raíz **`ProyectoLapPresta`** (donde se encuentra el archivo `pom.xml`).
2. Verifica que Maven esté disponible ejecutando:
   ```bash
   mvn -version
   ```
3. Compila y ejecuta la aplicación con el siguiente comando:
   ```bash
   mvn clean compile exec:java
   ```
4. **Verificación:** Maven compilará el proyecto, mostrará `BUILD SUCCESS` y abrirá la ventana principal de **LabPresta**.

---

## Ejecución de Pruebas Unitarias (JUnit 5)

Para comprobar que las pruebas unitarias (`HuC4Test` y `HuC5Test`) pasan correctamente:

* **Desde Apache NetBeans:**
  1. Haz clic derecho sobre el proyecto en el panel **Projects** y selecciona **Test** (o presiona **`Alt + F6`**).
  2. Para ver la barra verde y el detalle de cada caso de prueba, ve a **Window → IDE Tools → Test Results**.
* **Desde la terminal con Maven:**
  1. En la carpeta raíz del proyecto, ejecuta:
     ```bash
     mvn test
     ```
  2. Al finalizar, en la consola se mostrará el resumen de pruebas ejecutadas sin fallos ni errores (`Failures: 0, Errors: 0`) y el mensaje `BUILD SUCCESS`.
