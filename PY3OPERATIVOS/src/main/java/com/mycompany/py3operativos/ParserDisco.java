/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import com.mycompany.py3operativos.estructuras.MBR;

/**
 * Valida la estructura de los discos {@code .fs}.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class ParserDisco {

    /**
     * Verifica que el MBR tenga la firma MBRND.
     *
     * @param mbr MBR leído del disco.
     * @return true si la firma es válida.
     */
    public boolean validarMBR(MBR mbr) {
        return mbr.getFirma().equals("MBRND");
    }

    /*
     * public static boolean validarSistemaArchivos (String nombreDisco) {
     *
     * }
     */
}