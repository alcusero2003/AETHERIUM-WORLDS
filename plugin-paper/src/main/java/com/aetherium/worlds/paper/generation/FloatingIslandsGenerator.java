package com.aetherium.worlds.paper.generation;

import com.aetherium.worlds.paper.blocks.AetheriumBlockType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;
import java.util.EnumMap;

/**
 * Deterministic, entity-free floating-island generator.
 * All expensive work happens once during chunk generation, never on server ticks.
 */
public final class FloatingIslandsGenerator extends ChunkGenerator {
    private static final int CELL_CHUNKS = 7;
    private static final int MIN_ISLAND_Y = 88;
    private static final int MAX_ISLAND_Y = 224;

    private final WorldTheme theme;
    private final EnumMap<AetheriumBlockType, BlockData> carrierCache =
            new EnumMap<>(AetheriumBlockType.class);

    public FloatingIslandsGenerator(WorldTheme theme) {
        this.theme = theme;
        for (AetheriumBlockType type : AetheriumBlockType.values()) {
            carrierCache.put(type, type.carrierData());
        }
    }

    private BlockData carrierData(AetheriumBlockType type) {
        return carrierCache.get(type);
    }

    @Override
    public ChunkData generateChunkData(World world, Random random, int chunkX, int chunkZ,
                                       BiomeGrid biome) {
        ChunkData data = createChunkData(world);
        long seed = world.getSeed();

        // Main continent terrain is generated first; floating archipelagos are layered above it.
        generateMainland(data, world, chunkX, chunkZ, seed);

        // Six-chunk reach includes the outer edge of satellite islets.
        int minCellX = Math.floorDiv(chunkX - 6, CELL_CHUNKS);
        int maxCellX = Math.floorDiv(chunkX + 6, CELL_CHUNKS);
        int minCellZ = Math.floorDiv(chunkZ - 6, CELL_CHUNKS);
        int maxCellZ = Math.floorDiv(chunkZ + 6, CELL_CHUNKS);

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                Island island = createIsland(seed, cellX, cellZ);
                carveIslandIntoChunk(data, world, chunkX, chunkZ, island, seed);
                carveCaverns(data, world, chunkX, chunkZ, island);
                generateOreVeins(data, world, chunkX, chunkZ, island);
                generateNaturalFeatures(data, world, chunkX, chunkZ, island);

                // Smaller nearby islets create layered archipelagos around each
                // major island. They stay entity-free and use the same seed logic.
                int satelliteCount = 1 + new Random(mix(island.noiseSeed ^ 0x51A7E11L)).nextInt(2);
                for (int satellite = 0; satellite < satelliteCount; satellite++) {
                    Island islet = createSatelliteIsland(island, satellite);
                    carveIslandIntoChunk(data, world, chunkX, chunkZ, islet, seed);
                    generateNaturalFeatures(data, world, chunkX, chunkZ, islet);
                }
            }
        }

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) biome.setBiome(x, z, theme.biome());
        }
        return data;
    }

    public Location getRecommendedSpawn(World world) {
        Island island = createIsland(world.getSeed(), 0, 0);
        int safeSurfaceY = surfaceYAt(island.cx, island.cz, island);
        return new Location(world, island.cx + 0.5, safeSurfaceY + 3.0,
                island.cz + 0.5);
    }

    private Island createIsland(long seed, int cellX, int cellZ) {
        long key = mix(seed ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L)
                ^ theme.id().hashCode());
        Random random = new Random(key);
        int centerX = cellX * CELL_CHUNKS * 16 + 56 + random.nextInt(49) - 24;
        int centerZ = cellZ * CELL_CHUNKS * 16 + 56 + random.nextInt(49) - 24;
        int centerY = MIN_ISLAND_Y + random.nextInt(MAX_ISLAND_Y - MIN_ISLAND_Y + 1);
        // Three deliberately different island scales: small, medium and large.
        int sizeRoll = random.nextInt(100);
        int minRadius = sizeRoll < 24 ? 14 : sizeRoll < 72 ? 23 : 36;
        int maxRadius = sizeRoll < 24 ? 20 : sizeRoll < 72 ? 33 : 49;
        int radiusX = minRadius + random.nextInt(maxRadius - minRadius + 1);
        int radiusZ = minRadius + random.nextInt(maxRadius - minRadius + 1);
        int radiusY = (sizeRoll < 24 ? 6 : sizeRoll < 72 ? 10 : 14) + random.nextInt(7);
        return new Island(centerX, centerY, centerZ, radiusX, radiusY, radiusZ, random.nextLong());
    }

    private Island createSatelliteIsland(Island parent, int index) {
        Random random = new Random(mix(parent.noiseSeed ^ (0x51A7E11L + index * 0x9E3779B9L)));
        int radiusX = 7 + random.nextInt(7);
        int radiusZ = 7 + random.nextInt(7);
        int radiusY = 4 + random.nextInt(5);
        double angle = random.nextDouble() * Math.PI * 2.0;
        int offsetX = (int) Math.round(Math.cos(angle) * (parent.rx + radiusX + 3));
        int offsetZ = (int) Math.round(Math.sin(angle) * (parent.rz + radiusZ + 3));
        int centerY = parent.cy + random.nextInt(31) - 15;
        return new Island(parent.cx + offsetX, centerY, parent.cz + offsetZ,
                radiusX, radiusY, radiusZ, random.nextLong());
    }

    private void carveIslandIntoChunk(ChunkData data, World world, int chunkX, int chunkZ,
                                      Island island, long worldSeed) {
        int originX = chunkX << 4;
        int originZ = chunkZ << 4;
        int minX = Math.max(0, island.cx - island.rx - originX);
        int maxX = Math.min(15, island.cx + island.rx - originX);
        int minZ = Math.max(0, island.cz - island.rz - originZ);
        int maxZ = Math.min(15, island.cz + island.rz - originZ);
        if (minX > maxX || minZ > maxZ) return;

        int minY = Math.max(world.getMinHeight(), island.cy - island.ry - 2);
        int maxY = Math.min(world.getMaxHeight() - 1, island.cy + island.ry + 3);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int worldX = originX + x;
                int worldZ = originZ + z;
                double nx = (worldX - island.cx) / (double) island.rx;
                double nz = (worldZ - island.cz) / (double) island.rz;
                double horizontal = nx * nx + nz * nz;
                double edgeVariation = 1.0 + valueNoise(Math.floorDiv(worldX, 7),
                        Math.floorDiv(worldZ, 7), island.noiseSeed ^ 0xED6E5A1L) * 0.18;
                if (horizontal >= edgeVariation) continue;

                // Low-frequency edge variation breaks the perfect oval silhouette
                // without adding expensive per-block random generation.
                double shape = Math.sqrt(1.0 - horizontal / edgeVariation);
                double roughness = valueNoise(Math.floorDiv(worldX, 5), Math.floorDiv(worldZ, 5),
                        island.noiseSeed) * 3.8
                        + valueNoise(Math.floorDiv(worldX, 2), Math.floorDiv(worldZ, 2),
                        island.noiseSeed ^ 0x51A7L) * 1.4;
                int columnTop = island.cy + (int) Math.round(island.ry * shape + roughness);
                int columnBottom = island.cy - (int) Math.round(island.ry * shape * 0.82);

                for (int y = Math.max(minY, columnBottom); y <= Math.min(maxY, columnTop); y++) {
                    double vertical = (island.cy - y) / (double) island.ry;
                    double normalized = horizontal / edgeVariation + vertical * vertical;
                    if (normalized > 1.03) continue;

                    long blockKey = mix(worldSeed ^ (((long) worldX) << 32)
                            ^ worldZ ^ (((long) y) * 0x9E3779B97F4A7C15L) ^ island.noiseSeed);
                    AetheriumBlockType blockType = chooseBlockType(y, columnTop, blockKey);
                    if (blockType != null) data.setBlock(x, y, z, carrierData(blockType));
                }

                if (shape > 0.72 && Math.floorMod(worldX * 31 + worldZ * 17
                        + (int) island.noiseSeed, 19) == 0) {
                    int tip = Math.max(world.getMinHeight(), columnBottom - 1
                            - Math.floorMod(worldX + worldZ, 5));
                    for (int y = tip; y < columnBottom; y++) {
                        data.setBlock(x, y, z, carrierData(deepStoneType()));
                    }
                }
            }
        }
    }


    /**
     * Builds continuous overworld-style terrain beneath the floating islands.
     * Broad continents, rolling hills, mountain chains, valleys and liquid basins
     * are derived from the world seed so adjacent chunks line up deterministically.
     */
    private void generateMainland(ChunkData data, World world, int chunkX, int chunkZ, long seed) {
        int ox = chunkX << 4;
        int oz = chunkZ << 4;
        int minY = Math.max(world.getMinHeight(), -60);
        int maxY = Math.min(world.getMaxHeight() - 1, 128);
        Material liquid = theme == WorldTheme.CELESTIAL ? Material.WATER : Material.LAVA;

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = ox + lx;
                int wz = oz + lz;
                double continent = smoothNoise(wx / 420.0, wz / 420.0, seed ^ 0xC01171L);
                double hills = smoothNoise(wx / 115.0, wz / 115.0, seed ^ 0xA11CE5L);
                double detail = smoothNoise(wx / 34.0, wz / 34.0, seed ^ 0xD37A11L);
                double ridgeNoise = smoothNoise(wx / 205.0, wz / 205.0, seed ^ 0xBADC0DEL);
                double ridges = Math.max(0.0, 0.52 - Math.abs(ridgeNoise)) * 2.0;
                int surface = (int) Math.round(68 + continent * 28 + hills * 25
                        + detail * 8 + ridges * 24);
                surface = Math.max(48, Math.min(116, surface));

                // Meandering valleys become rivers. Their width changes smoothly along the route.
                double river = Math.abs(smoothNoise(wx / 175.0, wz / 175.0, seed ^ 0x71A3E5L));
                double riverWidth = 0.018 + (smoothNoise(wx / 43.0, wz / 43.0,
                        seed ^ 0x71A3E6L) + 0.5) * 0.012;
                boolean riverChannel = river < riverWidth;
                boolean broadLake = surface < 65 && Math.abs(smoothNoise(wx / 265.0,
                        wz / 265.0, seed ^ 0x1A4E5L)) < 0.105;
                int liquidY = theme == WorldTheme.CELESTIAL ? 63 : 60;
                if (riverChannel) surface = Math.min(surface, liquidY - 1);
                if (broadLake) surface = Math.min(surface, liquidY - 1);

                for (int y = minY; y <= Math.min(surface, maxY); y++) {
                    int depth = surface - y;
                    BlockData block;
                    if (depth == 0) block = carrierData(surfaceType());
                    else if (depth <= 4) block = carrierData(soilType());
                    else if (depth > 28) block = carrierData(deepStoneType());
                    else block = carrierData(stoneType());
                    data.setBlock(lx, y, lz, block);
                }

                if (riverChannel || broadLake) {
                    // A shallow, bounded channel/lake bed keeps liquid from flooding the whole valley.
                    int bedY = Math.max(minY + 1, liquidY - 2);
                    for (int y = bedY; y <= liquidY; y++) {
                        data.setBlock(lx, y, lz, liquid);
                    }
                    if (liquidY + 1 <= maxY) data.setBlock(lx, liquidY + 1, lz, Material.AIR);
                    if (theme == WorldTheme.DRACONIC) {
                        // Dark banks and magma seams frame the lava river.
                        if (riverChannel && Math.floorMod(wx * 13 + wz * 7, 5) == 0) {
                            data.setBlock(lx, liquidY - 1, lz, Material.MAGMA_BLOCK);
                        }
                    }
                }
            }
        }
    }

    private static double smoothNoise(double x, double z, long seed) {
        int x0 = (int) Math.floor(x);
        int z0 = (int) Math.floor(z);
        double tx = x - x0;
        double tz = z - z0;
        tx = tx * tx * (3.0 - 2.0 * tx);
        tz = tz * tz * (3.0 - 2.0 * tz);
        double a = valueNoise(x0, z0, seed);
        double b = valueNoise(x0 + 1, z0, seed);
        double c = valueNoise(x0, z0 + 1, seed);
        double d = valueNoise(x0 + 1, z0 + 1, seed);
        double top = a + (b - a) * tx;
        double bottom = c + (d - c) * tx;
        return top + (bottom - top) * tz;
    }

    /**
     * Sparse, deterministic surface features. They are clipped to the current chunk,
     * so neighboring chunk generation remains independent and repeatable.
     */
    private void generateNaturalFeatures(ChunkData data, World world, int chunkX, int chunkZ,
                                         Island island) {
        Random random = new Random(mix(island.noiseSeed ^ 0xA37E_2026L));
        int originX = chunkX << 4;
        int originZ = chunkZ << 4;

        // Crystal gardens on celestial islands; volcanic vents on draconic islands.
        int featureCount = 2 + random.nextInt(3);
        for (int i = 0; i < featureCount; i++) {
            int wx = island.cx + random.nextInt(island.rx * 2 + 1) - island.rx;
            int wz = island.cz + random.nextInt(island.rz * 2 + 1) - island.rz;
            int surfaceY = surfaceYAt(wx, wz, island);
            if (surfaceY <= world.getMinHeight() || surfaceY >= world.getMaxHeight() - 12) continue;

            if (theme == WorldTheme.CELESTIAL) {
                if (random.nextBoolean()) {
                    int height = 2 + random.nextInt(4);
                    for (int y = surfaceY + 1; y <= surfaceY + height; y++) {
                        setBlockIfInChunk(data, originX, originZ, wx, y, wz, carrierData(crystalType()));
                    }
                    // Small satellite crystals make the cluster less like a single column.
                    for (int n = 0; n < 3; n++) {
                        int sx = wx + random.nextInt(5) - 2;
                        int sz = wz + random.nextInt(5) - 2;
                        if (sx < originX || sx > originX + 15 || sz < originZ || sz > originZ + 15) continue;
                        int sy = surfaceYAt(sx, sz, island);
                        if (sy > world.getMinHeight() && sy < world.getMaxHeight() - 1) {
                            data.setBlock(sx - originX, sy + 1, sz - originZ, carrierData(crystalType()));
                        }
                    }
                } else {
                    // Shallow sky pools with a natural stone lip.
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            int px = wx + dx, pz = wz + dz;
                            if (px < originX || px > originX + 15 || pz < originZ || pz > originZ + 15) continue;
                            int py = surfaceYAt(px, pz, island);
                            if (py <= world.getMinHeight()) continue;
                            if (dx * dx + dz * dz <= 3) {
                                data.setBlock(px - originX, py, pz - originZ, Material.WATER);
                            } else if (dx * dx + dz * dz <= 6) {
                                data.setBlock(px - originX, py + 1, pz - originZ, carrierData(stoneType()));
                            }
                        }
                    }
                }
            } else {
                if (random.nextBoolean()) {
                    int radius = 1 + random.nextInt(2);
                    for (int dx = -radius; dx <= radius; dx++) {
                        for (int dz = -radius; dz <= radius; dz++) {
                            int px = wx + dx, pz = wz + dz;
                            if (px < originX || px > originX + 15 || pz < originZ || pz > originZ + 15) continue;
                            int py = surfaceYAt(px, pz, island);
                            if (py <= world.getMinHeight()) continue;
                            if (dx * dx + dz * dz <= radius * radius) {
                                data.setBlock(px - originX, py, pz - originZ, Material.MAGMA_BLOCK);
                            }
                        }
                    }
                    setBlockIfInChunk(data, originX, originZ, wx, surfaceY + 1, wz, Material.LAVA);
                    if (surfaceY + 2 < world.getMaxHeight()) {
                        setBlockIfInChunk(data, originX, originZ, wx, surfaceY + 2, wz, Material.AIR);
                    }
                } else {
                    // Jagged basalt-like spires around volcanic ridges.
                    int height = 2 + random.nextInt(5);
                    for (int y = surfaceY + 1; y <= surfaceY + height; y++) {
                        setBlockIfInChunk(data, originX, originZ, wx, y, wz, carrierData(deepStoneType()));
                    }
                    if (surfaceY + height + 1 < world.getMaxHeight()) {
                        setBlockIfInChunk(data, originX, originZ, wx, surfaceY + height + 1,
                                wz, carrierData(crystalType()));
                    }
                }
            }
        }


        // Occasional hanging water/lava ribbons just beyond the island rim.
        if (random.nextInt(100) < 28) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            int edgeX = island.cx + (int) Math.round(Math.cos(angle) * island.rx * 0.82);
            int edgeZ = island.cz + (int) Math.round(Math.sin(angle) * island.rz * 0.82);
            int streamX = island.cx + (int) Math.round(Math.cos(angle) * (island.rx + 2));
            int streamZ = island.cz + (int) Math.round(Math.sin(angle) * (island.rz + 2));
            int lipY = surfaceYAt(edgeX, edgeZ, island);
            if (lipY > world.getMinHeight() && lipY < world.getMaxHeight() - 2) {
                Material liquid = theme == WorldTheme.CELESTIAL ? Material.WATER : Material.LAVA;
                int distance = Math.max(Math.abs(streamX - edgeX), Math.abs(streamZ - edgeZ));
                for (int step = 0; step <= distance; step++) {
                    double t = distance == 0 ? 0.0 : step / (double) distance;
                    int px = (int) Math.round(edgeX + (streamX - edgeX) * t);
                    int pz = (int) Math.round(edgeZ + (streamZ - edgeZ) * t);
                    setBlockIfInChunk(data, originX, originZ, px, lipY + 1, pz, liquid);
                }
                int length = theme == WorldTheme.CELESTIAL ? 12 + random.nextInt(10) : 5 + random.nextInt(7);
                for (int step = 0; step < length && lipY - step > world.getMinHeight(); step++) {
                    setBlockIfInChunk(data, originX, originZ, streamX, lipY - step, streamZ, liquid);
                }
            }
        }

        // Rare remnants of an old civilization: a tiny, incomplete stone arch.
        if (random.nextInt(100) < 13) {
            int wx = island.cx + random.nextInt(island.rx) - island.rx / 2;
            int wz = island.cz + random.nextInt(island.rz) - island.rz / 2;
            int groundY = surfaceYAt(wx, wz, island);
            if (groundY != Integer.MIN_VALUE && groundY <= world.getMaxHeight() - 6) {
                int y = groundY + 1;
                Material ruin = theme == WorldTheme.CELESTIAL ? Material.QUARTZ_BRICKS : Material.POLISHED_BLACKSTONE_BRICKS;
                for (int dx = 0; dx < 4; dx++) {
                    setBlockIfInChunk(data, originX, originZ, wx + dx, y, wz, ruin);
                    setBlockIfInChunk(data, originX, originZ, wx + dx, y + 1, wz, ruin);
                }
                setBlockIfInChunk(data, originX, originZ, wx, y + 2, wz, ruin);
                setBlockIfInChunk(data, originX, originZ, wx + 3, y + 2, wz, ruin);
                setBlockIfInChunk(data, originX, originZ, wx + 1, y + 3, wz, ruin);
                setBlockIfInChunk(data, originX, originZ, wx + 2, y + 3, wz, ruin);
            }
        }
    }

    private void setBlockIfInChunk(ChunkData data, int originX, int originZ,
                                   int worldX, int y, int worldZ, Material material) {
        int localX = worldX - originX;
        int localZ = worldZ - originZ;
        if (localX >= 0 && localX < 16 && localZ >= 0 && localZ < 16) {
            data.setBlock(localX, y, localZ, material);
        }
    }

    private void setBlockIfInChunk(ChunkData data, int originX, int originZ,
                                   int worldX, int y, int worldZ, BlockData blockData) {
        int localX = worldX - originX;
        int localZ = worldZ - originZ;
        if (localX >= 0 && localX < 16 && localZ >= 0 && localZ < 16) {
            data.setBlock(localX, y, localZ, blockData);
        }
    }

    private int surfaceYAt(int worldX, int worldZ, Island island) {
        double nx = (worldX - island.cx) / (double) island.rx;
        double nz = (worldZ - island.cz) / (double) island.rz;
        double horizontal = nx * nx + nz * nz;
        double edgeVariation = 1.0 + valueNoise(Math.floorDiv(worldX, 7),
                Math.floorDiv(worldZ, 7), island.noiseSeed ^ 0xED6E5A1L) * 0.18;
        if (horizontal >= edgeVariation * 0.96) return Integer.MIN_VALUE;
        double shape = Math.sqrt(1.0 - horizontal / edgeVariation);
        double roughness = valueNoise(Math.floorDiv(worldX, 5), Math.floorDiv(worldZ, 5),
                island.noiseSeed) * 3.8
                + valueNoise(Math.floorDiv(worldX, 2), Math.floorDiv(worldZ, 2),
                island.noiseSeed ^ 0x51A7L) * 1.4;
        return island.cy + (int) Math.round(island.ry * shape + roughness);
    }

    /**
     * Selects each terrain block from a stable hash instead of allocating a
     * Random instance for every voxel. Separate salts keep each rarity roll
     * independent while preserving deterministic chunk generation.
     */
    private AetheriumBlockType chooseBlockType(int y, int top, long blockKey) {
        int depth = top - y;
        if (depth <= 0) {
            int surfaceCrystalRoll = (int) ((mix(blockKey ^ 0x51FACE11L) >>> 1) % 100L);
            if (surfaceCrystalRoll < (theme == WorldTheme.CELESTIAL ? 4 : 2)) return crystalType();
            return surfaceType();
        }
        if (depth <= 3) return soilType();

        int crystalRoll = (int) ((mix(blockKey ^ 0xC7A57A1L) >>> 1) % 100L);
        if (depth > 8 && crystalRoll < 2) return crystalType();

        int commonOreRoll = (int) ((mix(blockKey ^ 0x0AE710E5L) >>> 1) % 100L);
        if (depth > 5 && commonOreRoll < 2) return commonOreType();

        int rareOreRoll = (int) ((mix(blockKey ^ 0xD1A0D1A0L) >>> 1) % 1000L);
        if (depth > 10 && rareOreRoll < (theme == WorldTheme.DRACONIC ? 4 : 2)) {
            return rareOreType();
        }
        return depth > 14 ? deepStoneType() : stoneType();
    }

    private void carveCaverns(ChunkData data, World world, int chunkX, int chunkZ, Island island) {
        Random random = new Random(mix(island.noiseSeed ^ 0xCA7E2L));
        int chambers = 1 + random.nextInt(2);
        int originX = chunkX << 4;
        int originZ = chunkZ << 4;
        for (int i = 0; i < chambers; i++) {
            int cx = island.cx + random.nextInt(Math.max(3, island.rx / 2)) - island.rx / 4;
            int cz = island.cz + random.nextInt(Math.max(3, island.rz / 2)) - island.rz / 4;
            int cy = island.cy - 2 - random.nextInt(Math.max(2, island.ry / 2));
            int rx = 3 + random.nextInt(3);
            int ry = 2 + random.nextInt(2);
            int rz = 3 + random.nextInt(3);
            for (int wx = Math.max(originX, cx - rx); wx <= Math.min(originX + 15, cx + rx); wx++) {
                for (int wz = Math.max(originZ, cz - rz); wz <= Math.min(originZ + 15, cz + rz); wz++) {
                    for (int y = Math.max(world.getMinHeight(), cy - ry);
                         y <= Math.min(world.getMaxHeight() - 1, cy + ry); y++) {
                        double cave = square((wx - cx) / (double) rx)
                                + square((wz - cz) / (double) rz)
                                + square((y - cy) / (double) ry);
                        double islandShape = square((wx - island.cx) / (double) island.rx)
                                + square((wz - island.cz) / (double) island.rz)
                                + square((y - island.cy) / (double) island.ry);
                        if (cave < 0.82 && islandShape < 0.78) {
                            data.setBlock(wx - originX, y, wz - originZ, Material.AIR);
                        }
                    }
                }
            }
        }
    }

    private void generateOreVeins(ChunkData data, World world, int chunkX, int chunkZ, Island island) {
        Random random = new Random(mix(island.noiseSeed ^ 0x0AEE51L));
        int veins = 2 + random.nextInt(2);
        for (int vein = 0; vein < veins; vein++) {
            int cx = island.cx + random.nextInt(island.rx) - island.rx / 2;
            int cz = island.cz + random.nextInt(island.rz) - island.rz / 2;
            int cy = island.cy - 3 - random.nextInt(Math.max(2, island.ry));
            int rx = 1 + random.nextInt(2);
            int ry = 1 + random.nextInt(2);
            int rz = 1 + random.nextInt(2);
            AetheriumBlockType ore = vein == veins - 1 && random.nextInt(4) == 0
                    ? rareOreType() : commonOreType();
            placeVein(data, world, chunkX, chunkZ, island, cx, cy, cz, rx, ry, rz, ore);
        }
    }

    private void placeVein(ChunkData data, World world, int chunkX, int chunkZ, Island island,
                           int cx, int cy, int cz, int rx, int ry, int rz, AetheriumBlockType ore) {
        int ox = chunkX << 4;
        int oz = chunkZ << 4;
        for (int wx = Math.max(ox, cx - rx); wx <= Math.min(ox + 15, cx + rx); wx++) {
            for (int wz = Math.max(oz, cz - rz); wz <= Math.min(oz + 15, cz + rz); wz++) {
                for (int y = Math.max(world.getMinHeight(), cy - ry);
                     y <= Math.min(world.getMaxHeight() - 1, cy + ry); y++) {
                    double veinShape = square((wx - cx) / (double) rx)
                            + square((wz - cz) / (double) rz)
                            + square((y - cy) / (double) ry);
                    double islandShape = square((wx - island.cx) / (double) island.rx)
                            + square((wz - island.cz) / (double) island.rz)
                            + square((y - island.cy) / (double) island.ry);
                    if (veinShape > 1.0 || islandShape > 0.48) continue;
                    BlockData existing = data.getBlockData(wx - ox, y, wz - oz);
                    AetheriumBlockType existingType = AetheriumBlockType.fromCarrier(existing);
                    if (existingType == stoneType() || existingType == deepStoneType()) {
                        data.setBlock(wx - ox, y, wz - oz, carrierData(ore));
                    }
                }
            }
        }
    }

    private AetheriumBlockType surfaceType() {
        return theme == WorldTheme.CELESTIAL ? AetheriumBlockType.CELESTIAL_SOIL : AetheriumBlockType.DRACONIC_SOIL;
    }
    private AetheriumBlockType soilType() { return surfaceType(); }
    private AetheriumBlockType stoneType() {
        return theme == WorldTheme.CELESTIAL ? AetheriumBlockType.CELESTIAL_STONE : AetheriumBlockType.DRACONIC_STONE;
    }
    private AetheriumBlockType deepStoneType() {
        return theme == WorldTheme.CELESTIAL ? AetheriumBlockType.CELESTIAL_DEPTHSTONE
                : AetheriumBlockType.DRACONIC_DEPTHSTONE;
    }
    private AetheriumBlockType crystalType() {
        return theme == WorldTheme.CELESTIAL ? AetheriumBlockType.CELESTIAL_CRYSTAL : AetheriumBlockType.DRACONIC_CRYSTAL;
    }
    private AetheriumBlockType commonOreType() {
        return theme == WorldTheme.CELESTIAL ? AetheriumBlockType.AETHER_COPPER_ORE : AetheriumBlockType.DRACONIC_GOLD_ORE;
    }
    private AetheriumBlockType rareOreType() {
        return theme == WorldTheme.CELESTIAL ? AetheriumBlockType.AETHER_DIAMOND_ORE : AetheriumBlockType.DRACONIC_CORE_ORE;
    }

    private static double square(double value) { return value * value; }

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
