package nadiendev.attained.api;

import net.minecraft.world.item.ItemStack;

public interface IAttainedType {

	int getColor();

	ItemStack getDrop();

	String name();

}