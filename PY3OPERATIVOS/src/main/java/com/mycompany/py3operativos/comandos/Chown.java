/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.EntradaDirectorio;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;

/**
 * Comando chown de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Chown implements Comando {

    /**
     * Cambia el dueño de un archivo o directorio del directorio actual; con -R
     * también el de todo lo que tiene adentro. Solo lo puede usar un usuario con
     * privilegios.
     *
     * @param partes comando, -R opcional, nombre de usuario y nombre del archivo o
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
            System.out.println("Error: uso: chown [-R] username filename | directory");
            return;
        }
        if (sesion.getUsuarioActual().getGid() != 0) {
            System.out.println("Error: solo un usuario con privilegios puede cambiar el dueño.");
            return;
        }
        String nombreUsuario = partes[inicio];
        String nombre = partes[inicio + 1];
        SistemaArchivos sistema = sesion.getSistema();
        Usuario usuario = sistema.getTablaUsuarios().buscar(nombreUsuario);
        if (usuario == null) {
            System.out.println("Error: el usuario " + nombreUsuario + " no existe.");
            return;
        }
        int id = sistema.getDirectorios().buscar(sesion.actualizarDirectorio(), nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return;
        }
        cambiarDueño(sistema, sistema.getTablaFCB().leer(id), usuario.getUid(), recursivo);
    }

    /**
     * Cambia el dueño de un archivo o directorio y, si es recursivo, el de todo
     * lo que tiene adentro.
     *
     * @param sistema   sistema de archivos montado.
     * @param fcb       FCB del archivo o directorio.
     * @param uid       usuario nuevo.
     * @param recursivo si se entra en los subdirectorios.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void cambiarDueño(SistemaArchivos sistema, FCB fcb, int uid, boolean recursivo) throws IOException {
        fcb.setUid(uid);
        sistema.getTablaFCB().escribir(fcb);
        if (!recursivo || fcb.getTipo() != 2) {
            return;
        }
        for (EntradaDirectorio entrada : sistema.getDirectorios().leerEntradas(fcb)) {
            String nombre = entrada.getNombre();
            if (nombre.equals(".") || nombre.equals("..")) {
                continue;
            }
            cambiarDueño(sistema, sistema.getTablaFCB().leer(entrada.getIdFCB()), uid, true);
        }
    }
}
