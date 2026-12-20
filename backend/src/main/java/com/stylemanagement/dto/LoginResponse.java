package com.stylemanagement.dto;

import com.stylemanagement.entity.RolUsuario;

public record LoginResponse(
        String username,
        String nombreCompleto,
        RolUsuario rol
) {}