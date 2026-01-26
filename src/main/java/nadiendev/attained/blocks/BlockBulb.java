package nadiendev.attained.blocks;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import nadiendev.attained.AttainedConfig;
import nadiendev.attained.api.IAttainedType;
import nadiendev.attained.api.ITypedBlock;

public class BlockBulb extends BushBlock implements ITypedBlock {

	public static final VoxelShape SHAPE = box(5, 0, 5, 11, 8, 11);
	public static final BlockBehaviour.Properties PROPS = BlockBehaviour.Properties.of()
		.sound(SoundType.GRASS)
		.strength(0.4F, 0)
		.noCollission();

	protected final IAttainedType type;

	public BlockBulb(IAttainedType type) {
		super(PROPS);
		this.type = type;
	}

	@Override
	protected MapCodec<? extends BushBlock> codec() {
		throw new UnsupportedOperationException("BlockBulb does not support codec");
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource rand) {
		if (rand.nextFloat() >= 0.6937F) {
			int color = type.getColor();
			EndRodParticle p = (EndRodParticle) Minecraft.getInstance().particleEngine.createParticle(
				ParticleTypes.END_ROD, 
				pos.getX() + 1.0D - rand.nextDouble(), 
				pos.getY() + 0.4D, 
				pos.getZ() + 1.0D - rand.nextDouble(), 
				0, 0.03D, 0
			);
			if (p != null) {
				p.setColor(color);
				p.setFadeColor(color);
			}
		}
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		List<ItemStack> drops = new ArrayList<>();
		ItemStack harvester = params.getOptionalParameter(LootContextParams.TOOL);
		Level level = params.getLevel();
		
		if (harvester != null && level != null && (harvester.getItem() == Items.SHEARS || 
			harvester.getEnchantmentLevel(level.holderOrThrow(Enchantments.SILK_TOUCH)) > 0)) {
			drops.add(new ItemStack(this));
			return drops;
		}
		
		ItemStack drop = type.getDrop().copy();
		drops.add(drop);
		
		if (harvester != null && level != null) {
			int fortune = harvester.getEnchantmentLevel(level.holderOrThrow(Enchantments.FORTUNE));
			if (fortune > 0 && level.getRandom().nextInt(Math.max(1, 4 - fortune)) == 0) {
				drops.add(drop.copy());
			}
		}
		
		return drops;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (!AttainedConfig.RIGHT_CLICK_FARM.get()) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		
		if (!level.isClientSide) {
			ItemStack drop = type.getDrop().copy();
			if (!player.addItem(drop)) {
				popResource(level, pos, drop);
			}
			level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
		}
		
		return ItemInteractionResult.SUCCESS;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return !level.getBlockState(pos).isAir();
	}

	@Override
	public int getColor() {
		return type.getColor();
	}

	@Override
	public MutableComponent getName() {
		if (isCustom()) {
			return Component.translatable("block.attained_drops.custom_bulb", type.getDrop().getHoverName());
		}
		return Component.translatable(this.getDescriptionId());
	}

	public boolean isCustom() {
		return type instanceof CustomBulbType;
	}

}