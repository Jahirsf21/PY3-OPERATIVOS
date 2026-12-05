/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import com.mycompany.py3operativos.estructuras.MBR;
import com.mycompany.py3operativos.estructuras.SuperBloque;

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

    /**
     * Verifica la firma FSND, la estrategia, el tamaño de bloque, que el disco
     * mida lo que dice el superbloque y que las zonas estén en orden.
     *
     * @param superBloque superbloque leído del disco.
     * @param tamañoDisco tamaño real del archivo {@code .fs} en bytes.
     * @return true si el superbloque es válido.
     */
    public boolean validarSuperBloque(SuperBloque superBloque, long tamañoDisco) {
        int bloque = superBloque.getTamañoBloque();
        boolean firmaValida = superBloque.getFirma().equals("FSND");
        boolean estrategiaValida = superBloque.getEstrategia() >= 0 && superBloque.getEstrategia() <= 2;
        boolean bloqueValido = bloque == 512 || bloque == 1024 || bloque == 2048 || bloque == 4096;
        boolean tamañoValido = (long) superBloque.getCantidadBloques() * bloque == tamañoDisco;
        boolean zonasOrdenadas = 0 < superBloque.getInicioBitmapBloques()
                && superBloque.getInicioBitmapBloques() < superBloque.getInicioBitmapFCB()
                && superBloque.getInicioBitmapFCB() < superBloque.getInicioUsuarios()
                && superBloque.getInicioUsuarios() < superBloque.getInicioGrupos()
                && superBloque.getInicioGrupos() < superBloque.getInicioTablaFCB()
                && superBloque.getInicioTablaFCB() < superBloque.getInicioDatos()
                && superBloque.getInicioDatos() < superBloque.getCantidadBloques();
        return firmaValida && estrategiaValida && bloqueValido && tamañoValido && zonasOrdenadas;
    }

    /*
     * public static boolean validarSistemaArchivos (String nombreDisco) {
     *
     * }
     */
}