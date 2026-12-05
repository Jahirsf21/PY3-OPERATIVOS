/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.util.ArrayList;

/**
 * Tabla de archivos abiertos del sistema.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class TablaArchivosAbiertos {

    private ArrayList<ArchivoAbierto> archivos;

    /**
     * Crea la tabla vacía.
     */
    public TablaArchivosAbiertos() {
        this.archivos = new ArrayList<>();
    }

    /**
     * Abre un archivo.
     *
     * @param fcb  FCB del archivo.
     * @param ruta ruta absoluta del archivo.
     * @return la entrada del archivo.
     */
    public ArchivoAbierto abrir(FCB fcb, String ruta) {
        ArchivoAbierto archivo = buscar(fcb.getId());
        if (archivo != null) {
            archivo.setCantidadAperturas(archivo.getCantidadAperturas() + 1);
            return archivo;
        }
        archivo = new ArchivoAbierto(fcb, ruta);
        archivos.add(archivo);
        return archivo;
    }

    /**
     * Cierra un archivo.
     *
     * @param idFCB número del FCB del archivo.
     */
    public void cerrar(int idFCB) {
        ArchivoAbierto archivo = buscar(idFCB);
        if (archivo == null) {
            return;
        }
        archivo.setCantidadAperturas(archivo.getCantidadAperturas() - 1);
        if (archivo.getCantidadAperturas() == 0) {
            archivos.remove(archivo);
        }
    }

    /**
     * Busca un archivo abierto.
     *
     * @param idFCB número del FCB del archivo.
     * @return la entrada, o null si no está abierto.
     */
    public ArchivoAbierto buscar(int idFCB) {
        for (ArchivoAbierto archivo : archivos) {
            if (archivo.getFcb().getId() == idFCB) {
                return archivo;
            }
        }
        return null;
    }

    /**
     * Obtiene los archivos abiertos.
     *
     * @return lista de archivos abiertos.
     */
    public ArrayList<ArchivoAbierto> getArchivos() {
        return archivos;
    }
}
