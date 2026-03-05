package me.elaineqheart.farEndLandsGenerator;

import me.elaineqheart.farEndLandsGenerator.generation.MyWorldGenerator;
import me.elaineqheart.farEndLandsGenerator.storage.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class FarEndLandsGenerator extends JavaPlugin {

    private static FarEndLandsGenerator instance;
    public static FarEndLandsGenerator getInstance() { return instance; }
    private static MyWorldGenerator generator;
    public static MyWorldGenerator getGenerator() { return generator; }

    @Override
    public void onEnable() {
        instance = this;
        generator = new MyWorldGenerator();
        generator.generate();
        ConfigManager.setup();
    }

    @Override
    public void onDisable() {
        generator = null;
    }
}
