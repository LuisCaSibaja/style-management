package com.stylemanagement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylemanagement.dto.LoginRequest;
import com.stylemanagement.dto.LoginResponse;
import com.stylemanagement.entity.Usuario;
import com.stylemanagement.security.UsuarioDetailsService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthenticationManager authenticationManager;
    private final UsuarioDetailsService usuarioDetailsService;

    public AuthController(AuthenticationManager authenticationManager, UsuarioDetailsService usuarioDetailsService) {
        this.authenticationManager = authenticationManager;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())     
        );

        Usuario user = usuarioDetailsService.loadUserEntityByUsername(request.username());

        return ResponseEntity.ok(new LoginResponse(user.getUsername(), user.getNombreCompleto(), user.getRol()));
    }
}
