/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import com.mycompany.py3operativos.estructuras.ArchivoAbierto;
import com.mycompany.py3operativos.estructuras.ArchivoProceso;
import com.mycompany.py3operativos.estructuras.EntradaDirectorio;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import com.mycompany.py3operativos.estructuras.Grupo;
import com.mycompany.py3operativos.estructuras.SuperBloque;
import com.mycompany.py3operativos.estructuras.TablaGrupos;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.Console;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Consola interactiva de comandos del sistema de archivos.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Consola {

    private Scanner scanner;
    private SistemaArchivos sistema;
    private Usuario usuarioActual;
    private FCB directorioActual;
    private ArrayList<ArchivoProceso> archivosAbiertos;

    /**
     * Crea la consola sin disco cargado.
     */
    public Consola() {
        this.scanner = new Scanner(System.in);
        this.archivosAbiertos = new ArrayList<>();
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
            sistema = nuevo;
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
                String nombre = scanner.nextLine().trim();
                String contraseña = leerContraseña("Contraseña: ");
                Usuario usuario = sistema.getTablaUsuarios().buscar(nombre);
                if (usuario != null && usuario.verificarContraseña(contraseña)) {
                    cambiarUsuario(usuario);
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
        boolean enEjecucion = true;
        while (enEjecucion) {
            try {
                if (sistema != null) {
                    directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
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
                String comando = partes[0];
                if (sistema == null && requiereDisco(comando)) {
                    System.out.println("Error: no hay un disco cargado.");
                    continue;
                }
                switch (comando) {
                    case "format" ->
                        format(partes);
                    case "exit" ->
                        enEjecucion = false;
                    case "useradd" ->
                        useradd(partes);
                    case "groupadd" ->
                        groupadd(partes);
                    case "passwd" ->
                        passwd(partes);
                    case "su" ->
                        su(partes);
                    case "whoami" ->
                        whoami();
                    case "pwd" ->
                        pwd();
                    case "mkdir" ->
                        mkdir(partes);
                    case "rm" ->
                        rm(partes);
                    case "mv" ->
                        mv(partes);
                    case "ls" ->
                        ls();
                    case "clear" ->
                        clear();
                    case "cd" ->
                        cd(partes);
                    case "whereis" -> {
                    }
                    case "ln" -> {
                    }
                    case "touch" ->
                        touch(partes);
                    case "cat" ->
                        cat(partes);
                    case "less" ->
                        less(partes);
                    case "chown" -> {
                    }
                    case "chgrp" -> {
                    }
                    case "chmod" -> {
                    }
                    case "viewFilesOpen" ->
                        viewFilesOpen();
                    case "viewFCB" ->
                        viewFCB(partes);
                    case "infoFS" ->
                        infoFS();
                    case "note" ->
                        note(partes);
                    default ->
                        System.out.println("\"" + comando + "\" no se reconoce como un comando interno.");
                }
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        try {
            if (sistema != null) {
                sistema.desmontar();
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
        scanner.close();
    }

    /**
     * Crea un disco nuevo con los datos que pide al usuario, lo monta y entra como
     * root.
     *
     * @param partes comando y, opcionalmente, el nombre del archivo .fs.
     * @throws IOException si falla la creación del disco.
     */
    private void format(String[] partes) throws IOException {
        String ruta = solicitarArchivo(partes);
        if (ruta == null) {
            return;
        }
        String nombre = solicitarNombreFS();
        int tamañoMB = solicitarTamañoMB();
        int tamañoBloque = solicitarTamañoBloque();
        int estrategia = solicitarEstrategia();
        String contraseña = solicitarContraseñaNueva();

        if (sistema != null) {
            sistema.desmontar();
            sistema = null;
        }
        SistemaArchivos nuevo = new SistemaArchivos();
        nuevo.formatear(ruta, nombre, tamañoMB, tamañoBloque, estrategia, contraseña);
        sistema = nuevo;
        cambiarUsuario(sistema.getTablaUsuarios().leer(0));

        String[] estrategias = { "secuencial", "lista", "índice" };
        System.out.println("Disco " + ruta + " creado: " + tamañoMB + " MB, bloques de " + tamañoBloque
                + " B, asignación " + estrategias[estrategia] + ".");
    }

    /**
     * Crea un usuario con su grupo y su HOME; solo lo puede usar un usuario con
     * privilegios.
     *
     * @param partes comando y nombre de usuario.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void useradd(String[] partes) throws IOException {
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

        String nombreCompleto = solicitarNombreCompleto();
        String contraseña = solicitarContraseñaNueva();
        int gid = solicitarGrupo(nombreUsuario);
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
     * Crea un grupo; solo lo puede usar un usuario con privilegios.
     *
     * @param partes comando y nombre del grupo.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void groupadd(String[] partes) throws IOException {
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

    /**
     * Cambia la contraseña de un usuario: la propia, o la de cualquiera si tiene
     * privilegios.
     *
     * @param partes comando y nombre de usuario.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void passwd(String[] partes) throws IOException {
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
        usuario.setContraseña(solicitarContraseñaNueva());
        sistema.getTablaUsuarios().escribir(usuario);
        if (usuario.getUid() == usuarioActual.getUid()) {
            usuarioActual = usuario;
        }
        System.out.println("Contraseña de " + nombre + " cambiada.");
    }

    /**
     * Cambia al usuario indicado (root si no se indica) después de pedir su
     * contraseña.
     *
     * @param partes comando y, opcionalmente, el nombre de usuario.
     * @throws IOException si falla la lectura.
     */
    private void su(String[] partes) throws IOException {
        String nombre = "root";
        if (partes.length > 1) {
            nombre = partes[1];
        }
        Usuario usuario = sistema.getTablaUsuarios().buscar(nombre);
        if (usuario == null) {
            System.out.println("Error: el usuario " + nombre + " no existe.");
            return;
        }
        String contraseña = leerContraseña("Contraseña: ");
        if (!usuario.verificarContraseña(contraseña)) {
            System.out.println("Error: contraseña incorrecta.");
            return;
        }
        cambiarUsuario(usuario);
    }

    /**
     * Muestra el nombre de usuario y el nombre completo del usuario actual.
     */
    private void whoami() {
        System.out.println("username: " + usuarioActual.getNombreUsuario());
        System.out.println("Full name: " + usuarioActual.getNombreCompleto());
    }

    /**
     * Muestra la ruta del directorio actual.
     *
     * @throws IOException si falla la lectura.
     */
    private void pwd() throws IOException {
        System.out.println(sistema.getDirectorios().obtenerRuta(directorioActual));
    }

    /**
     * Crea uno o varios directorios dentro del directorio actual; si uno falla,
     * sigue con los demás.
     *
     * @param partes comando y nombres de los directorios nuevos.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void mkdir(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: mkdir name1 name2 ...");
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        for (int i = 1; i < partes.length; i++) {
            String nombre = partes[i];
            directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
            if (!directorios.validarNombre(nombre)) {
                System.out.println(
                        "Error: " + nombre + " no es un nombre válido (hasta 28 caracteres, sin tildes, ñ ni /).");
            } else if (directorios.buscar(directorioActual, nombre) != -1) {
                System.out.println("Error: " + nombre + " ya existe.");
            } else if (directorios.crearDirectorio(directorioActual, nombre, usuarioActual.getUid(),
                    usuarioActual.getGid(), 7, 5) == null) {
                System.out.println("Error: no hay espacio para crear " + nombre + ".");
            }
        }
    }

    /**
     * Borra un archivo o un directorio vacío del directorio actual.
     *
     * @param partes comando y nombre del archivo o directorio.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void rm(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: rm filename | directory");
            return;
        }
        String nombre = partes[1];
        if (nombre.equals(".") || nombre.equals("..")) {
            System.out.println("Error: no se puede borrar " + nombre);
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
        int id = directorios.buscar(directorioActual, nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return;
        }
        if (sistema.getArchivosAbiertos().buscar(id) != null) {
            System.out.println("Error: " + nombre + " está abierto.");
            return;
        }
        FCB fcb = sistema.getTablaFCB().leer(id);
        if (fcb.getTipo() == 2 && directorios.leerEntradas(fcb).size() > 2) {
            System.out.println("Error: " + nombre + " no está vacío (use rm -R).");
            return;
        }

        directorios.eliminarEntrada(directorioActual, nombre);
        fcb.setCantidadReferencias(fcb.getCantidadReferencias() - 1);
        if (fcb.getCantidadReferencias() == 0) {
            sistema.getAsignacion().liberarBloques(fcb);
            sistema.getTablaFCB().eliminar(id);
        } else {
            sistema.getTablaFCB().escribir(fcb);
        }
    }

    /**
     * Mueve un archivo o directorio a una carpeta del directorio actual (o a ..), o
     * le cambia el nombre.
     *
     * @param partes comando, nombre de origen y carpeta de destino o nombre nuevo.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void mv(String[] partes) throws IOException {
        if (partes.length < 3) {
            System.out.println("Error: uso: mv filename to_directory | mv filename new_filename");
            return;
        }
        String origen = partes[1];
        String destino = partes[2];
        if (origen.equals(".") || origen.equals("..")) {
            System.out.println("Error: no se puede mover " + origen);
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
        int idOrigen = directorios.buscar(directorioActual, origen);
        if (idOrigen == -1) {
            System.out.println("Error: " + origen + " no existe.");
            return;
        }
        int idDestino = directorios.buscar(directorioActual, destino);

        if (idDestino == -1) {
            if (!directorios.validarNombre(destino)) {
                System.out.println(
                        "Error: " + destino + " no es un nombre válido (hasta 28 caracteres, sin tildes, ñ ni /).");
                return;
            }
            directorios.eliminarEntrada(directorioActual, origen);
            directorios.agregarEntrada(directorioActual, destino, idOrigen);
            return;
        }

        FCB carpeta = sistema.getTablaFCB().leer(idDestino);
        if (carpeta.getTipo() != 2) {
            System.out.println("Error: " + destino + " ya existe.");
            return;
        }
        if (idDestino == idOrigen || idDestino == directorioActual.getId()) {
            System.out.println("Error: no se puede mover " + origen + " a " + destino);
            return;
        }
        if (directorios.buscar(carpeta, origen) != -1) {
            System.out.println("Error: " + destino + " ya tiene algo llamado " + origen + ".");
            return;
        }
        if (!directorios.agregarEntrada(carpeta, origen, idOrigen)) {
            System.out.println("Error: no hay espacio en " + destino + ".");
            return;
        }
        directorios.eliminarEntrada(directorioActual, origen);

        FCB movido = sistema.getTablaFCB().leer(idOrigen);
        if (movido.getTipo() == 2) {
            ArrayList<EntradaDirectorio> entradas = directorios.leerEntradas(movido);
            for (EntradaDirectorio entrada : entradas) {
                if (entrada.getNombre().equals("..")) {
                    entrada.setIdFCB(idDestino);
                }
            }
            directorios.guardarEntradas(movido, entradas);
        }
    }

    /**
     * Lista los archivos y directorios del directorio actual; los directorios
     * terminan en "/".
     *
     * @throws IOException si falla la lectura.
     */
    private void ls() throws IOException {
        for (EntradaDirectorio entrada : sistema.getDirectorios().leerEntradas(directorioActual)) {
            String nombre = entrada.getNombre();
            if (nombre.equals(".") || nombre.equals("..")) {
                continue;
            }
            FCB fcb = sistema.getTablaFCB().leer(entrada.getIdFCB());
            if (fcb.getTipo() == 2) {
                nombre = nombre + "/";
            }
            System.out.println(nombre);
        }
    }

    /**
     * Limpia la pantalla de la consola.
     *
     * @throws IOException si no se puede limpiar la pantalla.
     */
    private void clear() throws IOException {
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Cambia el directorio actual; sin ruta vuelve al HOME del usuario.
     *
     * @param partes comando y, opcionalmente, la ruta.
     * @throws IOException si falla la lectura.
     */
    private void cd(String[] partes) throws IOException {
        if (partes.length < 2) {
            cambiarUsuario(usuarioActual);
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
        directorioActual = destino;
    }

    /**
     * Crea un archivo vacío en el directorio actual.
     *
     * @param partes comando y nombre del archivo.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void touch(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: touch filename");
            return;
        }
        String nombre = partes[1];
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
        if (!directorios.validarNombre(nombre)) {
            System.out
                    .println("Error: " + nombre + " no es un nombre válido (hasta 28 caracteres, sin tildes, ñ ni /).");
            return;
        }
        if (directorios.buscar(directorioActual, nombre) != -1) {
            System.out.println("Error: " + nombre + " ya existe.");
            return;
        }

        FCB archivo = sistema.getTablaFCB().crear(1, usuarioActual.getUid(), usuarioActual.getGid(), 6, 4);
        if (archivo == null) {
            System.out.println("Error: no hay FCB libres.");
            return;
        }
        if (!sistema.getAsignacion().inicializar(archivo)) {
            sistema.getTablaFCB().eliminar(archivo.getId());
            System.out.println("Error: no hay espacio para crear " + nombre + ".");
            return;
        }
        sistema.getTablaFCB().escribir(archivo);
        if (!directorios.agregarEntrada(directorioActual, nombre, archivo.getId())) {
            sistema.getAsignacion().liberarBloques(archivo);
            sistema.getTablaFCB().eliminar(archivo.getId());
            System.out.println("Error: no hay espacio para crear " + nombre + ".");
            return;
        }
        System.out.println("Archivo creado");
    }

    /**
     * Abre un archivo del directorio actual, muestra su contenido y lo cierra.
     *
     * @param partes comando y nombre del archivo.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void cat(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: cat filename");
            return;
        }
        ArchivoProceso archivo = abrirArchivo(partes[1], 0);
        if (archivo == null) {
            return;
        }
        mostrarContenido(archivo);
        cerrarArchivo(archivo);
    }

    /**
     * Abre un archivo del directorio actual, muestra su contenido y lo cierra
     * cuando se escribe q.
     *
     * @param partes comando y nombre del archivo.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void less(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: less filename");
            return;
        }
        ArchivoProceso archivo = abrirArchivo(partes[1], 0);
        if (archivo == null) {
            return;
        }
        mostrarContenido(archivo);
        String opcion = "";
        while (!opcion.equals("q")) {
            System.out.print("(END):");
            if (!scanner.hasNextLine()) {
                break;
            }
            opcion = scanner.nextLine().trim();
        }
        cerrarArchivo(archivo);
    }

    /**
     * Muestra los archivos abiertos de la tabla del sistema.
     */
    private void viewFilesOpen() {
        ArrayList<ArchivoAbierto> archivos = sistema.getArchivosAbiertos().getArchivos();
        System.out.println("Total de archivos abiertos: " + archivos.size());
        for (ArchivoAbierto archivo : archivos) {
            String aperturas = archivo.getCantidadAperturas() + " aperturas";
            if (archivo.getCantidadAperturas() == 1) {
                aperturas = "1 apertura";
            }
            System.out.println("  " + archivo.getRuta() + " (" + aperturas + ")");
        }
    }

    /**
     * Muestra los atributos del FCB de un archivo o directorio del directorio
     * actual.
     *
     * @param partes comando y nombre del archivo.
     * @throws IOException si falla la lectura.
     */
    private void viewFCB(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: viewFCB filename");
            return;
        }
        String nombre = partes[1];
        directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
        int id = sistema.getDirectorios().buscar(directorioActual, nombre);
        if (id == -1) {
            System.out.println("Error: " + nombre + " no existe.");
            return;
        }
        FCB fcb = sistema.getTablaFCB().leer(id);
        Usuario dueño = sistema.getTablaUsuarios().leer(fcb.getUid());
        Grupo grupo = sistema.getTablaGrupos().leer(fcb.getGid());
        ArchivoAbierto abierto = sistema.getArchivosAbiertos().buscar(id);
        int estrategia = sistema.getSuperBloque().getEstrategia();
        String[] estrategias = { "secuencial", "lista", "índice" };

        String tipo = "archivo";
        if (fcb.getTipo() == 2) {
            tipo = "directorio";
        }
        String nombreDueño = String.valueOf(fcb.getUid());
        if (dueño != null) {
            nombreDueño = dueño.getNombreUsuario();
        }
        String nombreGrupo = String.valueOf(fcb.getGid());
        if (grupo != null) {
            nombreGrupo = grupo.getNombre();
        }
        String estado = "cerrado";
        if (abierto != null) {
            estado = "abierto (" + abierto.getCantidadAperturas() + ")";
        }

        System.out.printf("%-18s %s%n", "Nombre:", nombre);
        System.out.printf("%-18s %d%n", "FCB:", fcb.getId());
        System.out.printf("%-18s %s%n", "Tipo:", tipo);
        System.out.printf("%-18s %s%n", "Dueño:", nombreDueño);
        System.out.printf("%-18s %s%n", "Grupo:", nombreGrupo);
        System.out.printf("%-18s %d%d%n", "Permisos:", fcb.getPermisosDueño(), fcb.getPermisosGrupo());
        System.out.printf("%-18s %d bytes%n", "Tamaño:", fcb.getTamaño());
        System.out.printf("%-18s %d%n", "Referencias:", fcb.getCantidadReferencias());
        System.out.printf("%-18s %s%n", "Creado:", formatearFecha(fcb.getFechaCreacion()));
        System.out.printf("%-18s %s%n", "Modificado:", formatearFecha(fcb.getFechaModificacion()));
        System.out.printf("%-18s %s%n", "Último acceso:", formatearFecha(fcb.getFechaAcceso()));
        System.out.printf("%-18s %s%n", "Estado:", estado);
        System.out.printf("%-18s %s%n", "Asignación:", estrategias[estrategia]);
        if (estrategia == 2) {
            System.out.printf("%-18s %d%n", "Bloque índice:", fcb.getBloqueInicio());
        } else {
            System.out.printf("%-18s %d%n", "Bloque inicial:", fcb.getBloqueInicio());
        }
        if (estrategia == 1) {
            System.out.printf("%-18s %d%n", "Bloque final:", fcb.getBloqueFinal());
        }
        System.out.printf("%-18s %d%n", "Cantidad bloques:", fcb.getCantidadBloques());
        System.out.printf("%-18s %s%n", "Bloques:", Arrays.toString(sistema.getAsignacion().obtenerBloques(fcb)));
    }

    /**
     * Muestra el nombre, el tamaño y el espacio usado y disponible del sistema de
     * archivos.
     */
    private void infoFS() {
        SuperBloque superBloque = sistema.getSuperBloque();
        int tamañoBloque = superBloque.getTamañoBloque();
        int bloques = superBloque.getCantidadBloques();
        int bloquesUsados = sistema.getBitmapBloques().getOcupados();
        long tamaño = (long) bloques * tamañoBloque;
        long usado = (long) bloquesUsados * tamañoBloque;
        long disponible = tamaño - usado;
        double MB = 1024 * 1024;
        String[] estrategias = { "secuencial", "lista", "índice" };

        System.out.println("Nombre del FileSystem: " + superBloque.getNombre());
        System.out.printf("Tamaño: %.2f MB%n", tamaño / MB);
        System.out.printf("Espacio utilizado: %.2f MB%n", usado / MB);
        System.out.printf("Disponible: %.2f MB%n", disponible / MB);
        System.out.println("Tamaño de bloque: " + tamañoBloque + " bytes");
        System.out.println("Bloques: " + bloquesUsados + " usados de " + bloques);
        System.out
                .println("FCB: " + sistema.getBitmapFCB().getOcupados() + " usados de " + superBloque.getCantidadFCB());
        System.out.println("Asignación: " + estrategias[superBloque.getEstrategia()]);
    }

    /**
     * Edita un archivo existente del directorio actual; se sale con Ctrl+X y Enter.
     *
     * @param partes comando y nombre del archivo.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void note(String[] partes) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: note filename");
            return;
        }
        String nombre = partes[1];
        ArchivoProceso archivo = abrirArchivo(nombre, 1);
        if (archivo == null) {
            return;
        }
        try {
            int id = archivo.getArchivo().getFcb().getId();
            FCB fcb = sistema.getTablaFCB().leer(id);
            String texto = new String(sistema.getAsignacion().leerContenido(fcb), StandardCharsets.UTF_8);
            ArrayList<String> lineas = new ArrayList<>();
            for (String linea : texto.split("\n")) {
                if (!texto.isEmpty()) {
                    lineas.add(linea);
                }
            }

            mostrarLineasArchivo(nombre, lineas);
            char teclaSalida = 24;
            boolean editando = true;
            while (editando && scanner.hasNextLine()) {
                String linea = scanner.nextLine();
                int posicion = linea.indexOf(teclaSalida);
                if (posicion != -1) {
                    if (posicion > 0) {
                        lineas.add(linea.substring(0, posicion));
                    }
                    editando = false;
                } else if (linea.trim().equals(":borrar")) {
                    if (!lineas.isEmpty()) {
                        lineas.remove(lineas.size() - 1);
                    }
                    mostrarLineasArchivo(nombre, lineas);
                } else if (linea.trim().equals(":limpiar")) {
                    lineas.clear();
                    mostrarLineasArchivo(nombre, lineas);
                } else {
                    lineas.add(linea);
                }
            }

            System.out.print("¿Guardar los cambios? (s/n): ");
            String respuesta = "n";
            if (scanner.hasNextLine()) {
                respuesta = scanner.nextLine().trim();
            }
            if (!respuesta.equalsIgnoreCase("s")) {
                System.out.println("Cambios descartados.");
                return;
            }
            String contenido = String.join("\n", lineas);
            if (!lineas.isEmpty()) {
                contenido = contenido + "\n";
            }
            fcb = sistema.getTablaFCB().leer(id);
            if (!sistema.getAsignacion().escribirContenido(fcb, contenido.getBytes(StandardCharsets.UTF_8))) {
                System.out.println("Error: no hay espacio suficiente; el archivo no cambió.");
                return;
            }
            fcb.setFechaModificacion(System.currentTimeMillis());
            sistema.getTablaFCB().escribir(fcb);
            System.out.println("Archivo guardado.");
        } finally {
            cerrarArchivo(archivo);
        }
    }

    /**
     * Muestra el prompt: {@code usuario@nombreFS:ruta> } si hay disco cargado, o
     * {@code > } si no.
     *
     * @throws IOException si falla la lectura.
     */
    private void mostrarPrompt() throws IOException {
        if (sistema != null) {
            String ruta = sistema.getDirectorios().obtenerRuta(directorioActual);
            String nombreFS = sistema.getSuperBloque().getNombre();
            System.out.print(usuarioActual.getNombreUsuario() + "@" + nombreFS + ":" + ruta + "> ");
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

    /**
     * Solicita el nombre del archivo .fs y confirma si se reemplaza uno existente.
     *
     * @param partes comando y, opcionalmente, el nombre del archivo .fs.
     * @return ruta del archivo, o null si se cancela.
     */
    private String solicitarArchivo(String[] partes) {
        String ruta;
        if (partes.length > 1) {
            ruta = partes[1];
        } else {
            System.out.print("Nombre del archivo (.fs): ");
            ruta = scanner.nextLine().trim();
        }
        if (!ruta.endsWith(".fs")) {
            System.out.println("Error: la extensión debe ser .fs");
            return null;
        }
        if (new File(ruta).exists()) {
            System.out.print("El archivo ya existe. ¿Reemplazarlo? (s/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
                System.out.println("Formato cancelado.");
                return null;
            }
        }
        return ruta;
    }

    /**
     * Solicita el nombre del sistema de archivos.
     *
     * @return nombre del sistema de archivos.
     */
    private String solicitarNombreFS() {
        int tamañoNombre = 28;
        String nombre = "";
        while (nombre.isEmpty()) {
            System.out.print("Nombre del sistema de archivos [miFS]: ");
            nombre = scanner.nextLine().trim();
            if (nombre.isEmpty()) {
                nombre = "miFS";
            }
            for (char letra : nombre.toCharArray()) {
                if (letra > 127) {
                    nombre = "";
                }
            }
            if (nombre.isEmpty() || nombre.length() > tamañoNombre) {
                System.out.println("Error: el nombre debe tener hasta 28 caracteres, sin tildes ni ñ.");
                nombre = "";
            }
        }
        return nombre;
    }

    /**
     * Solicita el tamaño del disco.
     *
     * @return tamaño en MB.
     */
    private int solicitarTamañoMB() {
        int tamañoMB = 0;
        while (tamañoMB < 1) {
            System.out.print("Tamaño del disco en MB: ");
            try {
                tamañoMB = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                tamañoMB = 0;
            }
            if (tamañoMB < 1) {
                System.out.println("Error: escriba un número entero de MB, mayor o igual a 1.");
            }
        }
        return tamañoMB;
    }

    /**
     * Solicita el tamaño de bloque.
     *
     * @return tamaño de bloque en bytes.
     */
    private int solicitarTamañoBloque() {
        int tamañoBloque = 0;
        while (tamañoBloque == 0) {
            System.out.print("Tamaño de bloque en bytes [512]: ");
            String texto = scanner.nextLine().trim();
            int valor = 512;
            if (!texto.isEmpty()) {
                try {
                    valor = Integer.parseInt(texto);
                } catch (NumberFormatException e) {
                    valor = 0;
                }
            }
            if (valor <= 0 || valor % 512 != 0) {
                System.out.println("Error: el tamaño de bloque debe ser múltiplo de 512.");
            } else if (Integer.bitCount(valor) != 1) {
                System.out.println("Error: el tamaño de bloque debe ser potencia de 2.");
            } else if (valor > 4096) {
                System.out.println("Error: el tamaño de bloque debe ser como máximo 4096.");
            } else {
                tamañoBloque = valor;
            }
        }
        return tamañoBloque;
    }

    /**
     * Solicita la estrategia de asignación.
     *
     * @return 0 = contigua, 1 = enlazada, 2 = indexada.
     */
    private int solicitarEstrategia() {
        int estrategia = -1;
        while (estrategia == -1) {
            System.out.print("Estrategia de asignación (1 = secuencial, 2 = lista, 3 = índice): ");
            switch (scanner.nextLine().trim()) {
                case "1" ->
                    estrategia = 0;
                case "2" ->
                    estrategia = 1;
                case "3" ->
                    estrategia = 2;
                default ->
                    System.out.println("Error: escriba 1, 2 o 3.");
            }
        }
        return estrategia;
    }

    /**
     * Solicita una contraseña nueva y su confirmación.
     *
     * @return la contraseña.
     */
    private String solicitarContraseñaNueva() {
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
     * Solicita el nombre completo de un usuario.
     *
     * @return nombre completo.
     */
    private String solicitarNombreCompleto() {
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
     * @return gid del grupo, o -1 si hay que crearlo y la tabla de grupos está
     *         llena.
     * @throws IOException si falla la lectura o la escritura.
     */
    private int solicitarGrupo(String nombreUsuario) throws IOException {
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

    /**
     * Abre un archivo del directorio actual en la tabla del sistema y en la de esta
     * terminal.
     *
     * @param nombre nombre del archivo.
     * @param modo   0 = lectura, 1 = escritura.
     * @return la entrada de esta terminal, o null si no se pudo abrir.
     * @throws IOException si falla la lectura.
     */
    private ArchivoProceso abrirArchivo(String nombre, int modo) throws IOException {
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sistema.getTablaFCB().leer(directorioActual.getId());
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
    private void cerrarArchivo(ArchivoProceso archivo) {
        archivosAbiertos.remove(archivo);
        sistema.getArchivosAbiertos().cerrar(archivo.getArchivo().getFcb().getId());
    }

    /**
     * Muestra el contenido de un archivo abierto y actualiza su fecha de acceso.
     *
     * @param archivo entrada de esta terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    private void mostrarContenido(ArchivoProceso archivo) throws IOException {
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
     * Muestra el texto que se está editando en note.
     *
     * @param nombre nombre del archivo.
     * @param lineas líneas del texto.
     */
    private void mostrarLineasArchivo(String nombre, ArrayList<String> lineas) {
        System.out.println("--- " + nombre + " ---");
        for (String linea : lineas) {
            System.out.println(linea);
        }
        System.out.println("---");
        System.out.println("Ctrl+X y Enter para salir; :borrar quita la última línea; :limpiar borra todo.");
    }

    /**
     * Convierte una fecha guardada en milisegundos en texto, por ejemplo
     * "05/12/2026 14:32:10".
     *
     * @param milisegundos milisegundos desde 1970.
     * @return la fecha en texto.
     */
    private String formatearFecha(long milisegundos) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return formato.format(Instant.ofEpochMilli(milisegundos).atZone(ZoneId.systemDefault()));
    }

    /**
     * Cambia el usuario actual y lo deja en su HOME (o en la raíz si no tiene).
     *
     * @param usuario usuario que entra.
     * @throws IOException si falla la lectura.
     */
    private void cambiarUsuario(Usuario usuario) throws IOException {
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
    private String leerContraseña(String mensaje) {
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
}