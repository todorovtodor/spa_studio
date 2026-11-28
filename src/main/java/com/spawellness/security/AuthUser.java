package com.spawellness.security;

import com.spawellness.enums.Role;

/** Authenticated principal, rebuilt from the JWT claims on every request. */
public record AuthUser(Long id, String email, Role role) {
}
