/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Grupo de usuarios, guardado en 32 bytes de la tabla de grupos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Grupo {

    private int gid;
    private String nombre;

    /**
     * Crea un grupo nuevo.
     *
     * @param gid    número del grupo en la tabla.
     * @param nombre nombre del grupo (hasta 28 caracteres ASCII).
     */
    public Grupo(int gid, String nombre) {
        this.gid = gid;
        this.nombre = nombre;
    }

    /**
     * Crea el grupo a partir de los 32 bytes leídos de la tabla de grupos.
     *
     * @param datos los 32 bytes del grupo.
     */
    public Grupo(byte[] datos) {
        int tamañoNombre = 28;
        byte[] bytesNombre = new byte[tamañoNombre];

        ByteBuffer buffer = ByteBuffer.wrap(datos);
        this.gid = buffer.getInt();
        buffer.get(bytesNombre);
        this.nombre = new String(bytesNombre, StandardCharsets.US_ASCII).trim();
    }

    /**
     * Convierte el grupo en los 32 bytes que se guardan en la tabla de grupos.
     *
     * @return los 32 bytes del grupo.
     */
    public byte[] serializar() {
        int tamañoGrupo = 32;

        ByteBuffer buffer = ByteBuffer.allocate(tamañoGrupo);
        buffer.putInt(gid);
        buffer.put(nombre.getBytes(StandardCharsets.US_ASCII));
        return buffer.array();
    }

    /**
     * Obtiene el número del grupo.
     *
     * @return gid.
     */
    public int getGid() {
        return gid;
    }

    /**
     * Obtiene el nombre del grupo.
     *
     * @return nombre del grupo.
     */
    public String getNombre() {
        return nombre;
    }
}
