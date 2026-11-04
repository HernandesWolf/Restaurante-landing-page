package com.restaurante.service;

import com.restaurante.config.ApiException;
import com.restaurante.dto.Dtos.LoginRequest;
import com.restaurante.dto.Dtos.LoginResponse;
import com.restaurante.model.Usuario;
import com.restaurante.repository.UsuarioRepository;
import com.restaurante.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public LoginResponse login(LoginRequest req) {
        Usuario usuario = usuarios.findByUsername(req.username())
                .filter(u -> encoder.matches(req.senha(), u.getSenhaHash()))
                // Mesma mensagem para "usuário não existe" e "senha errada": não revela qual dos dois falhou.
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos"));
        return new LoginResponse(jwt.gerarToken(usuario.getUsername(), usuario.getPapel()),
                "Bearer", jwt.getExpiracaoSegundos());
    }
}
