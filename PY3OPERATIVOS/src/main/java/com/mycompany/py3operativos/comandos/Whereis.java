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
 * Comando whereis de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Whereis implements Comando {

    /**
     * Busca en todo el sistema de archivos los archivos y directorios con un nombre
     * y muestra sus rutas.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        if (partes.length < 2) {
            System.out.println("Error: uso: whereis filename");
            return;
        }
        String nombre = partes[1];
        SistemaArchivos sistema = sesion.getSistema();
        ArrayList<String> rutas = new ArrayList<>();
        buscar(sistema, sistema.getTablaFCB().leer(0), "", nombre, rutas);
        if (rutas.isEmpty()) {
            System.out.println("No se encontró " + nombre + ".");
            return;
        }
        for (String ruta : rutas) {
            System.out.println(ruta);
        }
    }

    /**
     * Recorre un directorio y sus subdirectorios agregando las rutas de las
     * entradas con ese nombre.
     *
     * @param sistema    sistema de archivos montado.
     * @param directorio FCB del directorio que se recorre.
     * @param ruta       ruta absoluta del directorio ("" para la raíz).
     * @param nombre     nombre que se busca.
     * @param rutas      lista donde se agregan las rutas encontradas.
     * @throws IOException si falla la lectura.
     */
    private void buscar(SistemaArchivos sistema, FCB directorio, String ruta, String nombre, ArrayList<String> rutas)
            throws IOException {
        for (EntradaDirectorio entrada : sistema.getDirectorios().leerEntradas(directorio)) {
            String nombreEntrada = entrada.getNombre();
            if (nombreEntrada.equals(".") || nombreEntrada.equals("..")) {
                continue;
            }
            String rutaEntrada = ruta + "/" + nombreEntrada;
            if (nombreEntrada.equals(nombre)) {
                rutas.add(rutaEntrada);
            }
            FCB fcb = sistema.getTablaFCB().leer(entrada.getIdFCB());
            if (fcb.getTipo() == 2) {
                buscar(sistema, fcb, rutaEntrada, nombre, rutas);
            }
        }
    }
}
