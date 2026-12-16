package com.dsg.nexusmod.icons;

import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

public class IconsActivator extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(IconsActivator.class);

	public static final String CATALOG_SCOPE_KEY = "plugin-icons.catalog";

	@Inject
	private PluginServices services;

	private IconCatalog catalog;

	public IconsActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@OnInit
	void onInit() {
		catalog = IconCatalog.load();
		services.scope().session().put(CATALOG_SCOPE_KEY, catalog);
		log.info("Plugin Icons iniciado: {} temas, {} ícones", catalog.themes().size(), catalog.totalIcons());
	}

	@OnDispose
	void onDispose() {
		catalog = null;
	}

	public IconCatalog catalog() {
		return catalog;
	}
}
