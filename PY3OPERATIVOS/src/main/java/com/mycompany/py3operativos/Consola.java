/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import java.util.Scanner;

/**
 * Consola interactiva de comandos del sistema de archivos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Consola {

    private String nombreUsuario;
    private String nombreDisco;
    private String rutaActual;
    private boolean discoCargado = false;

    /**
     * Muestra el prompt: {@code usuario@disco:ruta> } si hay disco cargado, o
     * {@code > } si no.
     */
    private void mostrarPrompt() {
        if (discoCargado) {
            System.out.printf("%s@%s:%s> ", nombreUsuario, nombreDisco, rutaActual);
        } else {
            System.out.print("> ");
        }
    }

    /**
     * Indica si un comando necesita un disco cargado.
     *
     * @param comando nombre del comando.
     * @return {@code true} si necesita un disco cargado.
     */
    private boolean requiereDisco(String comando) {
        return switch (comando) {
            case "useradd", "groupadd", "passwd", "su", "whoami", "pwd", "mkdir", "rm", "mv", "ls", "cd", "whereis",
                    "ln", "touch", "cat", "less", "chown", "chgrp", "chmod", "viewFilesOpen", "viewFCB", "infoFS",
                    "note" ->
                true;
            default ->
                false;
        };
    }

    /**
     * Lee y ejecuta comandos hasta recibir {@code exit}.
     */
    public void iniciar() {
        Scanner scanner = new Scanner(System.in);
        boolean enEjecucion = true;
        while (enEjecucion) {
            mostrarPrompt();
            if (!scanner.hasNextLine()) {
                break;
            }
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                continue;
            }
            String[] partes = entrada.split("\\s+");
            String comando = partes[0];
            if (!discoCargado && requiereDisco(comando)) {
                System.out.println("Error: no hay un disco cargado.");
                continue;
            }
            switch (comando) {
                case "exit" ->
                    enEjecucion = false;
                case "format" -> {
                }
                case "useradd" -> {
                }
                case "groupadd" -> {
                }
                case "passwd" -> {
                }
                case "su" -> {
                }
                case "whoami" -> {
                }
                case "pwd" -> {
                }
                case "mkdir" -> {
                }
                case "rm" -> {
                }
                case "mv" -> {
                }
                case "ls" -> {
                }
                case "clear" -> {
                }
                case "cd" -> {
                }
                case "whereis" -> {
                }
                case "ln" -> {
                }
                case "touch" -> {
                }
                case "cat" -> {
                }
                case "less" -> {
                }
                case "chown" -> {
                }
                case "chgrp" -> {
                }
                case "chmod" -> {
                }
                case "viewFilesOpen" -> {
                }
                case "viewFCB" -> {
                }
                case "infoFS" -> {
                }

                case "note" -> {
                }
                default ->
                    System.out.println("\"" + comando + "\" no se reconoce como un comando interno.");
            }
        }
        scanner.close();
    }

    /**
     * Establece el usuario activo.
     *
     * @param nombreUsuario nombre del usuario.
     */
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    /**
     * Establece el disco actual.
     *
     * @param nombreDisco nombre o ruta del disco.
     */
    public void setNombreDisco(String nombreDisco) {
        this.nombreDisco = nombreDisco;
    }

    /**
     * Marca que hay un disco cargado.
     */
    public void setDiscoCargado() {
        this.discoCargado = true;
    }

    /**
     * Establece el directorio actual.
     *
     * @param rutaActual ruta del directorio actual.
     */
    public void setRutaActual(String rutaActual) {
        this.rutaActual = rutaActual;
    }

}
