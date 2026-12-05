/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import com.mycompany.py3operativos.disco.DiscoVirtual;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Tabla de FCB: lee, escribe, crea y elimina los FCB guardados en el disco.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class TablaFCB {

    private DiscoVirtual disco;
    private int inicioTablaFCB;
    private Bitmap bitmapFCB;

    /**
     * Crea la tabla de FCB sobre su zona del disco.
     *
     * @param disco          disco donde está la tabla.
     * @param inicioTablaFCB bloque donde empieza la tabla.
     * @param bitmapFCB      bitmap que indica qué FCB están ocupados.
     */
    public TablaFCB(DiscoVirtual disco, int inicioTablaFCB, Bitmap bitmapFCB) {
        this.disco = disco;
        this.inicioTablaFCB = inicioTablaFCB;
        this.bitmapFCB = bitmapFCB;
    }

    /**
     * Lee un FCB del disco.
     *
     * @param id número del FCB.
     * @return el FCB leído.
     * @throws IOException si falla la lectura.
     */
    public FCB leer(int id) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoFCB = 64;
        int bloque = inicioTablaFCB + id * tamañoFCB / tamañoBloque;
        int posicion = id * tamañoFCB % tamañoBloque;

        byte[] datosBloque = disco.leerBloque(bloque);
        byte[] datos = new byte[tamañoFCB];
        ByteBuffer.wrap(datosBloque).get(posicion, datos);
        return new FCB(datos);
    }

    /**
     * Escribe un FCB en el disco sin tocar los demás FCB de su bloque.
     *
     * @param fcb FCB que se escribe.
     * @throws IOException si falla la lectura o la escritura.
     */
    public void escribir(FCB fcb) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoFCB = 64;
        int bloque = inicioTablaFCB + fcb.getId() * tamañoFCB / tamañoBloque;
        int posicion = fcb.getId() * tamañoFCB % tamañoBloque;

        byte[] datosBloque = disco.leerBloque(bloque);
        ByteBuffer.wrap(datosBloque).put(posicion, fcb.serializar());
        disco.escribirBloque(bloque, datosBloque);
    }

    /**
     * Crea un FCB nuevo en el primer lugar libre de la tabla.
     *
     * @param tipo          1 = archivo, 2 = directorio.
     * @param uid           usuario dueño.
     * @param gid           grupo.
     * @param permisosDueño permisos del dueño (0 a 7).
     * @param permisosGrupo permisos del grupo (0 a 7).
     * @return el FCB creado, o null si no hay FCB libres.
     * @throws IOException si falla la escritura.
     */
    public FCB crear(int tipo, int uid, int gid, int permisosDueño, int permisosGrupo) throws IOException {
        int id = bitmapFCB.buscarLibres(1, 0);
        if (id == -1) {
            return null;
        }
        bitmapFCB.ocupar(id, 1);
        FCB fcb = new FCB(id, tipo, uid, gid, permisosDueño, permisosGrupo);
        escribir(fcb);
        return fcb;
    }

    /**
     * Libera un FCB y deja sus 64 bytes en cero.
     *
     * @param id número del FCB.
     * @throws IOException si falla la lectura o la escritura.
     */
    public void eliminar(int id) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoFCB = 64;
        int bloque = inicioTablaFCB + id * tamañoFCB / tamañoBloque;
        int posicion = id * tamañoFCB % tamañoBloque;

        bitmapFCB.liberar(id, 1);
        byte[] datosBloque = disco.leerBloque(bloque);
        ByteBuffer.wrap(datosBloque).put(posicion, new byte[tamañoFCB]);
        disco.escribirBloque(bloque, datosBloque);
    }
}
