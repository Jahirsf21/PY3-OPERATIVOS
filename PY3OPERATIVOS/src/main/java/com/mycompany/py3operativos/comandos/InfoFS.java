/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.SuperBloque;

/**
 * Comando infoFS de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class InfoFS implements Comando {

    /**
     * Muestra el nombre, el tamaño y el espacio usado y disponible del sistema de
     * archivos.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) {
        SistemaArchivos sistema = sesion.getSistema();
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
}
