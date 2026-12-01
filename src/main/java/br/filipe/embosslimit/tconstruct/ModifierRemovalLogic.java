package br.filipe.embosslimit.tconstruct;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.library.modifiers.ModifierNBT;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.library.tinkering.TinkersItem;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.TinkerUtil;
import slimeknights.tconstruct.library.utils.ToolBuilder;

public final class ModifierRemovalLogic {
    private ModifierRemovalLogic() { }

    public static boolean isEligibleTool(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ToolCore;
    }

    public static List<String> listRemovableModifiers(NBTTagCompound root) {
        if (root == null) return Collections.emptyList();
        NBTTagList baseModifiers = TagUtil.getBaseModifiersTagList(root);
        List<String> result = new ArrayList<String>();
        for (int i = 0; i < baseModifiers.tagCount(); i++) {
            String id = baseModifiers.getStringTagAt(i);
            if (id != null && !id.isEmpty() && !result.contains(id)) {
                result.add(id);
            }
        }
        return result;
    }

    public static boolean removeModifierFromTag(NBTTagCompound root, String modifierId, int slotCost) {
        if (root == null || modifierId == null || modifierId.isEmpty()) return false;
        NBTTagList baseMods = TagUtil.getBaseModifiersTagList(root);
        NBTTagList remainingBaseMods = new NBTTagList();
        boolean found = false;
        for (int i = 0; i < baseMods.tagCount(); i++) {
            String id = baseMods.getStringTagAt(i);
            if (modifierId.equals(id)) {
                found = true;
            } else {
                remainingBaseMods.appendTag(new NBTTagString(id));
            }
        }
        if (!found) return false;
        TagUtil.setBaseModifiersTagList(root, remainingBaseMods);

        NBTTagList modifiers = TagUtil.getModifiersTagList(root);
        NBTTagList remainingModifiers = new NBTTagList();
        for (int i = 0; i < modifiers.tagCount(); i++) {
            NBTTagCompound tag = modifiers.getCompoundTagAt(i);
            if (!modifierId.equals(tag.getString("identifier"))) {
                remainingModifiers.appendTag(tag);
            }
        }
        TagUtil.setModifiersTagList(root, remainingModifiers);

        int safeCost = Math.max(0, slotCost);
        int used = TagUtil.getBaseModifiersUsed(root);
        TagUtil.setBaseModifiersUsed(root, Math.max(0, used - safeCost));

        NBTTagCompound toolTag = TagUtil.getToolTag(root);
        toolTag.setInteger("FreeModifiers", Math.max(0, toolTag.getInteger("FreeModifiers") + safeCost));
        TagUtil.setToolTag(root, toolTag);

        if (PickaxeTilling.MODIFIER_ID.equals(modifierId)) {
            root.removeTag(PickaxeTilling.ACTIVE_TAG);
        }
        if (ToolMagnet.MODIFIER_ID.equals(modifierId)) {
            root.removeTag(ToolMagnet.ACTIVE_TAG);
        }
        if (EnderTraveler.MODIFIER_ID.equals(modifierId)) {
            root.removeTag(EnderTraveler.COOLDOWN_TAG);
        }
        if (ExcavationGear.TIER_1_ID.equals(modifierId)) {
            root.removeTag(ExcavationGear.MODE_TAG);
        }
        if (ExcavationGear.TIER_2_ID.equals(modifierId)
                && root.getInteger(ExcavationGear.MODE_TAG) > ExcavationGear.MODE_LINE) {
            root.setInteger(ExcavationGear.MODE_TAG, ExcavationGear.MODE_LINE);
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public static int getModifierSlotCost(String modifierId, NBTTagCompound root) {
        if (modifierId == null || modifierId.isEmpty()) return 1;
        IModifier mod = TinkerRegistry.getModifier(modifierId);
        if (mod == null) return 1;
        int levels = 1;
        if (root != null) {
            NBTTagCompound modTag = TinkerUtil.getModifierTag(root, modifierId);
            if (modTag != null && !modTag.isEmpty()) {
                ModifierNBT data = ModifierNBT.readTag(modTag);
                if (data != null) levels = Math.max(1, data.level);
            }
        }
        if (!(mod instanceof Modifier)) return 1;
        try {
            Field aspectsField = Modifier.class.getDeclaredField("aspects");
            aspectsField.setAccessible(true);
            List<ModifierAspect> aspects = (List<ModifierAspect>) aspectsField.get(mod);
            if (aspects == null) return 1;
            ModifierAspect.FreeModifierAspect freeAspect = null;
            boolean hasLevelAspect = false;
            for (ModifierAspect aspect : aspects) {
                if (aspect instanceof ModifierAspect.FreeModifierAspect) {
                    freeAspect = (ModifierAspect.FreeModifierAspect) aspect;
                } else if (aspect instanceof ModifierAspect.LevelAspect) {
                    hasLevelAspect = true;
                }
            }
            if (freeAspect == null) return 0;
            int requiredModifiers = 1;
            try {
                Field reqField = ModifierAspect.FreeModifierAspect.class.getDeclaredField("requiredModifiers");
                reqField.setAccessible(true);
                requiredModifiers = reqField.getInt(freeAspect);
            } catch (Exception ignored) {
                requiredModifiers = 1;
            }
            return hasLevelAspect ? requiredModifiers * levels : requiredModifiers;
        } catch (Exception e) {
            return 1;
        }
    }

    public static boolean removeModifier(ItemStack stack, String modifierId) {
        if (!isEligibleTool(stack) || stack.getTagCompound() == null) return false;
        NBTTagCompound copy = stack.getTagCompound().copy();
        int cost = getModifierSlotCost(modifierId, copy);
        if (!removeModifierFromTag(copy, modifierId, cost)) return false;
        try {
            ToolBuilder.rebuildTool(copy, (TinkersItem) stack.getItem());
        } catch (TinkerGuiException e) {
            return false;
        }
        stack.setTagCompound(copy);
        if (stack.getItemDamage() > stack.getMaxDamage() && stack.getMaxDamage() > 0) {
            stack.setItemDamage(stack.getMaxDamage());
        }
        return true;
    }
}
