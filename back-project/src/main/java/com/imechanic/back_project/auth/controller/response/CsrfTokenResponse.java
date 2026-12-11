package com.imechanic.back_project.auth.controller.response;

/** Token CSRF y la cabecera en la que el frontend debe enviarlo. */
public record CsrfTokenResponse(String headerName, String token) {
}
