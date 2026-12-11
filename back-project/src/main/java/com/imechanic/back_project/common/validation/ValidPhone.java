package com.imechanic.back_project.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Teléfono: dígitos, espacios y un "+" inicial opcional (6 a 20 caracteres). null se acepta. */
@Pattern(regexp = "^\\+?[0-9 ]{6,20}$", message = "Ingresa un teléfono válido (solo números)")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhone {

    String message() default "Teléfono no válido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
