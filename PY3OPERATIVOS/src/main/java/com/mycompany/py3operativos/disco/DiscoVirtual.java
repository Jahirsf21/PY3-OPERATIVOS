/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.py3operativos.disco;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * Disco virtual: maneja el archivo {@code .fs} como un arreglo de bloques.
 *
 * @author Deislher Sánchez Funez
 * @author Natalia Granados Rosales
 */
public class DiscoVirtual {

    private String ruta;
    private RandomAccessFile archivo;
    private long tamañoDisco;
    private int tamañoBloque;
    private int cantidadBloques;

    /**
     * Crea un disco asociado a un archivo {@code .fs}, todavía sin abrir.
     *
     * @param ruta ruta del archivo.
     */
    public DiscoVirtual(String ruta) {
        this.ruta = ruta;
        this.archivo = null;
        this.tamañoDisco = 0;
        this.tamañoBloque = 0;
        this.cantidadBloques = 0;
    }

    /**
     * Crea el archivo {@code .fs} con el tamaño indicado y lo abre; si ya existe,
     * lo reemplaza.
     *
     * @param tamañoEnBytes tamaño del disco en bytes.
     * @param tamañoBloque  tamaño de bloque en bytes.
     * @throws IOException si no se puede crear el archivo.
     */
    public void crear(long tamañoEnBytes, int tamañoBloque) throws IOException {
        if (archivo != null) {
            throw new IllegalStateException("El disco ya está abierto.");
        }
        if (tamañoEnBytes <= 0 || tamañoBloque <= 0 || tamañoEnBytes % tamañoBloque != 0) {
            throw new IllegalArgumentException("El tamaño del disco debe ser un múltiplo del tamaño de bloque.");
        }
        if (tamañoEnBytes / tamañoBloque > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("El disco tiene demasiados bloques.");
        }
        RandomAccessFile nuevo = new RandomAccessFile(ruta, "rw");
        try {
            nuevo.setLength(0);
            nuevo.setLength(tamañoEnBytes);
        } catch (IOException e) {
            nuevo.close();
            throw e;
        }
        this.archivo = nuevo;
        this.tamañoDisco = tamañoEnBytes;
        this.tamañoBloque = tamañoBloque;
        this.cantidadBloques = (int) (tamañoEnBytes / tamañoBloque);
    }

    /**
     * Abre el archivo {@code .fs} existente, todavía sin tamaño de bloque.
     *
     * @throws IOException si el archivo no existe o no se puede abrir.
     */
    public void abrir() throws IOException {
        if (archivo != null) {
            throw new IllegalStateException("El disco ya está abierto.");
        }
        File archivoDisco = new File(ruta);
        if (!archivoDisco.isFile()) {
            throw new FileNotFoundException("El disco no existe: " + ruta);
        }
        this.archivo = new RandomAccessFile(archivoDisco, "rw");
        this.tamañoDisco = archivo.length();
        this.tamañoBloque = 0;
        this.cantidadBloques = 0;
    }

    /**
     * Establece el tamaño de bloque y calcula la cantidad de bloques.
     *
     * @param tamañoBloque tamaño de bloque en bytes.
     */
    public void setTamañoBloque(int tamañoBloque) {
        if (archivo == null) {
            throw new IllegalStateException("El disco no está abierto.");
        }
        if (this.tamañoBloque != 0) {
            throw new IllegalStateException("El tamaño de bloque ya está establecido.");
        }
        if (tamañoBloque <= 0 || tamañoDisco % tamañoBloque != 0) {
            throw new IllegalArgumentException("El tamaño de bloque no divide exactamente al disco.");
        }
        if (tamañoDisco / tamañoBloque > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("El disco tiene demasiados bloques.");
        }
        this.tamañoBloque = tamañoBloque;
        this.cantidadBloques = (int) (tamañoDisco / tamañoBloque);
    }

    /**
     * Lee bytes desde una posición del archivo.
     *
     * @param posicion byte inicial.
     * @param cantidad cantidad de bytes.
     * @return los bytes leídos.
     * @throws IOException si falla la lectura.
     */
    public byte[] leerBytes(long posicion, int cantidad) throws IOException {
        validarRango(posicion, cantidad);
        byte[] datos = new byte[cantidad];
        archivo.seek(posicion);
        archivo.readFully(datos);
        return datos;
    }

    /**
     * Escribe bytes en una posición del archivo.
     *
     * @param posicion byte inicial.
     * @param datos    bytes a escribir.
     * @throws IOException si falla la escritura.
     */
    public void escribirBytes(long posicion, byte[] datos) throws IOException {
        validarRango(posicion, datos.length);
        archivo.seek(posicion);
        archivo.write(datos);
    }

    /**
     * Lee un bloque completo.
     *
     * @param numero número del bloque.
     * @return el contenido del bloque.
     * @throws IOException si falla la lectura.
     */
    public byte[] leerBloque(int numero) throws IOException {
        validarBloque(numero);
        return leerBytes((long) numero * tamañoBloque, tamañoBloque);
    }

    /**
     * Escribe un bloque completo.
     *
     * @param numero número del bloque.
     * @param datos  contenido del bloque.
     * @throws IOException si falla la escritura.
     */
    public void escribirBloque(int numero, byte[] datos) throws IOException {
        validarBloque(numero);
        if (datos.length != tamañoBloque) {
            throw new IllegalArgumentException("Los datos deben medir " + tamañoBloque + " bytes.");
        }
        escribirBytes((long) numero * tamañoBloque, datos);
    }

    /**
     * Cierra el archivo del disco.
     *
     * @throws IOException si falla el cierre.
     */
    public void cerrar() throws IOException {
        if (archivo != null) {
            archivo.close();
            archivo = null;
        }
    }

    /**
     * Verifica que el disco esté abierto, con tamaño de bloque y que el bloque
     * exista.
     *
     * @param numero número del bloque.
     */
    private void validarBloque(int numero) {
        if (archivo == null) {
            throw new IllegalStateException("El disco no está abierto.");
        }
        if (tamañoBloque == 0) {
            throw new IllegalStateException("El tamaño de bloque no está establecido.");
        }
        if (numero < 0 || numero >= cantidadBloques) {
            throw new IllegalArgumentException("El bloque " + numero + " no existe.");
        }
    }

    /**
     * Verifica que el disco esté abierto y que un rango de bytes esté dentro de él.
     *
     * @param posicion byte inicial.
     * @param cantidad cantidad de bytes.
     */
    private void validarRango(long posicion, int cantidad) {
        if (archivo == null) {
            throw new IllegalStateException("El disco no está abierto.");
        }
        if (cantidad <= 0 || posicion < 0 || posicion + cantidad > tamañoDisco) {
            throw new IllegalArgumentException("El rango de bytes se sale del disco.");
        }
    }

    /**
     * Obtiene la ruta del archivo.
     *
     * @return ruta del archivo.
     */
    public String getRuta() {
        return ruta;
    }

    /**
     * Obtiene el tamaño del disco.
     *
     * @return tamaño en bytes.
     */
    public long getTamañoDisco() {
        return tamañoDisco;
    }

    /**
     * Obtiene el tamaño de bloque.
     *
     * @return tamaño de bloque en bytes.
     */
    public int getTamañoBloque() {
        return tamañoBloque;
    }

    /**
     * Obtiene la cantidad de bloques.
     *
     * @return cantidad de bloques.
     */
    public int getCantidadBloques() {
        return cantidadBloques;
    }
}
