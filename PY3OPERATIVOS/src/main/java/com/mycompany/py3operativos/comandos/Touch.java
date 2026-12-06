/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import com.mycompany.py3operativos.SistemaArchivos;
import com.mycompany.py3operativos.estructuras.FCB;
import com.mycompany.py3operativos.estructuras.GestorDirectorios;
import com.mycompany.py3operativos.estructuras.Usuario;
import java.io.IOException;

/**
 * Comando touch de la consola.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class Touch implements Comando {

    /**
     * Crea un archivo vacío en el directorio actual.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal.
     * @throws IOException si falla la lectura o la escritura.
     */
    @Override
    public void ejecutar(String[] partes, Sesion sesion) throws IOException {
        SistemaArchivos sistema = sesion.getSistema();
        Usuario usuarioActual = sesion.getUsuarioActual();
        FCB directorioActual = sesion.getDirectorioActual();
        if (partes.length < 2) {
            System.out.println("Error: uso: touch filename");
            return;
        }
        String nombre = partes[1];
        if (!sesion.tienePermiso(sesion.actualizarDirectorio(), 2)) {
            System.out.println("Error: no tiene permiso para modificar este directorio.");
            return;
        }
        GestorDirectorios directorios = sistema.getDirectorios();
        directorioActual = sesion.actualizarDirectorio();
        if (!directorios.validarNombre(nombre)) {
            System.out
                    .println("Error: " + nombre + " no es un nombre válido (hasta 28 caracteres, sin tildes, ñ ni /).");
            return;
        }
        if (directorios.buscar(directorioActual, nombre) != -1) {
            System.out.println("Error: " + nombre + " ya existe.");
            return;
        }

        FCB archivo = sistema.getTablaFCB().crear(1, usuarioActual.getUid(), usuarioActual.getGid(), 6, 4);
        if (archivo == null) {
            System.out.println("Error: no hay FCB libres.");
            return;
        }
        if (!sistema.getAsignacion().inicializar(archivo)) {
            sistema.getTablaFCB().eliminar(archivo.getId());
            System.out.println("Error: no hay espacio para crear " + nombre + ".");
            return;
        }
        sistema.getTablaFCB().escribir(archivo);
        if (!directorios.agregarEntrada(directorioActual, nombre, archivo.getId())) {
            sistema.getAsignacion().liberarBloques(archivo);
            sistema.getTablaFCB().eliminar(archivo.getId());
            System.out.println("Error: no hay espacio para crear " + nombre + ".");
            return;
        }
        System.out.println("Archivo creado");
    }
}
