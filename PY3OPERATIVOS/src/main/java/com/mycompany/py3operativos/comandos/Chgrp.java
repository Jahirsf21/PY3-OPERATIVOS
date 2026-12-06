/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.Grupo;
import java.io.IOException;

/**
 * Comando chgrp de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Chgrp implements Comando {

    /**
     * Cambia el grupo de un archivo o directorio del directorio actual; lo puede
     * usar el dueño o un usuario con
     * privilegios.
     *
     * @param partes comando, nombre del grupo y nombre del archivo o directorio.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        if (partes.length < 3) {
            System.out.println("Error: uso: chgrp groupname filename");
            return;
        }
        String nombreGrupo = partes[1];
        String nombre = partes[2];
        SistemaArchivos sistema = sesion.getSistema();
        Grupo grupo = sistema.getTablaGrupos().buscar(nombreGrupo);
        if (grupo == null) {
            System.out.println("Error: el grupo " + nombreGrupo + " no existe.");
            return;
        }
        int id = sistema.getDirectorios().buscar(sesion.actualizarDirectorio(), nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return;
        }
        FCB fcb = sistema.getTablaFCB().leer(id);
        if (sesion.getUsuarioActual().getUid() != fcb.getUid() && sesion.getUsuarioActual().getGid() != 0) {
            System.out.println(
                    "Error: solo el dueño de " + nombre + " o un usuario con privilegios puede cambiar su grupo.");
            return;
        }
        fcb.setGid(grupo.getGid());
        sistema.getTablaFCB().escribir(fcb);
    }
}
