import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * CASO 1 · Flujos de BYTES: FileOutputStream y FileInputStream.
 *
 * Un "flujo" (stream) es una secuencia de bytes que se lee o escribe en orden,
 * de principio a fin. Son las clases más básicas de java.io:
 *   - FileOutputStream: escribe bytes en un archivo.
 *   - FileInputStream : lee bytes de un archivo.
 *
 * No saben nada de "texto", "líneas" ni "números": solo mueven bytes (valores 0..255).
 * Por eso sirven para CUALQUIER archivo (imágenes, PDF, ZIP, .class, etc.).
 *
 * Uso: java -cp bin BytesBasico
 */
public class BytesBasico {

    public static void main(String[] args) {
        String archivo = "saludo.bin";

        escribir(archivo);
        agregarAlFinal(archivo);
        leerByteAByte(archivo);
        leerPorBloques(archivo);
        leerArchivoInexistente("no_existe.txt");
    }

    /** 1) Crea el archivo (o lo SOBRESCRIBE si ya existe) y escribe bytes. */
    static void escribir(String archivo) {
        // try-with-resources: el flujo se cierra solo al salir del bloque,
        // incluso si ocurre una excepción. Cerrar es obligatorio: libera el
        // descriptor de archivo del sistema operativo y vacía los datos al disco.
        try (FileOutputStream out = new FileOutputStream(archivo)) {
            // Un String no es bytes: hay que convertirlo con una codificación.
            // UTF-8 usa 1 byte para letras ASCII y 2 bytes para "ñ" o "á".
            byte[] datos = "Hola, Sistemas Distribuidos. Año 2026\n".getBytes(StandardCharsets.UTF_8);
            out.write(datos);          // escribe el arreglo completo
            out.write('A');            // escribe UN byte (solo usa los 8 bits bajos del int)
            out.write('\n');
            System.out.println("[escribir] " + (datos.length + 2) + " bytes escritos en " + archivo);
        } catch (IOException e) {
            System.out.println("[escribir] Error: " + e.getMessage());
        }
    }

    /** 2) El segundo parámetro "true" abre en modo APPEND: agrega sin borrar lo anterior. */
    static void agregarAlFinal(String archivo) {
        try (FileOutputStream out = new FileOutputStream(archivo, true)) {
            out.write("Línea agregada en modo append\n".getBytes(StandardCharsets.UTF_8));
            System.out.println("[append] contenido agregado al final");
        } catch (IOException e) {
            System.out.println("[append] Error: " + e.getMessage());
        }
    }

    /** 3) Lectura byte a byte: read() devuelve 0..255, o -1 cuando llega al final (EOF). */
    static void leerByteAByte(String archivo) {
        System.out.println("\n[byte a byte] primeros 10 bytes (valor decimal y carácter):");
        try (FileInputStream in = new FileInputStream(archivo)) {
            // available(): bytes que se pueden leer sin bloquear (en archivos locales ≈ tamaño restante)
            System.out.println("   available() = " + in.available() + " bytes");
            int b;          // es int y no byte, para poder distinguir el -1 del byte 255
            int contador = 0;
            while ((b = in.read()) != -1 && contador < 10) {
                System.out.printf("   byte %2d: %3d  '%c'%n", contador, b, (char) b);
                contador++;
            }
        } catch (IOException e) {
            System.out.println("[byte a byte] Error: " + e.getMessage());
        }
    }

    /** 4) Lectura por bloques: mucho más eficiente; read(buffer) llena el arreglo y dice cuántos bytes leyó. */
    static void leerPorBloques(String archivo) {
        System.out.println("\n[por bloques] contenido completo:");
        try (FileInputStream in = new FileInputStream(archivo)) {
            byte[] buffer = new byte[16];   // bloque pequeño a propósito, para ver varias vueltas
            int leidos;
            int vueltas = 0;
            StringBuilder texto = new StringBuilder();
            java.io.ByteArrayOutputStream acumulado = new java.io.ByteArrayOutputStream();
            while ((leidos = in.read(buffer)) != -1) {
                // ¡Ojo! Solo son válidos los primeros "leidos" bytes del buffer,
                // el resto puede tener basura de la vuelta anterior.
                acumulado.write(buffer, 0, leidos);
                vueltas++;
            }
            // Convertimos a texto al FINAL: si cortáramos en cada bloque podríamos partir
            // una "ñ" (2 bytes en UTF-8) por la mitad.
            texto.append(acumulado.toString(StandardCharsets.UTF_8));
            System.out.print(texto);
            System.out.println("   (" + acumulado.size() + " bytes leídos en " + vueltas + " llamadas a read)");
        } catch (IOException e) {
            System.out.println("[por bloques] Error: " + e.getMessage());
        }
    }

    /** 5) Manejo de error: abrir un archivo que no existe lanza FileNotFoundException. */
    static void leerArchivoInexistente(String archivo) {
        System.out.println();
        try (FileInputStream in = new FileInputStream(archivo)) {
            System.out.println("Esto no se imprime");
        } catch (FileNotFoundException e) {
            // FileNotFoundException es subclase de IOException: se captura primero la más específica
            System.out.println("[error esperado] FileNotFoundException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("[error] " + e.getMessage());
        }
    }
}
