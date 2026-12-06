/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.Grupo;
import com.mycompany.py3operativos.estructuras.TablaGrupos;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;

/**
 * Comando groupadd de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Groupadd implements Comando {

    /**
     * Crea un grupo; solo lo puede usar un usuario con privilegios.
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
            System.out.println("Error: uso: groupadd group_name");
            return;
        }
        if (usuarioActual.getGid() != 0) {
            System.out.println("Error: solo un usuario con privilegios puede crear grupos.");
            return;
        }
        String nombre = partes[1];
        if (!sistema.getDirectorios().validarNombre(nombre)) {
            System.out.println("Error: el nombre del grupo debe tener hasta 28 caracteres, sin tildes, ñ ni /.");
            return;
        }
        TablaGrupos tablaGrupos = sistema.getTablaGrupos();
        if (tablaGrupos.buscar(nombre) != null) {
            System.out.println("Error: el grupo " + nombre + " ya existe.");
            return;
        }
        Grupo grupo = tablaGrupos.crear(nombre);
        if (grupo == null) {
            System.out.println("Error: la tabla de grupos está llena.");
            return;
        }
        System.out.println("Grupo " + nombre + " creado (gid " + grupo.getGid() + ").");
    }
}
