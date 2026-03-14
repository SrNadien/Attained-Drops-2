package nadiendev.attained.integration;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import nadiendev.attained.AttainedDrops;
import nadiendev.attained.api.IAttainedType;
import nadiendev.attained.api.PlantingRegistry;
import nadiendev.attained.blocks.DefaultTypes;

@JeiPlugin
public class JEIPlugin implements IModPlugin {

	static ResourceLocation plugin = ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "plugin");

	@Override
	public ResourceLocation getPluginUid() {
		return plugin;
	}

	@Override
	public void registerRecipes(IRecipeRegistration registry) {
		registry.addIngredientInfo(new ItemStack(AttainedDrops.LIFE_ESSENCE.get()), VanillaTypes.ITEM_STACK, 
			Component.translatable("jei.attained_drops.desc.essence"));
		registry.addIngredientInfo(new ItemStack(PlantingRegistry.SOILS.get(DefaultTypes.NONE)), VanillaTypes.ITEM_STACK, 
			Component.translatable("jei.attained_drops.desc.vitalized"));
		registry.addIngredientInfo(new ItemStack(AttainedDrops.VITALITY_SPREADER.get()), VanillaTypes.ITEM_STACK, 
			Component.translatable("jei.attained_drops.desc.planter"));
		registry.addRecipes(AttainedCategory.RECIPE_TYPE, new ArrayList<>(PlantingRegistry.BULBS.keySet()));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration reg) {
		reg.addRecipeCatalyst(new ItemStack(AttainedDrops.SEED.get()), AttainedCategory.RECIPE_TYPE);
		reg.addRecipeCatalyst(new ItemStack(PlantingRegistry.SOILS.get(DefaultTypes.NONE)), AttainedCategory.RECIPE_TYPE);
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration reg) {
		reg.addRecipeCategories(new AttainedCategory(reg.getJeiHelpers().getGuiHelper()));
	}

	public static class AttainedCategory implements IRecipeCategory<IAttainedType> {

		public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "fletching");
		public static final ResourceLocation TEXTURES = ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "textures/gui/jei_screen.png");
		public static final RecipeType<IAttainedType> RECIPE_TYPE = RecipeType.create(AttainedDrops.MODID, "fletching", IAttainedType.class);

		private final IDrawable background;
		private final IDrawable icon;
		private final Component localizedName;

		public AttainedCategory(IGuiHelper guiHelper) {
			ResourceLocation location = TEXTURES;
			background = guiHelper.createDrawable(location, 0, 0, 98, 54);
			icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(AttainedDrops.SEED.get()));
			localizedName = Component.translatable("attained_drops.growing");
		}

		// Reemplazar getBackground() con width() y height()
		@Override
		public int getWidth() {
			return 98;
		}

		@Override
		public int getHeight() {
			return 54;
		}

		@Override
		public IDrawable getIcon() {
			return icon;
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
		public void setRecipe(IRecipeLayoutBuilder builder, IAttainedType recipe, IFocusGroup focuses) {
			builder.addSlot(RecipeIngredientRole.INPUT, 1, 19)
				.addItemStack(recipe.getDrop());
			
			builder.addSlot(RecipeIngredientRole.OUTPUT, 77, 19)
				.addItemStacks(Arrays.asList(new ItemStack(PlantingRegistry.BULBS.get(recipe)), recipe.getDrop()));
		}

		
		@Override
		public void draw(IAttainedType recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
			background.draw(guiGraphics, 0, 0);
		}

	}

}