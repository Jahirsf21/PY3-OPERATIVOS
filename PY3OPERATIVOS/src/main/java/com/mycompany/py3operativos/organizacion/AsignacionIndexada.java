/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.organizacion;

import com.mycompany.py3operativos.disco.DiscoVirtual;
import com.mycompany.py3operativos.estructuras.Bitmap;
import com.mycompany.py3operativos.estructuras.FCB;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Asignación indexada: cada archivo tiene un bloque índice con los números de
 * sus bloques de datos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class AsignacionIndexada implements Asignacion {

    private DiscoVirtual disco;
    private Bitmap bitmapBloques;
    private int inicioDatos;

    /**
     * Crea la asignación indexada.
     *
     * @param disco         disco donde están los bloques.
     * @param bitmapBloques bitmap de bloques.
     * @param inicioDatos   bloque donde empieza la zona de datos.
     */
    public AsignacionIndexada(DiscoVirtual disco, Bitmap bitmapBloques, int inicioDatos) {
        this.disco = disco;
        this.bitmapBloques = bitmapBloques;
        this.inicioDatos = inicioDatos;
    }

    @Override
    public boolean inicializar(FCB fcb) throws IOException {
        int tamañoPuntero = 4;
        int cantidadEntradas = disco.getTamañoBloque() / tamañoPuntero;

        int bloqueIndice = bitmapBloques.buscarLibres(1, inicioDatos);
        if (bloqueIndice == -1) {
            return false;
        }
        bitmapBloques.ocupar(bloqueIndice, 1);

        int[] entradas = new int[cantidadEntradas];
        for (int i = 0; i < cantidadEntradas; i++) {
            entradas[i] = -1;
        }
        escribirIndice(bloqueIndice, entradas);
        fcb.setBloqueInicio(bloqueIndice);
        return true;
    }

    @Override
    public boolean escribirContenido(FCB fcb, byte[] contenido) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoPuntero = 4;
        int cantidadEntradas = tamañoBloque / tamañoPuntero;
        int bloquesNecesarios = Math.ceilDiv(contenido.length, tamañoBloque);
        int cantidad = fcb.getCantidadBloques();

        int bloquesLibres = disco.getCantidadBloques() - bitmapBloques.getOcupados();
        if (bloquesNecesarios > cantidadEntradas || bloquesNecesarios - cantidad > bloquesLibres) {
            return false;
        }

        int[] entradas = leerIndice(fcb.getBloqueInicio());
        for (int i = cantidad; i < bloquesNecesarios; i++) {
            int nuevo = bitmapBloques.buscarLibres(1, inicioDatos);
            bitmapBloques.ocupar(nuevo, 1);
            entradas[i] = nuevo;
        }
        for (int i = bloquesNecesarios; i < cantidad; i++) {
            bitmapBloques.liberar(entradas[i], 1);
            entradas[i] = -1;
        }
        escribirBloques(entradas, contenido);
        escribirIndice(fcb.getBloqueInicio(), entradas);

        fcb.setCantidadBloques(bloquesNecesarios);
        fcb.setTamaño(contenido.length);
        return true;
    }

    @Override
    public byte[] leerContenido(FCB fcb) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int[] entradas = leerIndice(fcb.getBloqueInicio());
        byte[] contenido = new byte[fcb.getTamaño()];

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        for (int i = 0; i < fcb.getCantidadBloques(); i++) {
            byte[] bloque = disco.leerBloque(entradas[i]);
            buffer.put(bloque, 0, Math.min(tamañoBloque, buffer.remaining()));
        }
        return contenido;
    }

    @Override
    public void liberarBloques(FCB fcb) throws IOException {
        int[] entradas = leerIndice(fcb.getBloqueInicio());
        for (int i = 0; i < fcb.getCantidadBloques(); i++) {
            bitmapBloques.liberar(entradas[i], 1);
        }
        bitmapBloques.liberar(fcb.getBloqueInicio(), 1);

        fcb.setBloqueInicio(-1);
        fcb.setCantidadBloques(0);
        fcb.setTamaño(0);
    }

    @Override
    public int[] obtenerBloques(FCB fcb) throws IOException {
        int[] bloques = new int[fcb.getCantidadBloques()];
        if (bloques.length == 0) {
            return bloques;
        }
        int[] entradas = leerIndice(fcb.getBloqueInicio());
        for (int i = 0; i < bloques.length; i++) {
            bloques[i] = entradas[i];
        }
        return bloques;
    }

    /**
     * Lee el bloque índice y devuelve sus entradas.
     *
     * @param bloqueIndice número del bloque índice.
     * @return números de bloque de cada pedazo (-1 si la entrada está vacía).
     * @throws IOException si falla la lectura.
     */
    private int[] leerIndice(int bloqueIndice) throws IOException {
        int tamañoPuntero = 4;
        int cantidadEntradas = disco.getTamañoBloque() / tamañoPuntero;
        int[] entradas = new int[cantidadEntradas];

        ByteBuffer buffer = ByteBuffer.wrap(disco.leerBloque(bloqueIndice));
        for (int i = 0; i < cantidadEntradas; i++) {
            entradas[i] = buffer.getInt();
        }
        return entradas;
    }

    /**
     * Escribe las entradas en el bloque índice.
     *
     * @param bloqueIndice número del bloque índice.
     * @param entradas     números de bloque de cada pedazo (-1 si la entrada está
     *                     vacía).
     * @throws IOException si falla la escritura.
     */
    private void escribirIndice(int bloqueIndice, int[] entradas) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(disco.getTamañoBloque());
        for (int entrada : entradas) {
            buffer.putInt(entrada);
        }
        disco.escribirBloque(bloqueIndice, buffer.array());
    }

    /**
     * Escribe el contenido en los bloques del índice.
     *
     * @param entradas  números de bloque de cada pedazo.
     * @param contenido contenido completo del archivo.
     * @throws IOException si falla la escritura.
     */
    private void escribirBloques(int[] entradas, byte[] contenido) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int cantidad = Math.ceilDiv(contenido.length, tamañoBloque);

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        for (int i = 0; i < cantidad; i++) {
            byte[] bloque = new byte[tamañoBloque];
            buffer.get(bloque, 0, Math.min(tamañoBloque, buffer.remaining()));
            disco.escribirBloque(entradas[i], bloque);
        }
    }
}
