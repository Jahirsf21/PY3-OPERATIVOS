/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.ArchivoAbierto;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.Grupo;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Comando viewFCB de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class ViewFCB implements Comando {

    /**
     * Muestra los atributos del FCB de un archivo o directorio del directorio
     * actual.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        FCB directorioActual = sesion.getDirectorioActual();
        if (partes.length < 2) {
            System.out.println("Error: uso: viewFCB filename");
            return;
        }
        String nombre = partes[1];
        directorioActual = sesion.actualizarDirectorio();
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
}
