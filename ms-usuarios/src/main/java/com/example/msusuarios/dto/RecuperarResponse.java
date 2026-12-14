package com.example.msusuarios.dto;

// codigoDemo solo existe porque el MVP no envía correos: en un producto real
// el código llegaría por correo y nunca en la respuesta.
public record RecuperarResponse(String mensaje, String codigoDemo) {
}