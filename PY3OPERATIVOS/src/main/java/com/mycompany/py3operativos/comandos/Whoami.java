/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.estructuras.Usuario;

/**
 * Comando whoami de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Whoami implements Comando {

    /**
     * Muestra el nombre de usuario y el nombre completo del usuario actual.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) {
        Usuario usuarioActual = sesion.getUsuarioActual();
        System.out.println("username: " + usuarioActual.getNombreUsuario());
        System.out.println("Full name: " + usuarioActual.getNombreCompleto());
    }
}
