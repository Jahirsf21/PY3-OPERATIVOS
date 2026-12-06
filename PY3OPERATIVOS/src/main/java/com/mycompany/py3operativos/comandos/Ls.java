/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.EntradaDirectorio;
import com.mycompany.py3operativos.estructuras.FCB;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Comando ls de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Ls implements Comando {

    /**
     * Lista los archivos y directorios del directorio actual; los directorios
     * terminan en "/". Con -R lista los subdirectorios.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        FCB directorioActual = sesion.getDirectorioActual();
        boolean recursivo = (partes.length == 2 && partes[1].equals("-R"));
        if (partes.length > 1 && !recursivo) {
            System.out.println("Error: uso: ls o ls -R");
            return;
        }
        listar(sesion, directorioActual, ".", recursivo);
    }

    /**
     * Muestra el contenido de un directorio y, si es recursivo, el de sus
     * subdirectorios.
     *
     * @param sesion     sesión de la terminal.
     * @param directorio FCB del directorio a listar.
     * @param ruta       ruta que se muestra como encabezado.
     * @param recursivo  si se entra en los subdirectorios.
     * @throws IOException si falla la lectura.
     */
    private void listar(Sesion sesion, FCB directorio, String ruta, boolean recursivo) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        if (!sesion.tienePermiso(directorio, 4)) {
            System.out.println("Error: no tiene permiso para listar " + ruta + ".");
            return;
        }
        if (recursivo) {
            System.out.println(ruta + ":");
        }
        ArrayList<FCB> subdirectorios = new ArrayList<>();
        ArrayList<String> nombresSubdirectorios = new ArrayList<>();
        for (EntradaDirectorio entrada : sistema.getDirectorios().leerEntradas(directorio)) {
            String nombre = entrada.getNombre();
            if (nombre.equals(".") || nombre.equals("..")) {
                continue;
            }
            FCB fcb = sistema.getTablaFCB().leer(entrada.getIdFCB());
            if (fcb.getTipo() == 2) {
                System.out.println(nombre + "/");
                subdirectorios.add(fcb);
                nombresSubdirectorios.add(nombre);
            } else {
                System.out.println(nombre);
            }
        }
        if (!recursivo) {
            return;
        }
        for (int i = 0; i < subdirectorios.size(); i++) {
            System.out.println();
            listar(sesion, subdirectorios.get(i), ruta + "/" + nombresSubdirectorios.get(i), true);
        }
    }
}
