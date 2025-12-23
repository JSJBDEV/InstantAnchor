package ace.actually.instantanchor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

public class InstantAnchorBlock extends Block {

    public static final BooleanProperty STATIC = BooleanProperty.create("static");
    public InstantAnchorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STATIC, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(STATIC));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return super.getStateForPlacement(blockPlaceContext).setValue(STATIC,false);
    }

    @Override
    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if(!level.isClientSide)
        {
            level.scheduleTick(blockPos, this, 4);
        }
    }

    @Override
    public void destroy(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState) {
        if(levelAccessor instanceof ServerLevel serverLevel)
        {
            if(VSGameUtilsKt.isBlockInShipyard(serverLevel,blockPos))
            {
                ServerShip serverShip = VSGameUtilsKt.getShipManagingPos(serverLevel,blockPos);
                if(blockState.getValue(STATIC) && serverShip.isStatic())
                {
                    serverShip.setStatic(false);
                    serverLevel.playSound(null,blockPos,SoundEvents.ANVIL_BREAK, SoundSource.BLOCKS,1,1);
                }
            }
        }
        super.destroy(levelAccessor, blockPos, blockState);
    }

    @Override
    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        if(serverLevel.hasNeighborSignal(blockPos))
        {
            if(VSGameUtilsKt.isBlockInShipyard(serverLevel,blockPos))
            {
                ServerShip serverShip = VSGameUtilsKt.getShipManagingPos(serverLevel,blockPos);
                if(!blockState.getValue(STATIC) && !serverShip.isStatic())
                {
                    serverLevel.setBlockAndUpdate(blockPos,blockState.setValue(STATIC,true));
                    serverShip.setStatic(true);
                    serverLevel.playSound(null,blockPos,SoundEvents.ANVIL_LAND, SoundSource.BLOCKS,1,1);
                }
                else if(blockState.getValue(STATIC) && serverShip.isStatic())
                {
                    serverLevel.setBlockAndUpdate(blockPos,blockState.setValue(STATIC,false));
                    serverShip.setStatic(false);
                    serverLevel.playSound(null,blockPos,SoundEvents.ANVIL_BREAK, SoundSource.BLOCKS,1,1);
                }
            }
        }

    }
}
