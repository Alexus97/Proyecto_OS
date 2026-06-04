/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.simuladorj;

/**
 *
 * @author JEGM
 */
public class GestorMemoria {
  private final int total;
    private int usada;

    public GestorMemoria(int totalMB) {
        this.total = totalMB;
        this.usada = 0;
    }

    public int  getTotal() { return total; }
    public int  getUsada() { return usada; }
    public int  getLibre() { return total - usada; }
    public int  getPorcentaje() { return (int)((double) usada / total * 100); }

    public boolean hayEspacio(int cantidad) {
        return (usada + cantidad) <= total;
    }

    public synchronized void asignar(int cantidad) {
        usada = Math.min(usada + cantidad, total);
    }

    public synchronized void liberar(int cantidad) {
        usada = Math.max(usada - cantidad, 0);
    }
}
