package tallerM2.tallerM2;

import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import tallerM2.tallerM2.repository.RoleRepository;
import tallerM2.tallerM2.repository.UserRepository;

@SpringBootApplication
public class TallerM2Application {

    private static final Logger logger = LoggerFactory.getLogger(TallerM2Application.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${taller2M.app.jwtSecret:}")
    private String jwtSecret;

    @Value("${taller2M.app.secret.user:}")
    private String secretUser;

    @Value("${taller2M.app.secret.password:}")
    private String secretPassword;

    @Value("${spring.datasource.username:}")
    private String dbUsername;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    @Value("${minio.accessKey:}")
    private String minioAccessKey;

    @Value("${minio.secretKey:}")
    private String minioSecretKey;

    public static void main(String[] args) {
        SpringApplication.run(TallerM2Application.class, args);
    }

    @PostConstruct
    public void validarVariablesRequeridas() {
        String[] faltantes = new String[] {
            jwtSecret.isBlank() ? "taller2M.app.jwtSecret" : null,
            secretUser.isBlank() ? "taller2M.app.secret.user" : null,
            secretPassword.isBlank() ? "taller2M.app.secret.password" : null,
            dbUsername.isBlank() ? "spring.datasource.username" : null,
            dbPassword.isBlank() ? "spring.datasource.password" : null,
            minioAccessKey.isBlank() ? "minio.accessKey" : null,
            minioSecretKey.isBlank() ? "minio.secretKey" : null
        };
        StringBuilder mensaje = new StringBuilder("Faltan variables de entorno requeridas: ");
        boolean algunaFalta = false;
        for (String nombre : faltantes) {
            if (nombre != null) {
                if (algunaFalta) {
                    mensaje.append(", ");
                }
                mensaje.append(nombre);
                algunaFalta = true;
            }
        }
        if (algunaFalta) {
            throw new IllegalStateException(mensaje.toString());
        }
    }
}
