/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import com.mycompany.py3operativos.disco.DiscoVirtual;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Tabla de grupos: lee, crea y busca los grupos guardados en el disco.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class TablaGrupos {

    private DiscoVirtual disco;
    private int inicioGrupos;

    /**
     * Crea la tabla de grupos.
     *
     * @param disco        disco donde está la tabla.
     * @param inicioGrupos bloque donde empieza la tabla.
     */
    public TablaGrupos(DiscoVirtual disco, int inicioGrupos) {
        this.disco = disco;
        this.inicioGrupos = inicioGrupos;
    }

    /**
     * Lee un grupo del disco.
     *
     * @param gid número del grupo.
     * @return el grupo, o null si ese lugar está libre.
     * @throws IOException si falla la lectura.
     */
    public Grupo leer(int gid) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoGrupo = 32;
        int posicionNombre = 4;
        int bloque = inicioGrupos + gid * tamañoGrupo / tamañoBloque;
        int posicion = gid * tamañoGrupo % tamañoBloque;

        byte[] datosBloque = disco.leerBloque(bloque);
        byte[] datos = new byte[tamañoGrupo];
        ByteBuffer.wrap(datosBloque).get(posicion, datos);
        if (datos[posicionNombre] == 0) {
            return null;
        }
        return new Grupo(datos);
    }

    /**
     * Crea un grupo nuevo.
     *
     * @param nombre nombre del grupo.
     * @return el grupo creado, o null si la tabla está llena.
     * @throws IOException si falla la lectura o la escritura.
     */
    public Grupo crear(String nombre) throws IOException {
        int cantidadGrupos = 128;
        for (int gid = 0; gid < cantidadGrupos; gid++) {
            if (leer(gid) == null) {
                Grupo grupo = new Grupo(gid, nombre);
                escribir(grupo);
                return grupo;
            }
        }
        return null;
    }

    /**
     * Busca un grupo por su nombre.
     *
     * @param nombre nombre del grupo que se busca.
     * @return el grupo, o null si no existe.
     * @throws IOException si falla la lectura.
     */
    public Grupo buscar(String nombre) throws IOException {
        int cantidadGrupos = 128;
        for (int gid = 0; gid < cantidadGrupos; gid++) {
            Grupo grupo = leer(gid);
            if (grupo != null && grupo.getNombre().equals(nombre)) {
                return grupo;
            }
        }
        return null;
    }

    /**
     * Escribe un grupo en el disco.
     *
     * @param grupo grupo que se escribe.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void escribir(Grupo grupo) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoGrupo = 32;
        int bloque = inicioGrupos + grupo.getGid() * tamañoGrupo / tamañoBloque;
        int posicion = grupo.getGid() * tamañoGrupo % tamañoBloque;

        byte[] datosBloque = disco.leerBloque(bloque);
        ByteBuffer.wrap(datosBloque).put(posicion, grupo.serializar());
        disco.escribirBloque(bloque, datosBloque);
    }
}
