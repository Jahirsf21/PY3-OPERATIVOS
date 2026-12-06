/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * Comando format de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Format implements Comando {

    /**
     * Crea un disco nuevo con los datos que pide al usuario, lo monta y entra como
     * root.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        Scanner scanner = sesion.getScanner();
        String ruta = solicitarArchivo(partes, scanner);
        if (ruta == null) {
            return;
        }
        String nombre = solicitarNombreFS(scanner);
        int tamañoMB = solicitarTamañoMB(scanner);
        int tamañoBloque = solicitarTamañoBloque(scanner);
        int estrategia = solicitarEstrategia(scanner);
        String contraseña = sesion.solicitarContraseñaNueva();

        if (sesion.getSistema() != null) {
            sesion.getSistema().desmontar();
            sesion.setSistema(null);
        }
        SistemaArchivos nuevo = new SistemaArchivos();
        nuevo.formatear(ruta, nombre, tamañoMB, tamañoBloque, estrategia, contraseña);
        sesion.setSistema(nuevo);
        sesion.cambiarUsuario(nuevo.getTablaUsuarios().leer(0));

        String[] estrategias = { "secuencial", "lista", "índice" };
        System.out.println("Disco " + ruta + " creado: " + tamañoMB + " MB, bloques de " + tamañoBloque
                + " B, asignación " + estrategias[estrategia] + ".");
    }

    /**
     * Solicita el nombre del archivo .fs y confirma si se reemplaza uno existente.
     *
     * @param partes  comando y, opcionalmente, el nombre del archivo .fs.
     * @param scanner lector de la terminal.
     * @return ruta del archivo, o null si se cancela.
     */
    private String solicitarArchivo(String[] partes, Scanner scanner) {
        String ruta;
        if (partes.length > 1) {
            ruta = partes[1];
        } else {
            System.out.print("Nombre del archivo (.fs): ");
            ruta = scanner.nextLine().trim();
        }
        if (!ruta.endsWith(".fs")) {
            System.out.println("Error: la extensión debe ser .fs");
            return null;
        }
        if (new File(ruta).exists()) {
            System.out.print("El archivo ya existe. ¿Reemplazarlo? (s/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
                System.out.println("Formato cancelado.");
                return null;
            }
        }
        return ruta;
    }

    /**
     * Solicita el nombre del sistema de archivos.
     *
     * @param scanner lector de la terminal.
     * @return nombre del sistema de archivos.
     */
    private String solicitarNombreFS(Scanner scanner) {
        int tamañoNombre = 28;
        String nombre = "";
        while (nombre.isEmpty()) {
            System.out.print("Nombre del sistema de archivos [miFS]: ");
            nombre = scanner.nextLine().trim();
            if (nombre.isEmpty()) {
                nombre = "miFS";
            }
            for (char letra : nombre.toCharArray()) {
                if (letra > 127) {
                    nombre = "";
                }
            }
            if (nombre.isEmpty() || nombre.length() > tamañoNombre) {
                System.out.println("Error: el nombre debe tener hasta 28 caracteres, sin tildes ni ñ.");
                nombre = "";
            }
        }
        return nombre;
    }

    /**
     * Solicita el tamaño del disco.
     *
     * @param scanner lector de la terminal.
     * @return tamaño en MB.
     */
    private int solicitarTamañoMB(Scanner scanner) {
        int tamañoMB = 0;
        while (tamañoMB < 1) {
            System.out.print("Tamaño del disco en MB: ");
            try {
                tamañoMB = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                tamañoMB = 0;
            }
            if (tamañoMB < 1) {
                System.out.println("Error: escriba un número entero de MB, mayor o igual a 1.");
            }
        }
        return tamañoMB;
    }

    /**
     * Solicita el tamaño de bloque.
     *
     * @param scanner lector de la terminal.
     * @return tamaño de bloque en bytes.
     */
    private int solicitarTamañoBloque(Scanner scanner) {
        int tamañoBloque = 0;
        while (tamañoBloque == 0) {
            System.out.print("Tamaño de bloque en bytes [512]: ");
            String texto = scanner.nextLine().trim();
            int valor = 512;
            if (!texto.isEmpty()) {
                try {
                    valor = Integer.parseInt(texto);
                } catch (NumberFormatException e) {
                    valor = 0;
                }
            }
            if (valor <= 0 || valor % 512 != 0) {
                System.out.println("Error: el tamaño de bloque debe ser múltiplo de 512.");
            } else if (Integer.bitCount(valor) != 1) {
                System.out.println("Error: el tamaño de bloque debe ser potencia de 2.");
            } else if (valor > 4096) {
                System.out.println("Error: el tamaño de bloque debe ser como máximo 4096.");
            } else {
                tamañoBloque = valor;
            }
        }
        return tamañoBloque;
    }

    /**
     * Solicita la estrategia de asignación.
     *
     * @param scanner lector de la terminal.
     * @return 0 = contigua, 1 = enlazada, 2 = indexada.
     */
    private int solicitarEstrategia(Scanner scanner) {
        int estrategia = -1;
        while (estrategia == -1) {
            System.out.print("Estrategia de asignación (1 = secuencial, 2 = lista, 3 = índice): ");
            switch (scanner.nextLine().trim()) {
                case "1" ->
                    estrategia = 0;
                case "2" ->
                    estrategia = 1;
                case "3" ->
                    estrategia = 2;
                default ->
                    System.out.println("Error: escriba 1, 2 o 3.");
            }
        }
        return estrategia;
    }
}
