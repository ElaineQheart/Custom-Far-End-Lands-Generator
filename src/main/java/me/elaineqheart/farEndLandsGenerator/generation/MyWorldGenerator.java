package me.elaineqheart.farEndLandsGenerator.generation;

import me.elaineqheart.farEndLandsGenerator.FarEndLandsGenerator;
import me.elaineqheart.farEndLandsGenerator.storage.WorldUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;

public class MyWorldGenerator {

    public long seed;

    public void generate() {
        final String REGENERATE = "set_to_false_to_regenerate_the_end_on_next_restart";
        final String END = "world_the_end";

        World oldWorld = Bukkit.getWorld(END);
        if (oldWorld != null && !FarEndLandsGenerator.getInstance().getConfig().getBoolean(REGENERATE)) {
            seed = oldWorld.getSeed();
            WorldUtils.deleteWorldInstance(END, false);
            FarEndLandsGenerator.getInstance().getConfig().set(REGENERATE, true);
        }

        WorldCreator creator = new WorldCreator(END);
        creator.type(WorldType.NORMAL).environment(World.Environment.THE_END).generator(new VoidChunkGenerator()).seed(seed);
        Bukkit.getServer().createWorld(creator);
    }

}
