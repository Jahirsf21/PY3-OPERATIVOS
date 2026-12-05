/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Superbloque: datos del volumen, guardados en los bytes 512 a 1023 del disco.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class SuperBloque {

    private String firma;
    private String nombre;
    private int estrategia;
    private int tamañoBloque;
    private int cantidadBloques;
    private int cantidadFCB;
    private int inicioBitmapBloques;
    private int inicioBitmapFCB;
    private int inicioUsuarios;
    private int inicioGrupos;
    private int inicioTablaFCB;
    private int inicioDatos;

    /**
     * Crea el superbloque de un disco nuevo y calcula dónde empieza cada zona.
     *
     * @param nombre       nombre del sistema de archivos.
     * @param estrategia   0 = contigua, 1 = enlazada, 2 = indexada.
     * @param tamañoDisco  tamaño del disco en bytes.
     * @param tamañoBloque tamaño de bloque en bytes.
     */
    public SuperBloque(String nombre, int estrategia, long tamañoDisco, int tamañoBloque) {
        int tamañoMBRSuperBloque = 1024;
        int tamañoPromedioArchivo = 4096;
        int tamañoFCB = 64;
        int tamañoTablaUsuarios = 64 * 128; // 64 usuarios × 128 bytes por usuario
        int tamañoTablaGrupos = 128 * 32; // 128 grupos × 32 bytes por grupo

        this.firma = "FSND";
        this.nombre = nombre;
        this.estrategia = estrategia;
        this.tamañoBloque = tamañoBloque;

        this.cantidadBloques = (int) (tamañoDisco / tamañoBloque);
        this.cantidadFCB = (int) (tamañoDisco / tamañoPromedioArchivo);

        this.inicioBitmapBloques = Math.ceilDiv(tamañoMBRSuperBloque, tamañoBloque);
        this.inicioBitmapFCB = inicioBitmapBloques + Math.ceilDiv(cantidadBloques, 8 * tamañoBloque);
        this.inicioUsuarios = inicioBitmapFCB + Math.ceilDiv(cantidadFCB, 8 * tamañoBloque);
        this.inicioGrupos = inicioUsuarios + Math.ceilDiv(tamañoTablaUsuarios, tamañoBloque);
        this.inicioTablaFCB = inicioGrupos + Math.ceilDiv(tamañoTablaGrupos, tamañoBloque);
        this.inicioDatos = inicioTablaFCB + Math.ceilDiv(cantidadFCB * tamañoFCB, tamañoBloque);
    }

    /**
     * Crea el superbloque a partir de los 512 bytes leídos del disco.
     *
     * @param datos bytes 512 a 1023 del disco.
     */
    public SuperBloque(byte[] datos) {
        int tamañoFirma = 4;
        int tamañoNombre = 28;
        byte[] bytesFirma = new byte[tamañoFirma];
        byte[] bytesNombre = new byte[tamañoNombre];

        ByteBuffer buffer = ByteBuffer.wrap(datos);
        buffer.get(bytesFirma);
        buffer.get(bytesNombre);
        this.firma = new String(bytesFirma, StandardCharsets.US_ASCII);
        this.nombre = new String(bytesNombre, StandardCharsets.US_ASCII).trim();

        this.estrategia = buffer.getInt();
        this.tamañoBloque = buffer.getInt();
        this.cantidadBloques = buffer.getInt();
        this.cantidadFCB = buffer.getInt();
        this.inicioBitmapBloques = buffer.getInt();
        this.inicioBitmapFCB = buffer.getInt();
        this.inicioUsuarios = buffer.getInt();
        this.inicioGrupos = buffer.getInt();
        this.inicioTablaFCB = buffer.getInt();
        this.inicioDatos = buffer.getInt();
    }

    /**
     * Convierte el superbloque en los 512 bytes que se escriben en el disco.
     *
     * @return los 512 bytes del superbloque.
     */
    public byte[] serializar() {
        int tamañoSuperBloque = 512;
        int tamañoFirma = 4;
        int tamañoNombre = 28;

        ByteBuffer buffer = ByteBuffer.allocate(tamañoSuperBloque);
        buffer.put(firma.getBytes(StandardCharsets.US_ASCII));
        buffer.put(nombre.getBytes(StandardCharsets.US_ASCII));
        buffer.position(tamañoFirma + tamañoNombre);

        buffer.putInt(estrategia);
        buffer.putInt(tamañoBloque);
        buffer.putInt(cantidadBloques);
        buffer.putInt(cantidadFCB);
        buffer.putInt(inicioBitmapBloques);
        buffer.putInt(inicioBitmapFCB);
        buffer.putInt(inicioUsuarios);
        buffer.putInt(inicioGrupos);
        buffer.putInt(inicioTablaFCB);
        buffer.putInt(inicioDatos);
        return buffer.array();
    }

    /**
     * Obtiene la firma.
     *
     * @return firma del sistema de archivos.
     */
    public String getFirma() {
        return firma;
    }

    /**
     * Obtiene el nombre del sistema de archivos.
     *
     * @return nombre del sistema de archivos.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la estrategia de asignación.
     *
     * @return 0 contigua, 1 enlazada, 2 indexada.
     */
    public int getEstrategia() {
        return estrategia;
    }

    /**
     * Obtiene el tamaño de bloque.
     *
     * @return tamaño de bloque en bytes.
     */
    public int getTamañoBloque() {
        return tamañoBloque;
    }

    /**
     * Obtiene la cantidad de bloques.
     *
     * @return cantidad de bloques del disco.
     */
    public int getCantidadBloques() {
        return cantidadBloques;
    }

    /**
     * Obtiene la cantidad de FCB.
     *
     * @return cantidad de FCB de la tabla.
     */
    public int getCantidadFCB() {
        return cantidadFCB;
    }

    /**
     * Obtiene el bloque donde empieza el bitmap de bloques.
     *
     * @return número de bloque.
     */
    public int getInicioBitmapBloques() {
        return inicioBitmapBloques;
    }

    /**
     * Obtiene el bloque donde empieza el bitmap de FCB.
     *
     * @return número de bloque.
     */
    public int getInicioBitmapFCB() {
        return inicioBitmapFCB;
    }

    /**
     * Obtiene el bloque donde empieza la tabla de usuarios.
     *
     * @return número de bloque.
     */
    public int getInicioUsuarios() {
        return inicioUsuarios;
    }

    /**
     * Obtiene el bloque donde empieza la tabla de grupos.
     *
     * @return número de bloque.
     */
    public int getInicioGrupos() {
        return inicioGrupos;
    }

    /**
     * Obtiene el bloque donde empieza la tabla de FCB.
     *
     * @return número de bloque.
     */
    public int getInicioTablaFCB() {
        return inicioTablaFCB;
    }

    /**
     * Obtiene el bloque donde empieza la zona de datos.
     *
     * @return número de bloque.
     */
    public int getInicioDatos() {
        return inicioDatos;
    }
}
