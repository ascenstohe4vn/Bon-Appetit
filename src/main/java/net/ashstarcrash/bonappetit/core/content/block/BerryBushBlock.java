package net.ashstarcrash.bonappetit.core.content.block;

import net.ashstarcrash.bonappetit.core.common.util.MinMaxRange;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class BerryBushBlock extends SweetBerryBushBlock {
    private final Supplier<? extends ItemLike> berry;
    private final MinMaxRange baseDrops;

    public BerryBushBlock(Supplier<? extends ItemLike> berry, Properties properties) {
        this(berry, new MinMaxRange(1F, 2F), properties);
    }

    public BerryBushBlock(Supplier<? extends ItemLike> berry, MinMaxRange baseDrops, Properties properties) {
        super(properties);
        this.berry = berry;
        this.baseDrops = baseDrops;
    }

    @Override
    public @NotNull ItemStack getCloneItemStack(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState state) {
        return new ItemStack(this.berry.get());
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hitResult) {
        int age = state.getValue(AGE);
        boolean isMaxAge = age == 3;
        if (age > 1) {
            MinMaxRange drops = isMaxAge ? this.baseDrops.offset(1.0F) : this.baseDrops;
            int count = drops.sampleInt(level.random);
            popResource(level, pos, new ItemStack(this.berry.get(), count));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.7F + level.random.nextFloat() * 0.4F);
            BlockState resetState = state.setValue(AGE, 1);
            level.setBlock(pos, resetState, 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, resetState));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}