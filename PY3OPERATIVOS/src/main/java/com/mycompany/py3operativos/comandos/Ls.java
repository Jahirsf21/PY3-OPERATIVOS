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

/**
 * Comando ls de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Ls implements Comando {

    /**
     * Lista los archivos y directorios del directorio actual; los directorios
     * terminan en "/".
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        FCB directorioActual = sesion.getDirectorioActual();
        if (!sesion.tienePermiso(directorioActual, 4)) {
            System.out.println("Error: no tiene permiso para listar este directorio.");
            return;
        }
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
}
