package me.elaineqheart.farEndLandsGenerator.storage;

import me.elaineqheart.farEndLandsGenerator.FarEndLandsGenerator;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

public class WorldUtils {

    public static void deleteDirectory(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walkFileTree(path, new SimpleFileVisitor<>() {
                @NotNull
                @Override
                public FileVisitResult visitFile(@NotNull Path file, @NotNull BasicFileAttributes attrs) throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @NotNull
                @Override
                public FileVisitResult postVisitDirectory(@NotNull Path dir, IOException exc) throws IOException {
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        }
    }

    public static void deleteWorldInstance(String worldName, boolean isAsync) {
        World world = Bukkit.getWorld(worldName);

        if (world == null) return;
        for (Player player : world.getPlayers()) { player.teleport(Bukkit.getWorlds().getFirst().getSpawnLocation()); }
        Bukkit.unloadWorld(world,false);

        if (isAsync) Bukkit.getScheduler().runTaskAsynchronously(FarEndLandsGenerator.getInstance(), () ->
                deleteWorld(worldName));
        else deleteWorld(worldName);

    }

    private static void deleteWorld(String worldName) {
        try {
            File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
            deleteDirectory(worldFolder.toPath());
        } catch (IOException e) {
            FarEndLandsGenerator.getInstance().getLogger().severe("Could not delete world folder: " + e.getMessage());
        }
    }
}
