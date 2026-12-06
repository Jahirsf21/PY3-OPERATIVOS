/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import java.io.IOException;

/**
 * Comando rm de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Rm implements Comando {

    /**
     * Borra un archivo o un directorio vacío del directorio actual.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        FCB directorioActual = sesion.getDirectorioActual();
        if (partes.length < 2) {
            System.out.println("Error: uso: rm filename | directory");
            return;
        }
        String nombre = partes[1];
        if (nombre.equals(".") || nombre.equals("..")) {
            System.out.println("Error: no se puede borrar " + nombre);
            return;
        }
        if (!sesion.tienePermiso(sesion.actualizarDirectorio(), 2)) {
            System.out.println("Error: no tiene permiso para modificar este directorio.");
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sesion.actualizarDirectorio();
        int id = directorios.buscar(directorioActual, nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return;
        }
        if (sistema.getArchivosAbiertos().buscar(id) != null) {
            System.out.println("Error: " + nombre + " está abierto.");
            return;
        }
        FCB fcb = sistema.getTablaFCB().leer(id);
        if (fcb.getTipo() == 2 && directorios.leerEntradas(fcb).size() > 2) {
            System.out.println("Error: " + nombre + " no está vacío (use rm -R).");
            return;
        }

        directorios.eliminarEntrada(directorioActual, nombre);
        fcb.setCantidadReferencias(fcb.getCantidadReferencias() - 1);
        if (fcb.getCantidadReferencias() == 0) {
            sistema.getAsignacion().liberarBloques(fcb);
            sistema.getTablaFCB().eliminar(id);
        } else {
            sistema.getTablaFCB().escribir(fcb);
        }
    }
}
