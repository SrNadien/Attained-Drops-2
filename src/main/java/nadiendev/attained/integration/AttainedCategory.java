package nadiendev.attained.integration;

import java.util.Arrays;
import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.AttainedRegistry;
import nadiendev.attained.api.IAttainedType;
import nadiendev.attained.api.PlantingRegistry;

public class AttainedCategory implements IRecipeCategory<IAttainedType> {

	public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "growing");
	public static final RecipeType<IAttainedType> RECIPE_TYPE = RecipeType.create(AttainedDrops.MODID, "growing", IAttainedType.class);
	public static final ResourceLocation TEXTURES = ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "textures/gui/jei_screen.png");

	private final IDrawable background;
	private final IDrawable icon;
	private final Component localizedName;

	public AttainedCategory(IGuiHelper guiHelper) {
		background = guiHelper.createDrawable(TEXTURES, 0, 0, 98, 54);
		icon = guiHelper.createDrawableItemStack(new ItemStack(AttainedRegistry.SEED.get()));
		localizedName = Component.translatable("attained_drops.growing");
	}

	@Override
	public RecipeType<IAttainedType> getRecipeType() {
		return RECIPE_TYPE;
	}

	@Override
	public Component getTitle() {
		return localizedName;
	}

	@Override
	public IDrawable getBackground() {
		return background;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, IAttainedType recipe, IFocusGroup focuses) {
		builder.addSlot(RecipeIngredientRole.INPUT, 1, 19)
			.addItemStack(recipe.getDrop());
		
		builder.addSlot(RecipeIngredientRole.OUTPUT, 77, 19)
			.addItemStacks(List.of(
				new ItemStack(PlantingRegistry.BULBS.get(recipe)),
				recipe.getDrop()
			));
	}

}