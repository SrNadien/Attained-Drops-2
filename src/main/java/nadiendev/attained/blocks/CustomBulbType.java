package nadiendev.attained.blocks;

import java.util.function.Supplier;

import net.minecraft.world.item.ItemStack;
import nadiendev.attained.api.IAttainedType;

public class CustomBulbType implements IAttainedType {

	private final String name;
	private final int color;
	private ItemStack stack;
	private final Supplier<ItemStack> resolver;

	public CustomBulbType(String name, int color, Supplier<ItemStack> stackSupplier) {
		this.name = name;
		this.color = color;
		this.resolver = stackSupplier;
	}

	@Override
	public int getColor() {
		return color;
	}

	@Override
	public ItemStack getDrop() {
		if (stack == null) {
			stack = resolver.get();
		}
		return stack;
	}

	@Override
	public String name() {
		return name;
	}

}