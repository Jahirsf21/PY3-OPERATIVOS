/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.EntradaDirectorio;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Comando mv de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Mv implements Comando {

    /**
     * Mueve un archivo o directorio a una carpeta del directorio actual (o a ..), o
     * le cambia el nombre.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        FCB directorioActual = sesion.getDirectorioActual();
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
        if (!sesion.tienePermiso(sesion.actualizarDirectorio(), 2)) {
            System.out.println("Error: no tiene permiso para modificar este directorio.");
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sesion.actualizarDirectorio();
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
        if (!sesion.tienePermiso(carpeta, 2)) {
            System.out.println("Error: no tiene permiso para modificar " + destino + ".");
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
}
