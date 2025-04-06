package it.polimi.ingsw;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


//PICCOLO TEST PER VEDERE QUANTI THREAD RIESCE A GESTIRE IL MIO SISTEMA



public class provaThread {

    AtomicInteger counter;
    final int NUM_THREADS = 2; // Numero di thread da creare
    final int TARGET_COUNT = 10000000; // Il limite per il contatore

    @Before
    public void setup() {
        counter = new AtomicInteger(0);
        System.out.println("Setup: Counter resettato a 0.");
    }
    @Test
    public void multiThreadManualJoinTestApp() {
        System.out.println("Avvio test con " + NUM_THREADS + " thread (Join Manuale)...");
        final Object lock = new Object();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < NUM_THREADS; i++) {

            Thread workerThread = new Thread(new MyThread(lock, counter, TARGET_COUNT), "WorkerThread-" + i);
            threads.add(workerThread);
            workerThread.start();
        }
        System.out.println(NUM_THREADS + " thread avviati.");


        System.out.println("In attesa del completamento dei thread...");
        for (Thread thread : threads) {
            try {
                thread.join(); // Attende che questo specifico thread termini
            } catch (InterruptedException e) {
                System.err.println("Il thread principale è stato interrotto durante l'attesa!");
                Thread.currentThread().interrupt(); // Ripristina lo stato di interruzione

                e.printStackTrace();
                break; // Esci dal ciclo di join se interrotto
            }
        }

        System.out.println("Tutti i thread hanno completato.");
        System.out.println("Valore finale del contatore: " + counter.get());

    }

    //CONTA FINO A TARGET COUNT CON UN SOLO THREAD
    @Test
    public void monoThreadTestApp()
    {
        int counter = 0;
        while(counter < TARGET_COUNT){ //quante volte voglio scrivere
            System.out.println("mono-ciao"+counter);
            counter++;
        }
    }
}


class MyThread implements Runnable {
    private Object lock;
    private AtomicInteger counter;
    private final int targetCount; // Aggiunto limite

    public MyThread(Object lock, AtomicInteger counter, int targetCount) {
        this.lock = lock;
        this.counter = counter;
        this.targetCount = targetCount;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int currentValue;

                synchronized (lock) {
                    currentValue = counter.get();
                    if (currentValue >= targetCount) {
                        return;
                    }

                    System.out.println(Thread.currentThread().getName() + ": ciao" + currentValue);
                    System.out.flush();
                    counter.incrementAndGet(); // Incremento atomico
                }

                 try {
                     Thread.sleep(1);
                 }
                 catch (InterruptedException e) {
                     Thread.currentThread().interrupt();
                 }
            }
        } finally {
        }
    }
}