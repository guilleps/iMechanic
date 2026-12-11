package com.imechanic.back_project.auth.controller.response;

import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.auth.service.AccountProfile;
import com.imechanic.back_project.common.security.Role;

public record CurrentUserResponse(Long userId, String email, Role role, AccountStatus status,
                                  AccountProfile profile) {
}
