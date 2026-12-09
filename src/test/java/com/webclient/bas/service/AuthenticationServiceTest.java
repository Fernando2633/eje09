package com.webclient.bas.service;

import com.webclient.bas.dto.LoginUserDto;
import com.webclient.bas.dto.RegisterUserDto;
import com.webclient.bas.entity.User;
import com.webclient.bas.exception.EmailAlreadyExistsException;
import com.webclient.bas.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void signupNormalizesEmailAndEncodesPassword() {
        RegisterUserDto dto = new RegisterUserDto("  Usuario@Example.COM ", "secret123", "  Ana García  ");

        when(userRepository.existsByEmail("usuario@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = authenticationService.signup(dto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User captured = userCaptor.getValue();
        assertEquals("usuario@example.com", captured.getEmail());
        assertEquals("Ana García", captured.getFullName());
        assertEquals("encoded-secret", captured.getPassword());
        assertEquals("usuario@example.com", saved.getEmail());
    }

    @Test
    void signupThrowsWhenEmailAlreadyExists() {
        RegisterUserDto dto = new RegisterUserDto("User@Example.com", "secret123", "Usuario");

        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);

        EmailAlreadyExistsException ex = assertThrows(
                EmailAlreadyExistsException.class,
                () -> authenticationService.signup(dto)
        );

        assertTrue(ex.getMessage().contains("user@example.com"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void authenticateNormalizesEmailAndReturnsUser() {
        LoginUserDto dto = new LoginUserDto("  USER@Example.com ", "secret123");
        User expected = new User("Ana", "user@example.com", "encoded");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(expected));

        User authenticated = authenticationService.authenticate(dto);

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("user@example.com", "secret123")
        );
        assertSame(expected, authenticated);
    }
}
