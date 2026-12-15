package com.dsg.nexusmod.icons;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Catálogo dos temas de ícones públicos embarcados no plugin. Cada tema
 * representa um conjunto (Lucide, Tabler ou Bootstrap) em uma variante de
 * contraste para tema dark ou light.
 */
public final class IconCatalog {

	public static final String CATALOG_RESOURCE = "/icons/catalog.properties";

	public record Theme(
			String id,
			String name,
			String set,
			String mode,
			String ink,
			String license,
			String source,
			List<String> icons) {

		public Theme {
			icons = List.copyOf(icons);
		}

		public String iconPath(String iconId) {
			return "/icons/" + set + "/" + mode + "/" + iconId + ".svg";
		}

		public URL iconUrl(String iconId) {
			return IconCatalog.class.getResource(iconPath(iconId));
		}
	}

	private final List<Theme> themes;
	private final Map<String, Theme> themesById;

	private IconCatalog(List<Theme> themes) {
		this.themes = List.copyOf(themes);
		Map<String, Theme> byId = new LinkedHashMap<>();
		themes.forEach(theme -> byId.put(theme.id(), theme));
		this.themesById = Map.copyOf(byId);
	}

	public List<Theme> themes() {
		return themes;
	}

	public Theme theme(String id) {
		return themesById.get(id);
	}

	public int totalIcons() {
		return themes.stream().mapToInt(theme -> theme.icons().size()).sum();
	}

	public static IconCatalog load() {
		return load(IconCatalog.class.getClassLoader());
	}

	public static IconCatalog load(ClassLoader classLoader) {
		String resource = CATALOG_RESOURCE.startsWith("/") ? CATALOG_RESOURCE.substring(1) : CATALOG_RESOURCE;
		ClassLoader loader = classLoader != null ? classLoader : IconCatalog.class.getClassLoader();
		try (InputStream in = loader.getResourceAsStream(resource)) {
			if (in == null) {
				throw new IllegalStateException("Catálogo de ícones não encontrado: " + CATALOG_RESOURCE);
			}
			Properties properties = new Properties();
			properties.load(in);
			return fromProperties(properties);
		} catch (IOException e) {
			throw new IllegalStateException("Não foi possível ler o catálogo de ícones", e);
		}
	}

	static IconCatalog fromProperties(Properties properties) {
		List<Theme> themes = new ArrayList<>();
		for (String token : properties.getProperty("themes", "").split(",")) {
			String themeId = token.trim();
			if (themeId.isEmpty()) {
				continue;
			}
			String prefix = "theme." + themeId + ".";
			List<String> icons = new ArrayList<>();
			for (String icon : properties.getProperty(prefix + "icons", "").split(",")) {
				String iconId = icon.trim();
				if (!iconId.isEmpty()) {
					icons.add(iconId);
				}
			}
			themes.add(new Theme(
					themeId,
					properties.getProperty(prefix + "name", themeId),
					properties.getProperty(prefix + "set", ""),
					properties.getProperty(prefix + "mode", ""),
					properties.getProperty(prefix + "ink", ""),
					properties.getProperty(prefix + "license", ""),
					properties.getProperty(prefix + "source", ""),
					icons));
		}
		return new IconCatalog(themes);
	}
}
