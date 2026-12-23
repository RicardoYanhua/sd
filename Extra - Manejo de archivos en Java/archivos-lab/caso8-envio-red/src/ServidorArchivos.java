import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * CASO 8 · Archivos + red: un servidor que RECIBE archivos por TCP.
 *
 * Une todo lo anterior con la parte "distribuida" del curso:
 * un socket también es un flujo de bytes (getInputStream / getOutputStream),
 * así que recibir un archivo es copiar del flujo del socket a un FileOutputStream.
 *
 * PROTOCOLO (definido por nosotros, con DataInput/DataOutput):
 *   cliente -> servidor : writeUTF(nombreArchivo)  writeLong(tamaño)  [tamaño bytes]
 *   servidor -> cliente : writeUTF("OK <sha256>")  o  writeUTF("ERROR <motivo>")
 *
 * Se envía el TAMAÑO antes de los bytes para que el servidor sepa cuándo termina
 * el archivo sin cerrar la conexión (en TCP no hay "fin de mensaje", es un flujo continuo).
 *
 * Uso: java -cp bin ServidorArchivos [puerto]      (por defecto 6000)
 */
public class ServidorArchivos {

    static final Path CARPETA = Path.of("recibidos");
    static final long TAMANO_MAXIMO = 100L * 1024 * 1024;   // 100 MB: no aceptar cualquier cosa

    public static void main(String[] args) throws IOException {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 6000;
        Files.createDirectories(CARPETA);

        // Un hilo por cliente: varios pueden enviar archivos a la vez
        ExecutorService hilos = Executors.newCachedThreadPool();
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de archivos escuchando en el puerto " + puerto
                    + ". Guardando en " + CARPETA.toAbsolutePath());
            while (true) {
                Socket cliente = servidor.accept();
                hilos.submit(() -> atender(cliente));
            }
        }
    }

    static void atender(Socket s) {
        String quien = s.getRemoteSocketAddress().toString();
        try (s;
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
             DataOutputStream out = new DataOutputStream(s.getOutputStream())) {

            String nombre = in.readUTF();
            long tamano = in.readLong();

            // SEGURIDAD: getFileName() descarta rutas como "../../Windows/system.ini".
            // Nunca uses directamente un nombre de archivo que llega por la red.
            Path destino = CARPETA.resolve(Path.of(nombre).getFileName());

            if (tamano < 0 || tamano > TAMANO_MAXIMO) {
                out.writeUTF("ERROR tamaño no permitido: " + tamano);
                return;
            }
            System.out.printf("[%s] recibiendo %s (%,d bytes)%n", quien, destino.getFileName(), tamano);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (OutputStream archivo = new BufferedOutputStream(new FileOutputStream(destino.toFile()))) {
                byte[] buffer = new byte[8192];
                long faltan = tamano;
                while (faltan > 0) {
                    // Nunca leer más de lo que falta: lo que viene después ya no es del archivo
                    int n = in.read(buffer, 0, (int) Math.min(buffer.length, faltan));
                    if (n == -1) throw new IOException("el cliente cerró antes de terminar el envío");
                    archivo.write(buffer, 0, n);
                    md.update(buffer, 0, n);    // el hash se calcula mientras se recibe
                    faltan -= n;
                }
            }
            String hash = ServidorArchivos.hex(md.digest());
            out.writeUTF("OK " + hash);
            System.out.printf("[%s] guardado %s  sha256=%s%n", quien, destino, hash);

        } catch (Exception e) {
            System.out.println("[" + quien + "] error: " + e.getMessage());
        }
    }

    static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
