package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.request.AuthRequest;
import com.petsalud.backendpetsalud.dto.response.JwtResponse;
import com.petsalud.backendpetsalud.security.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {

    private final JwtUtils jwtUtils;

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public LoginController(JwtUtils jwtUtils, AuthenticationManager authenticationManager, @Qualifier("usuarioDetailsService") UserDetailsService userDetailsService) {
        this.jwtUtils = jwtUtils;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/api/login")
    @Operation(
            operationId = "login",
            tags = "Login",
            description = "Authenticate a user and obtain a JWT access token"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Authentication successful",
                    content = @Content(schema = @Schema(implementation = JwtResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request: malformed or missing credentials"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized: invalid username or password"
            )
    })
    public ResponseEntity<?> login(
            @RequestBody AuthRequest request
    ) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(), request.password()
                    )
            );
            UserDetails user = userDetailsService.loadUserByUsername(request.username());
            String accessToken = jwtUtils.generateToken(user.getUsername());
            return ResponseEntity.ok(new JwtResponse(accessToken, "Bearer", jwtUtils.extractUsername(accessToken)));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
