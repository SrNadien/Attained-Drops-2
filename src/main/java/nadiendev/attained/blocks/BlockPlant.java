package nadiendev.attained.blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import nadiendev.attained.AttainedConfig;
import nadiendev.attained.AttainedRegistry;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.util.ParticleMessage;

public class BlockPlant extends BushBlock implements BonemealableBlock {

	public static final IntegerProperty AGE = CropBlock.AGE;
	public static final IntegerProperty BULBS = IntegerProperty.create("bulbs", 0, 4);
	public static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[] { 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 2.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 4.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 6.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 8.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D), 
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D) 
	};
	
	public static final BlockBehaviour.Properties PROPS = BlockBehaviour.Properties.of()
		.strength(0.2F, 0)
		.sound(SoundType.GRASS)
		.randomTicks()
		.noCollission();

	public BlockPlant() {
		super(PROPS);
		registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(BULBS, 0));
	}

	@Override
	protected MapCodec<? extends BushBlock> codec() {
		throw new UnsupportedOperationException("BlockPlant does not support codec");
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
		return state.getBlock() instanceof BlockSoil;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE_BY_AGE[state.getValue(AGE)];
	}

	@Override
	public boolean isBonemealSuccess(Level world, RandomSource rand, BlockPos pos, BlockState state) {
		return AttainedConfig.ALLOW_BONEMEAL.get();
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		List<ItemStack> drops = new ArrayList<>();
		if (ThreadLocalRandom.current().nextFloat() >= 0.3) {
			drops.add(new ItemStack(AttainedRegistry.SEED.get()));
		}
		return drops;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state) {
		int age = getAge(world.getBlockState(pos));
		return age < this.getMaxAge() || (age == getMaxAge() && world.getBlockState(pos.above()).isAir());
	}

	@Override
	public void performBonemeal(ServerLevel world, RandomSource rand, BlockPos pos, BlockState state) {
		if (world.isClientSide) return;
		
		int age = getAge(state);
		if (age < getMaxAge()) {
			setAge(world, pos, getAge(state) + 1);
			return;
		}

		Block down = world.getBlockState(pos.below()).getBlock();
		if (down instanceof BlockSoil soil && isMaxAge(state) && world.isEmptyBlock(pos.above())) {
			BlockBulb place = PlantingRegistry.BULBS.get(soil.type);
			if (place == null) return;
			
			PacketDistributor.sendToPlayersTrackingChunk(
				world, 
				world.getChunkAt(pos).getPos(), 
				new ParticleMessage(pos.above(), place.type.getColor(), 1)
			);
			
			world.setBlockAndUpdate(pos.above(), place.defaultBlockState());
			int bulbsGrown = state.getValue(BULBS);
			
			if (bulbsGrown > 0 && rand.nextInt(5 - bulbsGrown) == 0) {
				world.setBlockAndUpdate(pos.below(), (AttainedConfig.REVERT_TO_DIRT.get() ? Blocks.DIRT : PlantingRegistry.SOILS.get(DefaultTypes.NONE)).defaultBlockState());
				world.setBlockAndUpdate(pos, state.setValue(BULBS, 0));
				PacketDistributor.sendToPlayersTrackingChunk(
					world, 
					world.getChunkAt(pos).getPos(), 
					new ParticleMessage(pos.above(), DyeColor.RED.getFireworkColor(), 2)
				);
			} else {
				world.setBlockAndUpdate(pos, state.setValue(BULBS, bulbsGrown + 1));
			}
		}
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		Block down = level.getBlockState(pos.below()).getBlock();
		if (down instanceof BlockSoil soil && PlantingRegistry.BULBS.get(soil.type) == null) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		if (world.random.nextInt(10) == 0 && isValidBonemealTarget(world, pos, state)) {
			performBonemeal(world, world.random, pos, state);
		} else if (world.getBlockState(pos.below()).getBlock() instanceof SnowyDirtBlock && 
				   !(world.getBlockState(pos.above()).getBlock() instanceof BlockBulb) && 
				   state.getValue(AGE) > 0) {
			world.setBlockAndUpdate(pos, state.setValue(AGE, state.getValue(AGE) - 1));
		}
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
		builder.add(AGE).add(BULBS);
	}

	public int getMaxAge() {
		return 7;
	}

	public int getAge(BlockState state) {
		return state.getValue(AGE);
	}

	private void setAge(Level world, BlockPos pos, int age) {
		world.setBlock(pos, withAge(age), 2);
	}

	public BlockState withAge(int age) {
		return defaultBlockState().setValue(AGE, age);
	}

	public boolean isMaxAge(BlockState state) {
		return state.getValue(AGE) == getMaxAge();
	}

}