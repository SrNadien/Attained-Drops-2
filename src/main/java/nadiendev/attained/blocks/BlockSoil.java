package nadiendev.attained.blocks;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import nadiendev.attained.api.IAttainedType;
import nadiendev.attained.api.ITypedBlock;
import nadiendev.attained.api.PlantingRegistry;

public class BlockSoil extends Block implements ITypedBlock {

	public static final BlockBehaviour.Properties PROPS = BlockBehaviour.Properties.of()
		.sound(SoundType.GRAVEL)
		.strength(0.7F, 4);

	public final IAttainedType type;

	public BlockSoil(IAttainedType type) {
		super(PROPS);
		this.type = type;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		IAttainedType type = PlantingRegistry.byStack(stack);

		if (type != null && this.type == DefaultTypes.NONE) {
			if (!level.isClientSide) {
				level.setBlockAndUpdate(pos, PlantingRegistry.SOILS.get(type).defaultBlockState());
				if (!player.isCreative()) {
					stack.shrink(1);
				}
			}
			level.playSound(player, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.5F, 1.0F);
			return ItemInteractionResult.SUCCESS;
		}

		if (hand == InteractionHand.MAIN_HAND && stack.isEmpty() && level.isClientSide) {
			if (this.type == DefaultTypes.NONE) {
				player.sendSystemMessage(Component.translatable("phrase.attained_drops.blank"));
				return ItemInteractionResult.SUCCESS;
			}
			player.sendSystemMessage(Component.translatable("phrase.attained_drops.vitalized", this.type.getDrop().getHoverName()));
			return ItemInteractionResult.SUCCESS;
		}

		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
		if (this.type == DefaultTypes.NONE) {
			tooltipComponents.add(Component.translatable("tooltip.attained_drops.unenriched"));
		} else {
			tooltipComponents.add(Component.translatable("tooltip.attained_drops.enrichedwith", type.getDrop().getHoverName()));
		}
	}

	@Override
	public String getDescriptionId() {
		if (type == DefaultTypes.NONE) {
			return "block.attained_drops.soil";
		} else {
			return "block.attained_drops.enriched.soil";
		}
	}

	@Override
	public int getColor() {
		return type.getColor();
	}

	public boolean isCustom() {
		return type instanceof CustomBulbType;
	}

}