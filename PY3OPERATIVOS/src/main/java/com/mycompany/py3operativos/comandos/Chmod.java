/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.FCB;
import java.io.IOException;

/**
 * Comando chmod de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Chmod implements Comando {

    /**
     * Cambia los permisos del dueño y del grupo de un archivo o directorio del
     * directorio actual.
     *
     * @param partes comando, dos dígitos de permisos y nombre del archivo o
     *               directorio.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        if (partes.length < 3) {
            System.out.println("Error: uso: chmod 77 filename");
            return;
        }
        String permisos = partes[1];
        String nombre = partes[2];
        if (permisos.length() != 2 || permisos.charAt(0) < '0' || permisos.charAt(0) > '7'
                || permisos.charAt(1) < '0' || permisos.charAt(1) > '7') {
            System.out.println("Error: los permisos son dos dígitos del 0 al 7 (dueño y grupo), por ejemplo 75.");
            return;
        }
        SistemaArchivos sistema = sesion.getSistema();
        int id = sistema.getDirectorios().buscar(sesion.actualizarDirectorio(), nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return;
        }
        FCB fcb = sistema.getTablaFCB().leer(id);
        int uid = sesion.getUsuarioActual().getUid();
        if (uid != fcb.getUid() && uid != 0) {
            System.out.println("Error: solo el dueño de " + nombre + " puede cambiar sus permisos.");
            return;
        }
        fcb.setPermisosDueño(Character.getNumericValue(permisos.charAt(0)));
        fcb.setPermisosGrupo(Character.getNumericValue(permisos.charAt(1)));
        sistema.getTablaFCB().escribir(fcb);
    }
}
