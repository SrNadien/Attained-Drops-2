package nadiendev.attained.datagen;

import nadiendev.attained.datagen.providers.AttainedBlockModelProvider;
import nadiendev.attained.datagen.providers.AttainedItemModelProvider;
import nadiendev.attained.datagen.providers.ModRecipeProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class AttainedDataGenerator {

    public static void gather(GatherDataEvent event) {
        var generator  = event.getGenerator();
        var output     = generator.getPackOutput();
        var lookup     = event.getLookupProvider();
        var fileHelper = event.getExistingFileHelper();

        // Server-side providers
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookup));

        // Client-side providers
        generator.addProvider(event.includeClient(), new AttainedBlockModelProvider(output, fileHelper));
        generator.addProvider(event.includeClient(), new AttainedItemModelProvider(output, fileHelper));
    }
}