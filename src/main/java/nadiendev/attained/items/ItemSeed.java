package nadiendev.attained.items;

import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.blocks.BlockSoil;

public class ItemSeed extends Item {

	public ItemSeed(Item.Properties props) {
		super(props);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Level world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		Player player = ctx.getPlayer();
		BlockState state = world.getBlockState(pos);
		if (state.getBlock() instanceof BlockSoil && world.isEmptyBlock(pos.above())) {
			ItemStack stack = ctx.getItemInHand();
			if (player != null && player.mayUseItemAt(pos, ctx.getClickedFace(), stack) && ctx.getClickedFace() == Direction.UP) {
				world.setBlockAndUpdate(pos.above(), AttainedDrops.PLANT.get().defaultBlockState());
				stack.shrink(1);
				world.playSound(player, pos, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, (float) 0.6, (float) 1.0);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.FAIL;
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> list, TooltipFlag advanced) {
		list.add(Component.translatable("tooltip.attained_drops.plantvitalized"));
	}

}