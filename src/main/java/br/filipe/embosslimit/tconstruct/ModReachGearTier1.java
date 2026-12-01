package br.filipe.embosslimit.tconstruct;

import br.filipe.embosslimit.item.EmbossLimitItems;
import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierTrait;
import slimeknights.tconstruct.library.utils.ToolHelper;

public final class ModReachGearTier1 extends ModifierTrait {
    public ModReachGearTier1() {
        super(ReachGear.TIER_1_ID, 0x36C9B8);
        addItem(EmbossLimitItems.REACH_GEAR_1);
    }

    @Override
    public boolean canApplyCustom(ItemStack stack) {
        return ReachGear.isEligibleTool(stack) && super.canApplyCustom(stack);
    }

    @Override
    public void getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack,
            Multimap<String, AttributeModifier> attributeMap) {
        if (slot != EntityEquipmentSlot.MAINHAND || !ReachGear.isEligibleTool(stack) || ToolHelper.isBroken(stack)) {
            return;
        }
        double bonus = ReachGear.getBonusReach(stack.getTagCompound());
        if (bonus > 0.0D) {
            attributeMap.put(EntityPlayer.REACH_DISTANCE.getName(),
                new AttributeModifier(ReachGear.REACH_UUID, "Reach Gear modifier", bonus, 0));
        }
    }
}
