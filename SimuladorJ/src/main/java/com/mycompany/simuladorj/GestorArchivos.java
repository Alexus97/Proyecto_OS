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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class ArchivoSimulado {
    private final String nombre;
    private final String contenido;

    public ArchivoSimulado(String nombre, String contenido) {
        this.nombre    = nombre;
        this.contenido = contenido;
    }

    public String getNombre()  { return nombre; }
    public int    getTamanio() { return contenido.length(); }
}

public class GestorArchivos {
    private final Map<String, ArchivoSimulado> archivos =
            new LinkedHashMap<String, ArchivoSimulado>();

    public boolean crearArchivo(String nombre, String contenido) {
        if (archivos.containsKey(nombre)) return false;
        archivos.put(nombre, new ArchivoSimulado(nombre, contenido));
        return true;
    }

    public boolean eliminarArchivo(String nombre) {
        if (!archivos.containsKey(nombre)) return false;
        archivos.remove(nombre);
        return true;
    }

    public List<ArchivoSimulado> getArchivos() {
        return new ArrayList<ArchivoSimulado>(archivos.values());
    }

    public int getTotalArchivos() { return archivos.size(); }
}
