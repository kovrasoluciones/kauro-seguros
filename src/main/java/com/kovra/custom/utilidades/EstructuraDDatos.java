package com.kovra.custom.utilidades;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Contenedor clave-valor empleado para transportar y normalizar datos entre
 * gestores, sistemas de reglas y servicios.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public final class EstructuraDDatos {

    private final Map<String, Object> almacenDDatos = new HashMap<>();

    /**
     * Recupera el valor asociado a una clave sin aplicar conversión.
     *
     * @param key clave del dato solicitado
     * @return valor almacenado o {@code null} si no existe
     */
    public Object getValor(String key) {
        Object value = this.almacenDDatos.get(key);
        return value;
    }

    /**
     * Recupera el valor asociado a una clave como texto recortado conservando
     * mayúsculas y minúsculas originales.
     *
     * @param key clave del dato solicitado
     * @return texto recortado o cadena vacía si el valor es {@code null}
     */
    public String getValorStringOriginal(String key) {
        Object value = getValor(key);
        return value == null ? "" : String.valueOf(value).trim();
    }

    /**
     * Recupera el valor asociado a una clave como texto recortado y convertido
     * a mayúsculas usando {@link Locale#ROOT}.
     *
     * @param key clave del dato solicitado
     * @return texto normalizado en mayúsculas o cadena vacía si es {@code null}
     */
    public String getValorString(String key) {
        String value = getValorStringOriginal(key);
        return value.toUpperCase(Locale.ROOT);
    }

    /**
     * Añade o reemplaza un valor en el almacén de datos.
     *
     * @param key clave identificativa del dato
     * @param value valor a almacenar
     */
    public void addValor(String key, Object value) {
        this.almacenDDatos.put(key, value);
    }

}
