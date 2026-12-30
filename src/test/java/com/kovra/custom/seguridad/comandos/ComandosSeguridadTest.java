package com.kovra.custom.seguridad.comandos;

import com.kovra.custom.seguridad.comandos.roles.ComandoPersistRol;
import com.kovra.custom.seguridad.comandos.usuarios.ComandoPersistUsuario;
import com.kovra.custom.seguridad.dtos.RequestRol;
import com.kovra.custom.seguridad.dtos.RequestUsuario;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para los comandos inmutables {@link ComandoPersistRol} y
 * {@link ComandoPersistUsuario}: normalización, validación de nulos y
 * protección de contraseña en {@code toString()}.
 *
 * @since KAURO-SEGUROS-1.0.0
 * @author Sergio_MP
 */
class ComandosSeguridadTest {

    @Test
    void testComandoPersistRolNormalizaYValidaNulos() {
        RequestRol request = new RequestRol("  rolnuevo00  ", "  Rol de prueba  ");
        ComandoPersistRol comando = ComandoPersistRol.of(request);

        assertEquals("ROLNUEVO00", comando.codigoDRol());
        assertEquals("ROL DE PRUEBA", comando.descripcionDRol());

        assertThrows(NullPointerException.class, () -> ComandoPersistRol.of(null));
        assertThrows(NullPointerException.class, () -> new ComandoPersistRol(null, "DESC"));
        assertThrows(NullPointerException.class, () -> new ComandoPersistRol("ROLNUEVO00", null));
    }

    @Test
    void testComandoPersistUsuarioNormalizaYProtegePasswordEnToString() {
        String passwordPlano = "ClaveSegura123!";
        RequestUsuario request = new RequestUsuario(
                "  Ana.Lopez@Kovra.ES  ",
                passwordPlano,
                "  Ana  ",
                "  López  ",
                "   ");
        ComandoPersistUsuario comando = ComandoPersistUsuario.of(request);

        assertEquals("ana.lopez@kovra.es", comando.emailDUsuario());
        assertEquals(passwordPlano, comando.passwordDUsuario());
        assertEquals("ANA", comando.nombreDUsuario());
        assertEquals("LÓPEZ", comando.apellido1DUsuario());
        assertNull(comando.apellido2DUsuario());

        String representacion = comando.toString();
        assertTrue(representacion.contains("passwordDUsuario=[PROTECTED]"));
        assertFalse(representacion.contains(passwordPlano));

        ComandoPersistUsuario conApellido2 = new ComandoPersistUsuario(
                "ana@kovra.es", passwordPlano, "ana", "lópez", "  garcía  ");
        assertEquals("GARCÍA", conApellido2.apellido2DUsuario());

        assertThrows(NullPointerException.class, () -> ComandoPersistUsuario.of(null));
        assertThrows(NullPointerException.class, () -> new ComandoPersistUsuario(null, passwordPlano, "Ana", "López", null));
        assertThrows(NullPointerException.class, () -> new ComandoPersistUsuario("ana@kovra.es", null, "Ana", "López", null));
        assertThrows(NullPointerException.class, () -> new ComandoPersistUsuario("ana@kovra.es", passwordPlano, null, "López", null));
        assertThrows(NullPointerException.class, () -> new ComandoPersistUsuario("ana@kovra.es", passwordPlano, "Ana", null, null));
    }
}
