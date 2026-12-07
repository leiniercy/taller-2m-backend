package tallerM2.tallerM2.support;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import tallerM2.tallerM2.configuration.service.AuthEntryPointJwt;

/**
 * Cadena de seguridad para slices MockMvc: replica el modelo vigente en producción
 * (URLs públicas, verificación por método vía @PreAuthorize) sin base de datos.
 */
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class TestSecurityConfig {

    @Bean
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http, AuthEntryPointJwt authEntryPointJwt) throws Exception {
        http.csrf().disable()
                .exceptionHandling().authenticationEntryPoint(authEntryPointJwt)
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests().anyRequest().permitAll();
        return http.build();
    }
}
