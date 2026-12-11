package com.imechanic.back_project.customer.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Documento de identidad (DNI, CE, RUC o pasaporte): 6 a 20 letras o números. null se acepta. */
@Pattern(regexp = "^\\s*[0-9A-Za-z]{6,20}\\s*$", message = "Ingresa un documento válido (6 a 20 letras o números)")
@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDocument {

    String message() default "Documento no válido";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
