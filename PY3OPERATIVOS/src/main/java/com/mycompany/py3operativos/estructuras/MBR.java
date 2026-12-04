/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Registro de arranque maestro: ocupa los bytes 0 a 511 del disco.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class MBR {

    private int primerSector;
    private String firma;

    /**
     * Crea el MBR de un disco nuevo, con el sistema de archivos desde el sector 1.
     */
    public MBR() {
        this.primerSector = 1;
        this.firma = "MBRND";
    }

    /**
     * Crea el MBR a partir de los 512 bytes leídos del disco.
     *
     * @param datos bytes 0 a 511 del disco.
     */
    public MBR(byte[] datos) {
        int tamañoMBR = 512;
        int posicionPrimerSector = 454;
        int posicionFirma = 507;
        int largoFirma = 5;
        if (datos.length != tamañoMBR) {
            throw new IllegalArgumentException("El MBR debe medir " + tamañoMBR + " bytes.");
        }
        ByteBuffer buffer = ByteBuffer.wrap(datos);
        this.primerSector = buffer.getInt(posicionPrimerSector);
        this.firma = new String(datos, posicionFirma, largoFirma, StandardCharsets.US_ASCII);
    }

    /**
     * Convierte el MBR en los 512 bytes que se escriben en el disco.
     *
     * @return los 512 bytes del MBR.
     */
    public byte[] serializar() {
        int tamañoMBR = 512;
        int posicionPrimerSector = 454;
        int posicionFirma = 507;
        ByteBuffer buffer = ByteBuffer.allocate(tamañoMBR);
        buffer.putInt(posicionPrimerSector, primerSector);
        buffer.put(posicionFirma, firma.getBytes(StandardCharsets.US_ASCII));
        return buffer.array();
    }

    /**
     * Obtiene el sector donde empieza el sistema de archivos.
     *
     * @return número de sector de 512 bytes.
     */
    public int getPrimerSector() {
        return primerSector;
    }

    /**
     * Obtiene la firma del MBR.
     *
     * @return texto de los bytes 507 a 511.
     */
    public String getFirma() {
        return firma;
    }
}
