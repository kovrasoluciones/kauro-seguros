package com.kovra.custom.seguridad.sistemasdreglas;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.sistemasdreglas.AbstractSistemaDReglas;
import com.kovra.custom.sistemasdreglas.qualifiers.SistemasDReglas;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

/**
 * Sistema de reglas CDI que agrupa las validaciones previas al alta de un
 * usuario de seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
@SistemasDReglas(KSeguridad.SistemasDReglas.SRPERSIUSU)
public class SistemaDReglasPersistUsuario extends AbstractSistemaDReglas {

    /**
     * {@inheritDoc}
     */
    @Override
    protected List<String> obtenerReglasValidacion() {
        List<String> lista = new ArrayList<>();
        lista.add(KSeguridad.ReglasDSistema.RUSUAR0000);
        return lista;
    }

}
