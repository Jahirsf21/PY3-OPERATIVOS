/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.estructuras.ArchivoProceso;
import java.io.IOException;
import java.util.Scanner;

/**
 * Comando less de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Less implements Comando {

    /**
     * Abre un archivo del directorio actual, muestra su contenido y lo cierra
     * cuando se escribe q.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        Scanner scanner = sesion.getScanner();
        if (partes.length < 2) {
            System.out.println("Error: uso: less filename");
            return;
        }
        ArchivoProceso archivo = sesion.abrirArchivo(partes[1], 0);
        if (archivo == null) {
            return;
        }
        sesion.mostrarContenido(archivo);
        String opcion = "";
        while (!opcion.equals("q")) {
            System.out.print("(END):");
            if (!scanner.hasNextLine()) {
                break;
            }
            opcion = scanner.nextLine().trim();
        }
        sesion.cerrarArchivo(archivo);
    }
}
