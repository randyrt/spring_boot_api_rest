package com.dev.demo.Service.Auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dev.demo.Entity.User.UserEntity;
import com.dev.demo.Repository.User.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplementationTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Authentication authentication;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private AuthServiceImplementation authService;

    @Captor
    private ArgumentCaptor<UserEntity> userCaptor;

    @Test
    void registerCreatesUserWithEncodedPassword() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity user = invocation.getArgument(0);
            ReflectionTestUtils.setField(user, "id", 42L);
            return user;
        });

        Map<String, Object> result = authService.register(
                "alice", "alice@example.com", "plain-password");

        assertEquals("Utilisateur créé avec succès", result.get("message"));
        @SuppressWarnings("unchecked")
        Map<String, Object> userResult = (Map<String, Object>) result.get("user");
        assertEquals(42L, userResult.get("id"));
        assertEquals("alice", userResult.get("username"));
        assertEquals("alice@example.com", userResult.get("email"));
        assertEquals("USER", userResult.get("role"));

        verify(userRepository).save(userCaptor.capture());
        assertEquals("encoded-password", userCaptor.getValue().getPassword());
        assertEquals("USER", userCaptor.getValue().getRole());
    }

    @Test
    void registerRejectsMissingRequiredFields() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.register(" ", "alice@example.com", "password"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(userRepository, never()).existsByUsername(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsAnExistingUsername() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.register("alice", "alice@example.com", "password"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Ce username existe déjà", exception.getReason());
        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsAnExistingEmail() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.register("alice", "alice@example.com", "password"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Cet email existe déjà", exception.getReason());
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginReturnsJwtAndDashboardDestination() {
        when(userRepository.findByUsernameAndEmail("alice", "alice@example.com"))
                .thenReturn(Optional.of(new UserEntity("alice", "encoded-password",
                        "alice@example.com", "USER")));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getName()).thenReturn("alice");
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .when(authentication).getAuthorities();
        when(jwt.getTokenValue()).thenReturn("jwt-test-token");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        Map<String, Object> result = authService.login(
                "alice", "plain-password", "alice@example.com");

        assertEquals("jwt-test-token", result.get("token"));
        assertEquals("Bearer", result.get("tokenType"));
        assertEquals(3600, result.get("expiresIn"));
        assertEquals("Connexion réussie", result.get("message"));
        assertEquals("/api/dashboard", result.get("redirectUrl"));
    }

    @Test
    void loginRejectsUnknownUsernameOrEmail() {
        when(userRepository.findByUsernameAndEmail("unknown", "unknown@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.login("unknown", "password", "unknown@example.com"));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Identifiants invalides", exception.getReason());
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void loginRejectsIncorrectPassword() {
        when(userRepository.findByUsernameAndEmail("alice", "alice@example.com"))
                .thenReturn(Optional.of(new UserEntity("alice", "encoded-password",
                        "alice@example.com", "USER")));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.login("alice", "wrong-password", "alice@example.com"));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Identifiants invalides", exception.getReason());
    }
}
