package com.deltav.deltavmod.worldgen.features;

import com.deltav.deltavmod.DeltaV;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OilFieldFeature extends Feature<NoneFeatureConfiguration>{

    private static int OIL_FIELD_SIZE = 16 * 16;
    private static int MAX_Y = -16;
    private static int MIN_Y = -32;

    public OilFieldFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        // Other setup 
        BlockPos origin = context.origin();
        WorldGenLevel level = context.level();
        OilRegion oilRegion = new OilRegion(context);

        // no field here 
        if (!oilRegion.chunkIsInRegion) {
            return false;
        }

        BlockPos.betweenClosedStream(origin, origin.offset(0, 100, 0))
            .forEach( pos -> {
                setBlock(level, pos, Blocks.ACACIA_BUTTON.defaultBlockState());
            });
        return true;
    }

    private class OilRegion {
        private RandomSource worldRegionRandom;
        private RandomSource regionRandom;
        private boolean chunkIsInRegion;

        private BlockPos centre;
        private float noise;
        
        public OilRegion(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            BlockPos origin = context.origin();
            WorldGenLevel level = context.level();
            
            // Create the random factory
            RandomState randomState = level.getLevel().getChunkSource().randomState();
            PositionalRandomFactory randomFactory = randomState.getOrCreateRandomFactory(
                Identifier.fromNamespaceAndPath(DeltaV.MODID, "oil_field")
            );

            // Sample random factory at larger resolution to determine if this chunk is in an oil field
            int regionX = Math.floorDiv(origin.getX(), OIL_FIELD_SIZE);
            int regionZ = Math.floorDiv(origin.getZ(), OIL_FIELD_SIZE);
            // region's RNG
            this.worldRegionRandom = randomFactory.at(regionX, 0, regionZ);
            this.chunkIsInRegion = worldRegionRandom.nextDouble() < 0.1;

            if (this.chunkIsInRegion) {
                int regionOriginX = regionX * OIL_FIELD_SIZE;
                int regionOriginZ = regionZ * OIL_FIELD_SIZE;

                int centreX = regionOriginX + Math.floorDiv(OIL_FIELD_SIZE , 2);
                int centreZ = regionOriginZ + Math.floorDiv(OIL_FIELD_SIZE , 2);
                int centreY = worldRegionRandom.nextIntBetweenInclusive(MIN_Y, MAX_Y);
                this.centre = new BlockPos(centreX, centreY, centreZ);

                this.regionRandom = randomFactory.at(centreX, centreY, centreZ);
                this.noise = regionRandom.nextFloat();

                DeltaV.LOGGER.debug("OIL FIELD IN REGION: " + regionX + ", " + regionZ + " centre: " + this.centre.toString() + "noise: " + this.noise);
            }
        }
    }
}
