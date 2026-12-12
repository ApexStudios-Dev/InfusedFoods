package dev.apexstudios.infusedfoods.client;

import dev.apexstudios.infusedfoods.api.InfusedFoods;
import dev.apexstudios.infusedfoods.api.PotionBlockEntity;
import dev.apexstudios.infusedfoods.api.PotionFluid;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;

@Mod(value = InfusedFoods.ID, dist = Dist.CLIENT)
public final class InfusedFoodsClientEntryPoint {
    public InfusedFoodsClientEntryPoint(IEventBus modBus) {
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> {
            event.register(
                    List.of(blockTint()),
                    InfusedFoods.POTION_CAULDRON_BLOCK.value()
            );

            event.register(
                    List.of(blockTint()),
                    InfusedFoods.POTION_FLUID_BLOCK.value()
            );
        });

        modBus.addListener(RegisterFluidModelsEvent.class, event -> event.register(
                InfusedFoods.POTION_FLUID,
                new FluidModel.Unbaked(
                        new Material(PotionFluid.SOURCE_TEXTURE),
                        new Material(PotionFluid.FLOWING_TEXTURE),
                        new Material(PotionFluid.OVERLAY_TEXTURE),
                        fluidTint()
                )
        ));

        modBus.addListener(RegisterClientExtensionsEvent.class, event -> event.registerFluid(new IClientFluidExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(Minecraft mc) {
                return PotionFluid.UNDERWATER_TEXTURE;
            }
        }, InfusedFoods.POTION_FLUID));
    }

    private static BlockTintSource blockTint() {
        return new BlockTintSource() {
            @Override
            public int color(BlockState blockState) {
                return PotionContents.BASE_POTION_COLOR;
            }

            @Override
            public int colorInWorld(BlockState blockState, BlockAndTintGetter level, BlockPos pos) {
                var potionContents = level.getModelData(pos).get(PotionBlockEntity.MODEL_PROPERTY);
                return potionContents == null ? color(blockState) : potionContents.getColor();
            }
        };
    }

    private static FluidTintSource fluidTint() {
        return new FluidTintSource() {
            @Override
            public int color(FluidState fluidState) {
                return PotionContents.BASE_POTION_COLOR;
            }

            @Override
            public int colorInWorld(FluidState fluidState, BlockState blockState, BlockAndTintGetter level, BlockPos pos) {
                var potionContents = level.getModelData(pos).get(PotionBlockEntity.MODEL_PROPERTY);
                return potionContents == null ? color(blockState) : potionContents.getColor();
            }

            @Override
            public <T extends TypedInstance<Fluid> & DataComponentGetter> int colorAsStack(T stack) {
                return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor();
            }
        };
    }
}
