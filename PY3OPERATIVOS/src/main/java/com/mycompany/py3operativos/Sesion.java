/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import com.mycompany.py3operativos.estructuras.ArchivoAbierto;
import com.mycompany.py3operativos.estructuras.ArchivoProceso;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.Console;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Sesión de una terminal: sistema de archivos montado, usuario y directorio
 * actuales y archivos abiertos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Sesion {

    private Scanner scanner;
    private SistemaArchivos sistema;
    private Usuario usuarioActual;
    private FCB directorioActual;
    private ArrayList<ArchivoProceso> archivosAbiertos;

    /**
     * Crea una sesión sin disco cargado.
     *
     * @param scanner lector de la terminal.
     */
    public Sesion(Scanner scanner) {
        this.scanner = scanner;
        this.archivosAbiertos = new ArrayList<>();
    }

    /**
     * Vuelve a leer del disco el FCB del directorio actual.
     *
     * @return FCB del directorio actual.
     * @throws IOException si falla la lectura.
     */
    public FCB actualizarDirectorio() throws IOException {
        directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
        return directorioActual;
    }

    /**
     * Indica si el usuario actual tiene un permiso sobre un archivo o directorio;
     * root siempre lo tiene y los demás
     * usuarios solo pueden entrar y listar directorios.
     *
     * @param fcb     FCB del archivo o directorio.
     * @param permiso 4 = leer, 2 = escribir, 1 = ejecutar.
     * @return true si tiene el permiso.
     */
    public boolean tienePermiso(FCB fcb, int permiso) {
        if (usuarioActual.getUid() == 0) {
            return true;
        }
        int permisos = 0;
        if (usuarioActual.getUid() == fcb.getUid()) {
            permisos = fcb.getPermisosDueño();
        } else if (usuarioActual.getGid() == fcb.getGid()) {
            permisos = fcb.getPermisosGrupo();
        } else if (fcb.getTipo() == 2) {
            permisos = 5;
        }
        return (permisos & permiso) != 0;
    }

    /**
     * Cambia el usuario actual y lo deja en su HOME (o en la raíz si no tiene).
     *
     * @param usuario usuario que entra.
     * @throws IOException si falla la lectura.
     */
    public void cambiarUsuario(Usuario usuario) throws IOException {
        FCB raiz = sistema.getTablaFCB().leer(0);
        FCB home = sistema.getDirectorios().resolverRuta("/user/" + usuario.getNombreUsuario(), raiz);
        usuarioActual = usuario;
        directorioActual = home;
        if (home == null) {
            directorioActual = raiz;
        }
    }

    /**
     * Lee una contraseña sin mostrarla si hay una terminal, o visible si no la hay.
     *
     * @param mensaje texto que se muestra antes de leer.
     * @return la contraseña escrita.
     */
    public String leerContraseña(String mensaje) {
        Console terminal = System.console();
        if (terminal != null && terminal.isTerminal()) {
            char[] contraseña = terminal.readPassword(mensaje);
            if (contraseña == null) {
                return "";
            }
            return new String(contraseña);
        }
        System.out.print(mensaje);
        return scanner.nextLine();
    }

    /**
     * Solicita una contraseña nueva y su confirmación.
     *
     * @return la contraseña.
     */
    public String solicitarContraseñaNueva() {
        int tamañoContraseña = 32;
        String contraseña = "";
        while (contraseña.isEmpty()) {
            String primera = leerContraseña("Contraseña: ");
            String confirmacion = leerContraseña("Confirme la contraseña: ");
            int largo = primera.getBytes(StandardCharsets.UTF_8).length;
            if (largo == 0 || largo > tamañoContraseña) {
                System.out.println("Error: la contraseña debe tener entre 1 y 32 bytes.");
            } else if (!primera.equals(confirmacion)) {
                System.out.println("Error: las contraseñas no coinciden.");
            } else {
                contraseña = primera;
            }
        }
        return contraseña;
    }

    /**
     * Abre un archivo del directorio actual en la tabla del sistema y en la de esta
     * terminal.
     *
     * @param nombre nombre del archivo.
     * @param modo   0 = lectura, 1 = escritura.
     * @return la entrada de esta terminal, o null si no se pudo abrir.
     * @throws IOException si falla la lectura.
     */
    public ArchivoProceso abrirArchivo(String nombre, int modo) throws IOException {
        GestorDirectorios directorios = sistema.getDirectorios();
        actualizarDirectorio();
        int id = directorios.buscar(directorioActual, nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return null;
        }
        FCB fcb = sistema.getTablaFCB().leer(id);
        if (fcb.getTipo() != 1) {
            System.out.println("Error: " + nombre + " no es un archivo.");
            return null;
        }
        if (!tienePermiso(fcb, 4) || (modo == 1 && !tienePermiso(fcb, 2))) {
            System.out.println("Error: no tiene permisos sobre " + nombre + ".");
            return null;
        }
        String rutaDirectorio = directorios.obtenerRuta(directorioActual);
        String ruta = rutaDirectorio + "/" + nombre;
        if (rutaDirectorio.equals("/")) {
            ruta = "/" + nombre;
        }
        ArchivoAbierto abierto = sistema.getArchivosAbiertos().abrir(fcb, ruta);
        ArchivoProceso archivo = new ArchivoProceso(abierto, modo);
        archivosAbiertos.add(archivo);
        return archivo;
    }

    /**
     * Cierra un archivo en la tabla de esta terminal y en la del sistema.
     *
     * @param archivo entrada de esta terminal.
     */
    public void cerrarArchivo(ArchivoProceso archivo) {
        archivosAbiertos.remove(archivo);
        sistema.getArchivosAbiertos().cerrar(archivo.getArchivo().getFcb().getId());
    }

    /**
     * Muestra el contenido de un archivo abierto y actualiza su fecha de acceso.
     *
     * @param archivo entrada de esta terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    public void mostrarContenido(ArchivoProceso archivo) throws IOException {
        FCB fcb = sistema.getTablaFCB().leer(archivo.getArchivo().getFcb().getId());
        byte[] contenido = sistema.getAsignacion().leerContenido(fcb);
        String texto = new String(contenido, StandardCharsets.UTF_8);
        System.out.print(texto);
        if (!texto.isEmpty() && !texto.endsWith("\n")) {
            System.out.println();
        }
        archivo.setPuntero(contenido.length);
        fcb.setFechaAcceso(System.currentTimeMillis());
        sistema.getTablaFCB().escribir(fcb);
    }

    /**
     * Obtiene el lector de la terminal.
     *
     * @return lector de la terminal.
     */
    public Scanner getScanner() {
        return scanner;
    }

    /**
     * Obtiene el sistema de archivos montado.
     *
     * @return sistema de archivos, o null si no hay disco cargado.
     */
    public SistemaArchivos getSistema() {
        return sistema;
    }

    /**
     * Cambia el sistema de archivos montado.
     *
     * @param sistema sistema de archivos, o null si no hay disco cargado.
     */
    public void setSistema(SistemaArchivos sistema) {
        this.sistema = sistema;
    }

    /**
     * Obtiene el usuario actual.
     *
     * @return usuario actual.
     */
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    /**
     * Cambia el usuario actual.
     *
     * @param usuarioActual usuario actual.
     */
    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }

    /**
     * Obtiene el directorio actual.
     *
     * @return FCB del directorio actual.
     */
    public FCB getDirectorioActual() {
        return directorioActual;
    }

    /**
     * Cambia el directorio actual.
     *
     * @param directorioActual FCB del directorio actual.
     */
    public void setDirectorioActual(FCB directorioActual) {
        this.directorioActual = directorioActual;
    }
}
