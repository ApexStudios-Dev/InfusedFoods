package dev.apexstudios.infusedfoods.data;

import dev.apexstudios.apexcore.api.data.LanguageProvider;
import dev.apexstudios.infusedfoods.api.InfusedFoods;
import dev.apexstudios.registree.api.util.CreativeModeTabRegistrations;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import org.apache.commons.lang3.text.WordUtils;

final class LangProvider extends LanguageProvider {
    LangProvider(PackOutput output) {
        super(output, InfusedFoods.ID);
    }

    @Override
    protected void addTranslations() {
        addTranslatableComponent(InfusedFoodsDataEntryPoint.PACK_DESC, "InfusedFoods resources");
        addBlock(InfusedFoods.POTION_CAULDRON_BLOCK, "Potion Cauldron");
        addBlock(InfusedFoods.POTION_FLUID_BLOCK, "Potion");
        addFluid(InfusedFoods.POTION_FLUID, "Potion");
        addItem(InfusedFoods.POTION_BUCKET, "Potion Bucket");
        add(InfusedFoods.CLEANSING_AGENTS, "Cleansing Agents");
        add(InfusedFoods.INFUSION_BLACKLIST, "Infusion Blacklist");
        add(CreativeModeTabRegistrations.defaultTranslationKey(InfusedFoods.POTION_BUCKET_TAB), "Potion Buckets");

        addEffects(
                InfusedFoods.POTION_BUCKET.value().getDescriptionId(),
                LangProvider::bucketOf,
                name -> name + " Potion Bucket",
                "Water Bucket"
        );

        addEffects(
                InfusedFoods.POTION_FLUID.value().getDescriptionId(),
                LangProvider::fluid,
                name -> name + " Potion",
                "Water"
        );
    }

    private void addEffects(String prefix, Function<String, String> nameModifier, Function<String, String> simpleModifier, String water) {
        addEffect(prefix, Potions.AWKWARD, simpleModifier.apply("Awkward"));
        addEffect(prefix, "empty", simpleModifier.apply("Uncraftable"));
        addEffect(prefix, Potions.FIRE_RESISTANCE, nameModifier);
        addEffect(prefix, Potions.HARMING, nameModifier);
        addEffect(prefix, Potions.HEALING, nameModifier);
        addEffect(prefix, Potions.INFESTED, nameModifier);
        addEffect(prefix, Potions.INVISIBILITY, nameModifier);
        addEffect(prefix, Potions.LEAPING, nameModifier);
        // addEffect(prefix, Potions.LEVITATION, nameModifier);
        addEffect(prefix, "levitation", nameModifier);
        addEffect(prefix, Potions.LUCK, nameModifier);
        addEffect(prefix, Potions.MUNDANE, simpleModifier.apply("Mundane"));
        addEffect(prefix, Potions.NIGHT_VISION, nameModifier);
        addEffect(prefix, Potions.OOZING, nameModifier);
        addEffect(prefix, Potions.POISON, nameModifier);
        addEffect(prefix, Potions.REGENERATION, nameModifier);
        addEffect(prefix, Potions.SLOW_FALLING, nameModifier);
        addEffect(prefix, Potions.SLOWNESS, nameModifier);
        addEffect(prefix, Potions.STRENGTH, nameModifier);
        addEffect(prefix, Potions.SWIFTNESS, nameModifier);
        addEffect(prefix, Potions.THICK, simpleModifier.apply("Thick"));
        addEffect(prefix, Potions.TURTLE_MASTER, nameModifier);
        addEffect(prefix, Potions.WATER, water);
        addEffect(prefix, Potions.WATER_BREATHING, nameModifier);
        addEffect(prefix, Potions.WEAKNESS, nameModifier);
        addEffect(prefix, Potions.WEAVING, nameModifier);
        addEffect(prefix, Potions.WIND_CHARGED, nameModifier);
        addEffect(prefix, Potions.FREEZING, nameModifier);
    }

    private void addEffect(String prefix, Holder<Potion> holder, Function<String, String> nameModifier) {
        addEffect(
                prefix,
                holder.value().name(),
                nameModifier
        );
    }

    private void addEffect(String prefix, Holder<Potion> holder, String value) {
        addEffect(prefix, holder, _ -> value);
    }

    private void addEffect(String prefix, String name, Function<String, String> nameModifier) {
        addEffect(
                prefix,
                name,
                nameModifier.apply(name.replace('_', ' '))
        );
    }

    private void addEffect(String prefix, String name, String value) {
        add(prefix + ".effect." + name, value);
    }

    private static String bucketOf(String name) {
        return "Bucket of " + WordUtils.capitalize(name);
    }

    private static String fluid(String name) {
        return WordUtils.capitalize(name) + " Potion";
    }
}
