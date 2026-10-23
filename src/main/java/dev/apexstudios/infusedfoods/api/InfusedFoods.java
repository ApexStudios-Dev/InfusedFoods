package dev.apexstudios.infusedfoods.api;

import dev.apexstudios.registree.api.Registree;
import dev.apexstudios.registree.api.holders.DeferredBlockEntityType;
import dev.apexstudios.registree.api.holders.DeferredFluid;
import dev.apexstudios.registree.api.holders.DeferredRecipeSerializer;
import dev.apexstudios.registree.api.util.BlockEntityRegistrations;
import dev.apexstudios.registree.api.util.BlockRegistrations;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import dev.apexstudios.registree.api.util.FluidRegistrations;
import dev.apexstudios.registree.api.util.ItemRegistrations;
import dev.apexstudios.registree.api.util.RecipeSerializerRegistrations;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public interface InfusedFoods {
    String ID = "infusedfoods";
    Registree REGISTREE = Registree.create(ID);

    TagKey<Item> CLEANSING_AGENTS = REGISTREE.tag(Registries.ITEM, "cleansing_agents");
    TagKey<Potion> INFUSION_BLACKLIST = REGISTREE.tag(Registries.POTION, "infusion_blacklist");
    TagKey<Fluid> POTION_FLUID_TAG = REGISTREE.tag(Registries.FLUID, "potion");

    DeferredRecipeSerializer<CleansingRecipe> CLEANSING_RECIPE = RecipeSerializerRegistrations.register(REGISTREE, "cleansing", CleansingRecipe.MAP_CODEC, CleansingRecipe.STREAM_CODEC);

    DeferredBlock<PotionCauldronBlock> POTION_CAULDRON_BLOCK = BlockRegistrations.register(
            REGISTREE,
            "potion_cauldron",
            PotionCauldronBlock::new,
            () -> BlockBehaviour.Properties.ofLegacyCopy(Blocks.CAULDRON),
            UnaryOperator.identity()
    );

    DeferredBlock<PotionLiquidBlock> POTION_FLUID_BLOCK = BlockRegistrations.register(
            REGISTREE,
            "potion",
            PotionLiquidBlock::new,
            properties -> properties
                    .mapColor(MapColor.WATER)
                    .replaceable()
                    .noCollision()
                    .strength(100F)
                    .pushReaction(PushReaction.POPPED)
                    .noLootTable()
                    .liquid()
                    .noSound()
    );

    DeferredItem<BucketItem> POTION_BUCKET = ItemRegistrations.register(
            REGISTREE,
            "potion_bucket",
            PotionBucketItem::new,
            properties -> properties
                    .craftRemainder(Items.BUCKET)
                    .stacksTo(1)
                    .component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .dispensed(DispenseBehaviorIds.FILLED_BUCKET)
    );

    DeferredFluid<PotionFluid> POTION_FLUID = FluidRegistrations.register(
            REGISTREE,
            "potion",
            PotionFluid::new,
            properties -> properties
                    .bucketItem(POTION_BUCKET.key())
                    .soundEvent(SoundEvents.BUCKET_FILL)
                    .explosionResistance(100F)
                    .drag(.8F)
                    .fogType(FogType.WATER)
                    .useCameraPositionForFogDetection()
                    .fallDistanceMultiplier(0F)
                    .dripstoneTransferProbability(PointedDripstoneBlock.MINIMUM_TRANSFER_PROBABILITY_PER_RANDOM_TICK)
                    .pathfindable()
                    .applyExtendedWaterProperties()
                    .dripstoneTransfer(
                            PointedDripstoneBlock.MINIMUM_TRANSFER_PROBABILITY_PER_RANDOM_TICK,
                            ParticleTypes.DRIPPING_DRIPSTONE_WATER,
                            POTION_CAULDRON_BLOCK,
                            SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON
                    )
                    .descriptionId(POTION_FLUID_BLOCK.getId().toLanguageKey("fluid"))
    );

    DeferredBlockEntityType<PotionBlockEntity> POTION_BLOCK_ENTITY = BlockEntityRegistrations.register(
            REGISTREE,
            "potion",
            PotionBlockEntity::new,
            POTION_CAULDRON_BLOCK,
            POTION_FLUID_BLOCK
    );

    ResourceKey<CreativeModeTab> POTION_BUCKET_TAB = CreativeModeTabRegistrations.register(
            REGISTREE,
            "potion_buckets",
            () -> POTION_BUCKET.value().getDefaultInstance(),
            (parameters, output) -> parameters.holders()
                    .lookupOrThrow(Registries.POTION)
                    .filterFeatures(parameters.enabledFeatures())
                    .listElements()
                    .map(potion -> PotionContents.createItemStack(POTION_BUCKET.value(), potion))
                    .forEach(output::accept)
    );
}
