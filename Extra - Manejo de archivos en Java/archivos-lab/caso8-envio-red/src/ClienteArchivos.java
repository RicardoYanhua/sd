import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * CASO 8 · Cliente que ENVÍA un archivo al ServidorArchivos.
 *
 * Lee el archivo con FileInputStream y copia sus bytes al flujo del socket.
 * Calcula el SHA-256 mientras envía y lo compara con el que responde el servidor:
 * si coinciden, el archivo llegó completo y sin alteraciones.
 *
 * Uso: java -cp bin ClienteArchivos [archivo] [host] [puerto]
 *      Sin argumentos crea y envía un archivo de prueba a localhost:6000.
 */
public class ClienteArchivos {

    public static void main(String[] args) throws Exception {
        String ruta  = args.length > 0 ? args[0] : crearArchivoDePrueba();
        String host  = args.length > 1 ? args[1] : "localhost";
        int puerto   = args.length > 2 ? Integer.parseInt(args[2]) : 6000;

        File archivo = new File(ruta);
        if (!archivo.isFile()) {
            System.out.println("No existe el archivo: " + archivo.getAbsolutePath());
            return;
        }

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        long t0 = System.nanoTime();

        try (Socket s = new Socket(host, puerto);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
             DataInputStream in = new DataInputStream(s.getInputStream());
             InputStream fis = new BufferedInputStream(new FileInputStream(archivo))) {

            // 1) Cabecera: nombre y tamaño
            out.writeUTF(archivo.getName());
            out.writeLong(archivo.length());

            // 2) Contenido: del archivo al socket, por bloques
            byte[] buffer = new byte[8192];
            int n;
            long enviados = 0;
            while ((n = fis.read(buffer)) != -1) {
                out.write(buffer, 0, n);
                md.update(buffer, 0, n);
                enviados += n;
            }
            out.flush();   // ¡importante! sin flush, lo último puede quedarse en el buffer

            // 3) Respuesta del servidor
            String respuesta = in.readUTF();
            long ms = (System.nanoTime() - t0) / 1_000_000;
            String miHash = ServidorArchivos.hex(md.digest());

            System.out.printf("Enviado %s (%,d bytes) a %s:%d en %d ms%n", archivo.getName(), enviados, host, puerto, ms);
            System.out.println("Servidor : " + respuesta);
            System.out.println("Local    : OK " + miHash);
            System.out.println(respuesta.equals("OK " + miHash)
                    ? "Integridad verificada: los hashes coinciden."
                    : "¡Atención! El archivo no llegó igual.");
        } catch (IOException e) {
            System.out.println("Error de conexión: " + e.getMessage() + "  (¿está corriendo ServidorArchivos?)");
        }
    }

    static String crearArchivoDePrueba() throws IOException {
        String nombre = "envio_demo.txt";
        try (PrintWriter pw = new PrintWriter(new File(nombre), StandardCharsets.UTF_8)) {
            for (int i = 1; i <= 1000; i++) pw.printf("Línea %04d · archivo enviado por TCP desde el cliente%n", i);
        }
        return nombre;
    }
}
