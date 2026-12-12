package dev.apexstudios.infusedfoods.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public final class PotionFluid extends BaseFlowingFluid {
    public static final Identifier SOURCE_TEXTURE = InfusedFoods.POTION_FLUID.getId().withPrefix("block/");
    public static final Identifier FLOWING_TEXTURE = InfusedFoods.POTION_FLUID.getId().withPrefix("block/flowing_");
    public static final Identifier OVERLAY_TEXTURE = SOURCE_TEXTURE.withSuffix("_overlay");
    public static final Identifier UNDERWATER_TEXTURE = InfusedFoods.POTION_FLUID.getId().withPath(name -> "textures/misc/" + name + "_underwater.png");

    PotionFluid(Properties properties) {
        super(properties, InfusedFoods.POTION_FLUID_BLOCK);
    }

    @Override
    public FluidStack getFluidStackFromItemStack(ItemStack stack) {
        var fluidStack = super.getFluidStackFromItemStack(stack);
        fluidStack.copyFrom(DataComponents.POTION_CONTENTS, stack);
        return fluidStack;
    }

    @Override
    public FluidResource getFluidTypeFromLevel(BlockGetter level, BlockPos pos, FluidState fluidState) {
        if(!(level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity)) {
            return FluidResource.EMPTY;
        }

        return FluidResource.of(InfusedFoods.POTION_FLUID, DataComponentPatch.builder()
                .set(DataComponents.POTION_CONTENTS, blockEntity.getPotionContents())
                .build());
    }

    @Override
    public void onPlace(LevelAccessor level, BlockPos pos, FluidState fluidState, FluidStack stack) {
        if(level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity) {
            blockEntity.setPotionContents(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
        }
    }

    @Override
    protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
        if (level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity) {
            blockEntity.applyTo(entity);
        }
    }

    @Override
    protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState blockState, Direction direction, FluidState fluidState) {
        super.spreadTo(level, pos, blockState, direction, fluidState);

        if(level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity) {
            var sourcePos = pos.relative(direction.getOpposite());

            if(level.getBlockEntity(sourcePos) instanceof PotionBlockEntity sourceBlockEntity) {
                blockEntity.setPotionContents(sourceBlockEntity.getPotionContents());
            }
        }
    }

    @Override
    public ItemStack getBucket(FluidStack stack) {
        var bucket = super.getBucket(stack);
        bucket.copyFrom(DataComponents.POTION_CONTENTS, stack);
        return bucket;
    }

    @Override
    public ItemStack getBucket(BlockGetter level, BlockPos pos, FluidState fluidState) {
        if(!(level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity)) {
            return ItemStack.EMPTY;
        }

        var stack = new ItemStack(InfusedFoods.POTION_BUCKET.value());
        stack.set(DataComponents.POTION_CONTENTS, blockEntity.getPotionContents());
        return stack;
    }

    @Override
    public Component getDescription(FluidStack stack) {
        var potion = stack.get(DataComponents.POTION_CONTENTS);

        if(potion == null) {
            return super.getDescription(stack);
        }

        return potion.getName(stack.getDescriptionId() + ".effect.");
    }
}
