package com.imechanic.back_project.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Política de contraseñas: 8 a 72 caracteres (BCrypt solo considera los primeros 72 bytes)
 * con al menos una letra y un número.
 */
@NotBlank(message = "Ingresa una contraseña")
@Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
@Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).*$", message = "La contraseña debe incluir al menos una letra y un número")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {

    String message() default "Contraseña no válida";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
