package com.kovra.custom.seguridad.sistemasdreglas;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.comandos.usuarios.ComandoPersistUsuario;
import com.kovra.custom.sistemasdreglas.AbstractSistemaDReglas;
import com.kovra.custom.sistemasdreglas.IReglaDSistema;
import com.kovra.custom.sistemasdreglas.qualifiers.ReglasDSistema;
import com.kovra.custom.sistemasdreglas.qualifiers.SistemasDReglas;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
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
public class SistemaDReglasPersistUsuario extends AbstractSistemaDReglas<ComandoPersistUsuario> {

    @Inject
    @ReglasDSistema(KSeguridad.ReglasDSistema.RUSUAR0000)
    IReglaDSistema<ComandoPersistUsuario> reglaExistenciaUsuario;

    /**
     * {@inheritDoc}
     */
    @Override
    protected List<IReglaDSistema<ComandoPersistUsuario>> obtenerReglasValidacion() {
        return List.of(this.reglaExistenciaUsuario);
    }

}
