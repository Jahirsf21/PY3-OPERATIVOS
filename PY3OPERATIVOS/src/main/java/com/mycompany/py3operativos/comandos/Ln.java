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
 * Comando ln de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Ln implements Comando {

    /**
     * Crea en el directorio actual un enlace a un archivo existente, si el usuario
     * tiene permiso de lectura sobre él.
     *
     * @param partes comando, nombre del enlace y ruta del archivo.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        if (partes.length < 3) {
            System.out.println("Error: uso: ln filename /ruta/del/archivo");
            return;
        }
        String nombre = partes[1];
        String ruta = partes[2];
        SistemaArchivos sistema = sesion.getSistema();
        GestorDirectorios directorios = sistema.getDirectorios();
        FCB directorioActual = sesion.actualizarDirectorio();

        FCB archivo = directorios.resolverRuta(ruta, directorioActual);
        if (archivo == null) {
            System.out.println("Error: " + ruta + " no existe.");
            return;
        }
        if (archivo.getTipo() != 1) {
            System.out.println("Error: solo se pueden enlazar archivos.");
            return;
        }
        if (!sesion.tienePermiso(archivo, 4)) {
            System.out.println("Error: no tiene permisos sobre " + ruta + ".");
            return;
        }
        if (!sesion.tienePermiso(directorioActual, 2)) {
            System.out.println("Error: no tiene permiso para modificar este directorio.");
            return;
        }
        if (!directorios.validarNombre(nombre)) {
            System.out
                    .println("Error: " + nombre + " no es un nombre válido (hasta 28 caracteres, sin tildes, ñ ni /).");
            return;
        }
        if (directorios.buscar(directorioActual, nombre) != -1) {
            System.out.println("Error: " + nombre + " ya existe.");
            return;
        }
        if (!directorios.agregarEntrada(directorioActual, nombre, archivo.getId())) {
            System.out.println("Error: no hay espacio para crear " + nombre + ".");
            return;
        }
        archivo.setCantidadReferencias(archivo.getCantidadReferencias() + 1);
        sistema.getTablaFCB().escribir(archivo);
        System.out.println("Enlace creado: " + nombre + " -> " + ruta);
    }
}
