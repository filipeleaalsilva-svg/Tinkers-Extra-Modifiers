package br.filipe.embosslimit.tconstruct;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.traits.AbstractTrait;

public final class TraitNetherSovereignty extends AbstractTrait {
    public static final String IDENTIFIER = "nether_sovereignty";

    public TraitNetherSovereignty() {
        super(IDENTIFIER, 0x9A3B82);
    }

    public static float calculateMiningSpeedMultiplier(boolean inNether) {
        return inNether ? 1.50F : 1.30F;
    }

    public static float calculateDamageMultiplier(float targetMaxHealth) {
        float clamped = Math.max(0.0F, Math.min(1.0F, (targetMaxHealth - 20.0F) / 180.0F));
        return 1.25F + 0.15F * clamped;
    }

    @Override
    public void miningSpeed(ItemStack tool, PlayerEvent.BreakSpeed event) {
        if (event != null && event.getEntityPlayer() != null) {
            boolean inNether = event.getEntityPlayer().dimension == -1;
            event.setNewSpeed(event.getNewSpeed() * calculateMiningSpeedMultiplier(inNether));
        }
    }

    @Override
    public float damage(ItemStack tool, EntityLivingBase player, EntityLivingBase target,
            float damage, float newDamage, boolean isCritical) {
        if (target != null) {
            return newDamage * calculateDamageMultiplier(target.getMaxHealth());
        }
        return newDamage;
    }
}
