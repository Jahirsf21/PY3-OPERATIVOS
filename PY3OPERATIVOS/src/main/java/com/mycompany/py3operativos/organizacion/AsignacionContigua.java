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
 * Asignación contigua: cada archivo ocupa bloques seguidos desde su bloque de
 * inicio.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class AsignacionContigua implements Asignacion {

    private DiscoVirtual disco;
    private Bitmap bitmapBloques;
    private int inicioDatos;

    /**
     * Crea la asignación contigua.
     *
     * @param disco         disco donde están los bloques.
     * @param bitmapBloques bitmap de bloques.
     * @param inicioDatos   bloque donde empieza la zona de datos.
     */
    public AsignacionContigua(DiscoVirtual disco, Bitmap bitmapBloques, int inicioDatos) {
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
        int bloquesNecesarios = Math.ceilDiv(contenido.length, tamañoBloque);
        int inicio = fcb.getBloqueInicio();
        int cantidad = fcb.getCantidadBloques();

        if (bloquesNecesarios <= cantidad) {
            escribirBloques(inicio, contenido);
            if (bloquesNecesarios < cantidad) {
                bitmapBloques.liberar(inicio + bloquesNecesarios, cantidad - bloquesNecesarios);
            }
            if (bloquesNecesarios == 0) {
                inicio = -1;
            }
        } else {
            if (cantidad > 0) {
                bitmapBloques.liberar(inicio, cantidad);
            }
            int nuevoInicio = bitmapBloques.buscarLibres(bloquesNecesarios, inicioDatos);
            if (nuevoInicio == -1) {
                if (cantidad > 0) {
                    bitmapBloques.ocupar(inicio, cantidad);
                }
                return false;
            }
            bitmapBloques.ocupar(nuevoInicio, bloquesNecesarios);
            escribirBloques(nuevoInicio, contenido);
            inicio = nuevoInicio;
        }

        fcb.setBloqueInicio(inicio);
        fcb.setCantidadBloques(bloquesNecesarios);
        fcb.setTamaño(contenido.length);
        return true;
    }

    @Override
    public byte[] leerContenido(FCB fcb) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        byte[] contenido = new byte[fcb.getTamaño()];

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        for (int i = 0; i < fcb.getCantidadBloques(); i++) {
            byte[] bloque = disco.leerBloque(fcb.getBloqueInicio() + i);
            buffer.put(bloque, 0, Math.min(tamañoBloque, buffer.remaining()));
        }
        return contenido;
    }

    @Override
    public void liberarBloques(FCB fcb) throws IOException {
        if (fcb.getCantidadBloques() > 0) {
            bitmapBloques.liberar(fcb.getBloqueInicio(), fcb.getCantidadBloques());
        }
        fcb.setBloqueInicio(-1);
        fcb.setCantidadBloques(0);
        fcb.setTamaño(0);
    }

    @Override
    public int[] obtenerBloques(FCB fcb) throws IOException {
        int[] bloques = new int[fcb.getCantidadBloques()];
        for (int i = 0; i < bloques.length; i++) {
            bloques[i] = fcb.getBloqueInicio() + i;
        }
        return bloques;
    }

    /**
     * Escribe el contenido en bloques seguidos.
     *
     * @param inicio    primer bloque donde se escribe.
     * @param contenido contenido completo del archivo.
     * @throws IOException si falla la escritura.
     */
    private void escribirBloques(int inicio, byte[] contenido) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int cantidad = Math.ceilDiv(contenido.length, tamañoBloque);

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        for (int i = 0; i < cantidad; i++) {
            byte[] bloque = new byte[tamañoBloque];
            buffer.get(bloque, 0, Math.min(tamañoBloque, buffer.remaining()));
            disco.escribirBloque(inicio + i, bloque);
        }
    }
}
