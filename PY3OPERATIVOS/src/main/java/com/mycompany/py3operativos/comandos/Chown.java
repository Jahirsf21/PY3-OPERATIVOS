/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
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
     * Cambia el dueño de un archivo o directorio del directorio actual; solo lo
     * puede usar un usuario con privilegios.
     *
     * @param partes comando, nombre de usuario y nombre del archivo o directorio.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        if (partes.length < 3) {
            System.out.println("Error: uso: chown username filename");
            return;
        }
        if (sesion.getUsuarioActual().getGid() != 0) {
            System.out.println("Error: solo un usuario con privilegios puede cambiar el dueño.");
            return;
        }
        String nombreUsuario = partes[1];
        String nombre = partes[2];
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
        FCB fcb = sistema.getTablaFCB().leer(id);
        fcb.setUid(usuario.getUid());
        sistema.getTablaFCB().escribir(fcb);
    }
}
