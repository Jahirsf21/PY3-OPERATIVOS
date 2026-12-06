/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.ArchivoProceso;
import com.mycompany.py3operativos.estructuras.FCB;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Comando note de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Note implements Comando {

    /**
     * Edita un archivo existente del directorio actual; se sale con Ctrl+X y Enter.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        Scanner scanner = sesion.getScanner();
        if (partes.length < 2) {
            System.out.println("Error: uso: note filename");
            return;
        }
        String nombre = partes[1];
        ArchivoProceso archivo = sesion.abrirArchivo(nombre, 1);
        if (archivo == null) {
            return;
        }
        try {
            int id = archivo.getArchivo().getFcb().getId();
            FCB fcb = sistema.getTablaFCB().leer(id);
            String texto = new String(sistema.getAsignacion().leerContenido(fcb), StandardCharsets.UTF_8);
            ArrayList<String> lineas = new ArrayList<>();
            for (String linea : texto.split("\n")) {
                if (!texto.isEmpty()) {
                    lineas.add(linea);
                }
            }

            mostrarLineasArchivo(nombre, lineas);
            char teclaSalida = 24;
            boolean editando = true;
            while (editando && scanner.hasNextLine()) {
                String linea = scanner.nextLine();
                int posicion = linea.indexOf(teclaSalida);
                if (posicion != -1) {
                    if (posicion > 0) {
                        lineas.add(linea.substring(0, posicion));
                    }
                    editando = false;
                } else if (linea.trim().equals(":borrar")) {
                    if (!lineas.isEmpty()) {
                        lineas.remove(lineas.size() - 1);
                    }
                    mostrarLineasArchivo(nombre, lineas);
                } else if (linea.trim().equals(":limpiar")) {
                    lineas.clear();
                    mostrarLineasArchivo(nombre, lineas);
                } else {
                    lineas.add(linea);
                }
            }

            System.out.print("¿Guardar los cambios? (s/n): ");
            String respuesta = "n";
            if (scanner.hasNextLine()) {
                respuesta = scanner.nextLine().trim();
            }
            if (!respuesta.equalsIgnoreCase("s")) {
                System.out.println("Cambios descartados.");
                return;
            }
            String contenido = String.join("\n", lineas);
            if (!lineas.isEmpty()) {
                contenido = contenido + "\n";
            }
            fcb = sistema.getTablaFCB().leer(id);
            if (!sistema.getAsignacion().escribirContenido(fcb, contenido.getBytes(StandardCharsets.UTF_8))) {
                System.out.println("Error: no hay espacio suficiente; el archivo no cambió.");
                return;
            }
            fcb.setFechaModificacion(System.currentTimeMillis());
            sistema.getTablaFCB().escribir(fcb);
            System.out.println("Archivo guardado.");
        } finally {
            sesion.cerrarArchivo(archivo);
        }
    }

    /**
     * Muestra el texto que se está editando en note.
     *
     * @param nombre nombre del archivo.
     * @param lineas líneas del texto.
     */
    private void mostrarLineasArchivo(String nombre, ArrayList<String> lineas) {
        System.out.println("--- " + nombre + " ---");
        for (String linea : lineas) {
            System.out.println(linea);
        }
        System.out.println("---");
        System.out.println("Ctrl+X y Enter para salir; :borrar quita la última línea; :limpiar borra todo.");
    }
}
