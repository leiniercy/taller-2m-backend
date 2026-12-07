package tallerM2.tallerM2;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import tallerM2.tallerM2.configuration.service.UserDetailsImpl;
import tallerM2.tallerM2.controller.AuthController;
import tallerM2.tallerM2.controller.UserController;
import tallerM2.tallerM2.controller.ProductController;

import java.util.List;

/**
 * Validación de los huecos críticos corregidos (C1, C2, C4 del spec de la tarea 1).
 * C1: GET /api/v1/auth/email/{email} exige ADMIN|MODERATOR y no devuelve la clave en el body.
 * C2: PUT /api/v1/user/change/password/{id} — USER solo su propio id.
 * C4: GET /api/v1/product/image/{name} valida el name (rechaza .. / \ -> 400).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({AuthController.class, UserController.class, ProductController.class})
class SecurityCriticalMockMvcTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private tallerM2.tallerM2.services.servicesImpl.UserService userService;

    @MockBean
    private tallerM2.tallerM2.services.servicesImpl.ProductService productService;

    @MockBean
    private tallerM2.tallerM2.utils.MinioAdapter minioAdapter;

    @BeforeEach
    void setUp() {
    }

    /* ---------- C1: email reset sin clave en el body ---------- */

    @Test
    @WithMockUser(roles = "ADMIN")
    void c1_email_reset_admin_200_no_clave_en_body() throws Exception {
        mockMvc.perform(get("/api/v1/auth/email/[EMAIL_2]"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Clave enviada")))
                .andExpect(result -> org.hamcrest.MatcherAssert.assertThat(
                        result.getResponse().getContentAsString(),
                        org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("claveAleatoria"))));
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void c1_email_reset_moderator_200() throws Exception {
        mockMvc.perform(get("/api/v1/auth/email/[EMAIL_2]"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void c1_email_reset_user_403() throws Exception {
        mockMvc.perform(get("/api/v1/auth/email/[EMAIL_2]"))
                .andExpect(status().isForbidden());
    }

    @Test
    void c1_email_reset_sin_token_401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/email/[EMAIL_2]"))
                .andExpect(status().isUnauthorized());
    }

    /* ---------- C2: cambio de contraseña con identidad ---------- */

    @Test
    void c2_change_password_usuario_proprio_id_200() throws Exception {
        UserDetailsImpl ud = new UserDetailsImpl(1L, "user1", "[EMAIL_3]", "taller", "pass",
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
        mockMvc.perform(put("/api/v1/user/change/password/1")
                        .with(user(auth))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nuevapass"))
                .andExpect(status().isOk());
    }

    @Test
    void c2_change_password_usuario_id_ajeno_403() throws Exception {
        UserDetailsImpl ud = new UserDetailsImpl(1L, "user1", "[EMAIL_3]", "taller", "pass",
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
        mockMvc.perform(put("/api/v1/user/change/password/2")
                        .with(user(auth))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nuevapass"))
                .andExpect(status().isForbidden());
    }

    @Test
    void c2_change_password_admin_id_ajeno_200() throws Exception {
        UserDetailsImpl ud = new UserDetailsImpl(99L, "admin", "[EMAIL_4]", "taller", "pass",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
        mockMvc.perform(put("/api/v1/user/change/password/2")
                        .with(user(auth))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nuevapass"))
                .andExpect(status().isOk());
    }

    @Test
    void c2_change_password_moderator_id_ajeno_200() throws Exception {
        UserDetailsImpl ud = new UserDetailsImpl(88L, "mod", "[EMAIL_5]", "taller", "pass",
                List.of(new SimpleGrantedAuthority("ROLE_MODERATOR")));
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
        mockMvc.perform(put("/api/v1/user/change/password/2")
                        .with(user(auth))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nuevapass"))
                .andExpect(status().isOk());
    }

    /* ---------- C4: validación del name de la imagen ---------- */

    @Test
    void c4_imagen_nombre_valido_no_400_por_nombre() throws Exception {
        mockMvc.perform(get("/api/v1/product/image/foto.png"))
                .andExpect(status().isNotEqualTo(400));
    }

    @Test
    void c4_imagen_nombre_con_puntos_puntos_400() throws Exception {
        mockMvc.perform(get("/api/v1/product/image/../../etc/passwd"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void c4_imagen_nombre_con_barra_400() throws Exception {
        mockMvc.perform(get("/api/v1/product/image/a/b"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void c4_imagen_nombre_con_barra_invertida_400() throws Exception {
        mockMvc.perform(get("/api/v1/product/image/a\\b"))
                .andExpect(status().isBadRequest());
    }
}
