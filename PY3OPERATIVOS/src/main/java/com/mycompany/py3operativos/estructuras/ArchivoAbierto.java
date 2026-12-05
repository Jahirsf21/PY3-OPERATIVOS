/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

/**
 * Archivo abierto en la tabla del sistema.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class ArchivoAbierto {

    private FCB fcb;
    private String ruta;
    private int cantidadAperturas;

    /**
     * Crea la entrada de un archivo abierto.
     *
     * @param fcb  FCB del archivo.
     * @param ruta ruta absoluta del archivo.
     */
    public ArchivoAbierto(FCB fcb, String ruta) {
        this.fcb = fcb;
        this.ruta = ruta;
        this.cantidadAperturas = 1;
    }

    /**
     * Obtiene el FCB del archivo.
     *
     * @return FCB del archivo.
     */
    public FCB getFcb() {
        return fcb;
    }

    /**
     * Obtiene la ruta del archivo.
     *
     * @return ruta absoluta.
     */
    public String getRuta() {
        return ruta;
    }

    /**
     * Obtiene la cantidad de aperturas.
     *
     * @return cantidad de aperturas.
     */
    public int getCantidadAperturas() {
        return cantidadAperturas;
    }

    /**
     * Cambia la cantidad de aperturas.
     *
     * @param cantidadAperturas cantidad de aperturas.
     */
    public void setCantidadAperturas(int cantidadAperturas) {
        this.cantidadAperturas = cantidadAperturas;
    }
}
