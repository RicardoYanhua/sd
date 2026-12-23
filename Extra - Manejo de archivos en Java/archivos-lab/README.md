# archivos-lab · Manejo de archivos en Java (Sistemas Distribuidos)

Ocho casos sencillos, cada uno en su propia carpeta, del más básico (bytes) al más "distribuido" (enviar archivos por TCP).
Todo el código está comentado en español. Probado con JDK 21 (sirve JDK 17 o superior).

| Carpeta | Qué enseña | Clases principales | Programas |
|---|---|---|---|
| `caso1-bytes` | Leer y escribir **bytes**; modo append; `read()` byte a byte o por bloques; copiar archivos; `FileNotFoundException` | `FileInputStream`, `FileOutputStream` | `BytesBasico`, `CopiarArchivo [origen destino]` |
| `caso2-buffer` | Patrón **decorador**; por qué el buffer acelera; `flush()` | `BufferedInputStream`, `BufferedOutputStream` | `FlujosConBuffer` |
| `caso3-texto` | Archivos de **texto** y codificación UTF-8; `readLine()`; `printf` en archivos; bitácora (log); leer un **CSV** con validación de errores | `InputStreamReader`, `BufferedReader`, `BufferedWriter`, `PrintWriter`, `FileReader`, `FileWriter` | `ArchivosDeTexto`, `LectorCSV` |
| `caso4-datos` | Guardar `int`, `double`, `boolean` y `String` en **binario**; cabecera con contador; `EOFException` | `DataInputStream`, `DataOutputStream` | `DatosBinarios` |
| `caso5-objetos` | **Serialización** de objetos; `serialVersionUID`; `transient`; `NotSerializableException` | `ObjectInputStream`, `ObjectOutputStream`, `Serializable` | `SerializarObjetos` |
| `caso6-aleatorio` | **Acceso directo** a registros de tamaño fijo con `seek()`; modificar un dato sin reescribir el archivo | `RandomAccessFile` | `AccesoAleatorio` |
| `caso7-file-nio` | Crear, listar, renombrar y borrar archivos y carpetas; API moderna `Path`/`Files`; hash **SHA-256** | `File`, `Path`, `Files`, `DigestInputStream` | `GestionArchivos`, `ArchivosNIO` |
| `caso8-envio-red` | **Enviar archivos por un socket TCP** con un protocolo propio y verificar la integridad con SHA-256 | `Socket`, `ServerSocket` + flujos anteriores | `ServidorArchivos [puerto]`, `ClienteArchivos [archivo] [host] [puerto]` |

## Mapa de las clases de java.io

```
             BYTES (cualquier archivo)                 CARACTERES (texto)
  Entrada    InputStream                               Reader
               ├─ FileInputStream        (archivo)       ├─ InputStreamReader  (puente bytes→texto)
               ├─ BufferedInputStream    (buffer)        │    └─ FileReader
               ├─ DataInputStream        (primitivos)    └─ BufferedReader     (readLine)
               └─ ObjectInputStream      (objetos)
  Salida     OutputStream                              Writer
               ├─ FileOutputStream                       ├─ OutputStreamWriter (puente texto→bytes)
               ├─ BufferedOutputStream                   │    └─ FileWriter
               ├─ DataOutputStream                       ├─ BufferedWriter
               └─ ObjectOutputStream                     └─ PrintWriter        (printf, println)

  Aparte: RandomAccessFile (leer y escribir en cualquier posición), File / Path / Files (gestión)
```

## En VS Code

1. Instala un JDK 17+ y comprueba con `java -version` y `javac -version`.
2. Instala la extensión **Extension Pack for Java** (Microsoft).
3. *Archivo › Abrir carpeta…* y elige la carpeta de un caso (por ejemplo `caso1-bytes`).
4. Pulsa **▶ Run** encima de cada `main()`, o usa la terminal como se indica abajo.

## Compilar y ejecutar

Desde la carpeta del caso:

```bash
javac -encoding UTF-8 -d bin src/*.java     # compilar (una vez)
java -cp bin BytesBasico                     # ejecutar
```

Usa `-encoding UTF-8` para que las tildes y la ñ de los textos se compilen bien en Windows con JDK 17.
Los archivos que crean los programas (`.bin`, `.txt`, `.dat`, `.ser`...) aparecen en la carpeta desde donde los ejecutas.

### Caso 8: enviar archivos por la red

```bash
java -cp bin ServidorArchivos                         # terminal A: servidor en el puerto 6000
java -cp bin ClienteArchivos                          # terminal B: envía un archivo de prueba
java -cp bin ClienteArchivos C:\ruta\foto.jpg         # envía cualquier archivo
java -cp bin ClienteArchivos informe.pdf 192.168.10.21 6000   # a otra PC del laboratorio
```

Los archivos recibidos se guardan en la carpeta `recibidos/` del servidor. Entre dos PC, abre el puerto 6000 en el firewall.

## Errores frecuentes

| Error | Causa / solución |
|---|---|
| `FileNotFoundException` | La ruta no existe o no hay permiso. Revisa desde qué carpeta ejecutas (`new File(".").getAbsolutePath()`) |
| Archivo vacío o incompleto | No se cerró el flujo ni se hizo `flush()`. Usa siempre try-with-resources |
| Tildes y ñ como `Ã±` o `?` | Codificación distinta al leer y escribir. Indica `StandardCharsets.UTF_8` en ambos lados |
| `EOFException` | Con `DataInputStream` u `ObjectInputStream` se intentó leer más allá del final, o se leyó en otro orden del que se escribió |
| `NotSerializableException` | La clase (o un atributo suyo) no implementa `Serializable` |
| `InvalidClassException` | La clase cambió después de serializar. Mantén `serialVersionUID` |
| `ConnectException: Connection refused` (caso 8) | Inicia primero `ServidorArchivos`; revisa IP y puerto |
