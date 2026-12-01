package br.filipe.embosslimit.tconstruct;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.PriorityQueue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.mantle.util.RecipeMatchRegistry;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modifiers.ModLuck;
import slimeknights.tconstruct.tools.modifiers.ModSilktouch;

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
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to install SilkFortune compatibility", e);
        }
    }

    public static void verify() {
        IModifier silk = TinkerRegistry.getModifier(SilkFortuneHarmony.SILKTOUCH_ID);
        IModifier luck = TinkerRegistry.getModifier(SilkFortuneHarmony.LUCK_ID);
        if (!(silk instanceof HarmonySilktouch) || !(luck instanceof HarmonyLuck)) {
            throw new IllegalStateException("SilkFortune compatibility verification failed: silk="
                + (silk != null ? silk.getClass().getName() : "null")
                + ", luck=" + (luck != null ? luck.getClass().getName() : "null"));
        }
    }
}
