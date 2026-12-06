/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.estructuras;

import com.mycompany.py3operativos.organizacion.Asignacion;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;

/**
 * Gestor de directorios: entradas de cada directorio, creación de directorios y
 * resolución de rutas.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class GestorDirectorios {

    private TablaFCB tablaFCB;
    private Asignacion asignacion;

    /**
     * Crea el gestor de directorios.
     *
     * @param tablaFCB   tabla de FCB del disco.
     * @param asignacion estrategia de asignación del disco.
     */
    public GestorDirectorios(TablaFCB tablaFCB, Asignacion asignacion) {
        this.tablaFCB = tablaFCB;
        this.asignacion = asignacion;
    }

    /**
     * Lee las entradas de un directorio.
     *
     * @param directorio FCB del directorio.
     * @return entradas del directorio, en orden.
     * @throws IOException si falla la lectura.
     */
    public ArrayList<EntradaDirectorio> leerEntradas(FCB directorio) throws IOException {
        int tamañoEntrada = 32;
        byte[] contenido = asignacion.leerContenido(directorio);
        ArrayList<EntradaDirectorio> entradas = new ArrayList<>();

        ByteBuffer buffer = ByteBuffer.wrap(contenido);
        for (int i = 0; i < contenido.length / tamañoEntrada; i++) {
            byte[] datos = new byte[tamañoEntrada];
            buffer.get(datos);
            entradas.add(new EntradaDirectorio(datos));
        }
        return entradas;
    }

    /**
     * Guarda las entradas de un directorio y su FCB.
     *
     * @param directorio FCB del directorio.
     * @param entradas   entradas que se guardan.
     * @return true si se guardaron, false si no hay espacio.
     * @throws IOException si falla la escritura.
     */
    public boolean guardarEntradas(FCB directorio, ArrayList<EntradaDirectorio> entradas) throws IOException {
        int tamañoEntrada = 32;

        ByteBuffer buffer = ByteBuffer.allocate(entradas.size() * tamañoEntrada);
        for (EntradaDirectorio entrada : entradas) {
            buffer.put(entrada.serializar());
        }
        if (!asignacion.escribirContenido(directorio, buffer.array())) {
            return false;
        }
        directorio.setFechaModificacion(System.currentTimeMillis());
        tablaFCB.escribir(directorio);
        return true;
    }

    /**
     * Busca un nombre en un directorio.
     *
     * @param directorio FCB del directorio.
     * @param nombre     nombre que se busca.
     * @return número del FCB, o -1 si no está.
     * @throws IOException si falla la lectura.
     */
    public int buscar(FCB directorio, String nombre) throws IOException {
        for (EntradaDirectorio entrada : leerEntradas(directorio)) {
            if (entrada.getNombre().equals(nombre)) {
                return entrada.getIdFCB();
            }
        }
        return -1;
    }

    /**
     * Agrega una entrada a un directorio.
     *
     * @param directorio FCB del directorio.
     * @param nombre     nombre de la entrada.
     * @param idFCB      número del FCB al que apunta.
     * @return true si se agregó, false si el nombre ya existe o no hay espacio.
     * @throws IOException si falla la lectura o la escritura.
     */
    public boolean agregarEntrada(FCB directorio, String nombre, int idFCB) throws IOException {
        ArrayList<EntradaDirectorio> entradas = leerEntradas(directorio);
        for (EntradaDirectorio entrada : entradas) {
            if (entrada.getNombre().equals(nombre)) {
                return false;
            }
        }
        entradas.add(new EntradaDirectorio(nombre, idFCB));
        return guardarEntradas(directorio, entradas);
    }

    /**
     * Elimina una entrada de un directorio.
     *
     * @param directorio FCB del directorio.
     * @param nombre     nombre de la entrada.
     * @return true si se eliminó, false si no está.
     * @throws IOException si falla la lectura o la escritura.
     */
    public boolean eliminarEntrada(FCB directorio, String nombre) throws IOException {
        ArrayList<EntradaDirectorio> entradas = leerEntradas(directorio);
        for (int i = 0; i < entradas.size(); i++) {
            if (entradas.get(i).getNombre().equals(nombre)) {
                int ultima = entradas.size() - 1;
                entradas.set(i, entradas.get(ultima));
                entradas.remove(ultima);
                return guardarEntradas(directorio, entradas);
            }
        }
        return false;
    }

    /**
     * Crea un directorio dentro de otro.
     *
     * @param padre         FCB del directorio padre.
     * @param nombre        nombre del directorio nuevo.
     * @param uid           usuario dueño.
     * @param gid           grupo.
     * @param permisosDueño permisos del dueño (0 a 7).
     * @param permisosGrupo permisos del grupo (0 a 7).
     * @return FCB del directorio nuevo, o null si no hay espacio o el nombre ya
     *         existe.
     * @throws IOException si falla la lectura o la escritura.
     */
    public FCB crearDirectorio(FCB padre, String nombre, int uid, int gid, int permisosDueño, int permisosGrupo)
            throws IOException {
        if (buscar(padre, nombre) != -1) {
            return null;
        }
        FCB nuevo = tablaFCB.crear(2, uid, gid, permisosDueño, permisosGrupo);
        if (nuevo == null) {
            return null;
        }
        if (!asignacion.inicializar(nuevo)) {
            tablaFCB.eliminar(nuevo.getId());
            return null;
        }

        ArrayList<EntradaDirectorio> entradas = new ArrayList<>();
        entradas.add(new EntradaDirectorio(".", nuevo.getId()));
        entradas.add(new EntradaDirectorio("..", padre.getId()));
        if (!guardarEntradas(nuevo, entradas) || !agregarEntrada(padre, nombre, nuevo.getId())) {
            asignacion.liberarBloques(nuevo);
            tablaFCB.eliminar(nuevo.getId());
            return null;
        }
        return nuevo;
    }

    /**
     * Crea el directorio raíz.
     *
     * @param uid           usuario dueño.
     * @param gid           grupo.
     * @param permisosDueño permisos del dueño (0 a 7).
     * @param permisosGrupo permisos del grupo (0 a 7).
     * @return FCB de la raíz, o null si no hay espacio.
     * @throws IOException si falla la escritura.
     */
    public FCB crearRaiz(int uid, int gid, int permisosDueño, int permisosGrupo) throws IOException {
        FCB raiz = tablaFCB.crear(2, uid, gid, permisosDueño, permisosGrupo);
        if (raiz == null || !asignacion.inicializar(raiz)) {
            return null;
        }

        ArrayList<EntradaDirectorio> entradas = new ArrayList<>();
        entradas.add(new EntradaDirectorio(".", raiz.getId()));
        entradas.add(new EntradaDirectorio("..", raiz.getId()));
        if (!guardarEntradas(raiz, entradas)) {
            return null;
        }
        return raiz;
    }

    /**
     * Busca el FCB de una ruta absoluta o relativa.
     *
     * @param ruta   ruta que se busca.
     * @param actual FCB del directorio actual.
     * @return FCB de la ruta, o null si no existe.
     * @throws IOException si falla la lectura.
     */
    public FCB resolverRuta(String ruta, FCB actual) throws IOException {
        FCB fcb = actual;
        if (ruta.startsWith("/")) {
            fcb = tablaFCB.leer(0);
        }

        for (String parte : ruta.split("/")) {
            if (parte.isEmpty()) {
                continue;
            }
            if (fcb.getTipo() != 2) {
                return null;
            }
            int id = buscar(fcb, parte);
            if (id == -1) {
                return null;
            }
            fcb = tablaFCB.leer(id);
        }
        return fcb;
    }

    /**
     * Obtiene la ruta absoluta de un directorio.
     *
     * @param directorio FCB del directorio.
     * @return ruta absoluta, por ejemplo "/user/ana".
     * @throws IOException si falla la lectura.
     */
    public String obtenerRuta(FCB directorio) throws IOException {
        if (directorio.getId() == 0) {
            return "/";
        }

        String ruta = "";
        FCB actual = directorio;
        ArrayList<EntradaDirectorio> entradasActual = leerEntradas(actual);
        while (actual.getId() != 0) {
            int idPadre = 0;
            for (EntradaDirectorio entrada : entradasActual) {
                if (entrada.getNombre().equals("..")) {
                    idPadre = entrada.getIdFCB();
                }
            }
            FCB padre = tablaFCB.leer(idPadre);
            ArrayList<EntradaDirectorio> entradasPadre = leerEntradas(padre);
            for (EntradaDirectorio entrada : entradasPadre) {
                String nombre = entrada.getNombre();
                if (entrada.getIdFCB() == actual.getId() && !nombre.equals(".") && !nombre.equals("..")) {
                    ruta = "/" + nombre + ruta;
                    break;
                }
            }
            actual = padre;
            entradasActual = entradasPadre;
        }
        return ruta;
    }

    /**
     * Revisa si un nombre se puede usar para un archivo o directorio.
     *
     * @param nombre nombre que se revisa.
     * @return true si es válido.
     */
    public boolean validarNombre(String nombre) {
        int tamañoNombre = 28;
        if (nombre.isEmpty() || nombre.length() > tamañoNombre) {
            return false;
        }
        if (nombre.contains("/") || nombre.equals(".") || nombre.equals("..")) {
            return false;
        }
        for (char letra : nombre.toCharArray()) {
            if (letra > 127) {
                return false;
            }
        }
        return true;
    }
}
