package fr.simplon.bibliotheque.controller;

import fr.simplon.bibliotheque.dto.LoginRequest;
import fr.simplon.bibliotheque.dto.LoginResponse;
import fr.simplon.bibliotheque.dto.UserDTO;
import fr.simplon.bibliotheque.service.AuthService;
import fr.simplon.bibliotheque.service.TokenService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService service;
    private final AuthenticationManager authManager;
    private final TokenService tokenService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public String register(@RequestBody UserDTO dto) {
        service.createUser(dto.getUsername(), dto.getPassword(), "USER");
        return "Utilisateur créé avec succès.";
    }

    @PostMapping("/register-admin")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public String registerAdmin(@RequestBody UserDTO dto) {
        service.createUser(dto.getUsername(), dto.getPassword(), "ADMIN");
        return "Administrateur créé avec succès.";
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            String token = tokenService.generateToken(request.getUsername());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Identifiants incorrects.");
        }
    }
}
