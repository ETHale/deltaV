package com.deltav.deltavmod.data;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;

import com.deltav.deltavmod.DeltaV;
import com.deltav.deltavmod.block.ModBlocks;
import com.deltav.deltavmod.block.custom.TreeTapperBlock;
import com.deltav.deltavmod.block.energy.cable.modelstate.CableBlockStateModel;
import com.deltav.deltavmod.block.energy.cable.modelstate.CableBlockStateModelBuilder;
import com.deltav.deltavmod.block.energy.cable.modelstate.CableModelPart;
import com.deltav.deltavmod.block.energy.cable.modelstate.CableModelState;
import com.deltav.deltavmod.block.energy.generators.RedstoneGenerator;
import com.deltav.deltavmod.item.ModItems;
import com.google.common.collect.ImmutableMap;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.BlockModelGenerators.BlockFamilyProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.block.dispatch.Variant ;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;

public class DeltaVModelProvider extends ModelProvider{
    public DeltaVModelProvider(PackOutput output) {
        super(output, DeltaV.MODID);
    }

    // CUSTOM ITEMS AND BLOCKS
    // FOR CUSTOM BLOCKSTATES OR MODELS EDIT THIS TO FILTER THEM OUT
    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        Stream<? extends Holder<Block>> list = BuiltInRegistries.BLOCK
            .listElements()
            .filter(holder -> holder.getKey().identifier().getNamespace().equals(modId))
            .filter(holder -> 
                !(holder.value() instanceof RedstoneGenerator) &&
                !(holder.value() instanceof TreeTapperBlock));
        return list;
    }
    
    // Generate models and associated files here
    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {

        // BLOCKS
        blockModels.createTrivialCube(ModBlocks.STEEL_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.ZINC_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.ZINC_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_ZINC_ORE.get());
        blockModels.createTrivialCube(ModBlocks.RAW_ZINC_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.COBALT_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.COBALT_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_COBALT_ORE.get());
        blockModels.createTrivialCube(ModBlocks.RAW_COBALT_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.PRISMIUM_BLOCK.get());

        // Fractionator (obtained from https://docs.neoforged.net/docs/1.21.5/resources/client/models/datagen/#modelprovider)
        blockModels.createHorizontallyRotatedBlock(
            ModBlocks.FRACTIONATOR.get(),
            TexturedModel.ORIENTABLE_ONLY_TOP.updateTexture(mapping ->
                mapping.put(TextureSlot.SIDE, new Material(this.modLocation("block/fractionator_side"), false))
                .put(TextureSlot.FRONT, new Material(this.modLocation("block/fractionator_front"), false))
                .put(TextureSlot.TOP, new Material(this.modLocation("block/fractionator_top"), false))
            )
        );

        // alloy furnace
        blockModels.createFurnace(ModBlocks.ALLOY_FURNACE.get(), TexturedModel.ORIENTABLE.updateTexture(mapping ->
            mapping.put(TextureSlot.SIDE, new Material(this.modLocation("block/alloy_furnace_side"), false))
            .put(TextureSlot.FRONT, new Material(this.modLocation("block/alloy_furnace_front"), false))
            .put(TextureSlot.TOP, new Material(this.modLocation("block/alloy_furnace_top"), false))
            .put(TextureSlot.BOTTOM, new Material(this.modLocation("block/alloy_furnace_bottom"), false))
        ));

        // Kimberlite models
        Block kimberlite = ModBlocks.KIMBERLITE.get();
        blockModels.createTrivialCube(kimberlite);
        blockModels.familyWithExistingFullBlock(kimberlite).button(ModBlocks.KIMBERLITE_BUTTON.get());
        blockModels.familyWithExistingFullBlock(kimberlite).stairs(ModBlocks.KIMBERLITE_STAIRS.get());
        blockModels.familyWithExistingFullBlock(kimberlite).slab(ModBlocks.KIMBERLITE_SLAB.get());
        blockModels.familyWithExistingFullBlock(kimberlite).wall(ModBlocks.KIMBERLITE_WALL.get());
        blockModels.familyWithExistingFullBlock(kimberlite).pressurePlate(ModBlocks.KIMBERLITE_PRESSURE_PLATE.get());
        Block polished_kimberlite = ModBlocks.POLISHED_KIMBERLITE.get();
        blockModels.createTrivialCube(polished_kimberlite);
        blockModels.familyWithExistingFullBlock(polished_kimberlite).stairs(ModBlocks.POLISHED_KIMBERLITE_STAIRS.get());
        blockModels.familyWithExistingFullBlock(polished_kimberlite).slab(ModBlocks.POLISHED_KIMBERLITE_SLAB.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_COAL_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_COPPER_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_DIAMOND_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_EMERALD_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_GOLD_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_LAPIS_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_REDSTONE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_ZINC_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_IRON_ORE.get());
        blockModels.createTrivialCube(ModBlocks.KIMBERLITE_COBALT_ORE.get());        
        
        blockModels.createTrivialCube(ModBlocks.COAGULATED_LATEX_BLOCK.get());        
        blockModels.createTrivialCube(ModBlocks.MOLTEN_BEDROCK.get());

        blockModels.createTrivialCube(ModBlocks.CRUSHER.get());

        blockModels.createTrivialCube(ModBlocks.SILICA_SAND.get());
        Block silica_sandstone = ModBlocks.SILICA_SANDSTONE.get();
        // dont ask how I found this 
        Map<Block, TexturedModel> TEXTURED_MODELS = ImmutableMap.<Block, TexturedModel>builder()
            .put(ModBlocks.SILICA_SANDSTONE.get(), TexturedModel.TOP_BOTTOM_WITH_WALL.get(ModBlocks.SILICA_SANDSTONE.get()))
            .put(ModBlocks.SMOOTH_SILICA_SANDSTONE.get(), 
                TexturedModel.createAllSame(TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get(), "_top"))
            )
            .put(ModBlocks.CUT_SILICA_SANDSTONE.get(),
                TexturedModel.COLUMN
                    .get(ModBlocks.SILICA_SANDSTONE.get())
                    .updateTextures(map -> map.put(
                        TextureSlot.SIDE, TextureMapping.getBlockTexture(ModBlocks.CUT_SILICA_SANDSTONE.get()))
                    )
            )
            .put(ModBlocks.CHISELED_SILICA_SANDSTONE.get(),
                TexturedModel.COLUMN
                    .get(ModBlocks.CHISELED_SILICA_SANDSTONE.get())
                    .updateTextures(map -> {
                        map.put(TextureSlot.END, TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get(), "_top"));
                        map.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ModBlocks.CHISELED_SILICA_SANDSTONE.get()));
                    })
            )
            .put(ModBlocks.BASIC_BATTERY.get(), TexturedModel.ORIENTABLE.get(ModBlocks.BASIC_BATTERY.get()).updateTextures(mapping ->
                mapping.put(TextureSlot.SIDE, new Material(this.modLocation("block/basic_battery_side"), false))
                .put(TextureSlot.FRONT, new Material(this.modLocation("block/basic_battery_side"), false))
                .put(TextureSlot.TOP, new Material(this.modLocation("block/basic_battery_top"), false))
                .put(TextureSlot.BOTTOM, new Material(this.modLocation("block/basic_battery_bottom"), false))
            ))
            .put(ModBlocks.STEAM_GEYSER.get(), TexturedModel.ORIENTABLE.get(ModBlocks.STEAM_GEYSER.get()).updateTextures(mapping ->
                mapping.put(TextureSlot.SIDE, new Material(this.modLocation("block/silica_sandstone"), false))
                .put(TextureSlot.FRONT, new Material(this.modLocation("block/silica_sandstone"), false))
                .put(TextureSlot.TOP, new Material(this.modLocation("block/steam_geyser_top"), false))
                .put(TextureSlot.BOTTOM, new Material(this.modLocation("block/silica_sandstone_bottom"), false))
            ))
            .build();
        TEXTURED_MODELS.forEach((block, textureModel) -> {
            MultiVariant multivariant = BlockModelGenerators.plainVariant(textureModel.create(block, blockModels.modelOutput));
            blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, multivariant));
        });
        TextureMapping silicaSandstoneMapping = new TextureMapping()
            .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get()))
            .put(TextureSlot.TOP, TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get(), "_top"))
            .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get()));
        BlockFamilyProvider silicaSandstoneFamilyProvider = createTempFamilyProvider(silicaSandstoneMapping, ModBlocks.SILICA_SANDSTONE.get(), blockModels);

        silicaSandstoneFamilyProvider.stairs(ModBlocks.SILICA_SANDSTONE_STAIRS.get());
        silicaSandstoneFamilyProvider.slab(ModBlocks.SILICA_SANDSTONE_SLAB.get());
        blockModels.familyWithExistingFullBlock(silica_sandstone).wall(ModBlocks.SILICA_SANDSTONE_WALL.get());

        TextureMapping cutSilicaSandstoneMapping = new TextureMapping()
            .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ModBlocks.CUT_SILICA_SANDSTONE.get()))
            .put(TextureSlot.END, TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get(), "_top"));
        BlockFamilyProvider cutSilicaSandstoneFamilyProvider = createTempFamilyProvider(cutSilicaSandstoneMapping, ModBlocks.CUT_SILICA_SANDSTONE.get(), blockModels);
        cutSilicaSandstoneFamilyProvider.slab(ModBlocks.CUT_SILICA_SANDSTONE_SLAB.get());

        TextureMapping smoothSilicaSandstoneMapping = new TextureMapping()
            .put(TextureSlot.ALL, TextureMapping.getBlockTexture(ModBlocks.SILICA_SANDSTONE.get(), "_top"));
        BlockFamilyProvider smoothSilicaSandstoneFamilyProvider = createTempFamilyProvider(smoothSilicaSandstoneMapping, ModBlocks.SMOOTH_SILICA_SANDSTONE.get(), blockModels);
        smoothSilicaSandstoneFamilyProvider.stairs(ModBlocks.SMOOTH_SILICA_SANDSTONE_STAIRS.get());
        smoothSilicaSandstoneFamilyProvider.slab(ModBlocks.SMOOTH_SILICA_SANDSTONE_SLAB.get());

        blockModels.woodProvider(ModBlocks.RUBBERWOOD_LOG.get()).logWithHorizontal(ModBlocks.RUBBERWOOD_LOG.get()).wood(ModBlocks.RUBBERWOOD_WOOD.get());
        blockModels.woodProvider(ModBlocks.STRIPPED_RUBBERWOOD_LOG.get()).logWithHorizontal(ModBlocks.STRIPPED_RUBBERWOOD_LOG.get()).wood(ModBlocks.STRIPPED_RUBBERWOOD_WOOD.get());
        blockModels.createPlantWithDefaultItem(ModBlocks.RUBBERWOOD_SAPLING.get(), ModBlocks.POTTED_RUBBERWOOD_SAPLING.get(), BlockModelGenerators.PlantType.NOT_TINTED);
        blockModels.createTintedLeaves(ModBlocks.RUBBERWOOD_LEAVES.get(), TexturedModel.LEAVES, -12031986);
        blockModels.createTrivialCube(ModBlocks.RUBBERWOOD_PLANKS.get());
        BlockFamily rubberwoodFamily = new BlockFamily.Builder(ModBlocks.RUBBERWOOD_PLANKS.get())
            .stairs(ModBlocks.RUBBERWOOD_STAIRS.get())
            .slab(ModBlocks.RUBBERWOOD_SLAB.get())
            .pressurePlate(ModBlocks.RUBBERWOOD_PRESSURE_PLATE.get())
            .button(ModBlocks.RUBBERWOOD_BUTTON.get())
            .fence(ModBlocks.RUBBERWOOD_FENCE.get())
            .fenceGate(ModBlocks.RUBBERWOOD_FENCE_GATE.get())
            .door(ModBlocks.RUBBERWOOD_DOOR.get())
            .sign(ModBlocks.RUBBERWOOD_SIGN.get(), ModBlocks.RUBBERWOOD_WALL_SIGN.get())
            .trapdoor(ModBlocks.RUBBERWOOD_TRAPDOOR.get())
            .hangingSign(ModBlocks.RUBBERWOOD_HANGING_SIGN.get(), ModBlocks.RUBBERWOOD_WALL_HANGING_SIGN.get())
            .getFamily();
        blockModels.familyWithExistingFullBlock(ModBlocks.RUBBERWOOD_PLANKS.get())
            .generateFor(rubberwoodFamily);
        
        // ITEMS
        itemModels.generateFlatItem(ModItems.STEEL_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.CRUSHED_IRON.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RAW_ZINC.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.CRUSHED_ZINC.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ZINC_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RAW_COBALT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.CRUSHED_COBALT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.COBALT_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ZINC_BATTERY.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.OIL_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.NAPHTHA_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.KEROSENE_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.PETROL_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.LATEX_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.BARREL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.GLOOPY_RESIDUE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.THERMAL_WATER_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RUBBERWOOD_BOAT_ITEM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RUBBERWOOD_CHEST_BOAT_ITEM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RUBBER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.COAGULATED_LATEX.get(), ModelTemplates.FLAT_ITEM);

        // FLUIDS
        blockModels.createNonTemplateModelBlock(ModBlocks.OIL_FLUID.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.NAPHTHA_FLUID.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.PETROL_FLUID.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.KEROSENE_FLUID.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.THERMAL_WATER_FLUID.get());
        blockModels.createNonTemplateModelBlock(ModBlocks.LATEX_FLUID.get());

        // Silica
        itemModels.generateFlatItem(ModItems.SILICA_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SILICON.get(), ModelTemplates.FLAT_ITEM);

        // CABLES
        CableModelState copperCableState = new CableModelState();
        CableModelPart.Unbaked copperCablePart = new CableModelPart.Unbaked(CableBlockStateModel.Unbaked.ID, copperCableState);
        CableBlockStateModelBuilder copperCableBuilder = new CableBlockStateModelBuilder().part(copperCablePart);
        copperCableBuilder.setTexture(Identifier.fromNamespaceAndPath(DeltaV.MODID, "block/cable/copper_cable"));
        blockModels.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.COPPER_CABLE.get(), 
                MultiVariant.of(copperCableBuilder)
            )
        );
        itemModels.generateFlatItem(ModItems.COPPER_CABLE_ITEM.get(), ModelTemplates.FLAT_ITEM);
        CableModelState insulatedCableState = new CableModelState();
        CableModelPart.Unbaked insulatedCablePart = new CableModelPart.Unbaked(CableBlockStateModel.Unbaked.ID, insulatedCableState);
        CableBlockStateModelBuilder insulatedCopperCableBuilder = new CableBlockStateModelBuilder().part(insulatedCablePart);
        insulatedCopperCableBuilder.setTexture(Identifier.fromNamespaceAndPath(DeltaV.MODID, "block/cable/insulated_copper_cable"));
        blockModels.blockStateOutput.accept(
            MultiVariantGenerator.dispatch(
                ModBlocks.INSULATED_COPPER_CABLE.get(), 
                MultiVariant.of(insulatedCopperCableBuilder)
            )
        );
        itemModels.generateFlatItem(ModItems.INSULATED_COPPER_CABLE_ITEM.get(), ModelTemplates.FLAT_ITEM);

        // CAULDRONS 
        itemModels.generateFlatItem(ModItems.LATEX_CAULDRON_ITEM.get(), ModelTemplates.FLAT_ITEM);
        blockModels.blockStateOutput
            .accept(
                MultiVariantGenerator.dispatch(ModBlocks.LATEX_CAULDRON.get())
                .with(
                    PropertyDispatch.initial(LayeredCauldronBlock.LEVEL)
                    .select(
                        1,
                        BlockModelGenerators.plainVariant(
                            ModelTemplates.CAULDRON_LEVEL1
                            .createWithSuffix(
                                ModBlocks.LATEX_CAULDRON.get(), 
                                "_level1",
                                TextureMapping.cauldron(TextureMapping.getBlockTexture(ModBlocks.LATEX_FLUID.get())), 
                                blockModels.modelOutput
                            )
                        )
                    )
                    .select(
                        2,
                        BlockModelGenerators.plainVariant(
                             ModelTemplates.CAULDRON_LEVEL2
                            .createWithSuffix(
                                ModBlocks.LATEX_CAULDRON.get(), 
                                "_level2",
                                TextureMapping.cauldron(TextureMapping.getBlockTexture(ModBlocks.LATEX_FLUID.get())), 
                                blockModels.modelOutput
                            )
                        )
                    )
                    .select(
                        3,
                        BlockModelGenerators.plainVariant(
                            ModelTemplates.CAULDRON_FULL
                            .createWithSuffix(
                                ModBlocks.LATEX_CAULDRON.get(), 
                                "_full",
                                TextureMapping.cauldron(TextureMapping.getBlockTexture(ModBlocks.LATEX_FLUID.get())), 
                                blockModels.modelOutput
                            )
                        )
                    )
                )
            );
    }

    private BlockFamilyProvider createTempFamilyProvider(TextureMapping mapping, Block block, BlockModelGenerators blockModels) {
        BlockFamilyProvider famProv = blockModels.new BlockFamilyProvider(mapping);
        try {
            Field field = BlockFamilyProvider.class.getDeclaredField("fullBlock");
            field.setAccessible(true);
            Variant variant = new Variant(ModelLocationUtils.getModelLocation(block));
            field.set(famProv, variant);
            return famProv;
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
