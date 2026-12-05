/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import com.mycompany.py3operativos.disco.DiscoVirtual;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Tabla de usuarios: lee, escribe, crea y busca los usuarios guardados en el
 * disco.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class TablaUsuarios {

    private DiscoVirtual disco;
    private int inicioUsuarios;

    /**
     * Crea la tabla de usuarios.
     *
     * @param disco          disco donde está la tabla.
     * @param inicioUsuarios bloque donde empieza la tabla.
     */
    public TablaUsuarios(DiscoVirtual disco, int inicioUsuarios) {
        this.disco = disco;
        this.inicioUsuarios = inicioUsuarios;
    }

    /**
     * Lee un usuario del disco.
     *
     * @param uid número del usuario.
     * @return el usuario, o null si ese lugar está libre.
     * @throws IOException si falla la lectura.
     */
    public Usuario leer(int uid) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoUsuario = 128;
        int posicionNombre = 8;
        int bloque = inicioUsuarios + uid * tamañoUsuario / tamañoBloque;
        int posicion = uid * tamañoUsuario % tamañoBloque;

        byte[] datosBloque = disco.leerBloque(bloque);
        byte[] datos = new byte[tamañoUsuario];
        ByteBuffer.wrap(datosBloque).get(posicion, datos);
        if (datos[posicionNombre] == 0) {
            return null;
        }
        return new Usuario(datos);
    }

    /**
     * Escribe un usuario en el disco.
     *
     * @param usuario usuario que se escribe.
     * @throws IOException si falla la lectura o la escritura.
     */
    public void escribir(Usuario usuario) throws IOException {
        int tamañoBloque = disco.getTamañoBloque();
        int tamañoUsuario = 128;
        int bloque = inicioUsuarios + usuario.getUid() * tamañoUsuario / tamañoBloque;
        int posicion = usuario.getUid() * tamañoUsuario % tamañoBloque;

        byte[] datosBloque = disco.leerBloque(bloque);
        ByteBuffer.wrap(datosBloque).put(posicion, usuario.serializar());
        disco.escribirBloque(bloque, datosBloque);
    }

    /**
     * Crea un usuario nuevo.
     *
     * @param nombreUsuario  nombre de usuario.
     * @param nombreCompleto nombre completo.
     * @param contraseña     contraseña.
     * @param gid            grupo principal.
     * @return el usuario creado, o null si la tabla está llena.
     * @throws IOException si falla la lectura o la escritura.
     */
    public Usuario crear(String nombreUsuario, String nombreCompleto, String contraseña, int gid) throws IOException {
        int cantidadUsuarios = 64;
        for (int uid = 0; uid < cantidadUsuarios; uid++) {
            if (leer(uid) == null) {
                Usuario usuario = new Usuario(uid, gid, nombreUsuario, nombreCompleto, contraseña);
                escribir(usuario);
                return usuario;
            }
        }
        return null;
    }

    /**
     * Busca un usuario por su nombre de usuario.
     *
     * @param nombreUsuario nombre de usuario que se busca.
     * @return el usuario, o null si no existe.
     * @throws IOException si falla la lectura.
     */
    public Usuario buscar(String nombreUsuario) throws IOException {
        int cantidadUsuarios = 64;
        for (int uid = 0; uid < cantidadUsuarios; uid++) {
            Usuario usuario = leer(uid);
            if (usuario != null && usuario.getNombreUsuario().equals(nombreUsuario)) {
                return usuario;
            }
        }
        return null;
    }
}
