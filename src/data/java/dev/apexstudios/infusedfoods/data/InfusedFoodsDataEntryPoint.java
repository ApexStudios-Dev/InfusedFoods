package dev.apexstudios.infusedfoods.data;

import dev.apexstudios.apexcore.api.util.ApexUtil;
import dev.apexstudios.infusedfoods.common.InfusedFoods;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@Mod(value = InfusedFoods.ID, dist = Dist.CLIENT)
public final class InfusedFoodsDataEntryPoint {
    public InfusedFoodsDataEntryPoint(IEventBus modBus) {
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            event.addProvider(IFPotionTagsProvider::new);
            event.addProvider(IFBlockTagsProvider::new);
            event.addProvider(IFItemTagsProvider::new);
            event.addProvider(IFFluidTagsProvider::new);
            event.addProvider(IFLanguageProvider::new);
            event.addProvider(IFModelsProvider::new);
            event.addProvider(IFDataMapProvider::new);
            event.addProvider(output -> ApexUtil.createMetadataProvider(output, Component.literal("InfusedFoods resources"), PackType.SERVER_DATA));
        });

        modBus.addListener(GatherDataRegistryEntriesEvent.class, event -> event.recipe(IFRecipesProvider::new));
    }
}
