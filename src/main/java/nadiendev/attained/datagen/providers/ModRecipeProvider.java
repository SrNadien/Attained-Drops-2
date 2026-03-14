package nadiendev.attained.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import nadiendev.attained.AttainedDrops;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // Shapeless recipe: 2 seeds from life essence + apple + wheat seeds
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AttainedDrops.SEED.get(), 2)
            .requires(AttainedDrops.LIFE_ESSENCE.get())
            .requires(Items.APPLE)
            .requires(Items.WHEAT_SEEDS)
            .unlockedBy("has_life_essence", has(AttainedDrops.LIFE_ESSENCE.get()))
            .save(output);

        // Shaped recipe: vitality spreader
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AttainedDrops.VITALITY_SPREADER.get())
            .pattern(" S ")
            .pattern("DED")
            .pattern(" W ")
            .define('S', AttainedDrops.SEED.get())
            .define('D', Items.DIAMOND)
            .define('E', Blocks.DIRT)
            .define('W', Items.WATER_BUCKET)
            .unlockedBy("has_seed", has(AttainedDrops.SEED.get()))
            .save(output);
    }
}