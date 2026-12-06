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
 * Comando su de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Su implements Comando {

    /**
     * Cambia al usuario indicado (root si no se indica) después de pedir su
     * contraseña.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        String nombre = "root";
        if (partes.length > 1) {
            nombre = partes[1];
        }
        Usuario usuario = sistema.getTablaUsuarios().buscar(nombre);
        if (usuario == null) {
            System.out.println("Error: el usuario " + nombre + " no existe.");
            return;
        }
        String contraseña = sesion.leerContraseña("Contraseña: ");
        if (!usuario.verificarContraseña(contraseña)) {
            System.out.println("Error: contraseña incorrecta.");
            return;
        }
        sesion.cambiarUsuario(usuario);
    }
}
