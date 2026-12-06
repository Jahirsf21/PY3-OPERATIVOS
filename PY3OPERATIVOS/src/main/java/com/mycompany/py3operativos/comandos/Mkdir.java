/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;

/**
 * Comando mkdir de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Mkdir implements Comando {

    /**
     * Crea uno o varios directorios dentro del directorio actual; si uno falla,
     * sigue con los demás.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        Usuario usuarioActual = sesion.getUsuarioActual();
        FCB directorioActual = sesion.getDirectorioActual();
        if (partes.length < 2) {
            System.out.println("Error: uso: mkdir name1 name2 ...");
            return;
        }
        if (!sesion.tienePermiso(sesion.actualizarDirectorio(), 2)) {
            System.out.println("Error: no tiene permiso para modificar este directorio.");
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        for (int i = 1; i < partes.length; i++) {
            String nombre = partes[i];
            directorioActual = sesion.actualizarDirectorio();
            if (!directorios.validarNombre(nombre)) {
                System.out.println(
                        "Error: " + nombre + " no es un nombre válido (hasta 28 caracteres, sin tildes, ñ ni /).");
            } else if (directorios.buscar(directorioActual, nombre) != -1) {
                System.out.println("Error: " + nombre + " ya existe.");
            } else if (directorios.crearDirectorio(directorioActual, nombre, usuarioActual.getUid(),
                    usuarioActual.getGid(), 7, 5) == null) {
                System.out.println("Error: no hay espacio para crear " + nombre + ".");
            }
        }
    }
}
