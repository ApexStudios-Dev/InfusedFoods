package dev.apexstudios.infusedfoods.data;

import dev.apexstudios.apexcore.api.data.DataGenUtil;
import dev.apexstudios.infusedfoods.api.InfusedFoods;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@Mod(value = InfusedFoods.ID, dist = Dist.CLIENT)
public final class InfusedFoodsDataEntryPoint {
    static final Component PACK_DESC = DataGenUtil.packDescription(InfusedFoods.ID);

    public InfusedFoodsDataEntryPoint(IEventBus modBus) {
        modBus.addListener(GatherDataEvent.Client.class, event -> {
            event.addProvider(output -> DataGenUtil.metadata(output, PACK_DESC, PackType.SERVER_DATA));
            event.addProvider(LangProvider::new);
            event.addProvider(BlockTagProvider::new);
            event.addProvider(ItemTagProvider::new);
            event.addProvider(PotionTagProvider::new);
            event.addProvider(FluidTagProvider::new);
            event.addProvider(ModelProvider::new);
            event.addProvider(DataMapProvider::new);
        });

        modBus.addListener(GatherDataRegistryEntriesEvent.class, event -> event
                .lootTable(BlockLootProvider.create(BlockLootProvider::new))
                .recipe(RecipeProvider::new)
        );
    }
}
