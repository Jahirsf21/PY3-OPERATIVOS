/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;

/**
 * Comando passwd de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Passwd implements Comando {

    /**
     * Cambia la contraseña de un usuario: la propia, o la de cualquiera si tiene
     * privilegios.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        Usuario usuarioActual = sesion.getUsuarioActual();
        if (partes.length < 2) {
            System.out.println("Error: uso: passwd username");
            return;
        }
        String nombre = partes[1];
        Usuario usuario = sistema.getTablaUsuarios().buscar(nombre);
        if (usuario == null) {
            System.out.println("Error: el usuario " + nombre + " no existe.");
            return;
        }
        if (usuario.getUid() != usuarioActual.getUid() && usuarioActual.getGid() != 0) {
            System.out.println("Error: solo un usuario con privilegios puede cambiar la contraseña de otro usuario.");
            return;
        }
        usuario.setContraseña(sesion.solicitarContraseñaNueva());
        sistema.getTablaUsuarios().escribir(usuario);
        if (usuario.getUid() == usuarioActual.getUid()) {
            sesion.setUsuarioActual(usuario);
        }
        System.out.println("Contraseña de " + nombre + " cambiada.");
    }
}
