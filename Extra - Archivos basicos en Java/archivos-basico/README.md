# archivos-basico · Casos básicos de archivos en Java

Seis casos cortos y comentados en español para practicar lo esencial: **crear, leer, editar (por línea y por carácter) y eliminar** archivos de texto.
Probado con JDK 21 (sirve JDK 17 o superior). Para casos más avanzados (binarios, serialización, envío por red) ver `archivos-lab`.

| Carpeta | Qué enseña | Programa |
|---|---|---|
| `caso1-crear` | Crear carpetas y archivos de 4 formas: `createNewFile`, `FileWriter`, `Files.createFile`, `Files.writeString`; archivos numerados; subcarpetas | `CrearArchivos` |
| `caso2-leer` | Leer línea por línea, carácter por carácter, todo de una vez y por palabras; contar vocales; buscar una palabra | `LeerArchivos` |
| `caso3-editar-lineas` | Agregar al final, **modificar, insertar y eliminar una línea**, quitar líneas vacías, reemplazar texto, numerar líneas, editar con archivo temporal | `EditarPorLinea` |
| `caso4-editar-caracteres` | **Reemplazar, insertar y eliminar un carácter** por posición o por línea y columna, reemplazar o quitar todos, copiar en mayúsculas, editar en el sitio con `RandomAccessFile` | `EditarPorCaracter` |
| `caso5-eliminar` | `File.delete` frente a `Files.delete`, `deleteIfExists`, borrar por extensión, **vaciar** o **recortar** un archivo, carpetas no vacías, borrado recursivo, `deleteOnExit` | `EliminarArchivos` |
| `caso6-menu` | **Programa interactivo** con menú que junta todo: crear, listar, ver, editar líneas y caracteres, buscar y reemplazar, renombrar y eliminar | `GestorArchivos` |

## La idea clave para editar

Un archivo de texto es una sola fila de caracteres guardada en el disco. No se puede "abrir un hueco" en el medio.
Por eso, para editar se sigue casi siempre este patrón:

```
1) LEER   el archivo a memoria     (List<String> por líneas  o  StringBuilder por caracteres)
2) CAMBIAR en memoria              (set, add, remove  /  setCharAt, insert, deleteCharAt)
3) ESCRIBIR el archivo completo    (FileWriter sin "true" = sobrescribe)
```

Excepciones:
- **Agregar al final**: `new FileWriter(archivo, true)` escribe directo, sin leer nada.
- **Cambiar un carácter por otro del mismo tamaño**: `RandomAccessFile` + `seek()` lo hace en el sitio.
- **Archivos enormes**: se lee línea por línea y se escribe en un archivo temporal que luego reemplaza al original.

| Para... | En líneas (`List<String>`) | En caracteres (`StringBuilder`) |
|---|---|---|
| Consultar | `get(i)` | `charAt(i)` |
| Reemplazar | `set(i, texto)` | `setCharAt(i, c)` |
| Insertar | `add(i, texto)` | `insert(i, texto)` |
| Eliminar | `remove(i)` | `deleteCharAt(i)` |
| Cantidad | `size()` | `length()` |

Recuerda: las listas y los `StringBuilder` empiezan en **0**, y las personas cuentan las líneas desde **1**.

## Compilar y ejecutar

Desde la carpeta de cada caso:

```bash
javac -encoding UTF-8 -d bin src/*.java
java -cp bin CrearArchivos
```

En VS Code también puedes abrir la carpeta del caso y pulsar **▶ Run** encima de `main()`.
Los archivos que crea cada programa aparecen en la carpeta desde donde lo ejecutas: `practica/`, `zona_borrado/`, `mis_archivos/`, etc.

**Atención:** borrar desde Java **no** manda a la Papelera de reciclaje. Por eso los casos 5 y 6 solo trabajan dentro de su propia carpeta.

## Errores frecuentes

| Error | Causa / solución |
|---|---|
| `FileNotFoundException` / `NoSuchFileException` | El archivo no existe o la ruta es otra. Revisa la carpeta actual con `new File(".").getAbsolutePath()` |
| El archivo quedó vacío | Se abrió con `FileWriter` **sin** `true`: eso sobrescribe. Para agregar usa `new FileWriter(f, true)` |
| Los cambios no se guardan | No se cerró el `FileWriter`. Usa try-with-resources |
| `IndexOutOfBoundsException` | Se pidió la línea o la posición que no existe (recuerda: empieza en 0 en la lista) |
| `delete()` devuelve `false` | La carpeta no está vacía, o el archivo está abierto en otro programa (en Windows) |
| Tildes como `Ã³` | Codificación distinta. Usa `StandardCharsets.UTF_8` al leer y al escribir |
