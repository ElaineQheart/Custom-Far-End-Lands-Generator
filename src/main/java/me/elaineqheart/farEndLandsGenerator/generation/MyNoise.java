package me.elaineqheart.farEndLandsGenerator.generation;

import me.elaineqheart.farEndLandsGenerator.FarEndLandsGenerator;
import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.util.noise.PerlinOctaveGenerator;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class MyNoise {

    private final SimplexOctaveGenerator roughGenerator;
    private final PerlinOctaveGenerator generator;
    private final Material material = Material.END_STONE;
    private final SimplexOctaveGenerator biomeMapGenerator;
    private final SimplexOctaveGenerator dottedGenerator;

    public MyNoise() {
        Random random = new Random(FarEndLandsGenerator.getGenerator().seed);
        biomeMapGenerator = new SimplexOctaveGenerator(random, 10);
        biomeMapGenerator.setScale(0.2);
        biomeMapGenerator.setXScale(0.04);
        biomeMapGenerator.setYScale(0.04);
        roughGenerator = new SimplexOctaveGenerator(random, 16);
        roughGenerator.setScale(0.008);
        generator = new PerlinOctaveGenerator(random, 8);
        generator.setScale(0.008);
        dottedGenerator = new SimplexOctaveGenerator(new Random(FarEndLandsGenerator.getGenerator().seed), 10);
        dottedGenerator.setXScale(0.0004);
        dottedGenerator.setScale(1);
    }

    public void biomeMap(int worldX, int worldZ, int x, int z, @NotNull ChunkGenerator.ChunkData chunkData, int height) {
        double biomeNoise = biomeMapGenerator.noise(worldX + x, worldZ + z, 0.02, 0.6, true);
        int topHeight = (int) (biomeNoise * 8);
        topHeight += height + 4;
        if (topHeight > chunkData.getMaxHeight()) topHeight = chunkData.getMaxHeight();

        double bottomNoise = generator.noise(worldX + x, worldZ + z, 1.4, 2, true);
        int bottomHeight = (int) (bottomNoise * 40);
        bottomHeight += height;

        fill(x, z, bottomHeight, topHeight, chunkData);
    }

    public void smoothFullTerrain(int worldX, int worldZ, int x, int z, @NotNull ChunkGenerator.ChunkData chunkData, boolean corrupt) {
        int absoluteX = worldX+x;
        int absoluteZ = worldZ+z;
        double noise = roughGenerator.noise(absoluteX, absoluteZ, 0.8, 0.8, true);

        int topHeight = (int) (noise * 40);
        topHeight += 80 + 4;
        if (topHeight > chunkData.getMaxHeight()) topHeight = chunkData.getMaxHeight();
        double amplitude = 0.9;
        if(corrupt) amplitude = 2;
        double bottomNoise = roughGenerator.noise(absoluteX, absoluteZ, 0.8, amplitude, true);
        int bottomHeight = (int) (bottomNoise * 40);
        bottomHeight += 60;
        if (corrupt) bottomHeight += 20;

        fill(x, z, bottomHeight, topHeight, chunkData);

    }

    public void multiLayered(int worldX, int worldZ, int x, int z, @NotNull ChunkGenerator.ChunkData chunkData, int maxHeight) {
        for (int t = 40; t < maxHeight; t += 20) biomeMap(worldX+t, worldZ+t, x, z, chunkData, t);
    }

    public void dotted(int worldX, int worldZ, int x, int z, @NotNull ChunkGenerator.ChunkData chunkData) {
        double biomeNoise = dottedGenerator.noise(worldX + x, worldZ + z, 0.02, 0.6, true);
        int topHeight = (int) (biomeNoise * 8);
        topHeight += 84;
        if (topHeight > chunkData.getMaxHeight()) topHeight = chunkData.getMaxHeight();

        double bottomNoise = generator.noise(worldX + x, worldZ + z, 1.4, 2, true);
        int bottomHeight = (int) (bottomNoise * 40);
        bottomHeight += 80;

        fill(x, z, bottomHeight, topHeight, chunkData);
    }

    public void highlands(int worldX, int worldZ, int x, int z, @NotNull ChunkGenerator.ChunkData chunkData) {
        double biomeNoise = biomeMapGenerator.noise(worldX + x, worldZ + z, 0.02, 0.6, true);
        int topHeight = (int) (biomeNoise * 80);
        topHeight += 80 + 4;
        if (topHeight > chunkData.getMaxHeight()) topHeight = chunkData.getMaxHeight();

        double bottomNoise = biomeMapGenerator.noise(worldX + x, worldZ + z, 1.4, 0.4, true);
        int bottomHeight = (int) (bottomNoise * 40);
        bottomHeight += 40;

        fill(x, z, bottomHeight, topHeight, chunkData);
    }

    public void randomChunks(int worldX, int worldZ, int x, int z, @NotNull ChunkGenerator.ChunkData chunkData, SimplexOctaveGenerator generator) {
        int absoluteX = worldX+x;
        int absoluteZ = worldZ+z;
        double noise = generator.noise(absoluteX, absoluteZ, 0.8, 0.6, true);
        int topHeight = (int) (noise * 20);
        topHeight += 80 + 4;
        if (topHeight > chunkData.getMaxHeight()) topHeight = chunkData.getMaxHeight();
        double bottomNoise = generator.noise(worldX, worldZ, 0.8, 0.6, true);
        int bottomHeight = (int) ((bottomNoise+1) * 20);
        for (int y = bottomHeight; y < topHeight; y++) {
            Material material1 = roughGenerator.noise(x,y,z,0,10,10) > 20 ? Material.END_STONE_BRICKS : Material.END_STONE;
            chunkData.setBlock(x, y, z, material1);
        }
    }

    private void fill(int x, int z, int bottom, int top, ChunkGenerator.ChunkData chunkData) {
        for (int y = bottom; y < top; y++) chunkData.setBlock(x, y, z, material);
    }

}
