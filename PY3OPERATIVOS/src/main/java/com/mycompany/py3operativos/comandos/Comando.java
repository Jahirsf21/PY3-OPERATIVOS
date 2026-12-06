/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.comandos;

import com.mycompany.py3operativos.Sesion;
import java.io.IOException;

/**
 * Comando de la consola: cada comando del sistema de archivos implementa esta
 * interfaz.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public interface Comando {

    /**
     * Ejecuta el comando.
     *
     * @param partes comando y sus argumentos.
     * @param sesion sesión de la terminal que lo ejecuta.
     * @throws IOException si falla la lectura o la escritura del disco.
     */
    void ejecutar(String[] partes, Sesion sesion) throws IOException;
}
