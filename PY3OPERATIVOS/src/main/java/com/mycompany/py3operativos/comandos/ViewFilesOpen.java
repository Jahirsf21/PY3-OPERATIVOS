/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.ArchivoAbierto;
import java.util.ArrayList;

/**
 * Comando viewFilesOpen de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class ViewFilesOpen implements Comando {

    /**
     * Muestra los archivos abiertos de la tabla del sistema.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) {
        SistemaArchivos sistema = sesion.getSistema();
        ArrayList<ArchivoAbierto> archivos = sistema.getArchivosAbiertos().getArchivos();
        System.out.println("Total de archivos abiertos: " + archivos.size());
        for (ArchivoAbierto archivo : archivos) {
            String aperturas = archivo.getCantidadAperturas() + " aperturas";
            if (archivo.getCantidadAperturas() == 1) {
                aperturas = "1 apertura";
            }
            System.out.println("  " + archivo.getRuta() + " (" + aperturas + ")");
        }
    }
}
