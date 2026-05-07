package org.dad1k1.armor_indicator;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Armor_indicator implements ModInitializer {
    public static final String MOD_ID = "armor_indicator";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Armor Indicator initialized!");
    }
}
