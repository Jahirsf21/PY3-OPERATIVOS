/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

/**
 * Archivo abierto por una terminal.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class ArchivoProceso {

    private ArchivoAbierto archivo;
    private int modo;
    private int puntero;

    /**
     * Crea la entrada de un archivo abierto.
     *
     * @param archivo entrada del archivo en la tabla del sistema.
     * @param modo    0 = lectura, 1 = escritura.
     */
    public ArchivoProceso(ArchivoAbierto archivo, int modo) {
        this.archivo = archivo;
        this.modo = modo;
        this.puntero = 0;
    }

    /**
     * Obtiene la entrada del sistema.
     *
     * @return entrada del sistema.
     */
    public ArchivoAbierto getArchivo() {
        return archivo;
    }

    /**
     * Obtiene el modo.
     *
     * @return 0 = lectura, 1 = escritura.
     */
    public int getModo() {
        return modo;
    }

    /**
     * Obtiene el puntero.
     *
     * @return posición en bytes.
     */
    public int getPuntero() {
        return puntero;
    }

    /**
     * Cambia el puntero.
     *
     * @param puntero posición en bytes.
     */
    public void setPuntero(int puntero) {
        this.puntero = puntero;
    }
}
