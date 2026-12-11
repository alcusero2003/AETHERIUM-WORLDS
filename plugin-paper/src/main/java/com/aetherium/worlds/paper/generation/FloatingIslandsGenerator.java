package com.aetherium.worlds.paper.generation;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

/**
 * Deterministic, entity-free floating-island terrain generator.
 * Terrain is generated only while chunks are generated; there is no per-tick scanning.
 */
public final class FloatingIslandsGenerator extends ChunkGenerator {
    private static final int CELL_CHUNKS = 7;
    private static final int MIN_ISLAND_Y = 88;
    private static final int MAX_ISLAND_Y = 224;

    private final WorldTheme theme;

    public FloatingIslandsGenerator(WorldTheme theme) {
        this.theme = theme;
    }

    @Override
    public ChunkData generateChunkData(WorldInfo worldInfo, Random random, int chunkX, int chunkZ,
                                       BiomeGrid biome) {
        ChunkData data = createChunkData(worldInfo);
        long seed = worldInfo.getSeed();

        int minCellX = Math.floorDiv(chunkX - 4, CELL_CHUNKS);
        int maxCellX = Math.floorDiv(chunkX + 4, CELL_CHUNKS);
        int minCellZ = Math.floorDiv(chunkZ - 4, CELL_CHUNKS);
        int maxCellZ = Math.floorDiv(chunkZ + 4, CELL_CHUNKS);

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                Island island = createIsland(seed, cellX, cellZ);
                carveIslandIntoChunk(data, worldInfo, chunkX, chunkZ, island, seed);
            }
        }

        int minY = Math.max(worldInfo.getMinHeight(), MIN_ISLAND_Y - 8);
        int maxY = Math.min(worldInfo.getMaxHeight() - 1, MAX_ISLAND_Y + 8);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = minY; y <= maxY; y++) {
                    if (data.getType(x, y, z) != Material.AIR) {
                        data.setBiome(x, y, z, theme.biome());
                    }
                }
            }
        }
        return data;
    }

    private Island createIsland(long seed, int cellX, int cellZ) {
        long key = mix(seed ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L)
                ^ theme.id().hashCode());
        Random random = new Random(key);
        int centerX = cellX * CELL_CHUNKS * 16 + 56 + random.nextInt(49) - 24;
        int centerZ = cellZ * CELL_CHUNKS * 16 + 56 + random.nextInt(49) - 24;
        int centerY = MIN_ISLAND_Y + random.nextInt(MAX_ISLAND_Y - MIN_ISLAND_Y + 1);
        int radiusX = theme == WorldTheme.CELESTIAL ? 22 + random.nextInt(25) : 26 + random.nextInt(27);
        int radiusZ = theme == WorldTheme.CELESTIAL ? 22 + random.nextInt(25) : 26 + random.nextInt(27);
        int radiusY = 10 + random.nextInt(13);
        return new Island(centerX, centerY, centerZ, radiusX, radiusY, radiusZ,
                random.nextLong());
    }

    private void carveIslandIntoChunk(ChunkData data, WorldInfo info, int chunkX, int chunkZ,
                                      Island island, long worldSeed) {
        int originX = chunkX << 4;
        int originZ = chunkZ << 4;
        int minX = Math.max(0, island.cx - island.rx - originX);
        int maxX = Math.min(15, island.cx + island.rx - originX);
        int minZ = Math.max(0, island.cz - island.rz - originZ);
        int maxZ = Math.min(15, island.cz + island.rz - originZ);
        if (minX > maxX || minZ > maxZ) return;

        int minY = Math.max(info.getMinHeight(), island.cy - island.ry - 2);
        int maxY = Math.min(info.getMaxHeight() - 1, island.cy + island.ry + 3);
        Random random = new Random(island.noiseSeed ^ worldSeed);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int worldX = originX + x;
                int worldZ = originZ + z;
                double nx = (worldX - island.cx) / (double) island.rx;
                double nz = (worldZ - island.cz) / (double) island.rz;
                double horizontal = nx * nx + nz * nz;
                if (horizontal >= 1.0) continue;

                double shape = Math.sqrt(1.0 - horizontal);
                int columnTop = island.cy + (int) Math.round(island.ry * shape);
                int columnBottom = island.cy - (int) Math.round(island.ry * shape * 0.82);
                double edgeNoise = valueNoise(worldX, worldZ, island.noiseSeed) * 2.2;
                columnTop += (int) Math.round(edgeNoise);

                for (int y = Math.max(minY, columnBottom); y <= Math.min(maxY, columnTop); y++) {
                    double vertical = (island.cy - y) / (double) island.ry;
                    double normalized = horizontal + vertical * vertical;
                    if (normalized > 1.03) continue;

                    long blockKey = mix(worldSeed ^ (((long) worldX) << 32)
                            ^ worldZ ^ (((long) y) * 0x9E3779B97F4A7C15L) ^ island.noiseSeed);
                    Material material = chooseMaterial(y, columnTop, columnBottom, normalized,
                            new Random(blockKey));
                    if (material != Material.AIR) data.setBlock(x, y, z, material);
                }

                // Small hanging stone spires make the underside read as a floating island.
                if (shape > 0.72 && Math.floorMod(worldX * 31 + worldZ * 17
                        + (int) island.noiseSeed, 19) == 0) {
                    int tip = Math.max(info.getMinHeight(), columnBottom - 1
                            - Math.floorMod(worldX + worldZ, 5));
                    for (int y = tip; y < columnBottom; y++) {
                        data.setBlock(x, y, z, theme.deepStone());
                    }
                }
            }
        }
    }

    private Material chooseMaterial(int y, int top, int bottom, double normalized, Random random) {
        int depth = top - y;
        if (depth <= 0) {
            if (theme == WorldTheme.CELESTIAL && random.nextInt(100) < 5) return theme.luminous();
            return theme.surface();
        }
        if (depth <= 3) return theme.soil();
        if (depth > 7 && random.nextInt(100) < 2) return theme.crystal();
        if (depth > 5 && random.nextInt(100) < 3) return theme.commonOre();
        if (depth > 9 && random.nextInt(1000) < (theme == WorldTheme.DRACONIC ? 5 : 3)) {
            return theme.rareOre();
        }
        if (depth > 8 && random.nextInt(100) < 2) return theme.luminous();
        return depth > 14 ? theme.deepStone() : theme.stone();
    }

    private static double valueNoise(int x, int z, long seed) {
        long h = mix(seed ^ ((long) x * 0x632BE59BD9B4E019L)
                ^ ((long) z * 0x9E3779B97F4A7C15L));
        return ((h >>> 11) * 0x1.0p-53) - 0.5;
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private record Island(int cx, int cy, int cz, int rx, int ry, int rz, long noiseSeed) { }
}
