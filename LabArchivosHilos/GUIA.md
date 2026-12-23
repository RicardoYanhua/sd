# LabArchivosHilos · Archivos e hilos en Java

Casos prácticos de la clase **"Archivos e hilos en Java"** (bytes, caracteres, BufferedReader, Thread y Runnable),
ordenados de lo más básico a lo más completo. Proyecto NetBeans (Ant, Java 8+), igual que `LabDistribuidos_all`.

## Cómo ejecutar

- **Todo desde un menú:** `Run Project` (F6) abre `Inicio.MenuPrincipal`. Cada pestaña es un nivel; los casos de
  consola muestran su salida dentro de la ventana (y en la consola de NetBeans), los de Swing abren su ventana.
- **Un caso solo:** clic derecho sobre el archivo → `Run File` (Shift+F6).
- Los `.txt` que crean los casos quedan en la **carpeta del proyecto** (al lado de `src`).
- El proyecto se ejecuta con `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8` (Propiedades → Run → VM Options),
  así la ñ y las tildes se guardan y se ven bien en cualquier versión de Java.
- Usa FlatLaf (`lib/flatlaf-3.5.4.jar`, el mismo de LabDistribuidos) para que las ventanas se vean modernas.

## Ejercicios de la diapositiva 18 — paquete `Ejercicios`

| Archivo | Qué resuelve |
|---|---|
| `Ejercicio1_GuardarNombres` | 5 nombres en `alumnos.txt` con **FileWriter**, uno por línea (incluye Begoña, José, Martín). |
| `Ejercicio2_LeerNombres` | Lee `alumnos.txt` con **FileInputStream + InputStreamReader("utf-8") + BufferedReader**. Si no existe, ejecuta antes el Ejercicio 1. |
| `Ejercicio3_DosHilos` | Dos tareas **Runnable**: una cuenta 1..5 y otra muestra A..E; salen intercaladas. |

## Nivel 1 · Básico — una clase por diapositiva (`Nivel1_Basico`)

| Caso | Diapositiva | Qué practicas | Fíjate en… |
|---|---|---|---|
| 01 EscribirBytes | 3 | `FileOutputStream`, `getBytes("utf-8")`, modo agregar | La ñ ocupa 2 bytes: 195 177 |
| 02 LeerBytes | 4 | `FileInputStream.read()` hasta `-1` | Sale `72 111 108 97`; error si el archivo no existe |
| 03 ProblemaEnie | 5 | Byte por byte vs `InputStreamReader` | `AÃ±o` vs `Año`: 29 letras pero 34 bytes |
| 04 EscribirTexto | 10 | `FileWriter` reemplazar vs `(ruta, true)` | Qué pasa con el contenido en cada modo |
| 05 LeerTexto | 11 | `FileReader` + `(char)` | Aquí la ñ es UN número (241), no dos |
| 06 LeerLineas | 7, 8, 9 | Las 3 clases juntas, `readLine()` y búsqueda | `readLine` devuelve `null` al final |
| 07 ExtendsThread | 15 | `extends Thread`, `getName()`, `start()` | El orden cambia en cada ejecución |
| 08 ImplementsRunnable | 16 | `new Thread(tarea, nombre)`, `currentThread()` | `main` también es un hilo |

## Nivel 2 · Intermedio — combinar y comparar (`Nivel2_Intermedio`)

| Caso | Qué practicas | Fíjate en… |
|---|---|---|
| 09 CopiarArchivo | Copiar imagen/PDF con bytes, byte a byte vs por bloques `read(byte[])` | La diferencia de tiempo (diap. 6: "leer de uno en uno es lento") y que la copia sea idéntica |
| 10 RegistroNotas | Escribir → leer → `split(":")` → reporte con FileWriter | Promedio, mayor, menor y aprobados (≥ 11) en `reporte_notas.txt` |
| 11 AnalizarTexto | Contar líneas, palabras, vocales, ñ/tildes, palabra más repetida | Caracteres < bytes del archivo: por la ñ y las tildes |
| 12 RunVsStart | `run()` directo vs `start()` | Con `run()` todo lo hace `main` y tarda el doble; `start()` dos veces da error |
| 13 TareaCompartida | Ventajas de Runnable (diap. 17) | La clase hereda de `Persona` y una sola tarea la usan 3 hilos |
| 14 HilosYArchivos | Dos hilos escriben `pares.txt` e `impares.txt` a la vez | Por qué hace falta `join()` antes de leer los archivos |

## Nivel 3 · Swing — formularios con botones (`Nivel3_Swing`)

| Caso | Qué hace | Temas que mezcla |
|---|---|---|
| 15 FormularioAlumnos | Formulario: guardar alumno y nota, mostrar en tabla, analizar, vaciar archivo | FileWriter (agregar / reemplazar), BufferedReader UTF-8 |
| 16 EditorTexto | Mini editor: abrir, guardar, contador de bytes en vivo, **Ver bytes**, **Comparar lectura** | Las 4 clases de archivos + el problema de la ñ visto en pantalla |
| 17 AnalizadorArchivos | Elige cualquier archivo: análisis como texto o de bytes (¿texto o binario?, firma PNG/JPG/PDF), reporte | El análisis corre en un **hilo Runnable** con barra de progreso; `SwingUtilities.invokeLater` |
| 18 CopiadorConProgreso | Copia un archivo en un hilo, con barra y botón **Cancelar** | FileInputStream/FileOutputStream + hilo + variable `volatile` |
| 19 CarreraHilos | Ejercicio 3 visual: 3 corredores (1..5, A..E, vocales), árbitro con `join()`, historial | Runnable, `Thread.sleep`, FileWriter (historial) y BufferedReader |

> **Regla de Swing** (casos 17–19): solo el hilo de Swing modifica la ventana. Un hilo de trabajo pide los
> cambios con `SwingUtilities.invokeLater(...)`. Esto es lo único "nuevo" que no está en las diapositivas,
> junto con `join()` (esperar a que un hilo termine) y `volatile` (variable que leen varios hilos).

## Orden sugerido de estudio

1. Ejercicios 1 → 2 → 3 (lo que piden en clase).
2. Casos 01 → 06 (archivos) y 07 → 08 (hilos).
3. Casos 03 y 16 juntos para entender bien **por qué** la ñ se rompe.
4. Casos 09 → 14.
5. Casos 15 → 19, leyendo cómo cada botón llama a un método.

## Tabla resumen (diapositiva 13)

| Necesito… | Uso | Caso |
|---|---|---|
| Leer una imagen u otro archivo | FileInputStream | 02, 09, 17, 18 |
| Guardar bytes | FileOutputStream | 01, 09, 18 |
| Leer texto con tildes, por líneas | FileInputStream + InputStreamReader + BufferedReader | 06, Ej. 2, 10, 15 |
| Leer un texto sencillo | FileReader | 05, 04 |
| Guardar texto | FileWriter | 04, Ej. 1, 10, 15, 19 |

## Retos para practicar (sin solución)

1. **Ej. 1:** pide los 5 nombres con `JOptionPane.showInputDialog` en lugar de escribirlos en el código.
2. **Caso 02:** cuenta cuántos bytes del archivo son mayores o iguales a 128.
3. **Caso 06:** muestra solo las líneas cuya nota sea mayor a 15.
4. **Caso 08:** crea 5 hilos con la misma clase `MiTarea` usando un `for`.
5. **Caso 10:** ordena el reporte de mayor a menor nota.
6. **Caso 14:** agrega un tercer hilo que escriba los múltiplos de 3 en `tres.txt`.
7. **Caso 15:** agrega un botón "Buscar" que muestre la nota de un alumno por su nombre.
8. **Caso 19:** agrega un cuarto corredor que muestre las letras de la F a la J.
