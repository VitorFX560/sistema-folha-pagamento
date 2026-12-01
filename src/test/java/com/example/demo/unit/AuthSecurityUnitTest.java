package com.example.demo.unit;

import com.example.demo.controller.AuthController;
import com.example.demo.controller.UsuarioController;
import com.example.demo.dominio.Role;
import com.example.demo.dominio.Usuario;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UsuarioRequest;
import com.example.demo.repositorio.UsuarioRepositorio;
import com.example.demo.security.AutenticationService;
import com.example.demo.security.SecurityFilter;
import com.example.demo.security.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthSecurityUnitTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private TokenService tokenService;
    private AuthController authController;
    private UsuarioController usuarioController;
    private AutenticationService autenticationService;
    private SecurityFilter securityFilter;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", "chave-secreta-teste-folha-pagamento-2026");

        authController = new AuthController();
        ReflectionTestUtils.setField(authController, "authenticationManager", authenticationManager);
        ReflectionTestUtils.setField(authController, "tokenService", tokenService);

        usuarioController = new UsuarioController();
        ReflectionTestUtils.setField(usuarioController, "usuarioRepositorio", usuarioRepositorio);
        ReflectionTestUtils.setField(usuarioController, "passwordEncoder", passwordEncoder);

        autenticationService = new AutenticationService();
        ReflectionTestUtils.setField(autenticationService, "usuarioRepositorio", usuarioRepositorio);

        securityFilter = new SecurityFilter();
        ReflectionTestUtils.setField(securityFilter, "tokenService", tokenService);
        ReflectionTestUtils.setField(securityFilter, "usuarioRepositorio", usuarioRepositorio);

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveValidarMetodosUserDetailsDeUsuario() {
        Usuario usuario = new Usuario(1L, "Admin Teste", "admin@empresa.com", "senhaHash", Role.ADMIN);

        assertEquals("admin@empresa.com", usuario.getUsername());
        assertEquals("senhaHash", usuario.getPassword());
        assertEquals(1, usuario.getAuthorities().size());
        assertEquals("ROLE_ADMIN", usuario.getAuthorities().iterator().next().getAuthority());
        assertTrue(usuario.isAccountNonExpired());
        assertTrue(usuario.isAccountNonLocked());
        assertTrue(usuario.isCredentialsNonExpired());
        assertTrue(usuario.isEnabled());
    }

    @Test
    void deveGerarEValidarTokenJwtComSucesso() {
        Usuario usuario = new Usuario(1L, "Analista RH", "rh@empresa.com", "senhaHash", Role.RH);

        String token = tokenService.gerarToken(usuario);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("rh@empresa.com", tokenService.validarToken(token));
    }

    @Test
    void deveRetornarVazioParaTokenInvalido() {
        String subject = tokenService.validarToken("token.jwt.invalido");
        assertEquals("", subject);
    }

    @Test
    void deveCarregarUsuarioPorEmailNoAutenticationService() {
        Usuario usuario = new Usuario(1L, "Admin", "admin@empresa.com", "senhaHash", Role.ADMIN);
        when(usuarioRepositorio.findByEmail("admin@empresa.com")).thenReturn(Optional.of(usuario));

        UserDetails details = autenticationService.loadUserByUsername("admin@empresa.com");

        assertEquals("admin@empresa.com", details.getUsername());
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontrado() {
        when(usuarioRepositorio.findByEmail("inexistente@empresa.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> autenticationService.loadUserByUsername("inexistente@empresa.com"));
    }

    @Test
    void deveRealizarLoginERetornarTokenEDadosDoUsuario() {
        Usuario usuario = new Usuario(1L, "Admin", "admin@empresa.com", "senhaHash", Role.ADMIN);
        Authentication authMock = mock(Authentication.class);
        when(authMock.getPrincipal()).thenReturn(usuario);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authMock);

        ResponseEntity<LoginResponse> resposta = authController.login(new LoginRequest("admin@empresa.com", "123456"));

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertNotNull(resposta.getBody());
        assertEquals("Admin", resposta.getBody().nome());
        assertEquals("admin@empresa.com", resposta.getBody().email());
        assertEquals(Role.ADMIN, resposta.getBody().role());
        assertNotNull(resposta.getBody().token());
    }

    @Test
    void deveCriarUsuarioQuandoEmailNaoExiste() {
        UsuarioRequest req = new UsuarioRequest("Novo RH", "novo@empresa.com", "senha123", Role.RH);
        when(usuarioRepositorio.existsByEmail("novo@empresa.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("hashBCrypt");

        ResponseEntity<?> resposta = usuarioController.criarUsuario(req);

        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
        verify(usuarioRepositorio, times(1)).save(any(Usuario.class));
    }

    @Test
    void deveRetornarConflitoAoCriarUsuarioComEmailDuplicado() {
        UsuarioRequest req = new UsuarioRequest("Duplicado", "admin@empresa.com", "senha123", Role.ADMIN);
        when(usuarioRepositorio.existsByEmail("admin@empresa.com")).thenReturn(true);

        ResponseEntity<?> resposta = usuarioController.criarUsuario(req);

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
        verify(usuarioRepositorio, never()).save(any(Usuario.class));
    }

    @Test
    void deveAutenticarNoSecurityFilterQuandoTokenValido() throws Exception {
        Usuario usuario = new Usuario(1L, "Admin", "admin@empresa.com", "senhaHash", Role.ADMIN);
        String token = tokenService.gerarToken(usuario);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(usuarioRepositorio.findByEmail("admin@empresa.com")).thenReturn(Optional.of(usuario));

        securityFilter.doFilter(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("admin@empresa.com", SecurityContextHolder.getContext().getAuthentication().getName());
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void deveSeguirSemAutenticarNoSecurityFilterQuandoSemHeaderOuTokenInvalido() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);
        securityFilter.doFilter(request, response, filterChain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        when(request.getHeader("Authorization")).thenReturn("Bearer token-invalido");
        securityFilter.doFilter(request, response, filterChain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain, times(2)).doFilter(request, response);
    }
}