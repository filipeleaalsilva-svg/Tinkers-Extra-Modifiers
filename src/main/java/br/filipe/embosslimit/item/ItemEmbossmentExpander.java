package br.filipe.embosslimit.item;

import br.filipe.embosslimit.EmbossLimitMod;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public final class ItemEmbossmentExpander extends Item {
    public ItemEmbossmentExpander(int tier) {
        this("embossment_expander_" + tier);
    }

    public ItemEmbossmentExpander(String id) {
        setRegistryName(new ResourceLocation(EmbossLimitMod.MOD_ID, id));
        setTranslationKey(EmbossLimitMod.MOD_ID + "." + id);
        setCreativeTab(CreativeTabs.MISC);
    }
}
