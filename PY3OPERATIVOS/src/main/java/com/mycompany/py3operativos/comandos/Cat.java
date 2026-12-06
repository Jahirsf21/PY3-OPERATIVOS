/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.estructuras.ArchivoProceso;
import java.io.IOException;

/**
 * Comando cat de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Cat implements Comando {

    /**
     * Abre un archivo del directorio actual, muestra su contenido y lo cierra.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: cat filename");
            return;
        }
        ArchivoProceso archivo = sesion.abrirArchivo(partes[1], 0);
        if (archivo == null) {
            return;
        }
        sesion.mostrarContenido(archivo);
        sesion.cerrarArchivo(archivo);
    }
}
