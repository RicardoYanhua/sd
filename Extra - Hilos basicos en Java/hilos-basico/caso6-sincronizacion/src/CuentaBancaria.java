/**
 * Recurso COMPARTIDO por varios hilos.
 *
 * "saldo += monto" parece una sola instrucción, pero en realidad son tres pasos:
 *     1) leer saldo      2) sumarle monto      3) guardar el resultado
 * Si dos hilos hacen esos pasos a la vez, uno puede pisar el trabajo del otro:
 *
 *     Hilo A lee 100          Hilo B lee 100
 *     Hilo A guarda 110       Hilo B guarda 110   <- ¡se perdió un depósito!
 *
 * Eso se llama CONDICIÓN DE CARRERA (race condition).
 */
public class CuentaBancaria {

    private int saldo = 0;

    /** SIN sincronizar: varios hilos pueden entrar a la vez -> resultados incorrectos. */
    public void depositarInseguro(int monto) {
        saldo += monto;
    }

    /**
     * CON synchronized: solo UN hilo a la vez puede ejecutar este método en este objeto.
     * Los demás esperan su turno (estado BLOCKED). Es como una puerta con llave.
     */
    public synchronized void depositar(int monto) {
        saldo += monto;
    }

    /** Retirar verificando el saldo: la verificación y el cambio deben ser "una sola cosa". */
    public synchronized boolean retirar(int monto) {
        if (saldo >= monto) {
            saldo -= monto;
            return true;
        }
        return false;
    }

    public synchronized int getSaldo() {
        return saldo;
    }

    public synchronized void reiniciar() {
        saldo = 0;
    }
}
