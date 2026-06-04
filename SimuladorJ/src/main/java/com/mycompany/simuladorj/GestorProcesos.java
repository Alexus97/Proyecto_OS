/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.simuladorj;

/**
 *
 * @author JEGM
 */
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class GestorProcesos {
   private final Queue<Proceso> cola      = new LinkedList<Proceso>();
    private final List<Proceso>  historial = new ArrayList<Proceso>();

    public void crearProceso(String nombre, int memoria) {
        Proceso p = new Proceso(nombre, memoria);
        cola.offer(p);
        historial.add(p);
    }

    public void ejecutarTodos(final GestorMemoria gm, final Runnable onUpdate) {
        if (cola.isEmpty()) return;

        List<Proceso> lote = new ArrayList<Proceso>();
        while (!cola.isEmpty()) lote.add(cola.poll());

        for (final Proceso p : lote) {
            Thread hilo = new Thread(new Runnable() {
                public void run() {
                    p.setEstado(Proceso.EJECUTANDO);
                    p.setProgreso(0);
                    if (onUpdate != null) onUpdate.run();

                    // Simula ejecucion con progreso
                    int duracion = 2000 + (int)(Math.random() * 3000); // 2-5 seg
                    int pasos = 20;
                    int espera = duracion / pasos;
                    for (int i = 1; i <= pasos; i++) {
                        try { Thread.sleep(espera); } catch (InterruptedException e) {}
                        p.setProgreso(i * 100 / pasos);
                        if (onUpdate != null) onUpdate.run();
                    }

                    p.setEstado(Proceso.TERMINADO);
                    p.setProgreso(100);
                    gm.liberar(p.getMemoriaRequerida());
                    if (onUpdate != null) onUpdate.run();
                }
            });
            hilo.setDaemon(true);
            hilo.start();
        }
    }

    public int getCantidadEnCola()    { return cola.size(); }
    public int getTotalProcesos()     { return historial.size(); }

    public int getConteo(int estado) {
        int c = 0;
        for (Proceso p : historial)
            if (p.getEstado() == estado) c++;
        return c;
    }

    public List<Proceso> getHistorial() { return historial; }
    public Queue<Proceso> getCola()     { return cola; }
}
