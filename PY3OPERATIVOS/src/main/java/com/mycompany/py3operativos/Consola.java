/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import com.mycompany.py3operativos.comandos.Cat;
import com.mycompany.py3operativos.comandos.Cd;
import com.mycompany.py3operativos.comandos.Chgrp;
import com.mycompany.py3operativos.comandos.Chmod;
import com.mycompany.py3operativos.comandos.Chown;
import com.mycompany.py3operativos.comandos.Clear;
import com.mycompany.py3operativos.comandos.Comando;
import com.mycompany.py3operativos.comandos.Format;
import com.mycompany.py3operativos.comandos.Groupadd;
import com.mycompany.py3operativos.comandos.InfoFS;
import com.mycompany.py3operativos.comandos.Less;
import com.mycompany.py3operativos.comandos.Ln;
import com.mycompany.py3operativos.comandos.Ls;
import com.mycompany.py3operativos.comandos.Mkdir;
import com.mycompany.py3operativos.comandos.Mv;
import com.mycompany.py3operativos.comandos.Note;
import com.mycompany.py3operativos.comandos.Passwd;
import com.mycompany.py3operativos.comandos.Pwd;
import com.mycompany.py3operativos.comandos.Rm;
import com.mycompany.py3operativos.comandos.Su;
import com.mycompany.py3operativos.comandos.Touch;
import com.mycompany.py3operativos.comandos.Useradd;
import com.mycompany.py3operativos.comandos.ViewFCB;
import com.mycompany.py3operativos.comandos.ViewFilesOpen;
import com.mycompany.py3operativos.comandos.Whereis;
import com.mycompany.py3operativos.comandos.Whoami;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Consola interactiva de comandos del sistema de archivos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Consola {

    private Sesion sesion;
    private HashMap<String, Comando> comandos;

    /**
     * Crea la consola sin disco cargado y registra los comandos.
     */
    public Consola() {
        this.sesion = new Sesion(new Scanner(System.in));
        this.comandos = new HashMap<>();
        comandos.put("format", new Format());
        comandos.put("useradd", new Useradd());
        comandos.put("groupadd", new Groupadd());
        comandos.put("passwd", new Passwd());
        comandos.put("su", new Su());
        comandos.put("whoami", new Whoami());
        comandos.put("pwd", new Pwd());
        comandos.put("mkdir", new Mkdir());
        comandos.put("rm", new Rm());
        comandos.put("mv", new Mv());
        comandos.put("ls", new Ls());
        comandos.put("clear", new Clear());
        comandos.put("cd", new Cd());
        comandos.put("whereis", new Whereis());
        comandos.put("ln", new Ln());
        comandos.put("touch", new Touch());
        comandos.put("cat", new Cat());
        comandos.put("less", new Less());
        comandos.put("chown", new Chown());
        comandos.put("chgrp", new Chgrp());
        comandos.put("chmod", new Chmod());
        comandos.put("viewFilesOpen", new ViewFilesOpen());
        comandos.put("viewFCB", new ViewFCB());
        comandos.put("infoFS", new InfoFS());
        comandos.put("note", new Note());
    }

    /**
     * Monta un disco existente.
     *
     * @param ruta ruta del archivo .fs.
     * @return true si el disco es válido y quedó montado.
     */
    public boolean cargarDisco(String ruta) {
        try {
            SistemaArchivos nuevo = new SistemaArchivos();
            if (!nuevo.montar(ruta)) {
                System.out.println("Error: el disco no tiene un sistema de archivos válido.");
                return false;
            }
            sesion.setSistema(nuevo);
            return true;
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Pide usuario y contraseña (3 intentos) y entra en el HOME del usuario.
     *
     * @return true si el usuario entró.
     */
    public boolean iniciarSesion() {
        int intentos = 3;
        try {
            for (int i = 0; i < intentos; i++) {
                System.out.print("Usuario: ");
                String nombre = sesion.getScanner().nextLine().trim();
                String contraseña = sesion.leerContraseña("Contraseña: ");
                Usuario usuario = sesion.getSistema().getTablaUsuarios().buscar(nombre);
                if (usuario != null && usuario.verificarContraseña(contraseña)) {
                    sesion.cambiarUsuario(usuario);
                    return true;
                }
                System.out.println("Usuario o contraseña incorrectos.");
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Lee y ejecuta comandos hasta recibir {@code exit}.
     */
    public void iniciar() {
        Scanner scanner = sesion.getScanner();
        boolean enEjecucion = true;
        while (enEjecucion) {
            try {
                if (sesion.getSistema() != null) {
                    sesion.actualizarDirectorio();
                }
                mostrarPrompt();
                if (!scanner.hasNextLine()) {
                    break;
                }
                String entrada = scanner.nextLine().trim();
                if (entrada.isEmpty()) {
                    continue;
                }
                String[] partes = entrada.split("\\s+");
                String nombre = partes[0];
                if (sesion.getSistema() == null && requiereDisco(nombre)) {
                    System.out.println("Error: no hay un disco cargado.");
                    continue;
                }
                if (nombre.equals("exit")) {
                    enEjecucion = false;
                    continue;
                }
                Comando comando = comandos.get(nombre);
                if (comando == null) {
                    System.out.println("\"" + nombre + "\" no se reconoce como un comando interno.");
                } else {
                    comando.ejecutar(partes, sesion);
                }
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        try {
            if (sesion.getSistema() != null) {
                sesion.getSistema().desmontar();
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        scanner.close();
    }

    /**
     * Muestra el prompt: {@code usuario@nombreFS:ruta> } si hay disco cargado, o
     * {@code > } si no.
     *
     * @throws IOException si falla la lectura.
     */
    private void mostrarPrompt() throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        if (sistema != null) {
            String ruta = sistema.getDirectorios().obtenerRuta(sesion.getDirectorioActual());
            String nombreFS = sistema.getSuperBloque().getNombre();
            System.out.print(sesion.getUsuarioActual().getNombreUsuario() + "@" + nombreFS + ":" + ruta + "> ");
        } else {
            System.out.print("> ");
        }
    }

    /**
     * Indica si un comando necesita un disco cargado.
     *
     * @param comando nombre del comando.
     * @return {@code true} si necesita un disco cargado.
     */
    private boolean requiereDisco(String comando) {
        return switch (comando) {
            case "useradd", "groupadd", "passwd", "su", "whoami", "pwd", "mkdir", "rm", "mv", "ls", "cd", "whereis",
                    "ln", "touch", "cat", "less", "chown", "chgrp", "chmod", "viewFilesOpen", "viewFCB",
                    "infoFS",
                    "note" ->
                true;
            default ->
                false;
        };
    }
}
