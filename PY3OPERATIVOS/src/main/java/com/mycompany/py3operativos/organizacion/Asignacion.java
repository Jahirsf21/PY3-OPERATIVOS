/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.py3operativos.organizacion;

import com.mycompany.py3operativos.estructuras.FCB;
import java.io.IOException;

/**
 * Estrategia de asignación de bloques: guarda y lee el contenido de un archivo
 * en sus bloques.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public interface Asignacion {

    /**
     * Prepara los bloques de un archivo recién creado.
     *
     * @param fcb FCB del archivo nuevo.
     * @return true si se preparó, false si no hay espacio.
     * @throws IOException si falla la escritura.
     */
    boolean inicializar(FCB fcb) throws IOException;

    /**
     * Guarda el contenido completo del archivo.
     *
     * @param fcb       FCB del archivo.
     * @param contenido contenido completo del archivo.
     * @return true si se guardó, false si no hay espacio (el archivo queda como
     *         estaba).
     * @throws IOException si falla la lectura o la escritura.
     */
    boolean escribirContenido(FCB fcb, byte[] contenido) throws IOException;

    /**
     * Lee el contenido completo del archivo.
     *
     * @param fcb FCB del archivo.
     * @return contenido del archivo.
     * @throws IOException si falla la lectura.
     */
    byte[] leerContenido(FCB fcb) throws IOException;

    /**
     * Libera todos los bloques del archivo.
     *
     * @param fcb FCB del archivo.
     * @throws IOException si falla la lectura o la escritura.
     */
    void liberarBloques(FCB fcb) throws IOException;

    /**
     * Obtiene los bloques de datos del archivo, en orden.
     *
     * @param fcb FCB del archivo.
     * @return números de los bloques de datos.
     * @throws IOException si falla la lectura.
     */
    int[] obtenerBloques(FCB fcb) throws IOException;
}
