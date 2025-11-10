package com.uptc.scrsds.core.dto;

import jakarta.validation.constraints.NotBlank;

public class UserDtos {
    public static class CreateUserRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
        @NotBlank
        private String role; // ADMIN, OPERADOR, VISUALIZADOR

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }

    public static class UpdatePasswordRequest {
        @NotBlank
        private String password;
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}


