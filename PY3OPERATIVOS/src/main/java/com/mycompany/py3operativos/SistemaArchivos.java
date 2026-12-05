/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos;

import com.mycompany.py3operativos.disco.DiscoVirtual;
import com.mycompany.py3operativos.estructuras.Bitmap;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import com.mycompany.py3operativos.estructuras.MBR;
import com.mycompany.py3operativos.estructuras.SuperBloque;
import com.mycompany.py3operativos.estructuras.TablaArchivosAbiertos;
import com.mycompany.py3operativos.estructuras.TablaFCB;
import com.mycompany.py3operativos.estructuras.TablaGrupos;
import com.mycompany.py3operativos.estructuras.TablaUsuarios;
import com.mycompany.py3operativos.organizacion.Asignacion;
import com.mycompany.py3operativos.organizacion.AsignacionContigua;
import com.mycompany.py3operativos.organizacion.AsignacionEnlazada;
import com.mycompany.py3operativos.organizacion.AsignacionIndexada;
import java.io.IOException;

/**
 * Sistema de archivos montado: reúne el disco y todas sus estructuras.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class SistemaArchivos {

    private DiscoVirtual disco;
    private SuperBloque superBloque;
    private Bitmap bitmapBloques;
    private Bitmap bitmapFCB;
    private TablaFCB tablaFCB;
    private TablaUsuarios tablaUsuarios;
    private TablaGrupos tablaGrupos;
    private Asignacion asignacion;
    private GestorDirectorios directorios;
    private TablaArchivosAbiertos archivosAbiertos;

    /**
     * Crea un disco nuevo con el usuario root y los directorios /, /user y
     * /user/root.
     *
     * @param ruta           ruta del archivo .fs.
     * @param nombre         nombre del sistema de archivos.
     * @param tamañoMB       tamaño del disco en MB.
     * @param tamañoBloque   tamaño de bloque en bytes.
     * @param estrategia     0 = contigua, 1 = enlazada, 2 = indexada.
     * @param contraseñaRoot contraseña del usuario root.
     * @throws IOException si falla la escritura.
     */
    public void formatear(String ruta, String nombre, int tamañoMB, int tamañoBloque, int estrategia,
            String contraseñaRoot) throws IOException {
        long tamañoDisco = (long) tamañoMB * 1024 * 1024;
        int tamañoSector = 512;

        disco = new DiscoVirtual(ruta);
        disco.crear(tamañoDisco, tamañoBloque);
        superBloque = new SuperBloque(nombre, estrategia, tamañoDisco, tamañoBloque);

        byte[] ceros = new byte[tamañoBloque];
        for (int i = 0; i < superBloque.getInicioDatos(); i++) {
            disco.escribirBloque(i, ceros);
        }
        MBR mbr = new MBR();
        disco.escribirBytes(0, mbr.serializar());
        disco.escribirBytes((long) mbr.getPrimerSector() * tamañoSector, superBloque.serializar());

        crearEstructuras();
        bitmapBloques.ocupar(0, superBloque.getInicioDatos());

        tablaGrupos.crear("root");
        tablaUsuarios.crear("root", "root", contraseñaRoot, 0);
        FCB raiz = directorios.crearRaiz(0, 0, 7, 5);
        FCB user = directorios.crearDirectorio(raiz, "user", 0, 0, 7, 5);
        directorios.crearDirectorio(user, "root", 0, 0, 7, 5);
    }

    /**
     * Abre un disco existente y carga sus estructuras.
     *
     * @param ruta ruta del archivo .fs.
     * @return true si el disco es válido, false si no.
     * @throws IOException si falla la lectura.
     */
    public boolean montar(String ruta) throws IOException {
        int tamañoSector = 512;
        int tamañoMBRSuperBloque = 1024;
        ParserDisco parser = new ParserDisco();

        disco = new DiscoVirtual(ruta);
        disco.abrir();
        if (disco.getTamañoDisco() < tamañoMBRSuperBloque) {
            disco.cerrar();
            return false;
        }

        MBR mbr = new MBR(disco.leerBytes(0, tamañoSector));
        if (!parser.validarMBR(mbr)) {
            disco.cerrar();
            return false;
        }
        superBloque = new SuperBloque(disco.leerBytes((long) mbr.getPrimerSector() * tamañoSector, tamañoSector));
        if (!parser.validarSuperBloque(superBloque, disco.getTamañoDisco())) {
            disco.cerrar();
            return false;
        }

        disco.setTamañoBloque(superBloque.getTamañoBloque());
        crearEstructuras();
        bitmapBloques.cargar();
        bitmapFCB.cargar();
        return true;
    }

    /**
     * Cierra el disco.
     *
     * @throws IOException si falla el cierre.
     */
    public void desmontar() throws IOException {
        disco.cerrar();
    }

    /**
     * Obtiene el superbloque.
     *
     * @return superbloque del disco.
     */
    public SuperBloque getSuperBloque() {
        return superBloque;
    }

    /**
     * Obtiene el bitmap de bloques.
     *
     * @return bitmap de bloques.
     */
    public Bitmap getBitmapBloques() {
        return bitmapBloques;
    }

    /**
     * Obtiene el bitmap de FCB.
     *
     * @return bitmap de FCB.
     */
    public Bitmap getBitmapFCB() {
        return bitmapFCB;
    }

    /**
     * Obtiene la tabla de FCB.
     *
     * @return tabla de FCB.
     */
    public TablaFCB getTablaFCB() {
        return tablaFCB;
    }

    /**
     * Obtiene la tabla de usuarios.
     *
     * @return tabla de usuarios.
     */
    public TablaUsuarios getTablaUsuarios() {
        return tablaUsuarios;
    }

    /**
     * Obtiene la tabla de grupos.
     *
     * @return tabla de grupos.
     */
    public TablaGrupos getTablaGrupos() {
        return tablaGrupos;
    }

    /**
     * Obtiene la estrategia de asignación.
     *
     * @return asignación del disco.
     */
    public Asignacion getAsignacion() {
        return asignacion;
    }

    /**
     * Obtiene el gestor de directorios.
     *
     * @return gestor de directorios.
     */
    public GestorDirectorios getDirectorios() {
        return directorios;
    }

    /**
     * Obtiene la tabla de archivos abiertos del sistema.
     *
     * @return tabla de archivos abiertos.
     */
    public TablaArchivosAbiertos getArchivosAbiertos() {
        return archivosAbiertos;
    }

    /**
     * Crea las estructuras en memoria a partir del superbloque.
     */
    private void crearEstructuras() {
        int inicioDatos = superBloque.getInicioDatos();

        bitmapBloques = new Bitmap(disco, superBloque.getInicioBitmapBloques(), superBloque.getCantidadBloques());
        bitmapFCB = new Bitmap(disco, superBloque.getInicioBitmapFCB(), superBloque.getCantidadFCB());
        tablaFCB = new TablaFCB(disco, superBloque.getInicioTablaFCB(), bitmapFCB);
        tablaUsuarios = new TablaUsuarios(disco, superBloque.getInicioUsuarios());
        tablaGrupos = new TablaGrupos(disco, superBloque.getInicioGrupos());

        if (superBloque.getEstrategia() == 0) {
            asignacion = new AsignacionContigua(disco, bitmapBloques, inicioDatos);
        } else if (superBloque.getEstrategia() == 1) {
            asignacion = new AsignacionEnlazada(disco, bitmapBloques, inicioDatos);
        } else {
            asignacion = new AsignacionIndexada(disco, bitmapBloques, inicioDatos);
        }
        directorios = new GestorDirectorios(tablaFCB, asignacion);
        archivosAbiertos = new TablaArchivosAbiertos();
    }
}
