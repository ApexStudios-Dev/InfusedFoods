package dev.apexstudios.infusedfoods.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

public final class PotionLiquidBlock extends LiquidBlock implements EntityBlock {
    PotionLiquidBlock(Properties properties) {
        super(InfusedFoods.POTION_FLUID.value(), properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState blockState) {
        return new PotionBlockEntity(pos, blockState);
    }

    @Override
    public void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
        if(level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity) {
            blockEntity.addParticles(level, random, blockState.getValue(LEVEL), true);
        }
    }

    @Override
    public FluidStack pickupFluid(@Nullable LivingEntity user, Level level, BlockPos pos, BlockState blockState) {
        if(blockState.getValue(LEVEL) != 0 || !(level.getBlockEntity(pos) instanceof PotionBlockEntity blockEntity)) {
            return FluidStack.EMPTY;
        }

        var stack = new FluidStack(InfusedFoods.POTION_FLUID, FluidInstance.BUCKET_VOLUME);
        stack.set(DataComponents.POTION_CONTENTS, blockEntity.getPotionContents());
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_ALL_IMMEDIATE);
        return stack;
    }
}
