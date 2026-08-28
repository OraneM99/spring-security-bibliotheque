package fr.simplon.bibliotheque.controller;

import fr.simplon.bibliotheque.dto.LoginRequest;
import fr.simplon.bibliotheque.dto.LoginResponse;
import fr.simplon.bibliotheque.dto.RegisterRequest;
import fr.simplon.bibliotheque.dto.UserResponse;
import fr.simplon.bibliotheque.entity.User;
import fr.simplon.bibliotheque.service.AuthService;
import fr.simplon.bibliotheque.service.TokenService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public UserResponse register(@RequestBody RegisterRequest request) {
        User user = service.createUser(request.username(), request.password(), "USER");
        return new UserResponse(user.getId(), user.getUsername(), user.getRole());
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody LoginRequest request) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            String token = tokenService.generateToken(request.getUsername());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Identifiants incorrects.");
        }
    }
}
