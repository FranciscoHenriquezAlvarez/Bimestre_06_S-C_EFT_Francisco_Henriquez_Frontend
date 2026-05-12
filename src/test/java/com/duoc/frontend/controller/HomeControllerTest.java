package com.duoc.frontend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest {

    private final HomeController homeController = new HomeController();

    @Test
    void shouldRedirectAuthenticatedUserToDashboard() {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("francisco", "token", AuthorityUtils.createAuthorityList("ROLE_USER"));

        assertEquals("redirect:/dashboard", homeController.home(authentication));
    }

    @Test
    void shouldRedirectAnonymousUserToCatalog() {
        AnonymousAuthenticationToken authentication =
                new AnonymousAuthenticationToken("key", "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));

        assertEquals("redirect:/adoption/catalog", homeController.home(authentication));
        assertEquals("redirect:/adoption/catalog", homeController.home(null));
    }
}
