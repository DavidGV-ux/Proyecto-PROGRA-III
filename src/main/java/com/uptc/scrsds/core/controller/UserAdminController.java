package com.uptc.scrsds.core.controller;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.uptc.scrsds.core.domain.User;
import com.uptc.scrsds.core.dto.UserDtos;
import com.uptc.scrsds.core.service.UserAdminService;
import com.uptc.scrsds.core.web.ApiResponse;

import java.util.List;

@RestController
@RequestMapping(path = "/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class UserAdminController {
    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) { this.userAdminService = userAdminService; }

    @GetMapping("/listar")
    public ApiResponse<List<User>> listar() { return ApiResponse.ok(userAdminService.listar()); }

    @PostMapping(path = "/crear", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<User> crear(@Valid @RequestBody UserDtos.CreateUserRequest req) { return ApiResponse.ok(userAdminService.crear(req)); }

    @PutMapping(path = "/{id}/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<User> cambiarPassword(@PathVariable Long id, @Valid @RequestBody UserDtos.UpdatePasswordRequest req) {
        return ApiResponse.ok(userAdminService.cambiarPassword(id, req.getPassword()));
    }

    @DeleteMapping(path = "/{id}")
    public ApiResponse<Void> desactivar(@PathVariable Long id) { userAdminService.desactivar(id); return ApiResponse.ok("Usuario desactivado", null); }
}


