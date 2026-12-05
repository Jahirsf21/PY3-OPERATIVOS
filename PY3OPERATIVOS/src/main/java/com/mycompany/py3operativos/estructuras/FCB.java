/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import java.nio.ByteBuffer;

/**
 * Bloque de control de archivo: atributos de un archivo o directorio, guardados
 * en 64 bytes.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class FCB {

    private int id;
    private int tipo;
    private int permisosDueño;
    private int permisosGrupo;
    private int uid;
    private int gid;
    private int tamaño;
    private int cantidadReferencias;
    private long fechaCreacion;
    private long fechaModificacion;
    private long fechaAcceso;
    private int bloqueInicio;
    private int cantidadBloques;
    private int bloqueFinal;

    /**
     * Crea el FCB de un archivo o directorio nuevo, vacío y sin bloques.
     *
     * @param id            número del FCB en la tabla.
     * @param tipo          1 = archivo, 2 = directorio.
     * @param uid           usuario dueño.
     * @param gid           grupo.
     * @param permisosDueño permisos del dueño (0 a 7).
     * @param permisosGrupo permisos del grupo (0 a 7).
     */
    public FCB(int id, int tipo, int uid, int gid, int permisosDueño, int permisosGrupo) {
        long ahora = System.currentTimeMillis();

        this.id = id;
        this.tipo = tipo;
        this.permisosDueño = permisosDueño;
        this.permisosGrupo = permisosGrupo;
        this.uid = uid;
        this.gid = gid;
        this.tamaño = 0;
        this.cantidadReferencias = 1;
        this.fechaCreacion = ahora;
        this.fechaModificacion = ahora;
        this.fechaAcceso = ahora;
        this.bloqueInicio = -1;
        this.cantidadBloques = 0;
        this.bloqueFinal = -1;
    }

    /**
     * Crea el FCB a partir de los 64 bytes leídos de la tabla de FCB.
     *
     * @param datos los 64 bytes del FCB.
     */
    public FCB(byte[] datos) {
        int posicionUid = 8;

        ByteBuffer buffer = ByteBuffer.wrap(datos);
        this.id = buffer.getInt();
        this.tipo = Byte.toUnsignedInt(buffer.get());
        this.permisosDueño = Byte.toUnsignedInt(buffer.get());
        this.permisosGrupo = Byte.toUnsignedInt(buffer.get());
        buffer.position(posicionUid);

        this.uid = buffer.getInt();
        this.gid = buffer.getInt();
        this.tamaño = buffer.getInt();
        this.cantidadReferencias = buffer.getInt();
        this.fechaCreacion = buffer.getLong();
        this.fechaModificacion = buffer.getLong();
        this.fechaAcceso = buffer.getLong();
        this.bloqueInicio = buffer.getInt();
        this.cantidadBloques = buffer.getInt();
        this.bloqueFinal = buffer.getInt();
    }

    /**
     * Convierte el FCB en los 64 bytes que se escriben en la tabla de FCB.
     *
     * @return los 64 bytes del FCB.
     */
    public byte[] serializar() {
        int tamañoFCB = 64;
        int posicionUid = 8;

        ByteBuffer buffer = ByteBuffer.allocate(tamañoFCB);
        buffer.putInt(id);
        buffer.put((byte) tipo);
        buffer.put((byte) permisosDueño);
        buffer.put((byte) permisosGrupo);
        buffer.position(posicionUid);

        buffer.putInt(uid);
        buffer.putInt(gid);
        buffer.putInt(tamaño);
        buffer.putInt(cantidadReferencias);
        buffer.putLong(fechaCreacion);
        buffer.putLong(fechaModificacion);
        buffer.putLong(fechaAcceso);
        buffer.putInt(bloqueInicio);
        buffer.putInt(cantidadBloques);
        buffer.putInt(bloqueFinal);
        return buffer.array();
    }

    /**
     * Obtiene el número del FCB.
     *
     * @return número del FCB en la tabla.
     */
    public int getId() {
        return id;
    }

    /**
     * Obtiene el tipo.
     *
     * @return 0 = sin usar, 1 = archivo, 2 = directorio.
     */
    public int getTipo() {
        return tipo;
    }

    /**
     * Obtiene los permisos del dueño.
     *
     * @return permisos del dueño (0 a 7).
     */
    public int getPermisosDueño() {
        return permisosDueño;
    }

    /**
     * Cambia los permisos del dueño.
     *
     * @param permisosDueño permisos del dueño (0 a 7).
     */
    public void setPermisosDueño(int permisosDueño) {
        this.permisosDueño = permisosDueño;
    }

    /**
     * Obtiene los permisos del grupo.
     *
     * @return permisos del grupo (0 a 7).
     */
    public int getPermisosGrupo() {
        return permisosGrupo;
    }

    /**
     * Cambia los permisos del grupo.
     *
     * @param permisosGrupo permisos del grupo (0 a 7).
     */
    public void setPermisosGrupo(int permisosGrupo) {
        this.permisosGrupo = permisosGrupo;
    }

    /**
     * Obtiene el usuario dueño.
     *
     * @return uid del dueño.
     */
    public int getUid() {
        return uid;
    }

    /**
     * Cambia el usuario dueño.
     *
     * @param uid uid del nuevo dueño.
     */
    public void setUid(int uid) {
        this.uid = uid;
    }

    /**
     * Obtiene el grupo.
     *
     * @return gid del grupo.
     */
    public int getGid() {
        return gid;
    }

    /**
     * Cambia el grupo.
     *
     * @param gid gid del nuevo grupo.
     */
    public void setGid(int gid) {
        this.gid = gid;
    }

    /**
     * Obtiene el tamaño del contenido.
     *
     * @return tamaño en bytes.
     */
    public int getTamaño() {
        return tamaño;
    }

    /**
     * Cambia el tamaño del contenido.
     *
     * @param tamaño tamaño en bytes.
     */
    public void setTamaño(int tamaño) {
        this.tamaño = tamaño;
    }

    /**
     * Obtiene la cantidad de entradas de directorio que apuntan a este FCB.
     *
     * @return cantidad de referencias.
     */
    public int getCantidadReferencias() {
        return cantidadReferencias;
    }

    /**
     * Cambia la cantidad de entradas de directorio que apuntan a este FCB.
     *
     * @param cantidadReferencias cantidad de referencias.
     */
    public void setCantidadReferencias(int cantidadReferencias) {
        this.cantidadReferencias = cantidadReferencias;
    }

    /**
     * Obtiene la fecha de creación.
     *
     * @return milisegundos desde 1970.
     */
    public long getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Obtiene la fecha de la última modificación.
     *
     * @return milisegundos desde 1970.
     */
    public long getFechaModificacion() {
        return fechaModificacion;
    }

    /**
     * Cambia la fecha de la última modificación.
     *
     * @param fechaModificacion milisegundos desde 1970.
     */
    public void setFechaModificacion(long fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    /**
     * Obtiene la fecha del último acceso.
     *
     * @return milisegundos desde 1970.
     */
    public long getFechaAcceso() {
        return fechaAcceso;
    }

    /**
     * Cambia la fecha del último acceso.
     *
     * @param fechaAcceso milisegundos desde 1970.
     */
    public void setFechaAcceso(long fechaAcceso) {
        this.fechaAcceso = fechaAcceso;
    }

    /**
     * Obtiene el primer bloque (en la indexada, el bloque índice).
     *
     * @return número de bloque, o -1 si no tiene.
     */
    public int getBloqueInicio() {
        return bloqueInicio;
    }

    /**
     * Cambia el primer bloque (en la indexada, el bloque índice).
     *
     * @param bloqueInicio número de bloque, o -1 si no tiene.
     */
    public void setBloqueInicio(int bloqueInicio) {
        this.bloqueInicio = bloqueInicio;
    }

    /**
     * Obtiene la cantidad de bloques de datos.
     *
     * @return cantidad de bloques de datos.
     */
    public int getCantidadBloques() {
        return cantidadBloques;
    }

    /**
     * Cambia la cantidad de bloques de datos.
     *
     * @param cantidadBloques cantidad de bloques de datos.
     */
    public void setCantidadBloques(int cantidadBloques) {
        this.cantidadBloques = cantidadBloques;
    }

    /**
     * Obtiene el último bloque (solo en la enlazada).
     *
     * @return número de bloque, o -1 si no tiene.
     */
    public int getBloqueFinal() {
        return bloqueFinal;
    }

    /**
     * Cambia el último bloque (solo en la enlazada).
     *
     * @param bloqueFinal número de bloque, o -1 si no tiene.
     */
    public void setBloqueFinal(int bloqueFinal) {
        this.bloqueFinal = bloqueFinal;
    }
}
