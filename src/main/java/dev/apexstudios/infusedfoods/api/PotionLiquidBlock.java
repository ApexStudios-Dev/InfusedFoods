package dev.apexstudios.infusedfoods.api;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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
}
