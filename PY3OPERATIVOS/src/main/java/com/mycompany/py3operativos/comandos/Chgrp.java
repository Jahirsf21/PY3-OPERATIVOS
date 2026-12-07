/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.EntradaDirectorio;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.Grupo;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;

/**
 * Comando chgrp de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Chgrp implements Comando {

    /**
     * Cambia el grupo de un archivo o directorio del directorio actual; con -R
     * también el de todo lo que tiene adentro. Lo puede usar el dueño o un
     * usuario con privilegios.
     *
     * @param partes comando, -R opcional, nombre del grupo y nombre del archivo o
     *               directorio.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        boolean recursivo = (partes.length > 1 && partes[1].equals("-R"));
        int inicio = 1;
        if (recursivo) {
            inicio = 2;
        }
        if (partes.length < inicio + 2) {
            System.out.println("Error: uso: chgrp [-R] groupname filename | directory");
            return;
        }
        String nombreGrupo = partes[inicio];
        String nombre = partes[inicio + 1];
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
        cambiarGrupo(sesion, sistema.getTablaFCB().leer(id), nombre, grupo.getGid(), recursivo);
    }

    /**
     * Cambia el grupo de un archivo o directorio y, si es recursivo, el de todo
     * lo que tiene adentro; salta con un error lo que no es del usuario.
     *
     * @param sesion    sesión de la terminal.
     * @param fcb       FCB del archivo o directorio.
     * @param ruta      ruta que se muestra en los errores.
     * @param gid       grupo nuevo.
     * @param recursivo si se entra en los subdirectorios.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void cambiarGrupo(Sesion sesion, FCB fcb, String ruta, int gid, boolean recursivo) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        Usuario usuarioActual = sesion.getUsuarioActual();
        if (usuarioActual.getUid() != fcb.getUid() && usuarioActual.getGid() != 0) {
            System.out.println(
                    "Error: solo el dueño de " + ruta + " o un usuario con privilegios puede cambiar su grupo.");
        } else {
            fcb.setGid(gid);
            sistema.getTablaFCB().escribir(fcb);
        }
        if (!recursivo || fcb.getTipo() != 2) {
            return;
        }
        for (EntradaDirectorio entrada : sistema.getDirectorios().leerEntradas(fcb)) {
            String nombre = entrada.getNombre();
            if (nombre.equals(".") || nombre.equals("..")) {
                continue;
            }
            cambiarGrupo(sesion, sistema.getTablaFCB().leer(entrada.getIdFCB()), ruta + "/" + nombre, gid, true);
        }
    }
}
