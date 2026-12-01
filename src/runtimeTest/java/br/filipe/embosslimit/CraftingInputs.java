package br.filipe.embosslimit;

import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraftforge.oredict.OreDictionary;

final class CraftingInputs {
    private CraftingInputs() { }

    static ItemStack[] grid(int tier) {
        String[] ingredients = tier == 1
            ? new String[] {"blockGold", "blockCobalt", "blockGold", "blockArdite", "blockDiamond", "blockArdite", "blockManyullyn", "blockManyullyn", "blockManyullyn"}
            : new String[] {"blockManyullyn", "blockDiamond", "blockManyullyn", "blockGold", "nether_star", "blockGold", "blockManyullyn", "blockDiamond", "blockManyullyn"};
        ItemStack[] result = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            result[i] = ingredients[i].equals("nether_star") ? new ItemStack(Items.NETHER_STAR)
                : OreDictionary.getOres(ingredients[i]).get(0).copy();
        }
        return result;
    }
}
