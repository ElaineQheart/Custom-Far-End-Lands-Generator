package me.elaineqheart.farEndLandsGenerator.storage;

import me.elaineqheart.farEndLandsGenerator.FarEndLandsGenerator;

public class ConfigManager {

    public static void setup() {
        FarEndLandsGenerator instance = FarEndLandsGenerator.getInstance();
        instance.getConfig().options().copyDefaults(true);
        instance.saveConfig();
        instance.reloadConfig();
    }

}
