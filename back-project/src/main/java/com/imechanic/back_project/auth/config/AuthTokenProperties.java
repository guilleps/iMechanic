package com.imechanic.back_project.auth.config;

import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Vigencia de los enlaces enviados por correo (app.auth.tokens.*).
 *
 * @param resendCooldown tiempo mínimo entre dos correos del mismo tipo a la misma cuenta
 */
@ConfigurationProperties(prefix = "app.auth.tokens")
public record AuthTokenProperties(@DefaultValue("PT24H") Duration confirmationValidity,
                                  @DefaultValue("PT72H") Duration invitationValidity,
                                  @DefaultValue("PT1H") Duration passwordResetValidity,
                                  @DefaultValue("PT1M") Duration resendCooldown) {

    public Duration validityOf(AccountTokenPurpose purpose) {
        return switch (purpose) {
            case EMAIL_CONFIRMATION -> confirmationValidity;
            case INVITATION -> invitationValidity;
            case PASSWORD_RESET -> passwordResetValidity;
        };
    }
}
