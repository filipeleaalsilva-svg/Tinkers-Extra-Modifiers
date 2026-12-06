package br.filipe.embosslimit.tconstruct;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.mantle.util.RecipeMatchRegistry;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.library.traits.ITrait;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.TinkerTraits;
import slimeknights.tconstruct.tools.modifiers.ModLuck;
import slimeknights.tconstruct.tools.modifiers.ModSilktouch;
import slimeknights.tconstruct.tools.traits.TraitSqueaky;

public final class SilkFortuneInstaller {
    private static final Logger LOG = LogManager.getLogger("embosslimit");

    private SilkFortuneInstaller() { }

    @SuppressWarnings("unchecked")
    public static void install() {
        try {
            Field modMapField = TinkerRegistry.class.getDeclaredField("modifiers");
            modMapField.setAccessible(true);
            Map<String, IModifier> modifiers = (Map<String, IModifier>) modMapField.get(null);

            Field itemsField = RecipeMatchRegistry.class.getDeclaredField("items");
            itemsField.setAccessible(true);

            IModifier rawSilk = modifiers.get(SilkFortuneHarmony.SILKTOUCH_ID);
            if (rawSilk instanceof ModSilktouch && !(rawSilk instanceof HarmonySilktouch)) {
                ModSilktouch oldSilk = (ModSilktouch) rawSilk;
                PriorityQueue<RecipeMatch> oldSilkItems = (PriorityQueue<RecipeMatch>) itemsField.get(oldSilk);

                modifiers.remove(SilkFortuneHarmony.SILKTOUCH_ID);
                HarmonySilktouch newSilk = new HarmonySilktouch();
                PriorityQueue<RecipeMatch> newSilkItems = (PriorityQueue<RecipeMatch>) itemsField.get(newSilk);
                newSilkItems.addAll(oldSilkItems);

                TinkerModifiers.modSilktouch = newSilk;
                LOG.info("Installed HarmonySilktouch compatibility on Tinkers' Construct");
            }

            IModifier rawLuck = modifiers.get(SilkFortuneHarmony.LUCK_ID);
            if (rawLuck instanceof ModLuck && !(rawLuck instanceof HarmonyLuck)) {
                ModLuck oldLuck = (ModLuck) rawLuck;
                PriorityQueue<RecipeMatch> oldLuckItems = (PriorityQueue<RecipeMatch>) itemsField.get(oldLuck);

                modifiers.remove(SilkFortuneHarmony.LUCK_ID);
                HarmonyLuck newLuck = new HarmonyLuck();
                PriorityQueue<RecipeMatch> newLuckItems = (PriorityQueue<RecipeMatch>) itemsField.get(newLuck);
                newLuckItems.addAll(oldLuckItems);

                TinkerModifiers.modLuck = newLuck;
                LOG.info("Installed HarmonyLuck compatibility on Tinkers' Construct");
            }

            Field traitMapField = TinkerRegistry.class.getDeclaredField("traits");
            traitMapField.setAccessible(true);
            Map<String, ITrait> traits = (Map<String, ITrait>) traitMapField.get(null);

            ITrait rawSqueaky = traits.get(SilkFortuneHarmony.SQUEAKY_ID);
            if (rawSqueaky instanceof TraitSqueaky && !(rawSqueaky instanceof HarmonySqueaky)) {
                traits.remove(SilkFortuneHarmony.SQUEAKY_ID);
                modifiers.remove(SilkFortuneHarmony.SQUEAKY_ID);

                HarmonySqueaky newSqueaky = new HarmonySqueaky();
                setFinalStatic(TinkerTraits.class.getDeclaredField("squeaky"), newSqueaky);

                Field matTraitsField = Material.class.getDeclaredField("traits");
                matTraitsField.setAccessible(true);
                for (Material mat : TinkerRegistry.getAllMaterials()) {
                    Map<String, List<ITrait>> matTraits = (Map<String, List<ITrait>>) matTraitsField.get(mat);
                    for (List<ITrait> list : matTraits.values()) {
                        for (int i = 0; i < list.size(); i++) {
                            ITrait t = list.get(i);
                            if (t != null && SilkFortuneHarmony.SQUEAKY_ID.equals(t.getIdentifier())) {
                                list.set(i, newSqueaky);
                            }
                        }
                    }
                }
                LOG.info("Installed HarmonySqueaky compatibility on Tinkers' Construct");
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to install SilkFortune compatibility", e);
        }
    }

    private static void setFinalStatic(Field field, Object newValue) throws ReflectiveOperationException {
        field.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
        field.set(null, newValue);
    }

    public static void verify() {
        IModifier silk = TinkerRegistry.getModifier(SilkFortuneHarmony.SILKTOUCH_ID);
        IModifier luck = TinkerRegistry.getModifier(SilkFortuneHarmony.LUCK_ID);
        ITrait squeaky = TinkerRegistry.getTrait(SilkFortuneHarmony.SQUEAKY_ID);
        if (!(silk instanceof HarmonySilktouch) || !(luck instanceof HarmonyLuck) || !(squeaky instanceof HarmonySqueaky)) {
            throw new IllegalStateException("SilkFortune compatibility verification failed: silk="
                + (silk != null ? silk.getClass().getName() : "null")
                + ", luck=" + (luck != null ? luck.getClass().getName() : "null")
                + ", squeaky=" + (squeaky != null ? squeaky.getClass().getName() : "null"));
        }
    }
}
