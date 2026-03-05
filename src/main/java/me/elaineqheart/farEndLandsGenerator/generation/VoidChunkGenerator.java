package me.elaineqheart.farEndLandsGenerator.generation;

import me.elaineqheart.farEndLandsGenerator.FarEndLandsGenerator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class VoidChunkGenerator extends ChunkGenerator {

    private final MyNoise noise = new MyNoise();
    private final SimplexOctaveGenerator biomeMap;

    public VoidChunkGenerator() {
        biomeMap = new SimplexOctaveGenerator(new Random(FarEndLandsGenerator.getGenerator().seed), 10);
        biomeMap.setScale(0.2);
        biomeMap.setXScale(getBiomeSpacing());
        biomeMap.setYScale(getBiomeSpacing());
    }

    @Override
    public boolean shouldGenerateNoise(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ) {
        return shouldGenerateVanilla(chunkX, chunkZ);
    }

    @Override
    public void generateNoise(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull ChunkGenerator.ChunkData chunkData) {
        if (!shouldGenerateCustom(chunkX, chunkZ)) return;
        int worldX = chunkX * 16;
        int worldZ = chunkZ * 16;
        double biomeNoise = biomeMap.noise(chunkX, chunkZ, 0.02, 0.02, true);
        int biomeHeight = (int) (biomeNoise * 8);
        if (!shouldGenerateStripe(chunkX, chunkZ)) {
            if (biomeHeight == 1 || biomeHeight == 0 || biomeHeight == -1) return;
        }
        SimplexOctaveGenerator newGenerator = new SimplexOctaveGenerator(new Random(), 10);
        newGenerator.setScale(0.008);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                switch (biomeHeight) {
                    case -7 -> noise.multiLayered(worldX, worldZ, x, z, chunkData, 320);
                    case -2 -> noise.multiLayered(worldX, worldZ, x, z, chunkData, 140);
                    case -1 -> noise.multiLayered(worldX, worldZ, x, z, chunkData, 100);
                    case 0 -> noise.biomeMap(worldX, worldZ, x, z, chunkData, 80);
                    case 1 -> noise.smoothFullTerrain(worldX, worldZ, x, z, chunkData,false);
                    case 2,3 -> noise.smoothFullTerrain(worldX, worldZ, x, z, chunkData, true);
                    case 4 -> noise.randomChunks(worldX, worldZ, x, z, chunkData, newGenerator);
                    case 6 -> noise.dotted(worldX, worldZ, x, z, chunkData);
                    case 7 -> noise.highlands(worldX, worldZ, x, z, chunkData);
                }

            }
        }
    }

    @Override
    public boolean shouldGenerateSurface() {
        return true;
    }

    @Override
    public boolean shouldGenerateCaves() {
        return true;
    }

    @Override
    public boolean shouldGenerateDecorations(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ) {
        return shouldGenerateDecorations(chunkX, chunkZ);
    }

    @Override
    public boolean shouldGenerateMobs() {
        return true;
    }

    @Override
    public boolean shouldGenerateStructures(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ) {
        return true;
    }

    private boolean shouldGenerateVanilla(int chunkX, int chunkZ) {
        double chunkR = getDistance(chunkX, chunkZ);
        if (chunkR < getMissingChunksDistance()) return true;
        if (chunkR > getCorruptTerrainDistance()) return false;
        return shouldGenerateStripe(chunkR);
    }
    private boolean shouldGenerateDecorations(int chunkX, int chunkZ) {
        double chunkR = getDistance(chunkX, chunkZ);
        if (chunkR < getMissingChunksDistance()) return true;
        if (chunkR > getCorruptTerrainDistance()) return true;
        return shouldGenerateStripe(chunkR);
    }
    private boolean shouldGenerateStripe(double chunkR) {
        return Math.floor(chunkR / 2) % 3 == 0;
    }
    private boolean shouldGenerateStripe(int chunkX, int chunkZ) {
        double chunkR = getDistance(chunkX, chunkZ);
        return Math.floor(chunkR / 2) % 3 == 0;
    }
    private boolean shouldGenerateCustom(int chunkX, int chunkZ) {
        double chunkR = getDistance(chunkX, chunkZ);
        return chunkR > getCorruptTerrainDistance();
    }

    private double getDistance(int chunkX, int chunkZ) {
        return Math.sqrt((double) chunkX * (double) chunkX + (double) chunkZ * (double) chunkZ);
    }

    private double getMissingChunksDistance() {
        return FarEndLandsGenerator.getInstance().getConfig().getLong("missing_chunks_at") / 16.0;
    }
    private double getCorruptTerrainDistance() {
        return FarEndLandsGenerator.getInstance().getConfig().getLong("corrupt_terrain_at") / 16.0;
    }
    private double getBiomeSpacing() {
        return 1 / FarEndLandsGenerator.getInstance().getConfig().getDouble("corrupt_biome_spacing");
    }
}