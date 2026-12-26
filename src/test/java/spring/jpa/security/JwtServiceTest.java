package spring.jpa.security;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretBase64",
                "SWl0R2VzdGlvblN0YWdlc1NlY3JldEtleTIwMjYyMDI3U3ByaW5nQm9vdEp3dFN0YXRlbGVzcw==");
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);
    }

    @Test
    void genererEtValiderTokenJwt() {
        UserDetails user = new User("admin", "secret",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtService.genererToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extraireUsername(token)).isEqualTo("admin");
        assertThat(jwtService.estTokenValide(token, user)).isTrue();
    }
}
