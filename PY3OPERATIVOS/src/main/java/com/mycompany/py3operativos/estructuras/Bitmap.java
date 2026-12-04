/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import com.mycompany.py3operativos.disco.DiscoVirtual;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Mapa de bits: un bit por elemento (bloque o FCB), 1 = ocupado y 0 = libre.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Bitmap {

    private DiscoVirtual disco;
    private int inicioBitmap;
    private int cantidadBits;
    private byte[] bits;

    /**
     * Crea el bitmap en memoria con todos los elementos libres.
     *
     * @param disco        disco donde se guarda el bitmap.
     * @param inicioBitmap bloque donde empieza el bitmap.
     * @param cantidadBits cantidad de elementos que representa.
     */
    public Bitmap(DiscoVirtual disco, int inicioBitmap, int cantidadBits) {
        int tamañoBloque = disco.getTamañoBloque();
        int cantidadBloques = Math.ceilDiv(cantidadBits, 8 * tamañoBloque);

        this.disco = disco;
        this.inicioBitmap = inicioBitmap;
        this.cantidadBits = cantidadBits;
        this.bits = new byte[cantidadBloques * tamañoBloque];
    }

    /**
     * Lee el bitmap desde el disco.
     *
     * @throws IOException si falla la lectura.
     */
    public void cargar() throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int cantidadBloques = bits.length / tamañoBloque;

        ByteBuffer buffer = ByteBuffer.wrap(bits);
        for (int i = 0; i < cantidadBloques; i++) {
            buffer.put(disco.leerBloque(inicioBitmap + i));
        }
    }

    /**
     * Marca como ocupados los elementos de un rango y guarda el bitmap.
     *
     * @param inicio   primer elemento del rango.
     * @param cantidad cantidad de elementos seguidos.
     * @throws IOException si falla la escritura.
     */
    public void ocupar(int inicio, int cantidad) throws IOException {
        for (int n = inicio; n < inicio + cantidad; n++) {
            int posicionBit = (int) Math.pow(2, n % 8);
            bits[n / 8] = (byte) (bits[n / 8] | posicionBit);
        }
        guardar();
    }

    /**
     * Marca como libres los elementos de un rango y guarda el bitmap.
     *
     * @param inicio   primer elemento del rango.
     * @param cantidad cantidad de elementos seguidos.
     * @throws IOException si falla la escritura.
     */
    public void liberar(int inicio, int cantidad) throws IOException {
        for (int n = inicio; n < inicio + cantidad; n++) {
            int posicionBit = (int) Math.pow(2, n % 8);
            bits[n / 8] = (byte) (bits[n / 8] & (255 - posicionBit));
        }
        guardar();
    }

    /**
     * Indica si un elemento está ocupado.
     *
     * @param numero número del elemento.
     * @return true si está ocupado.
     */
    public boolean estaOcupado(int numero) {
        int posicionBit = (int) Math.pow(2, numero % 8);
        return (bits[numero / 8] & posicionBit) != 0;
    }

    /**
     * Busca el primer hueco de elementos libres seguidos.
     *
     * @param cantidad cantidad de elementos libres seguidos que se necesitan.
     * @param inicio   elemento donde empieza la búsqueda.
     * @return primer elemento del hueco, o -1 si no hay.
     */
    public int buscarLibres(int cantidad, int inicio) {
        int tamañoHueco = 0;
        for (int n = inicio; n < cantidadBits; n++) {
            if (estaOcupado(n)) {
                tamañoHueco = 0;
            } else {
                tamañoHueco++;
                if (tamañoHueco == cantidad) {
                    return n - cantidad + 1;
                }
            }
        }
        return -1;
    }

    /**
     * Cuenta los elementos ocupados.
     *
     * @return cantidad de elementos ocupados.
     */
    public int getOcupados() {
        int ocupados = 0;
        for (int n = 0; n < cantidadBits; n++) {
            if (estaOcupado(n)) {
                ocupados++;
            }
        }
        return ocupados;
    }

    /**
     * Escribe el bitmap completo en el disco.
     *
     * @throws IOException si falla la escritura.
     */
    private void guardar() throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int cantidadBloques = bits.length / tamañoBloque;

        ByteBuffer buffer = ByteBuffer.wrap(bits);
        for (int i = 0; i < cantidadBloques; i++) {
            byte[] bloque = new byte[tamañoBloque];
            buffer.get(bloque);
            disco.escribirBloque(inicioBitmap + i, bloque);
        }
    }
}
