/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Usuario del sistema de archivos, guardado en 128 bytes de la tabla de
 * usuarios.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Usuario {

    private int uid;
    private int gid;
    private String nombreUsuario;
    private String contraseña;
    private String nombreCompleto;

    /**
     * Crea un usuario nuevo.
     *
     * @param uid            número del usuario en la tabla.
     * @param gid            grupo principal.
     * @param nombreUsuario  nombre de usuario (hasta 28 caracteres ASCII).
     * @param nombreCompleto nombre completo (hasta 60 bytes).
     * @param contraseña     contraseña (hasta 32 bytes).
     */
    public Usuario(int uid, int gid, String nombreUsuario, String nombreCompleto, String contraseña) {
        this.uid = uid;
        this.gid = gid;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.contraseña = contraseña;
    }

    /**
     * Crea el usuario a partir de los 128 bytes leídos de la tabla de usuarios.
     *
     * @param datos los 128 bytes del usuario.
     */
    public Usuario(byte[] datos) {
        int tamañoNombreUsuario = 28;
        int tamañoContraseña = 32;
        int tamañoNombreCompleto = 60;
        byte[] bytesNombreUsuario = new byte[tamañoNombreUsuario];
        byte[] bytesContraseña = new byte[tamañoContraseña];
        byte[] bytesNombreCompleto = new byte[tamañoNombreCompleto];

        ByteBuffer buffer = ByteBuffer.wrap(datos);
        this.uid = buffer.getInt();
        this.gid = buffer.getInt();
        buffer.get(bytesNombreUsuario);
        buffer.get(bytesContraseña);
        buffer.get(bytesNombreCompleto);
        this.nombreUsuario = new String(bytesNombreUsuario, StandardCharsets.US_ASCII).trim();
        this.contraseña = new String(bytesContraseña, StandardCharsets.UTF_8).replace("\0", "");
        this.nombreCompleto = new String(bytesNombreCompleto, StandardCharsets.UTF_8).trim();
    }

    /**
     * Convierte el usuario en los 128 bytes que se guardan en la tabla de usuarios.
     *
     * @return los 128 bytes del usuario.
     */
    public byte[] serializar() {
        int tamañoUsuario = 128;
        int posicionContraseña = 36;
        int posicionNombreCompleto = 68;

        ByteBuffer buffer = ByteBuffer.allocate(tamañoUsuario);
        buffer.putInt(uid);
        buffer.putInt(gid);
        buffer.put(nombreUsuario.getBytes(StandardCharsets.US_ASCII));
        buffer.position(posicionContraseña);
        buffer.put(contraseña.getBytes(StandardCharsets.UTF_8));
        buffer.position(posicionNombreCompleto);
        buffer.put(nombreCompleto.getBytes(StandardCharsets.UTF_8));
        return buffer.array();
    }

    /**
     * Revisa si una contraseña es la del usuario.
     *
     * @param contraseña contraseña escrita.
     * @return true si coincide.
     */
    public boolean verificarContraseña(String contraseña) {
        return this.contraseña.equals(contraseña);
    }

    /**
     * Cambia la contraseña.
     *
     * @param contraseña contraseña nueva (hasta 32 bytes).
     */
    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    /**
     * Obtiene el número del usuario.
     *
     * @return uid.
     */
    public int getUid() {
        return uid;
    }

    /**
     * Obtiene el grupo principal.
     *
     * @return gid.
     */
    public int getGid() {
        return gid;
    }

    /**
     * Obtiene el nombre de usuario.
     *
     * @return nombre de usuario.
     */
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    /**
     * Obtiene el nombre completo.
     *
     * @return nombre completo.
     */
    public String getNombreCompleto() {
        return nombreCompleto;
    }
}
