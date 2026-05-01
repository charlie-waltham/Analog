package org.uplevel.analog.content.redstone;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.redstone.diodes.AbstractDiodeBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ticks.TickPriority;
import org.jetbrains.annotations.NotNull;
import org.uplevel.analog.register.AnaBlockEntities;

public class CalculatorBlock extends AbstractDiodeBlock implements IBE<CalculatorBlockEntity> {
    public static EnumProperty<CalculatorMode> MODE = EnumProperty.create("mode", CalculatorMode.class);

    public static final MapCodec<CalculatorBlock> CODEC = simpleCodec(CalculatorBlock::new);

    public CalculatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(POWERED, false)
                .setValue(MODE, CalculatorMode.ADD)
        );
    }

    @Override
    public Class<CalculatorBlockEntity> getBlockEntityClass() {
        return CalculatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<CalculatorBlockEntity> getBlockEntityType() {
        return AnaBlockEntities.calculator.get();
    }

    @Override
    protected @NotNull MapCodec<? extends DiodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, MODE, FACING);
    }

    @Override
    protected int getDelay(@NotNull BlockState state) {
        return 1;
    }

    @Override
    public int getSignal(BlockState blockState, @NotNull BlockGetter blockAccess, @NotNull BlockPos pos, @NotNull Direction side) {
        return blockState.getValue(FACING) == side ? this.getOutputSignal(blockAccess, pos, blockState) : 0;
    }

    @Override
    protected int getOutputSignal(@NotNull BlockGetter worldIn, @NotNull BlockPos pos, @NotNull BlockState state) {
        var blockEntity = worldIn.getBlockEntity(pos, AnaBlockEntities.calculator.get());
        return blockEntity.map(CalculatorBlockEntity::getState).orElse(0);
    }

    private int calculateOutputSignal(@NotNull BlockGetter worldIn, @NotNull BlockPos pos, @NotNull BlockState state) {
        Level level = (Level) worldIn;
        int sidePower = this.getAlternateSignal(level, pos, state);
        int backPower = this.getInputSignal(level, pos, state);

        CalculatorMode mode = state.getValue(MODE);
        int output = switch(mode) {
            case ADD -> backPower + sidePower;
            case SUBTRACT -> backPower - sidePower;
            case MULTIPLY -> backPower * (sidePower > 0 ? sidePower : 1);
            case DIVIDE -> backPower / (sidePower > 0 ? sidePower : 1);
        };

        return Mth.clamp(output, 0, 15);
    }
    
    @Override
    protected void checkTickOnNeighbor(@NotNull Level worldIn, @NotNull BlockPos pos, @NotNull BlockState state) {
        if (worldIn.getBlockTicks().willTickThisTick(pos, this))
            return;

        int output = calculateOutputSignal(worldIn, pos, state);
        int currentOutput = getOutputSignal(worldIn, pos, state);

        if (output != currentOutput) {
            TickPriority tickpriority = TickPriority.HIGH;
            if (this.shouldPrioritize(worldIn, pos, state))
                tickpriority = TickPriority.EXTREMELY_HIGH;
            else if (output > 0)
                tickpriority = TickPriority.VERY_HIGH;

            worldIn.scheduleTick(pos, this, this.getDelay(state), tickpriority);
        }
    }

    public void refreshOutputState(Level level, BlockPos pos, BlockState state) {
        int output = calculateOutputSignal(level, pos, state);
        int currentOutput = getOutputSignal(level, pos, state);

        if (output != currentOutput) {
            var optionalBlockEntity = level.getBlockEntity(pos, AnaBlockEntities.calculator.get());
            if (optionalBlockEntity.isEmpty()) return;

            optionalBlockEntity.get().setState(output);
            state = output > 0 ? state.setValue(POWERED, true) : state;
        }

        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        this.updateNeighborsInFront(level, pos, state);
    }

    @Override
    public void tick(@NotNull BlockState state, @NotNull ServerLevel worldIn, @NotNull BlockPos pos, @NotNull RandomSource random) {
        refreshOutputState(worldIn, pos, state);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(
            @NotNull ItemStack stack,
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull Player player,
            @NotNull InteractionHand hand,
            @NotNull BlockHitResult hitResult) {

        if (!player.mayBuild())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (player.isShiftKeyDown())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (AllItems.WRENCH.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.3F, 0.5f);
            state = state.cycle(MODE);
            refreshOutputState(level, pos, state);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public boolean canConnectRedstone(@NotNull BlockState state, @NotNull BlockGetter world, @NotNull BlockPos pos, Direction side) {
        if (side == null)
            return false;
        return side.getAxis() == state.getValue(FACING)
            .getAxis();
    }
}
