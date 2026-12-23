# hilos-basico · Casos de inicio sobre hilos (Threads) en Java

Ocho casos cortos y comentados en español para aprender **hilos** desde cero, usando `extends Thread` e `implements Runnable`.
Probado con JDK 21 (sirve JDK 17 o superior).

| Carpeta | Qué enseña | Forma de crear el hilo | Programa |
|---|---|---|---|
| `caso1-extends-thread` | Crear hilos heredando de `Thread`; **`start()` frente a `run()`**; un hilo no se inicia dos veces | `extends Thread` | `MainThread` |
| `caso2-implements-runnable` | Crear hilos con `Runnable`: clase, clase anónima y lambda; **por qué Runnable** (la clase ya hereda de otra) | `implements Runnable` | `MainRunnable` |
| `caso3-ciclo-de-vida` | Estados `NEW → RUNNABLE → TIMED_WAITING → TERMINATED`; `sleep()`, `join()`, `join(ms)`, `isAlive()` | lambda | `CicloDeVida` |
| `caso4-dividir-trabajo` | **Dividir un cálculo** entre varios hilos (contar primos), esperar con `join()` y combinar resultados; medir la aceleración | `implements Runnable` | `PrimosParalelo [hilos]` |
| `caso5-detener-hilos` | Detener un hilo bien: bandera **`volatile`** e **`interrupt()`**; hilos **daemon** | `implements Runnable` | `DetenerHilos` |
| `caso6-sincronizacion` | **Condición de carrera** en una cuenta bancaria compartida y su solución con **`synchronized`** | lambda | `CondicionDeCarrera` |
| `caso7-productor-consumidor` | Productor–consumidor con un buffer limitado, **`wait()` / `notifyAll()`** | `Runnable` (productor) + `Thread` (consumidor) | `ProductorConsumidor` |
| `caso8-carrera` | Ejemplo integrador: una carrera donde cada corredor es un hilo y otro hilo narra | `implements Runnable` | `CarreraDeHilos` |

## extends Thread frente a implements Runnable

```java
// 1) Heredando de Thread                       // 2) Implementando Runnable (recomendado)
class MiHilo extends Thread {                    class MiTarea implements Runnable {
    public void run() { ... }                        public void run() { ... }
}                                                }

new MiHilo().start();                            new Thread(new MiTarea()).start();
                                                 new Thread(() -> { ... }).start();   // con lambda
```

| | `extends Thread` | `implements Runnable` |
|---|---|---|
| La clase es... | un hilo | un **trabajo** que un hilo ejecuta |
| ¿Puede heredar de otra clase? | No (Java no tiene herencia múltiple) | **Sí** |
| ¿Varios hilos con la misma tarea? | No | **Sí**: `new Thread(tarea)` varias veces |
| Nombre del hilo dentro de `run()` | `getName()` | `Thread.currentThread().getName()` |

## Lo más importante

- **`start()`**, no `run()`: `run()` es una llamada normal y se ejecuta en el hilo `main` (lo ves en el caso 1).
- **El orden cambia en cada ejecución**: lo decide el sistema operativo. No escribas código que dependa de él.
- **`join()`** hace que un hilo espere a que otro termine.
- **Datos compartidos + varios hilos = `synchronized`**, o los resultados salen mal (caso 6).
- Para detener un hilo se le **pide** que pare (`interrupt()` o bandera `volatile`); nunca se usa `stop()`.

## Compilar y ejecutar

Desde la carpeta de cada caso:

```bash
javac -encoding UTF-8 -d bin src/*.java
java -cp bin MainThread
```

En VS Code también puedes abrir la carpeta del caso y pulsar **▶ Run** encima de `main()`.
Ejecuta cada programa **varias veces**: con hilos, la salida cambia de una ejecución a otra, y eso es lo esperado.

## Errores frecuentes

| Error / síntoma | Causa / solución |
|---|---|
| Los hilos se ejecutan en orden, uno tras otro | Llamaste a `run()` en vez de `start()` |
| `IllegalThreadStateException` | Se llamó a `start()` dos veces sobre el mismo hilo. Crea un `Thread` nuevo |
| `unreported exception InterruptedException` | `sleep()`, `join()` y `wait()` obligan a capturarla con `try/catch` o a declararla con `throws` |
| El resultado sale distinto cada vez y a veces mal | Condición de carrera: protege los datos compartidos con `synchronized` |
| `IllegalMonitorStateException` | `wait()` o `notify()` usados fuera de un método o bloque `synchronized` |
| El programa no termina | Queda un hilo vivo (por ejemplo un `while(true)`). Detenlo con `interrupt()` o márcalo con `setDaemon(true)` |
| El resultado leído de un hilo es 0 | Se leyó antes de que el hilo terminara. Llama primero a `join()` |
