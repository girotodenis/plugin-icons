package com.dsg.nexusmod.icons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IconCatalogTest {

	@Test
	void exposesDarkAndLightThemesForEverySource() {
		IconCatalog catalog = IconCatalog.load();

		assertEquals(6, catalog.themes().size());
		for (String source : new String[] { "lucide", "tabler", "bootstrap" }) {
			assertTrue(catalog.themes().stream()
					.anyMatch(theme -> source.equals(theme.set()) && "dark".equals(theme.mode())));
			assertTrue(catalog.themes().stream()
					.anyMatch(theme -> source.equals(theme.set()) && "light".equals(theme.mode())));
		}
	}

	@Test
	void everyCatalogIconHasResource() {
		IconCatalog catalog = IconCatalog.load();

		assertTrue(catalog.totalIcons() > 0);
		for (IconCatalog.Theme theme : catalog.themes()) {
			assertFalse(theme.icons().isEmpty());
			for (String icon : theme.icons()) {
				assertNotNull(theme.iconUrl(icon), theme.id() + "/" + icon);
			}
		}
	}
}
