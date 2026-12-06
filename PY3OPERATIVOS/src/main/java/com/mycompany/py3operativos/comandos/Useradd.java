/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import com.mycompany.py3operativos.estructuras.Grupo;
import com.mycompany.py3operativos.estructuras.TablaGrupos;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Comando useradd de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Useradd implements Comando {

    /**
     * Crea un usuario con su grupo y su HOME; solo lo puede usar un usuario con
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
        Scanner scanner = sesion.getScanner();
        if (partes.length < 2) {
            System.out.println("Error: uso: useradd username");
            return;
        }
        if (usuarioActual.getGid() != 0) {
            System.out.println("Error: solo un usuario con privilegios puede crear usuarios.");
            return;
        }
        String nombreUsuario = partes[1];
        GestorDirectorios directorios = sistema.getDirectorios();
        if (!directorios.validarNombre(nombreUsuario)) {
            System.out.println("Error: el nombre de usuario debe tener hasta 28 caracteres, sin tildes, ñ ni /.");
            return;
        }
        if (sistema.getTablaUsuarios().buscar(nombreUsuario) != null) {
            System.out.println("Error: el usuario " + nombreUsuario + " ya existe.");
            return;
        }

        String nombreCompleto = solicitarNombreCompleto(scanner);
        String contraseña = sesion.solicitarContraseñaNueva();
        int gid = solicitarGrupo(nombreUsuario, sesion);
        if (gid == -1) {
            System.out.println("Error: la tabla de grupos está llena.");
            return;
        }
        Usuario usuario = sistema.getTablaUsuarios().crear(nombreUsuario, nombreCompleto, contraseña, gid);
        if (usuario == null) {
            System.out.println("Error: la tabla de usuarios está llena.");
            return;
        }

        FCB raiz = sistema.getTablaFCB().leer(0);
        FCB user = directorios.resolverRuta("/user", raiz);
        FCB home = directorios.crearDirectorio(user, nombreUsuario, usuario.getUid(), gid, 7, 5);
        String grupo = sistema.getTablaGrupos().leer(gid).getNombre();
        if (home == null) {
            System.out.println(
                    "Usuario " + nombreUsuario + " creado (grupo " + grupo + "), pero no se pudo crear su HOME.");
        } else {
            System.out.println(
                    "Usuario " + nombreUsuario + " creado (grupo " + grupo + ", HOME /user/" + nombreUsuario + ").");
        }
    }

    /**
     * Solicita el nombre completo de un usuario.
     *
     * @param scanner lector de la terminal.
     * @return nombre completo.
     */
    private String solicitarNombreCompleto(Scanner scanner) {
        int tamañoNombreCompleto = 60;
        String nombre = "";
        while (nombre.isEmpty()) {
            System.out.print("Nombre completo: ");
            nombre = scanner.nextLine().trim();
            int largo = nombre.getBytes(StandardCharsets.UTF_8).length;
            if (largo == 0 || largo > tamañoNombreCompleto) {
                System.out.println(
                        "Error: el nombre completo debe tener entre 1 y 60 caracteres (tildes y ñ cuentan como 2).");
                nombre = "";
            }
        }
        return nombre;
    }

    /**
     * Solicita el grupo principal de un usuario nuevo; con Enter usa un grupo con
     * su nombre.
     *
     * @param nombreUsuario nombre del usuario nuevo.
     * @param sesion        sesión de la terminal.
     * @return gid del grupo, o -1 si hay que crearlo y la tabla de grupos está
     *         llena.
     * @throws IOException si falla la lectura o la escritura.
     */
    private int solicitarGrupo(String nombreUsuario, Sesion sesion) throws IOException {
        Scanner scanner = sesion.getScanner();
        SistemaArchivos sistema = sesion.getSistema();
        TablaGrupos tablaGrupos = sistema.getTablaGrupos();
        Grupo grupo = null;
        while (grupo == null) {
            System.out.print("Grupo [" + nombreUsuario + "]: ");
            String nombre = scanner.nextLine().trim();
            if (nombre.isEmpty()) {
                grupo = tablaGrupos.buscar(nombreUsuario);
                if (grupo == null) {
                    grupo = tablaGrupos.crear(nombreUsuario);
                    if (grupo == null) {
                        return -1;
                    }
                }
            } else {
                grupo = tablaGrupos.buscar(nombre);
                if (grupo == null) {
                    System.out.println("Error: el grupo " + nombre + " no existe.");
                }
            }
        }
        return grupo.getGid();
    }
}
