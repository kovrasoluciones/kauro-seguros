package com.kovra.custom.seguridad.sistemasdreglas;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.comandos.roles.ComandoPersistRol;
import com.kovra.custom.sistemasdreglas.AbstractSistemaDReglas;
import com.kovra.custom.sistemasdreglas.IReglaDSistema;
import com.kovra.custom.sistemasdreglas.qualifiers.ReglasDSistema;
import com.kovra.custom.sistemasdreglas.qualifiers.SistemasDReglas;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

/**
 * Sistema de reglas CDI que agrupa las validaciones previas al alta de un rol
 * de seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
@SistemasDReglas(KSeguridad.SistemasDReglas.SRPERSIROL)
public class SistemaDReglasPersistRol extends AbstractSistemaDReglas<ComandoPersistRol> {

    @Inject
    @ReglasDSistema(KSeguridad.ReglasDSistema.RENROL0000)
    IReglaDSistema<ComandoPersistRol> reglaExistenciaRol;

    /**
     * {@inheritDoc}
     */
    @Override
    protected List<IReglaDSistema<ComandoPersistRol>> obtenerReglasValidacion() {
        return List.of(this.reglaExistenciaRol);
    }

}
