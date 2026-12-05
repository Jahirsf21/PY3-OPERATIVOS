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
 * Asignación enlazada: cada bloque guarda su pedazo del archivo y el número del
 * bloque siguiente.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class AsignacionEnlazada implements Asignacion {

    private DiscoVirtual disco;
    private Bitmap bitmapBloques;
    private int inicioDatos;

    /**
     * Crea la asignación enlazada sobre la zona de datos del disco.
     *
     * @param disco         disco donde están los bloques.
     * @param bitmapBloques bitmap de bloques.
     * @param inicioDatos   bloque donde empieza la zona de datos.
     */
    public AsignacionEnlazada(DiscoVirtual disco, Bitmap bitmapBloques, int inicioDatos) {
        this.disco = disco;
        this.bitmapBloques = bitmapBloques;
        this.inicioDatos = inicioDatos;
    }

    @Override
    public boolean inicializar(FCB fcb) throws IOException {
        return true;
    }

    @Override
    public boolean escribirContenido(FCB fcb, byte[] contenido) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoPuntero = 4;
        int bloquesNecesarios = Math.ceilDiv(contenido.length, tamañoBloque - tamañoPuntero);
        int[] bloquesActuales = obtenerBloques(fcb);
        int cantidad = bloquesActuales.length;

        int bloquesLibres = disco.getCantidadBloques() - bitmapBloques.getOcupados();
        if (bloquesNecesarios - cantidad > bloquesLibres) {
            return false;
        }

        int[] bloques = new int[bloquesNecesarios];
        for (int i = 0; i < bloquesNecesarios; i++) {
            if (i < cantidad) {
                bloques[i] = bloquesActuales[i];
            } else {
                int nuevo = bitmapBloques.buscarLibres(1, inicioDatos);
                bitmapBloques.ocupar(nuevo, 1);
                bloques[i] = nuevo;
            }
        }
        for (int i = bloquesNecesarios; i < cantidad; i++) {
            bitmapBloques.liberar(bloquesActuales[i], 1);
        }
        escribirBloques(bloques, contenido);

        if (bloquesNecesarios == 0) {
            fcb.setBloqueInicio(-1);
            fcb.setBloqueFinal(-1);
        } else {
            fcb.setBloqueInicio(bloques[0]);
            fcb.setBloqueFinal(bloques[bloquesNecesarios - 1]);
        }
        fcb.setCantidadBloques(bloquesNecesarios);
        fcb.setTamaño(contenido.length);
        return true;
    }

    @Override
    public byte[] leerContenido(FCB fcb) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoPuntero = 4;
        int tamañoDatos = tamañoBloque - tamañoPuntero;
        byte[] contenido = new byte[fcb.getTamaño()];

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        int actual = fcb.getBloqueInicio();
        while (actual != -1) {
            byte[] bloque = disco.leerBloque(actual);
            buffer.put(bloque, 0, Math.min(tamañoDatos, buffer.remaining()));
            actual = ByteBuffer.wrap(bloque).getInt(tamañoDatos);
        }
        return contenido;
    }

    @Override
    public void liberarBloques(FCB fcb) throws IOException {
        for (int bloque : obtenerBloques(fcb)) {
            bitmapBloques.liberar(bloque, 1);
        }
        fcb.setBloqueInicio(-1);
        fcb.setBloqueFinal(-1);
        fcb.setCantidadBloques(0);
        fcb.setTamaño(0);
    }

    /**
     * Sigue los punteros desde el primer bloque y devuelve los bloques del archivo
     * en orden.
     *
     * @param fcb FCB del archivo.
     * @return números de bloque, del primero al último.
     * @throws IOException si falla la lectura.
     */
    private int[] obtenerBloques(FCB fcb) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoPuntero = 4;
        int[] bloques = new int[fcb.getCantidadBloques()];

        int actual = fcb.getBloqueInicio();
        for (int i = 0; i < bloques.length; i++) {
            bloques[i] = actual;
            byte[] bloque = disco.leerBloque(actual);
            actual = ByteBuffer.wrap(bloque).getInt(tamañoBloque - tamañoPuntero);
        }
        return bloques;
    }

    /**
     * Escribe en cada bloque su pedazo del contenido y el número del bloque
     * siguiente (-1 en el último).
     *
     * @param bloques   bloques del archivo, en orden.
     * @param contenido contenido completo del archivo.
     * @throws IOException si falla la escritura.
     */
    private void escribirBloques(int[] bloques, byte[] contenido) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoPuntero = 4;
        int tamañoDatos = tamañoBloque - tamañoPuntero;

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        for (int i = 0; i < bloques.length; i++) {
            int siguiente = -1;
            if (i + 1 < bloques.length) {
                siguiente = bloques[i + 1];
            }
            byte[] bloque = new byte[tamañoBloque];
            buffer.get(bloque, 0, Math.min(tamañoDatos, buffer.remaining()));
            ByteBuffer.wrap(bloque).putInt(tamañoDatos, siguiente);
            disco.escribirBloque(bloques[i], bloque);
        }
    }
}
