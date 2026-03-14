package nadiendev.attained.blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.registry.AttainedConfig;
import nadiendev.attained.util.ParticleMessage;

public class BlockPlant extends BushBlock implements BonemealableBlock {

	public static final MapCodec<BlockPlant> CODEC = simpleCodec(BlockPlant::new);
	public static final IntegerProperty AGE   = CropBlock.AGE;
	public static final IntegerProperty BULBS = IntegerProperty.create("bulbs", 0, 4);

	public static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[] {
		Block.box(3.0D, 0.0D, 3.0D, 13.0D,  2.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D,  4.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D,  6.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D,  8.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 14.0D, 13.0D),
		Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D)
	};

	public static final Properties PROPS = Properties.of()
		.strength(0.2F, 0).sound(SoundType.GRASS).randomTicks().noOcclusion();

	public BlockPlant(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(BULBS, 0));
	}

	public BlockPlant() {
		this(PROPS);
	}

	@Override
	protected MapCodec<? extends BushBlock> codec() {
		return CODEC;
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
		return state.getBlock() instanceof BlockSoil;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return SHAPE_BY_AGE[state.getValue(AGE)];
	}

	// ── Bonemeal ────────────────────────────────────────────────────────────

	@Override
	public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state) {
		int age = getAge(state);
		return age < getMaxAge() || (age == getMaxAge() && world.getBlockState(pos.above()).isAir());
	}

	@Override
	public boolean isBonemealSuccess(Level world, RandomSource rand, BlockPos pos, BlockState state) {
		// Usar el campo estático cacheado, no .get() directo
		return AttainedConfig.allowBonemeal;
	}

	@Override
	public void performBonemeal(ServerLevel world, RandomSource rand, BlockPos pos, BlockState state) {
		int age = getAge(state);

		if (age < getMaxAge()) {
			world.setBlock(pos, state.setValue(AGE, age + 1), 2);
			return;
		}

		spawnBulb(world, pos, state);
	}

	// ── Random tick ─────────────────────────────────────────────────────────

	@Override
	protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		BlockState above = world.getBlockState(pos.above());

		// Hay un bulb encima → lógica de revert
		if (above.getBlock() instanceof BlockBulb) {
			if (random.nextInt(10) == 0) {
				int bulbsGrown = state.getValue(BULBS);
				if (bulbsGrown >= 4 || (bulbsGrown > 0 && random.nextInt(5 - bulbsGrown) == 0)) {
					world.setBlockAndUpdate(pos.below(),
						(AttainedConfig.revertToDirt
							? Blocks.DIRT
							: PlantingRegistry.SOILS.get(DefaultTypes.NONE)).defaultBlockState());
					world.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
					world.setBlockAndUpdate(pos, state.setValue(AGE, 0).setValue(BULBS, 0));
					PacketDistributor.sendToPlayersTrackingChunk(world, world.getChunkAt(pos).getPos(),
						new ParticleMessage(pos, DyeColor.RED.getFireworkColor(), 2));
				}
			}
			return;
		}

		// Crecimiento normal: 1/5 de chance por random tick
		if (random.nextInt(5) == 0 && isValidBonemealTarget(world, pos, state)) {
			performBonemeal(world, random, pos, state);
		} else if (world.getBlockState(pos.below()).getBlock() instanceof SnowyDirtBlock
				&& state.getValue(AGE) > 0) {
			world.setBlockAndUpdate(pos, state.setValue(AGE, state.getValue(AGE) - 1));
		}
	}

	// ── Helpers ─────────────────────────────────────────────────────────────

	private void spawnBulb(ServerLevel world, BlockPos pos, BlockState state) {
		Block down = world.getBlockState(pos.below()).getBlock();
		if (!(down instanceof BlockSoil soil)) return;
		if (!world.isEmptyBlock(pos.above())) return;

		BlockBulb place = PlantingRegistry.BULBS.get(soil.type);
		if (place == null) return;

		PacketDistributor.sendToPlayersTrackingChunk(world, world.getChunkAt(pos).getPos(),
			new ParticleMessage(pos.above(), place.type.getColor(), 1));
		world.setBlockAndUpdate(pos.above(), place.defaultBlockState());

		int bulbsGrown = state.getValue(BULBS);
		world.setBlockAndUpdate(pos, state.setValue(BULBS, Math.min(bulbsGrown + 1, 4)));
	}

	// ── Drops & misc ────────────────────────────────────────────────────────

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder ctx) {
		List<ItemStack> drops = new ArrayList<>();
		if (ThreadLocalRandom.current().nextFloat() >= 0.3) {
			drops.add(new ItemStack(AttainedDrops.SEED.get()));
		}
		return drops;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return Shapes.empty();
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player,
			net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader world, BlockPos pos, Player player) {
		return new ItemStack(AttainedDrops.SEED.get());
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
		builder.add(AGE).add(BULBS);
	}

	public int getMaxAge() { return 7; }

	public int getAge(BlockState state) { return state.getValue(AGE); }

	public BlockState withAge(int age) {
		return defaultBlockState().setValue(AGE, age);
	}

	public boolean isMaxAge(BlockState state) {
		return state.getValue(AGE) == getMaxAge();
	}
}