/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.py3operativos;

import java.io.File;

/**
 * Punto de entrada de la aplicación del sistema de archivos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Main {

    /**
     * Inicia la consola, opcionalmente con un disco {@code .fs} recibido como
     * argumento.
     *
     * @param args nombre o ruta del disco {@code .fs} (opcional).
     */
    public static void main(String[] args) {
        Consola consola = new Consola();
        switch (args.length) {
            case 0 ->
                consola.iniciar();
            case 1 -> {
                String nombreDisco = args[0];
                if (!nombreDisco.endsWith(".fs")) {
                    System.out.println("Error: La extensión debe ser .fs");
                    return;
                }
                File disco = new File(nombreDisco);
                if (!disco.isFile()) {
                    System.out.println("Error: El disco no existe.");
                    return;
                }
                if (consola.cargarDisco(nombreDisco) && !consola.iniciarSesion()) {
                    return;
                }
                consola.iniciar();
            }
            default ->
                System.out.println("Error: Cantidad de argumentos inválida.");
        }
    }
}
