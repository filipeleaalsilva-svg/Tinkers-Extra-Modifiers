package br.filipe.embosslimit.tconstruct;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.text.TextFormatting;
import org.junit.Test;
import slimeknights.tconstruct.library.utils.TagUtil;
import static org.junit.Assert.*;

public class ToolCosmeticLogicTest {

    private NBTTagCompound makeToolTag(String[] materials, String[] modifiers, boolean broken) {
        NBTTagCompound root = new NBTTagCompound();
        NBTTagList matList = new NBTTagList();
        for (String mat : materials) {
            matList.appendTag(new NBTTagString(mat));
        }
        NBTTagList baseMods = new NBTTagList();
        NBTTagList modCompounds = new NBTTagList();
        for (String mod : modifiers) {
            baseMods.appendTag(new NBTTagString(mod));
            NBTTagCompound modTag = new NBTTagCompound();
            modTag.setString("identifier", mod);
            modTag.setInteger("level", 1);
            modCompounds.appendTag(modTag);
        }
        NBTTagCompound tinkerData = new NBTTagCompound();
        tinkerData.setTag("Materials", matList);
        tinkerData.setTag("Modifiers", baseMods);
        tinkerData.setInteger("UsedModifiers", modifiers.length);
        root.setTag("TinkerData", tinkerData);
        root.setTag("Modifiers", modCompounds);

        NBTTagCompound stats = new NBTTagCompound();
        stats.setInteger("Durability", 1000);
        stats.setInteger("FreeModifiers", 2);
        stats.setBoolean("Broken", broken);
        root.setTag("Stats", stats);
        return root;
    }

    @Test
    public void nullAndEmptyTagsHaveNoVisualOverrides() {
        assertFalse(ToolCosmeticLogic.hasVisualOverrides(null));
        assertFalse(ToolCosmeticLogic.hasVisualOverrides(new NBTTagCompound()));
        assertTrue(ToolCosmeticLogic.getPartOverrides(null).isEmpty());
        assertTrue(ToolCosmeticLogic.getHiddenModifiers(null).isEmpty());
        assertTrue(ToolCosmeticLogic.listDisplayableModifiers(null).isEmpty());
    }

    @Test
    public void applyAndClearOverridesWorkAndLeaveNoGarbageTag() {
        NBTTagCompound root = makeToolTag(
            new String[] { "wood", "cobalt", "paper" },
            new String[] { "redstone", "diamond", "quartz" },
            false);

        Map<Integer, String> parts = new LinkedHashMap<Integer, String>();
        parts.put(0, "manyullyn");
        parts.put(2, "aetherullyn");
        parts.put(-1, "invalid_negative");
        parts.put(1, "   ");

        ToolCosmeticLogic.applyVisualOverrides(root, parts, Arrays.asList("redstone", "quartz", "redstone", ""));

        assertTrue(ToolCosmeticLogic.hasVisualOverrides(root));
        assertTrue(root.hasKey(ToolCosmeticLogic.VISUAL_TAG));

        Map<Integer, String> readParts = ToolCosmeticLogic.getPartOverrides(root);
        assertEquals(2, readParts.size());
        assertEquals("manyullyn", readParts.get(0));
        assertEquals("aetherullyn", readParts.get(2));
        assertFalse(readParts.containsKey(-1));
        assertFalse(readParts.containsKey(1));

        Set<String> readHidden = ToolCosmeticLogic.getHiddenModifiers(root);
        assertEquals(2, readHidden.size());
        assertTrue(readHidden.contains("redstone"));
        assertTrue(readHidden.contains("quartz"));

        // Clearing via empty inputs removes the VISUAL_TAG completely
        ToolCosmeticLogic.applyVisualOverrides(root, Collections.<Integer, String>emptyMap(), Collections.<String>emptyList());
        assertFalse(ToolCosmeticLogic.hasVisualOverrides(root));
        assertFalse(root.hasKey(ToolCosmeticLogic.VISUAL_TAG));

        // Explicit clear also removes the tag
        ToolCosmeticLogic.applyVisualOverrides(root, Collections.singletonMap(0, "cobalt"), null);
        assertTrue(ToolCosmeticLogic.hasVisualOverrides(root));
        ToolCosmeticLogic.clearVisualOverrides(root);
        assertFalse(ToolCosmeticLogic.hasVisualOverrides(root));
        assertFalse(root.hasKey(ToolCosmeticLogic.VISUAL_TAG));
    }

    @Test
    public void buildRenderTagOverridesVisualsWithoutMutatingRealToolData() {
        NBTTagCompound root = makeToolTag(
            new String[] { "wood", "cobalt", "paper" },
            new String[] { "redstone", "diamond", "quartz" },
            true);

        Map<Integer, String> parts = new LinkedHashMap<Integer, String>();
        parts.put(0, "manyullyn");
        parts.put(2, "aetherullyn");
        ToolCosmeticLogic.applyVisualOverrides(root, parts, Arrays.asList("redstone", "quartz"));

        NBTTagCompound renderTag = ToolCosmeticLogic.buildRenderTag(root);

        // Visual render tag has overridden materials, filtered modifiers, and Broken=true
        NBTTagList renderMats = TagUtil.getBaseMaterialsTagList(renderTag);
        assertEquals(3, renderMats.tagCount());
        assertEquals("manyullyn", renderMats.getStringTagAt(0));
        assertEquals("cobalt", renderMats.getStringTagAt(1));
        assertEquals("aetherullyn", renderMats.getStringTagAt(2));

        NBTTagList renderMods = TagUtil.getModifiersTagList(renderTag);
        assertEquals(1, renderMods.tagCount());
        assertEquals("diamond", renderMods.getCompoundTagAt(0).getString("identifier"));

        NBTTagList renderBaseMods = TagUtil.getBaseModifiersTagList(renderTag);
        assertEquals(1, renderBaseMods.tagCount());
        assertEquals("diamond", renderBaseMods.getStringTagAt(0));

        assertTrue(TagUtil.getToolTag(renderTag).getBoolean("Broken"));
        assertEquals("manyullyn,cobalt,aetherullyn|diamond|1", ToolCosmeticLogic.buildRenderCacheKey(renderTag));

        // Real tool data remains 100% untouched
        NBTTagList realMats = TagUtil.getBaseMaterialsTagList(root);
        assertEquals("wood", realMats.getStringTagAt(0));
        assertEquals("cobalt", realMats.getStringTagAt(1));
        assertEquals("paper", realMats.getStringTagAt(2));
        assertEquals(3, TagUtil.getModifiersTagList(root).tagCount());
        assertEquals(1000, TagUtil.getToolTag(root).getInteger("Durability"));
        assertEquals(2, TagUtil.getToolTag(root).getInteger("FreeModifiers"));
    }

    @Test
    public void modifierRemovalPreservesVisualCustomization() {
        NBTTagCompound root = makeToolTag(
            new String[] { "iron", "wood", "obsidian" },
            new String[] { "redstone", "diamond" },
            false);
        ToolCosmeticLogic.applyVisualOverrides(root,
            Collections.singletonMap(0, "aetherullyn"),
            Collections.singletonList("redstone"));

        assertTrue(ModifierRemovalLogic.removeModifierFromTag(root, "diamond", 1));
        assertTrue(ToolCosmeticLogic.hasVisualOverrides(root));
        assertEquals("aetherullyn", ToolCosmeticLogic.getPartOverrides(root).get(0));
        assertTrue(ToolCosmeticLogic.getHiddenModifiers(root).contains("redstone"));
    }

    @Test
    public void formattedNameRoundTripsAndSanitizesInput() {
        String formatted = ToolCosmeticLogic.formatCustomName("  Excalibur \u00A74Hack ", 6, true, false);
        assertEquals(TextFormatting.GOLD.toString() + TextFormatting.BOLD.toString() + "Excalibur Hack", formatted);

        ToolCosmeticLogic.ParsedName parsed = ToolCosmeticLogic.parseFormattedName(formatted);
        assertEquals("Excalibur Hack", parsed.plainText);
        assertEquals(6, parsed.colorIndex);
        assertTrue(parsed.bold);
        assertFalse(parsed.italic);

        assertEquals("", ToolCosmeticLogic.formatCustomName("   ", 5, true, true));

        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 100; i++) longName.append('A');
        String capped = ToolCosmeticLogic.formatCustomName(longName.toString(), ToolCosmeticLogic.COLOR_NONE, false, false);
        assertEquals(ToolCosmeticLogic.MAX_NAME_LENGTH, capped.length());
    }

    @Test
    public void modDependencyRangeAcceptsBoth209And210Plus() {
        net.minecraftforge.fml.common.versioning.ArtifactVersion range =
            net.minecraftforge.fml.common.versioning.VersionParser.parseVersionReference("tconstruct@[1.12.2-2.13.0.209,)");
        assertTrue("Should accept Tinkers' Antique 2.13.0.210",
            range.containsVersion(new net.minecraftforge.fml.common.versioning.DefaultArtifactVersion("tconstruct", "2.13.0.210")));
        assertTrue("Should accept future 2.13.0.211",
            range.containsVersion(new net.minecraftforge.fml.common.versioning.DefaultArtifactVersion("tconstruct", "2.13.0.211")));
        assertTrue("Should stay compatible with 1.12.2-2.13.0.209",
            range.containsVersion(new net.minecraftforge.fml.common.versioning.DefaultArtifactVersion("tconstruct", "1.12.2-2.13.0.209")));
        assertFalse("Should reject older Tinkers Construct 1.12.2-2.13.0.183",
            range.containsVersion(new net.minecraftforge.fml.common.versioning.DefaultArtifactVersion("tconstruct", "1.12.2-2.13.0.183")));
    }

    @Test
    public void hasVisualChangesDetectsNoOpAndRealChanges() {
        NBTTagCompound root = makeToolTag(
            new String[] { "wood", "cobalt", "paper" },
            new String[] { "redstone", "diamond" },
            false);

        // Unmodified tool with empty draft -> no change (must NOT spend dye)
        assertFalse(ToolCosmeticLogic.hasVisualChanges(root, Collections.<Integer, String>emptyMap(), Collections.<String>emptyList()));

        // Selecting a part override -> has change
        Map<Integer, String> parts = Collections.singletonMap(0, "manyullyn");
        assertTrue(ToolCosmeticLogic.hasVisualChanges(root, parts, Collections.<String>emptyList()));

        // Apply it; re-applying the exact same state -> no change
        ToolCosmeticLogic.applyVisualOverrides(root, parts, Collections.singletonList("redstone"));
        assertFalse(ToolCosmeticLogic.hasVisualChanges(root, parts, Collections.singletonList("redstone")));

        // Hiding an additional modifier -> has change
        assertTrue(ToolCosmeticLogic.hasVisualChanges(root, parts, Arrays.asList("redstone", "diamond")));

        // buildRenderTag strips EmbossLimitVisual and preserves extra addon tags
        root.setString("AddonCustomKey", "keep_me");
        NBTTagCompound renderTag = ToolCosmeticLogic.buildRenderTag(root);
        assertFalse(renderTag.hasKey(ToolCosmeticLogic.VISUAL_TAG));
        assertEquals("keep_me", renderTag.getString("AddonCustomKey"));
    }

    @Test
    public void multicolorNameFormatsEachCharacterAndRoundTrips() {
        String multi = ToolCosmeticLogic.formatCustomName("Hi Go", ToolCosmeticLogic.COLOR_MULTICOLOR, true, false);
        assertTrue(multi.contains(TextFormatting.RED.toString() + TextFormatting.BOLD.toString() + "H"));
        assertTrue(multi.contains(TextFormatting.GOLD.toString() + TextFormatting.BOLD.toString() + "i"));
        assertTrue(multi.contains(" " + TextFormatting.YELLOW.toString() + TextFormatting.BOLD.toString() + "G"));
        assertTrue(multi.contains(TextFormatting.GREEN.toString() + TextFormatting.BOLD.toString() + "o"));

        ToolCosmeticLogic.ParsedName parsed = ToolCosmeticLogic.parseFormattedName(multi);
        assertTrue(parsed.plainText.contains("&c&lH"));
        assertEquals(ToolCosmeticLogic.COLOR_MULTICOLOR, parsed.colorIndex);
        assertTrue(parsed.bold);
        assertFalse(parsed.italic);

        String segmented = ToolCosmeticLogic.formatCustomName(
            "&9PICARETA &eULTRA &dPLUS", ToolCosmeticLogic.COLOR_MULTICOLOR, false, false);
        assertEquals(TextFormatting.BLUE + "PICARETA " + TextFormatting.YELLOW + "ULTRA " + TextFormatting.LIGHT_PURPLE + "PLUS",
            segmented);
        ToolCosmeticLogic.ParsedName parsedSeg = ToolCosmeticLogic.parseFormattedName(segmented);
        assertEquals("&9PICARETA &eULTRA &dPLUS", parsedSeg.plainText);
        assertEquals(ToolCosmeticLogic.COLOR_MULTICOLOR, parsedSeg.colorIndex);
    }
}
