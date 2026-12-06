package br.filipe.embosslimit.tconstruct;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.util.Constants;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TagUtil;

/**
 * Pure NBT and validation logic for visual customization of Tinkers' Construct tools.
 * Never mutates real tool stats, materials, or modifiers; all visual preferences live
 * under {@link #VISUAL_TAG} and are read client-side when rendering the tool model.
 */
public final class ToolCosmeticLogic {
    public static final String VISUAL_TAG = "EmbossLimitVisual";
    public static final String PARTS_TAG = "Parts";
    public static final String HIDDEN_MODS_TAG = "HiddenMods";
    public static final int MAX_NAME_LENGTH = 64;
    public static final int MAX_HIDDEN_MODS = 64;
    public static final int COLOR_NONE = -1;
    public static final int COLOR_MULTICOLOR = 16;

    private static final TextFormatting[] RAINBOW_COLORS = new TextFormatting[] {
        TextFormatting.RED,
        TextFormatting.GOLD,
        TextFormatting.YELLOW,
        TextFormatting.GREEN,
        TextFormatting.AQUA,
        TextFormatting.BLUE,
        TextFormatting.LIGHT_PURPLE
    };

    private static final TextFormatting[] NAME_COLORS = new TextFormatting[] {
        TextFormatting.BLACK,
        TextFormatting.DARK_BLUE,
        TextFormatting.DARK_GREEN,
        TextFormatting.DARK_AQUA,
        TextFormatting.DARK_RED,
        TextFormatting.DARK_PURPLE,
        TextFormatting.GOLD,
        TextFormatting.GRAY,
        TextFormatting.DARK_GRAY,
        TextFormatting.BLUE,
        TextFormatting.GREEN,
        TextFormatting.AQUA,
        TextFormatting.RED,
        TextFormatting.LIGHT_PURPLE,
        TextFormatting.YELLOW,
        TextFormatting.WHITE
    };

    private ToolCosmeticLogic() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static boolean isValidPigment(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.getItem() == Items.DYE && stack.getMetadata() == EnumDyeColor.BLUE.getDyeDamage();
    }

    public static boolean hasVisualOverrides(NBTTagCompound root) {
        if (root == null || !root.hasKey(VISUAL_TAG, Constants.NBT.TAG_COMPOUND)) {
            return false;
        }
        NBTTagCompound visual = root.getCompoundTag(VISUAL_TAG);
        if (visual.hasKey(PARTS_TAG, Constants.NBT.TAG_COMPOUND)) {
            NBTTagCompound parts = visual.getCompoundTag(PARTS_TAG);
            for (String key : parts.getKeySet()) {
                String matId = parts.getString(key);
                if (matId != null && !matId.isEmpty()) {
                    return true;
                }
            }
        }
        if (visual.hasKey(HIDDEN_MODS_TAG, Constants.NBT.TAG_LIST)) {
            NBTTagList hidden = visual.getTagList(HIDDEN_MODS_TAG, Constants.NBT.TAG_STRING);
            for (int i = 0; i < hidden.tagCount(); i++) {
                String id = hidden.getStringTagAt(i);
                if (id != null && !id.isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static Map<Integer, String> getPartOverrides(NBTTagCompound root) {
        if (root == null || !root.hasKey(VISUAL_TAG, Constants.NBT.TAG_COMPOUND)) {
            return Collections.emptyMap();
        }
        NBTTagCompound visual = root.getCompoundTag(VISUAL_TAG);
        if (!visual.hasKey(PARTS_TAG, Constants.NBT.TAG_COMPOUND)) {
            return Collections.emptyMap();
        }
        NBTTagCompound parts = visual.getCompoundTag(PARTS_TAG);
        Map<Integer, String> result = new TreeMap<Integer, String>();
        for (String key : parts.getKeySet()) {
            try {
                int index = Integer.parseInt(key);
                if (index < 0) continue;
                String matId = parts.getString(key);
                if (matId != null && !matId.isEmpty()) {
                    result.put(index, matId);
                }
            } catch (NumberFormatException ignored) {
                // Ignore malformed keys.
            }
        }
        return result;
    }

    public static Set<String> getHiddenModifiers(NBTTagCompound root) {
        if (root == null || !root.hasKey(VISUAL_TAG, Constants.NBT.TAG_COMPOUND)) {
            return Collections.emptySet();
        }
        NBTTagCompound visual = root.getCompoundTag(VISUAL_TAG);
        if (!visual.hasKey(HIDDEN_MODS_TAG, Constants.NBT.TAG_LIST)) {
            return Collections.emptySet();
        }
        NBTTagList list = visual.getTagList(HIDDEN_MODS_TAG, Constants.NBT.TAG_STRING);
        Set<String> result = new LinkedHashSet<String>();
        for (int i = 0; i < list.tagCount(); i++) {
            String id = list.getStringTagAt(i);
            if (id != null && !id.isEmpty()) {
                result.add(id);
            }
        }
        return result;
    }

    public static void applyVisualOverrides(NBTTagCompound root, Map<Integer, String> partOverrides,
            Collection<String> hiddenMods) {
        if (root == null) return;
        NBTTagCompound partsTag = new NBTTagCompound();
        if (partOverrides != null) {
            for (Map.Entry<Integer, String> entry : partOverrides.entrySet()) {
                Integer idx = entry.getKey();
                String matId = entry.getValue();
                if (idx != null && idx >= 0 && matId != null && !matId.trim().isEmpty()) {
                    partsTag.setString(Integer.toString(idx), matId.trim());
                }
            }
        }

        NBTTagList hiddenList = new NBTTagList();
        if (hiddenMods != null) {
            Set<String> seen = new LinkedHashSet<String>();
            for (String modId : hiddenMods) {
                if (seen.size() >= MAX_HIDDEN_MODS) break;
                if (modId != null && !modId.trim().isEmpty() && seen.add(modId.trim())) {
                    hiddenList.appendTag(new NBTTagString(modId.trim()));
                }
            }
        }

        if (partsTag.isEmpty() && hiddenList.tagCount() == 0) {
            root.removeTag(VISUAL_TAG);
            return;
        }

        NBTTagCompound visual = new NBTTagCompound();
        if (!partsTag.isEmpty()) {
            visual.setTag(PARTS_TAG, partsTag);
        }
        if (hiddenList.tagCount() > 0) {
            visual.setTag(HIDDEN_MODS_TAG, hiddenList);
        }
        root.setTag(VISUAL_TAG, visual);
    }

    public static void clearVisualOverrides(NBTTagCompound root) {
        if (root != null) {
            root.removeTag(VISUAL_TAG);
        }
    }

    /**
     * Sanitizes overrides against the tool's real part count and TinkerRegistry materials
     * before writing on the server.
     */
    public static Map<Integer, String> sanitizePartOverrides(ToolCore tool, Map<Integer, String> requested) {
        if (tool == null || requested == null || requested.isEmpty()) {
            return Collections.emptyMap();
        }
        int partCount = tool.getRequiredComponents().size();
        Map<Integer, String> sanitized = new LinkedHashMap<Integer, String>();
        for (Map.Entry<Integer, String> entry : requested.entrySet()) {
            Integer idx = entry.getKey();
            String matId = entry.getValue();
            if (idx == null || idx < 0 || idx >= partCount || matId == null || matId.isEmpty()) {
                continue;
            }
            Material mat = TinkerRegistry.getMaterial(matId);
            if (mat != null && mat != Material.UNKNOWN) {
                sanitized.put(idx, mat.getIdentifier());
            }
        }
        return sanitized;
    }

    /**
     * Lists unique applied modifier identifiers from {@code TinkerData.Modifiers}
     * (the exact list Tinkers' BakedToolModel reads for modifier overlays).
     */
    public static List<String> listDisplayableModifiers(NBTTagCompound root) {
        if (root == null) return Collections.emptyList();
        NBTTagList mods = TagUtil.getBaseModifiersTagList(root);
        List<String> result = new ArrayList<String>();
        for (int i = 0; i < mods.tagCount(); i++) {
            String id = mods.getStringTagAt(i);
            if (id != null && !id.isEmpty() && !result.contains(id)) {
                result.add(id);
            }
        }
        return result;
    }

    /**
     * Builds a synthetic NBT tag strictly for client-side BakedToolModel / BakedBowModel rendering.
     * Copies {@code originalRoot} so addon/bow/crossbow tags (such as LoadedAmmo or Broken) stay
     * intact, replaces {@code TinkerData.Materials} with visual overrides, filters hidden modifiers
     * from both {@code TinkerData.Modifiers} and {@code Modifiers}, and strips {@link #VISUAL_TAG}.
     * Does not mutate {@code originalRoot}.
     */
    public static NBTTagCompound buildRenderTag(NBTTagCompound originalRoot) {
        if (originalRoot == null) return new NBTTagCompound();
        NBTTagCompound renderRoot = originalRoot.copy();
        renderRoot.removeTag(VISUAL_TAG);

        Map<Integer, String> partOverrides = getPartOverrides(originalRoot);
        Set<String> hiddenMods = getHiddenModifiers(originalRoot);

        // Ensure TinkerData is attached on renderRoot (TagUtil.setBaseMaterialsTagList does not attach a new compound).
        NBTTagCompound renderBase = TagUtil.getBaseTag(renderRoot);
        TagUtil.setBaseTag(renderRoot, renderBase);

        // 1. Visual materials list (TinkerData.Materials)
        NBTTagList origMaterials = TagUtil.getBaseMaterialsTagList(originalRoot);
        NBTTagList renderMaterials = new NBTTagList();
        for (int i = 0; i < origMaterials.tagCount(); i++) {
            String override = partOverrides.get(i);
            if (override != null && !override.isEmpty()) {
                renderMaterials.appendTag(new NBTTagString(override));
            } else {
                renderMaterials.appendTag(new NBTTagString(origMaterials.getStringTagAt(i)));
            }
        }
        TagUtil.setBaseMaterialsTagList(renderRoot, renderMaterials);

        // 2. Filtered base modifiers list (TinkerData.Modifiers — read by BakedToolModel.addModifierQuads)
        NBTTagList origBaseMods = TagUtil.getBaseModifiersTagList(originalRoot);
        NBTTagList renderBaseMods = new NBTTagList();
        for (int i = 0; i < origBaseMods.tagCount(); i++) {
            String id = origBaseMods.getStringTagAt(i);
            if (!hiddenMods.contains(id)) {
                renderBaseMods.appendTag(new NBTTagString(id));
            }
        }
        TagUtil.setBaseModifiersTagList(renderRoot, renderBaseMods);

        // 3. Filtered modifier compounds (Modifiers)
        NBTTagList origModifiers = TagUtil.getModifiersTagList(originalRoot);
        NBTTagList renderModifiers = new NBTTagList();
        for (int i = 0; i < origModifiers.tagCount(); i++) {
            NBTTagCompound modTag = origModifiers.getCompoundTagAt(i);
            String id = modTag.getString("identifier");
            if (!hiddenMods.contains(id)) {
                renderModifiers.appendTag(modTag.copy());
            }
        }
        TagUtil.setModifiersTagList(renderRoot, renderModifiers);

        return renderRoot;
    }

    public static boolean hasAnyCustomization(ItemStack tool) {
        if (tool == null || tool.isEmpty()) return false;
        return hasVisualOverrides(tool.getTagCompound()) || tool.hasDisplayName();
    }

    /**
     * Checks whether applying the requested visual overrides / name formatting would actually
     * change the tool compared to its current state, preventing wasted pigment on no-op clicks.
     */
    public static boolean hasPendingChanges(ItemStack tool, Map<Integer, String> requestedParts,
            Collection<String> requestedHiddenMods, boolean updateName, String rawName,
            int colorIndex, boolean bold, boolean italic) {
        if (tool == null || tool.isEmpty()) return false;
        NBTTagCompound root = tool.getTagCompound();
        if (hasVisualChanges(root, requestedParts, requestedHiddenMods)) {
            return true;
        }
        if (updateName) {
            String currentCustomName = tool.hasDisplayName() ? tool.getDisplayName() : "";
            String targetName = formatCustomName(rawName, colorIndex, bold, italic);
            return !currentCustomName.equals(targetName);
        }
        return false;
    }

    /**
     * Tag-only overload (unit-testable without constructing an ItemStack).
     */
    public static boolean hasVisualChanges(NBTTagCompound root, Map<Integer, String> requestedParts,
            Collection<String> requestedHiddenMods) {
        Map<Integer, String> currentParts = getPartOverrides(root);
        Map<Integer, String> normalizedParts = new TreeMap<Integer, String>();
        if (requestedParts != null) {
            for (Map.Entry<Integer, String> entry : requestedParts.entrySet()) {
                Integer idx = entry.getKey();
                String matId = entry.getValue();
                if (idx != null && idx >= 0 && matId != null && !matId.trim().isEmpty()) {
                    normalizedParts.put(idx, matId.trim());
                }
            }
        }
        if (!currentParts.equals(normalizedParts)) {
            return true;
        }

        Set<String> currentHidden = getHiddenModifiers(root);
        Set<String> normalizedHidden = new LinkedHashSet<String>();
        if (requestedHiddenMods != null) {
            for (String modId : requestedHiddenMods) {
                if (normalizedHidden.size() >= MAX_HIDDEN_MODS) break;
                if (modId != null && !modId.trim().isEmpty()) {
                    normalizedHidden.add(modId.trim());
                }
            }
        }
        return !currentHidden.equals(normalizedHidden);
    }

    /**
     * Produces a deterministic cache key for a render tag built by {@link #buildRenderTag}.
     */
    public static String buildRenderCacheKey(NBTTagCompound renderRoot) {
        if (renderRoot == null) return "";
        StringBuilder sb = new StringBuilder(96);
        NBTTagList mats = TagUtil.getBaseMaterialsTagList(renderRoot);
        for (int i = 0; i < mats.tagCount(); i++) {
            if (i > 0) sb.append(',');
            sb.append(mats.getStringTagAt(i));
        }
        sb.append('|');
        NBTTagList mods = TagUtil.getBaseModifiersTagList(renderRoot);
        for (int i = 0; i < mods.tagCount(); i++) {
            if (i > 0) sb.append(',');
            sb.append(mods.getStringTagAt(i));
        }
        sb.append('|');
        sb.append(TagUtil.getToolTag(renderRoot).getBoolean("Broken") ? '1' : '0');
        return sb.toString();
    }

    public static TextFormatting getColorByIndex(int index) {
        if (index < 0 || index >= NAME_COLORS.length) return null;
        return NAME_COLORS[index];
    }

    public static int getColorCount() {
        return NAME_COLORS.length;
    }

    /**
     * Formats a custom tool display name with optional single color, inline {@code &} color/style
     * codes (e.g. {@code &9PICARETA &eULTRA &dPLUS}), bold, and italic codes.
     * Strips any raw section signs typed by the user and caps length to {@link #MAX_NAME_LENGTH}.
     * Returns empty string when the cleaned name is blank.
     */
    public static String formatCustomName(String rawName, int colorIndex, boolean bold, boolean italic) {
        if (rawName == null) return "";
        if (colorIndex == COLOR_MULTICOLOR) {
            String clean = rawName.replace("\u00A7", "").trim();
            if (clean.isEmpty()) return "";
            if (clean.length() > MAX_NAME_LENGTH) {
                clean = clean.substring(0, MAX_NAME_LENGTH);
            }
            String translated = translateAmpersandCodes(clean);
            if (TextFormatting.getTextWithoutFormattingCodes(translated).trim().isEmpty()) {
                return "";
            }
            if (!translated.contains("\u00A7")) {
                // Fallback rainbow if user toggled Multicolor without inserting & codes
                StringBuilder rb = new StringBuilder(clean.length() * 6);
                int step = 0;
                for (int i = 0; i < clean.length(); i++) {
                    char ch = clean.charAt(i);
                    if (ch == ' ') {
                        rb.append(ch);
                        continue;
                    }
                    rb.append(RAINBOW_COLORS[step % RAINBOW_COLORS.length].toString());
                    if (bold) rb.append(TextFormatting.BOLD.toString());
                    if (italic) rb.append(TextFormatting.ITALIC.toString());
                    rb.append(ch);
                    step++;
                }
                return rb.toString();
            }
            StringBuilder prefix = new StringBuilder();
            if (bold) prefix.append(TextFormatting.BOLD.toString());
            if (italic) prefix.append(TextFormatting.ITALIC.toString());
            return prefix.length() > 0 ? prefix.toString() + translated : translated;
        }

        String stripped = TextFormatting.getTextWithoutFormattingCodes(rawName);
        if (stripped == null) return "";
        stripped = stripped.replace("\u00A7", "").trim();
        if (stripped.isEmpty()) return "";
        if (stripped.length() > MAX_NAME_LENGTH) {
            stripped = stripped.substring(0, MAX_NAME_LENGTH);
        }

        StringBuilder sb = new StringBuilder(stripped.length() + 8);
        TextFormatting color = getColorByIndex(colorIndex);
        if (color != null) {
            sb.append(color.toString());
        }
        if (bold) {
            sb.append(TextFormatting.BOLD.toString());
        }
        if (italic) {
            sb.append(TextFormatting.ITALIC.toString());
        }
        sb.append(stripped);
        return sb.toString();
    }

    public static String translateAmpersandCodes(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder out = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '&' && i + 1 < input.length()) {
                char code = Character.toLowerCase(input.charAt(i + 1));
                if ((code >= '0' && code <= '9') || (code >= 'a' && code <= 'f')
                        || code == 'l' || code == 'o' || code == 'r') {
                    out.append('\u00A7').append(code);
                    i++;
                    continue;
                }
            }
            out.append(c);
        }
        return out.toString();
    }

    public static String toEditableAmpersandText(String displayName) {
        if (displayName == null || displayName.isEmpty()) return "";
        return displayName.replace('\u00A7', '&');
    }

    public static String getColorCodeChar(int colorIndex) {
        TextFormatting fmt = getColorByIndex(colorIndex);
        if (fmt == null) return "";
        String s = fmt.toString();
        return s.length() >= 2 ? String.valueOf(s.charAt(1)) : "";
    }

    public static void applyFormattedName(ItemStack stack, String rawName, int colorIndex, boolean bold, boolean italic) {
        if (stack == null || stack.isEmpty()) return;
        String formatted = formatCustomName(rawName, colorIndex, bold, italic);
        if (formatted.isEmpty()) {
            stack.clearCustomName();
        } else {
            stack.setStackDisplayName(formatted);
        }
    }

    /**
     * Parses an existing formatted custom name back into plain text, color index (including
     * {@link #COLOR_MULTICOLOR}), bold, and italic flags.
     */
    public static ParsedName parseFormattedName(String displayName) {
        if (displayName == null || displayName.isEmpty()) {
            return new ParsedName("", COLOR_NONE, false, false);
        }
        int firstColor = COLOR_NONE;
        int distinctColors = 0;
        int lastColor = COLOR_NONE;
        boolean bold = false;
        boolean italic = false;
        for (int pos = 0; pos + 1 < displayName.length(); pos++) {
            if (displayName.charAt(pos) != '\u00A7') continue;
            char code = Character.toLowerCase(displayName.charAt(pos + 1));
            if (code == 'l') {
                bold = true;
            } else if (code == 'o') {
                italic = true;
            } else {
                int idx = findColorIndexByCode(code);
                if (idx >= 0) {
                    if (firstColor == COLOR_NONE) {
                        firstColor = idx;
                    }
                    if (idx != lastColor) {
                        distinctColors++;
                        lastColor = idx;
                    }
                }
            }
            pos++;
        }
        String stripped = TextFormatting.getTextWithoutFormattingCodes(displayName);
        String plain = stripped == null ? "" : stripped.replace("\u00A7", "");
        int resolvedColor = distinctColors > 1 ? COLOR_MULTICOLOR : firstColor;
        String editableText = resolvedColor == COLOR_MULTICOLOR ? toEditableAmpersandText(displayName) : plain;
        return new ParsedName(editableText, resolvedColor, bold, italic);
    }

    private static int findColorIndexByCode(char code) {
        for (int i = 0; i < NAME_COLORS.length; i++) {
            String s = NAME_COLORS[i].toString();
            if (s.length() >= 2 && Character.toLowerCase(s.charAt(1)) == code) {
                return i;
            }
        }
        return COLOR_NONE;
    }

    public static final class ParsedName {
        public final String plainText;
        public final int colorIndex;
        public final boolean bold;
        public final boolean italic;

        public ParsedName(String plainText, int colorIndex, boolean bold, boolean italic) {
            this.plainText = plainText;
            this.colorIndex = colorIndex;
            this.bold = bold;
            this.italic = italic;
        }
    }
}
