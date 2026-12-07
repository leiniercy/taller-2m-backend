package tallerM2.tallerM2.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.security.test.context.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tallerM2.tallerM2.configuration.jwt.JwtUtil;
import tallerM2.tallerM2.configuration.service.AuthEntryPointJwt;
import tallerM2.tallerM2.repository.RoleRepository;
import tallerM2.tallerM2.repository.UserRepository;
import tallerM2.tallerM2.services.servicesImpl.UserService;
import tallerM2.tallerM2.support.TestSecurityConfig;
import tallerM2.tallerM2.utils.EmailSenderService;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.body;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Contrato de C1: GET /api/v1/auth/email/{email} exige ADMIN/MODERATOR y la
 * respuesta no incluye la clave generada.
 */
@WebMvcTest(controllers = AuthController.class)
@Import(TestSecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private WebApplicationContext wac;

    @MockBean
    private EmailSenderService senderService;
    @MockBean
    private UserService userService;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private RoleRepository roleRepository;
    @MockBean
    private PasswordEncoder passwordEncoder;
    @MockBean
    private AuthenticationManager authenticationManager;
    @MockBean
    private JwtUtil jwtUtil;
    @MockBean
    private AuthEntryPointJwt authEntryPointJwt;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    @Test
    void emailSinTokenRetorna401() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/email/a@b.c"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void emailConRolUserRetorna403() throws Exception {
        RequestPostProcessor rolUser = SecurityMockMvcRequestPostProcessors
                .user("u").roles("USER");
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/email/a@b.c").with(rolUser))
                .andExpect(status().isForbidden());
    }

    @Test
    void emailConRolModeratorRetorna200SinLaClave() throws Exception {
        RequestPostProcessor rolModerator = SecurityMockMvcRequestPostProcessors
                .user("m").roles("MODERATOR");
        ArgumentCaptor<String> cuerpoEmail = ArgumentCaptor.forClass(String.class);
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/email/a@b.c").with(rolModerator))
                .andExpect(status().isOk())
                .andDo(result -> {
                    Mockito.verify(senderService).sendSimpleEmail(Mockito.eq("a@b.c"),
                            Mockito.anyString(), cuerpoEmail.capture());
                    String clave = extraerClave(cuerpoEmail.getValue());
                    result.andExpect(body().string(not(org.hamcrest.Matchers.containsString(clave))));
                });
    }

    @Test
    void emailConRolAdminRetorna200SinLaClave() throws Exception {
        RequestPostProcessor rolAdmin = SecurityMockMvcRequestPostProcessors
                .user("a").roles("ADMIN");
        ArgumentCaptor<String> cuerpoEmail = ArgumentCaptor.forClass(String.class);
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/email/a@b.c").with(rolAdmin))
                .andExpect(status().isOk())
                .andDo(result -> {
                    Mockito.verify(senderService).sendSimpleEmail(Mockito.eq("a@b.c"),
                            Mockito.anyString(), cuerpoEmail.capture());
                    String clave = extraerClave(cuerpoEmail.getValue());
                    result.andExpect(body().string(not(org.hamcrest.Matchers.containsString(clave))));
                });
    }

    @Test
    void emailConFalloDeEnvioRetorna400() throws Exception {
        RequestPostProcessor rolAdmin = SecurityMockMvcRequestPostProcessors.user("a").roles("ADMIN");
        Mockito.doThrow(new RuntimeException("smtp caido"))
                .when(senderService).sendSimpleEmail(Mockito.anyString(), Mockito.anyString(), Mockito.anyString());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/auth/email/a@b.c").with(rolAdmin))
                .andExpect(status().isBadRequest());
    }

    private static String extraerClave(String cuerpoEmail) {
        int indice = cuerpoEmail.lastIndexOf("Su nueva contraseña es ");
        return cuerpoEmail.substring(indice + "Su nueva contraseña es ".length());
    }
}
