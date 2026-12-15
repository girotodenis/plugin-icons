package com.dsg.nexusmod.icons;

import org.pf4j.Extension;
import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.osgi.CoreResourses;
import com.dsg.nexusmod.osgi.OsgiPlugin;

public class IconsActivator extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(IconsActivator.class);

	public IconsActivator(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Override
	public void start() {
		IconCatalog catalog = IconCatalog.load();
		log.info("Plugin Icons iniciado: {} temas, {} ícones", catalog.themes().size(), catalog.totalIcons());
	}

	@Extension
	public static class OsgiPluginImpl implements OsgiPlugin {
		@Override
		public void load(CoreResourses resourses) {
			log.debug("Plugin Icons carregado");
		}
	}
}
