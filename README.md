# AppGastos - Aplicación Android

Aplicación nativa para Android de control y gestión de gastos, desarrollada con **Kotlin** y **Jetpack Compose (Material 3)**.

## Características Implementadas

1. **Estructura Moderna y Lista para Android Studio**:
   - Gradle Wrapper 9.6.0 y Android Gradle Plugin (AGP) 9.5.1.
   - Jetpack Compose con Material Design 3.
   - Configuración lista para abrir directamente en Android Studio.

2. **Botón de Importación y Comprobación de `.csv`**:
   - Botón **"Importar CSV"** en la barra superior y acceso directo en la pantalla principal.
   - Abre el selector de archivos del sistema (`OpenDocument` / Storage Access Framework).
   - **Solo comprobación de formato**: analiza la estructura del fichero **sin guardar datos en la base de datos** (cumpliendo con el requerimiento de verificación previa).
   - **Verificaciones realizadas**:
     - Detección automática del delimitador (coma `,`, punto y coma `;` o tabulador `\t`).
     - Detección e identificación de columnas (Concepto, Monto/Importe, Fecha, Categoría).
     - Validación de consistencia de columnas por fila.
     - Comprobación de formato numérico de montos (admite tanto formato europeo `12,50` / `1.234,56` como internacional `12.50` / `1,234.56`).
     - Informe visual en diálogo: estado (válido/errores), resumen de filas leídas, advertencias y previsualización de datos.

3. **Gestión Local de Gastos**:
   - Tarjeta de resumen con gasto total calculado.
   - Historial de transacciones con categoría, fecha e importe.
   - Diálogo manual para añadir nuevos gastos y opción para eliminar.

## Cómo abrir en Android Studio

1. Abre **Android Studio**.
2. Selecciona **File > Open...** (o **Open** en la pantalla de bienvenida).
3. Selecciona la carpeta:
   `C:\Users\alber\AndroidStudioProjects\AppGastos`
4. Android Studio sincronizará Gradle y el proyecto estará listo para ejecutar en tu emulador o dispositivo físico.
