package com.uptc.scrsds.core.controller;

import com.uptc.scrsds.core.domain.User;
import com.uptc.scrsds.core.dto.AuthDtos;
import com.uptc.scrsds.core.repository.UserRepository;
import com.uptc.scrsds.core.security.JwtService;
import jakarta.validation.Valid;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
public class AuthController {

  private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final UserRepository userRepository;
  private final PasswordEncoder encoder;

  public AuthController(
    AuthenticationManager authenticationManager,
    JwtService jwtService,
    UserRepository userRepository,
    PasswordEncoder encoder
  ) {
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
    this.userRepository = userRepository;
    this.encoder = encoder;
  }

  @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
  public AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) {
    Authentication auth = authenticationManager.authenticate(
      new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
    );
    SecurityContextHolder.getContext().setAuthentication(auth);

    User user = userRepository.findByUsernameAndActiveTrue(request.getUsername()).orElseThrow();
    String token = jwtService.generateToken(user.getUsername(), user.getRole(), new HashMap<>());
    logger.info("El usuario {} inició sesión", user.getUsername());
    return new AuthDtos.LoginResponse(token, user.getRole());
  }
}
