/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Entrada de directorio: nombre de un archivo o directorio y el número de su
 * FCB, guardados en 32 bytes.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class EntradaDirectorio {

    private String nombre;
    private int idFCB;

    /**
     * Crea una entrada nueva.
     *
     * @param nombre nombre del archivo o directorio (hasta 28 caracteres ASCII).
     * @param idFCB  número del FCB al que apunta.
     */
    public EntradaDirectorio(String nombre, int idFCB) {
        this.nombre = nombre;
        this.idFCB = idFCB;
    }

    /**
     * Crea la entrada a partir de los 32 bytes leídos del directorio.
     *
     * @param datos los 32 bytes de la entrada.
     */
    public EntradaDirectorio(byte[] datos) {
        int tamañoNombre = 28;
        this.nombre = new String(datos, 0, tamañoNombre, StandardCharsets.US_ASCII).trim();
        this.idFCB = ByteBuffer.wrap(datos).getInt(tamañoNombre);
    }

    /**
     * Convierte la entrada en los 32 bytes que se guardan en el directorio.
     *
     * @return los 32 bytes de la entrada.
     */
    public byte[] serializar() {
        int tamañoEntrada = 32;
        int tamañoNombre = 28;

        ByteBuffer buffer = ByteBuffer.allocate(tamañoEntrada);
        buffer.put(nombre.getBytes(StandardCharsets.US_ASCII));
        buffer.putInt(tamañoNombre, idFCB);
        return buffer.array();
    }

    /**
     * Obtiene el nombre.
     *
     * @return nombre del archivo o directorio.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene el número del FCB al que apunta.
     *
     * @return número del FCB.
     */
    public int getIdFCB() {
        return idFCB;
    }

    /**
     * Cambia el FCB al que apunta.
     *
     * @param idFCB número del FCB.
     */
    public void setIdFCB(int idFCB) {
        this.idFCB = idFCB;
    }
}
