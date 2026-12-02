package com.leviplus.acceso;

import com.leviplus.acceso.model.Rol;
import com.leviplus.acceso.model.Usuario;
import com.leviplus.acceso.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerfilTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    UsuarioRepository usuarios;
    @Autowired
    PasswordEncoder codificador;

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        usuarios.save(new Usuario("Ana Admin", "ana", codificador.encode("clave-de-prueba"), Rol.ADMINISTRADOR));
        usuarios.save(new Usuario("Beto Ventas", "beto", codificador.encode("clave-de-prueba"), Rol.ENCARGADO_DE_VENTAS));
    }

    @Test
    void elInicioSaludaConElNombreCompleto() throws Exception {
        mvc.perform(get("/").with(user("beto").roles("ENCARGADO_DE_VENTAS")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hola <span>Beto Ventas</span>")));
    }

    @Test
    void cualquierRolVeSuPerfilPeroSinSesionNo() throws Exception {
        mvc.perform(get("/perfil").with(user("beto").roles("ENCARGADO_DE_VENTAS")))
                .andExpect(status().isOk())
                .andExpect(view().name("acceso/perfil"));
        mvc.perform(get("/perfil")).andExpect(status().is3xxRedirection());
    }

    @Test
    void cambiaSoloElNombreCompletoYSigueConLaSesion() throws Exception {
        mvc.perform(post("/perfil/datos").with(user("beto").roles("ENCARGADO_DE_VENTAS")).with(csrf())
                        .param("nombreCompleto", "Beto José Ramírez")
                        .param("nombreUsuario", "beto"))
                .andExpect(redirectedUrl("/perfil"))
                .andExpect(flash().attributeExists("ok"));
        Usuario beto = usuarios.findByNombreUsuario("beto").orElseThrow();
        assertThat(beto.getNombreCompleto()).isEqualTo("Beto José Ramírez");
    }

    @Test
    void cambiaNombreYUsuarioYPideIngresarDeNuevo() throws Exception {
        mvc.perform(post("/perfil/datos").with(user("beto").roles("ENCARGADO_DE_VENTAS")).with(csrf())
                        .param("nombreCompleto", "Alberto Pérez")
                        .param("nombreUsuario", "beto.nuevo"))
                .andExpect(redirectedUrl("/login?usuarioCambiado"));
        assertThat(usuarios.existsByNombreUsuario("beto")).isFalse();
        Usuario beto = usuarios.findByNombreUsuario("beto.nuevo").orElseThrow();
        assertThat(beto.getNombreCompleto()).isEqualTo("Alberto Pérez");
    }

    @Test
    void datosInvalidosOUsuarioOcupadoSeRechazan() throws Exception {
        String[][] casos = {{"Beto", "ana"}, {"Beto", "con espacios"}, {"", "beto"}};
        for (String[] c : casos) {
            mvc.perform(post("/perfil/datos").with(user("beto").roles("ENCARGADO_DE_VENTAS")).with(csrf())
                            .param("nombreCompleto", c[0]).param("nombreUsuario", c[1]))
                    .andExpect(status().isOk()).andExpect(view().name("acceso/perfil"));
        }
        Usuario beto = usuarios.findByNombreUsuario("beto").orElseThrow();
        assertThat(beto.getNombreCompleto()).isEqualTo("Beto Ventas");
    }

    @Test
    void cambiaLaContrasenaConLaActualCorrecta() throws Exception {
        mvc.perform(post("/perfil/contrasena").with(user("beto").roles("ENCARGADO_DE_VENTAS")).with(csrf())
                        .param("contrasenaActual", "clave-de-prueba")
                        .param("contrasenaNueva", "clave-nueva-123")
                        .param("confirmacion", "clave-nueva-123"))
                .andExpect(redirectedUrl("/perfil"))
                .andExpect(flash().attributeExists("ok"));
        Usuario beto = usuarios.findByNombreUsuario("beto").orElseThrow();
        assertThat(codificador.matches("clave-nueva-123", beto.getContrasenaHash())).isTrue();
    }

    @Test
    void contrasenaActualIncorrectaConfirmacionDistintaOCortaNoCambian() throws Exception {
        String[][] casos = {
                {"equivocada", "clave-nueva-123", "clave-nueva-123"},
                {"clave-de-prueba", "clave-nueva-123", "otra-distinta-1"},
                {"clave-de-prueba", "corta", "corta"},
                {"clave-de-prueba", "clave-de-prueba", "clave-de-prueba"},
        };
        for (String[] c : casos) {
            mvc.perform(post("/perfil/contrasena").with(user("beto").roles("ENCARGADO_DE_VENTAS")).with(csrf())
                            .param("contrasenaActual", c[0]).param("contrasenaNueva", c[1]).param("confirmacion", c[2]))
                    .andExpect(status().isOk()).andExpect(view().name("acceso/perfil"));
        }
        Usuario beto = usuarios.findByNombreUsuario("beto").orElseThrow();
        assertThat(codificador.matches("clave-de-prueba", beto.getContrasenaHash())).isTrue();
    }
}
