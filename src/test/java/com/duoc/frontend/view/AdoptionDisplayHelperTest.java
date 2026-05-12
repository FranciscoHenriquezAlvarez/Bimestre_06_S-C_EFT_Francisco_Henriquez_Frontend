package com.duoc.frontend.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdoptionDisplayHelperTest {

    private final AdoptionDisplayHelper helper = new AdoptionDisplayHelper();

    @Test
    void shouldTranslateOnlyMainVisibleValues() {
        assertEquals("Perro", helper.species("dog"));
        assertEquals("Hembra", helper.gender("female"));
        assertEquals("Disponible", helper.status("available"));
        assertTrue(helper.isAvailable("disponible"));
    }
}