package com.duoc.frontend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalViewAttributesTest {

    private final GlobalViewAttributes globalViewAttributes = new GlobalViewAttributes();

    @Test
    void shouldExposeAuthenticatedUserFlags() {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("francisco", "token", AuthorityUtils.createAuthorityList("ROLE_USER"));

        assertTrue(globalViewAttributes.authenticated(authentication));
        assertEquals("francisco", globalViewAttributes.currentUser(authentication));
    }

    @Test
    void shouldHideFlagsForAnonymousOrMissingAuthentication() {
        AnonymousAuthenticationToken authentication =
                new AnonymousAuthenticationToken("key", "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));

        assertFalse(globalViewAttributes.authenticated(authentication));
        assertNull(globalViewAttributes.currentUser(authentication));
        assertFalse(globalViewAttributes.authenticated(null));
        assertNull(globalViewAttributes.currentUser(null));
    }
}
