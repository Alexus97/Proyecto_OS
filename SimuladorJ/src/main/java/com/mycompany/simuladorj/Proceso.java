/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.simuladorj;

/**
 *
 * @author JEGM
 */
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Proceso {
    public static final int LISTO      = 0;
    public static final int EJECUTANDO = 1;
    public static final int TERMINADO  = 2;

    private static int contadorId = 1;

    private final int    id;
    private String       nombre;
    private int          memoriaRequerida;
    private int          estado;
    private int          progreso;
    private final String horaCreacion;
    private String       horaInicio;
    private String       horaFin;
    private final List<String> historialEstados = new ArrayList<>();

    public Proceso(String nombre, int memoriaRequerida) {
        this.id               = contadorId++;
        this.nombre           = nombre;
        this.memoriaRequerida = memoriaRequerida;
        this.estado           = LISTO;
        this.progreso         = 0;
        this.horaCreacion     = horaActual();
        historialEstados.add("[" + horaCreacion + "] Estado inicial: LISTO");
    }

    public int    getId()               { return id; }
    public String getNombre()           { return nombre; }
    public int    getMemoriaRequerida() { return memoriaRequerida; }
    public int    getEstado()           { return estado; }
    public int    getProgreso()         { return progreso; }
    public String getHoraCreacion()     { return horaCreacion; }
    public String getHoraInicio()       { return horaInicio != null ? horaInicio : "-"; }
    public String getHoraFin()          { return horaFin    != null ? horaFin    : "-"; }
    public List<String> getHistorial()  { return historialEstados; }

    public void setProgreso(int p)         { this.progreso = p; }
    public void setNombre(String n)        { this.nombre = n; }
    public void setMemoriaRequerida(int m) { this.memoriaRequerida = m; }

    public void setEstado(int nuevoEstado) {
        this.estado = nuevoEstado;
        String hora = horaActual();
        if (nuevoEstado == EJECUTANDO) {
            horaInicio = hora;
            historialEstados.add("[" + hora + "] Cambio a: EJECUTANDO");
        } else if (nuevoEstado == TERMINADO) {
            horaFin = hora;
            historialEstados.add("[" + hora + "] Cambio a: TERMINADO");
        }
    }

    public String getNombreEstado() {
        switch (estado) {
            case LISTO:      return "LISTO";
            case EJECUTANDO: return "EJECUTANDO";
            default:         return "TERMINADO";
        }
    }

    private String horaActual() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    public String toString() {
        return String.format("PID %-3d | %-15s | %-12s | %3d MB",
                id, nombre, getNombreEstado(), memoriaRequerida);
    }
}
