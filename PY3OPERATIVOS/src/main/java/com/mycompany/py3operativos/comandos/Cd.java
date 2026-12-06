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
 * Comando cd de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Cd implements Comando {

    /**
     * Cambia el directorio actual; sin ruta vuelve al HOME del usuario.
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
            sesion.cambiarUsuario(usuarioActual);
            return;
        }
        FCB destino = sistema.getDirectorios().resolverRuta(partes[1], directorioActual);
        if (destino == null) {
            System.out.println("Error: " + partes[1] + " no existe.");
            return;
        }
        if (destino.getTipo() != 2) {
            System.out.println("Error: " + partes[1] + " no es un directorio.");
            return;
        }
        if (!sesion.tienePermiso(destino, 1)) {
            System.out.println("Error: no tiene permiso para entrar a " + partes[1] + ".");
            return;
        }
        sesion.setDirectorioActual(destino);
    }
}
