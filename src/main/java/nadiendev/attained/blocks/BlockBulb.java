package nadiendev.attained.blocks;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import nadiendev.attained.api.IAttainedType;
import nadiendev.attained.api.ITypedBlock;
import nadiendev.attained.registry.AttainedConfig;

public class BlockBulb extends BushBlock implements ITypedBlock {

	public static final MapCodec<BlockBulb> CODEC = simpleCodec(p -> new BlockBulb(null));
	public static final VoxelShape SHAPE = box(5, 0, 5, 11, 8, 11);
	public static final Properties PROPS = Properties.of().sound(SoundType.GRASS).strength(0.4F, 0).noOcclusion();

	protected final IAttainedType type;

	public BlockBulb(IAttainedType type) {
		super(PROPS);
		this.type = type;
	}

	@Override
	protected MapCodec<? extends BushBlock> codec() {
		return CODEC;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource rand) {
		if (rand.nextFloat() >= 0.6937F) {
			int color = type.getColor();
			EndRodParticle p = (EndRodParticle) Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.END_ROD, pos.getX() + 1.0D - rand.nextDouble(), pos.getY() + 0.4D, pos.getZ() + 1.0D - rand.nextDouble(), 0, 0.03D, 0);
			if (p != null) {
				p.setColor(color);
				p.setFadeColor(color);
			}
		}
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder ctx) {
		List<ItemStack> drops = new ArrayList<>();
		ItemStack harvester = ctx.getOptionalParameter(LootContextParams.TOOL);
		if (harvester != null && (harvester.getItem() == Items.SHEARS || EnchantmentHelper.getItemEnchantmentLevel(ctx.getLevel().holderOrThrow(Enchantments.SILK_TOUCH), harvester) > 0)) {
			drops.add(new ItemStack(this));
			return drops;
		}
		ItemStack drop = type.getDrop().copy();
		drops.add(drop);
		int fortune = harvester != null ? EnchantmentHelper.getItemEnchantmentLevel(ctx.getLevel().holderOrThrow(Enchantments.FORTUNE), harvester) : 0;
		if (fortune > 0 && ctx.getLevel().getRandom().nextInt(Math.max(1, 4 - fortune)) == 0) drops.add(drop.copy());
		return drops;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult trace) {
		if (!AttainedConfig.RIGHT_CLICK_FARM.get()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (!world.isClientSide) {
			ItemStack drop = type.getDrop().copy();
			if (!player.addItem(drop)) popResource(world, pos, drop);
			world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
		}
		return ItemInteractionResult.SUCCESS;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
		return Shapes.empty();
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return !world.isEmptyBlock(pos.below());
	}

	@Override
	public int getColor() {
		return type.getColor();
	}

	@Override
	public MutableComponent getName() {
		if (isCustom()) return Component.translatable("block.attained_drops.custom_bulb", type.getDrop().getHoverName());
		return Component.translatable(this.getDescriptionId());
	}

	public boolean isCustom() {
		return type instanceof CustomBulbType;
	}

}