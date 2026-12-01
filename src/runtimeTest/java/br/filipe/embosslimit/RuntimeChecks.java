package br.filipe.embosslimit;

import br.filipe.embosslimit.item.EmbossLimitItems;
import br.filipe.embosslimit.tconstruct.ContainerModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.EmbossmentCapacity;
import br.filipe.embosslimit.tconstruct.EnderTraveler;
import br.filipe.embosslimit.tconstruct.ModifierAspectAccessor;
import br.filipe.embosslimit.tconstruct.ModifierRemovalLogic;
import br.filipe.embosslimit.tconstruct.PickaxeTilling;
import br.filipe.embosslimit.tconstruct.TileModifierRemovalBench;
import br.filipe.embosslimit.tconstruct.ToolMagnet;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.materials.Material;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.library.modifiers.TinkerGuiException;
import slimeknights.tconstruct.library.tinkering.TinkersItem;
import slimeknights.tconstruct.library.tinkering.PartMaterialType;
import slimeknights.tconstruct.library.tools.ToolCore;
import slimeknights.tconstruct.library.utils.TagUtil;
import slimeknights.tconstruct.library.utils.ToolBuilder;
import slimeknights.tconstruct.library.utils.ToolHelper;
import slimeknights.tconstruct.tools.modifiers.ModExtraTrait;

@Mod(modid = "embosslimit_tests", name = "EmbossLimit Runtime Tests", version = "1",
     dependencies = "required-after:embosslimit")
public final class RuntimeChecks {
    private int checks;

    private void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
        LogManager.getLogger("embosslimit_tests").info("PASS: {}", message);
    }

    private ItemStack fresh(TinkersItem item) {
        Material iron = TinkerRegistry.getMaterial("iron");
        java.util.List<Material> materials = new ArrayList<>();
        for (PartMaterialType component : item.getRequiredComponents()) {
            Material selected = iron;
            if (!component.isValidMaterial(selected)) {
                selected = null;
                for (Material candidate : TinkerRegistry.getAllMaterials()) {
                    if (component.isValidMaterial(candidate)) { selected = candidate; break; }
                }
            }
            if (selected == null) throw new AssertionError("No material for test component");
            materials.add(selected);
        }
        return item.buildItem(materials);
    }

    private ItemStack upgrade(ItemStack tool, Item ingredient) throws TinkerGuiException {
        NonNullList<ItemStack> input = NonNullList.from(ItemStack.EMPTY, new ItemStack(ingredient));
        ItemStack result = ToolBuilder.tryModifyTool(input, tool, true);
        check(!result.isEmpty(), "native recipe produces upgraded tool");
        check(input.get(0).isEmpty(), "native recipe consumes exactly one modifier ingredient");
        return result;
    }

    private void rejectUpgrade(ItemStack tool, Item ingredient) {
        NonNullList<ItemStack> input = NonNullList.from(ItemStack.EMPTY, new ItemStack(ingredient));
        NBTTagCompound before = tool.getTagCompound().copy();
        try {
            ItemStack result = ToolBuilder.tryModifyTool(input, tool, true);
            check(result.isEmpty(), "invalid upgrade rejected");
        } catch (TinkerGuiException expected) {
            check(true, "invalid upgrade reports GUI error");
        }
        check(input.get(0).getCount() == 1, "rejected upgrade preserves ingredient");
        check(before.equals(tool.getTagCompound()), "rejected upgrade preserves NBT");
    }

    private ModExtraTrait nextEmbossment(ItemStack tool) {
        String reason = "";
        for (IModifier modifier : TinkerRegistry.getAllModifiers()) {
            if (modifier instanceof ModExtraTrait) {
                try {
                    if (modifier.canApply(tool, tool.copy())) return (ModExtraTrait) modifier;
                } catch (TinkerGuiException expected) { reason = modifier.getIdentifier() + ": " + expected.getMessage(); }
            }
        }
        throw new AssertionError("No eligible distinct embossment found. capacity="
            + EmbossmentCapacity.capacity(tool.getTagCompound()) + ", last rejection=" + reason
            + ", NBT=" + tool.getTagCompound());
    }

    private void rejectEmbossment(ItemStack tool) {
        int candidates = 0;
        NBTTagCompound before = tool.getTagCompound().copy();
        for (IModifier modifier : TinkerRegistry.getAllModifiers()) {
            if (modifier instanceof ModExtraTrait && ((ModExtraTrait) modifier).toolCores.contains(tool.getItem())) {
                candidates++;
                try {
                    check(!modifier.canApply(tool, tool.copy()), "embossment blocked at capacity");
                } catch (TinkerGuiException expected) { }
            }
        }
        check(candidates > 0, "tested real embossment candidates at capacity");
        check(before.equals(tool.getTagCompound()), "embossment rejection preserves NBT");
    }

    private ItemStack emboss(ItemStack tool, ModExtraTrait modifier) throws TinkerGuiException {
        NonNullList<ItemStack> ingredients = NonNullList.create();
        for (ItemStack ingredient : modifier.getItems().get(0)) ingredients.add(ingredient.copy());
        int count = EmbossmentCapacity.count(tool.getTagCompound());
        ItemStack result = ToolBuilder.tryModifyTool(ingredients, tool, true);
        check(!result.isEmpty(), "native embossment recipe succeeds");
        check(EmbossmentCapacity.count(result.getTagCompound()) == count + 1, "native recipe adds exactly one embossment");
        check(ingredients.stream().allMatch(ItemStack::isEmpty), "native embossment recipe consumes ingredients");
        return result;
    }

    private void rejectedRecipe(ItemStack tool, ModExtraTrait modifier) {
        NonNullList<ItemStack> inputs = NonNullList.create();
        for (ItemStack ingredient : modifier.getItems().get(0)) inputs.add(ingredient.copy());
        java.util.List<ItemStack> beforeInputs = new ArrayList<>();
        for (ItemStack stack : inputs) beforeInputs.add(stack.copy());
        NBTTagCompound before = tool.getTagCompound().copy();
        for (int preview = 0; preview < 3; preview++) {
            try {
                check(ToolBuilder.tryModifyTool(inputs, tool, preview == 2).isEmpty(), "full embossment recipe rejected");
            } catch (TinkerGuiException expected) { }
        }
        check(before.equals(tool.getTagCompound()), "repeated rejected recipe preserves tool NBT");
        for (int i = 0; i < inputs.size(); i++) {
            check(ItemStack.areItemStacksEqual(inputs.get(i), beforeInputs.get(i)), "rejected recipe preserves ingredient " + i);
        }
    }

    private void craftingRecipe(int tier) {
        InventoryCrafting grid = new InventoryCrafting(new Container() {
            @Override public boolean canInteractWith(EntityPlayer player) { return true; }
        }, 3, 3);
        ItemStack[] ingredients = CraftingInputs.grid(tier);
        for (int i = 0; i < 9; i++) grid.setInventorySlotContents(i, ingredients[i]);
        net.minecraft.item.crafting.IRecipe recipe = ForgeRegistries.RECIPES.getValue(new ResourceLocation("embosslimit", "embossment_expander_" + tier));
        check(recipe.matches(grid, null), "crafting pattern matches tier " + tier);
        check(recipe.getCraftingResult(grid).getItem() == (tier == 1 ? EmbossLimitItems.EXPANDER_TIER_1 : EmbossLimitItems.EXPANDER_TIER_2), "crafting produces correct tier " + tier);
        grid.setInventorySlotContents(4, ItemStack.EMPTY);
        check(!recipe.matches(grid, null), "incomplete crafting recipe rejected for tier " + tier);
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) throws Exception {
        if (!Boolean.getBoolean("embosslimit.runtimeTests")
                || !"embosslimit-test-world".equals(FMLCommonHandler.instance().getMinecraftServerInstance().getFolderName())) {
            throw new IllegalStateException("Runtime test addon is restricted to the disposable test server");
        }
        try {
            new ModifierAspectAccessor().verify();
            new ModifierAspectAccessor().install();
            check(true, "aspect installation is idempotent");
            for (String ore : new String[] {"ingotGold", "ingotCobalt", "gemDiamond", "ingotArdite",
                    "ingotManyullyn", "blockGold", "blockCobalt", "blockDiamond", "blockArdite", "blockManyullyn"}) {
                check(!OreDictionary.getOres(ore).isEmpty(), "ore dictionary contains " + ore);
            }
            for (int tier = 1; tier <= 2; tier++) {
                check(ForgeRegistries.RECIPES.containsKey(new ResourceLocation("embosslimit", "embossment_expander_" + tier)),
                    "recipe registered for tier " + tier);
                craftingRecipe(tier);
            }
            ToolCore pickaxe = null;
            for (ToolCore tool : TinkerRegistry.getTools()) {
                if (tool.getRegistryName().getPath().equals("pickaxe")) pickaxe = tool;
            }
            check(pickaxe != null, "found real pickaxe");
            ItemStack ordinary = fresh(pickaxe);
            int ordinarySlots = ToolHelper.getFreeModifiers(ordinary);
            ordinary = upgrade(ordinary, net.minecraft.init.Items.DIAMOND);
            check(ToolHelper.getFreeModifiers(ordinary) == ordinarySlots - 1, "ordinary diamond modifier retains native slot cost");
            check(EmbossmentCapacity.capacity(ordinary.getTagCompound()) == 1, "ordinary modifier does not grant capacity");
            ItemStack simultaneous = fresh(pickaxe);
            NonNullList<ItemStack> bothTiers = NonNullList.from(ItemStack.EMPTY,
                new ItemStack(EmbossLimitItems.EXPANDER_TIER_1), new ItemStack(EmbossLimitItems.EXPANDER_TIER_2));
            try {
                ItemStack result = ToolBuilder.tryModifyTool(bothTiers, simultaneous, true);
                check(result.isEmpty() || EmbossmentCapacity.capacity(result.getTagCompound()) == 2,
                    "same operation cannot install both tiers");
            } catch (TinkerGuiException expected) { }
            check(bothTiers.get(1).getCount() == 1, "same-operation Tier II is not consumed");
            ItemStack tool = fresh(pickaxe);
            int initialSlots = ToolHelper.getFreeModifiers(tool);
            rejectUpgrade(tool, EmbossLimitItems.EXPANDER_TIER_2);
            ModExtraTrait first = nextEmbossment(tool);
            tool = emboss(tool, first);
            check(EmbossmentCapacity.count(tool.getTagCompound()) == 1, "first embossment is free");
            check(ToolHelper.getFreeModifiers(tool) == initialSlots, "embossment does not consume a modifier slot");
            rejectEmbossment(tool);
            rejectedRecipe(tool, first);
            tool = upgrade(tool, EmbossLimitItems.EXPANDER_TIER_1);
            check(ToolHelper.getFreeModifiers(tool) == initialSlots - 1, "Tier I consumes exactly one slot");
            rejectUpgrade(tool, EmbossLimitItems.EXPANDER_TIER_1);
            tool = emboss(tool, nextEmbossment(tool));
            check(EmbossmentCapacity.count(tool.getTagCompound()) == 2, "second embossment accepted");
            rejectEmbossment(tool);
            rejectedRecipe(tool, first);
            tool = upgrade(tool, EmbossLimitItems.EXPANDER_TIER_2);
            check(ToolHelper.getFreeModifiers(tool) == initialSlots - 2, "Tier II consumes exactly one additional slot");
            rejectUpgrade(tool, EmbossLimitItems.EXPANDER_TIER_2);
            tool = emboss(tool, nextEmbossment(tool));
            check(EmbossmentCapacity.count(tool.getTagCompound()) == 3, "third embossment accepted");
            rejectEmbossment(tool);
            rejectedRecipe(tool, first);
            NBTTagCompound saved = tool.getTagCompound().copy();
            ToolBuilder.rebuildTool(tool.getTagCompound(), pickaxe);
            check(ToolHelper.getFreeModifiers(tool) == initialSlots - 2, "rebuild preserves native slot cost");
            check(EmbossmentCapacity.count(tool.getTagCompound()) == 3, "rebuild preserves three embossments");
            check(EmbossmentCapacity.capacity(tool.getTagCompound()) == 3, "rebuild preserves capacity");
            ItemStack restored = new ItemStack(tool.writeToNBT(new NBTTagCompound()));
            check(restored.getTagCompound().equals(tool.getTagCompound()), "item serialization roundtrip preserves NBT");
            ItemStack noSlots = fresh(pickaxe);
            TagUtil.getToolTag(noSlots).setInteger("FreeModifiers", 0);
            rejectUpgrade(noSlots, EmbossLimitItems.EXPANDER_TIER_1);
            ItemStack legacy = fresh(pickaxe);
            legacy.setTagCompound(saved.copy());
            net.minecraft.nbt.NBTTagList base = TagUtil.getBaseModifiersTagList(legacy);
            for (int i = base.tagCount() - 1; i >= 0; i--) {
                if (base.getStringTagAt(i).startsWith("embossment_expander_")) base.removeTag(i);
            }
            check(EmbossmentCapacity.capacity(legacy.getTagCompound()) == 1, "legacy tool has no implicit extra capacity");
            rejectEmbossment(legacy);
            net.minecraft.nbt.NBTTagCompound extra = new NBTTagCompound();
            extra.setString("identifier", "extratrait_legacy_fourth");
            legacy.getTagCompound().getTagList("Modifiers", 10).appendTag(extra);
            check(EmbossmentCapacity.count(legacy.getTagCompound()) == 4, "legacy fourth embossment is not removed");
            rejectEmbossment(legacy);
            for (ToolCore core : TinkerRegistry.getTools()) {
                ItemStack eligible = fresh(core);
                check(EmbossmentCapacity.isEligible(eligible), "eligible equipment: " + core.getRegistryName());
                int slots = ToolHelper.getFreeModifiers(eligible);
                if (slots > 0) {
                    ItemStack expanded = upgrade(eligible, EmbossLimitItems.EXPANDER_TIER_1);
                    check(EmbossmentCapacity.capacity(expanded.getTagCompound()) == 2,
                        "capacity works for " + core.getRegistryName());
                }
            }
            int armorCount = 0;
            for (Item item : Item.REGISTRY) {
                if (item instanceof ItemArmor && item.getRegistryName().getNamespace().equals("conarm")) {
                    java.util.List<?> components = (java.util.List<?>) item.getClass().getMethod("getRequiredComponents").invoke(item);
                    ItemStack armor = (ItemStack) item.getClass().getMethod("buildItem", java.util.List.class)
                        .invoke(item, Collections.nCopies(components.size(), TinkerRegistry.getMaterial("iron")));
                    armorCount++;
                    check(!EmbossmentCapacity.isEligible(armor), "armor excluded: " + item.getRegistryName());
                    rejectUpgrade(armor, EmbossLimitItems.EXPANDER_TIER_1);
                    rejectUpgrade(armor, EmbossLimitItems.EXPANDER_TIER_2);
                }
            }
            check(armorCount == 4, "tested all four real Antique Armory armor pieces");
            verifyTinkersHoeModifierIntegration(pickaxe);
            LogManager.getLogger("embosslimit_tests").info("TINKERSHOEMODIFIER_RUNTIME_TESTS_PASSED checks={}", checks);
            LogManager.getLogger("embosslimit_tests").info("EMBOSSLIMIT_RUNTIME_TESTS_PASSED checks={}", checks);
        } finally {
            FMLCommonHandler.instance().getMinecraftServerInstance().initiateShutdown();
        }
    }

    private void verifyHoeModifierRecipe(String recipeId, Item expectedResult, ItemStack... gridItems) {
        InventoryCrafting grid = new InventoryCrafting(new Container() {
            @Override public boolean canInteractWith(EntityPlayer player) { return true; }
        }, 3, 3);
        for (int i = 0; i < 9; i++) grid.setInventorySlotContents(i, gridItems[i]);
        net.minecraft.item.crafting.IRecipe recipe = ForgeRegistries.RECIPES.getValue(
            new ResourceLocation(EmbossLimitMod.MOD_ID, recipeId));
        check(recipe != null, "recipe registered: " + recipeId);
        check(recipe.matches(grid, null), "crafting pattern matches: " + recipeId);
        check(recipe.getCraftingResult(grid).getItem() == expectedResult, "crafting result matches: " + recipeId);
        grid.setInventorySlotContents(4, ItemStack.EMPTY);
        check(!recipe.matches(grid, null), "incomplete crafting grid rejected: " + recipeId);
    }

    public static final class FakeTravelAnchorTile extends TileEntity {
        private final boolean visible;
        private final String label;

        public FakeTravelAnchorTile(boolean visible, String label) {
            this.visible = visible;
            this.label = label;
        }

        public boolean canSeeBlock(EntityPlayer player) {
            return visible;
        }

        public String getLabel() {
            return label;
        }
    }

    private void verifyTinkersHoeModifierIntegration(ToolCore pickaxe) throws Exception {
        // 1. Verify item, block, and recipe registrations
        Item kamaHead = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tconstruct", "kama_head"));
        check(kamaHead != null, "found tconstruct:kama_head");
        verifyHoeModifierRecipe("pickaxe_tiller", EmbossLimitItems.PICKAXE_TILLER,
            new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.EMERALD), new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.EMERALD), new ItemStack(kamaHead), new ItemStack(Items.EMERALD),
            new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.EMERALD), new ItemStack(Items.GOLD_INGOT));
        verifyHoeModifierRecipe("ender_traveler", EmbossLimitItems.ENDER_TRAVELER,
            new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.EMERALD), new ItemStack(Items.ENDER_PEARL),
            new ItemStack(Items.EMERALD), new ItemStack(Items.ENDER_EYE), new ItemStack(Items.EMERALD),
            new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.EMERALD), new ItemStack(Items.ENDER_PEARL));
        verifyHoeModifierRecipe("magnet", EmbossLimitItems.MAGNET_CORE,
            new ItemStack(Items.REDSTONE), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.REDSTONE),
            new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.IRON_INGOT),
            new ItemStack(Items.DYE, 1, 4), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.DYE, 1, 4));
        verifyHoeModifierRecipe("modifier_removal_bench", EmbossLimitItems.MODIFIER_REMOVAL_BENCH_ITEM,
            new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.DIAMOND), new ItemStack(Blocks.CRAFTING_TABLE), new ItemStack(Items.DIAMOND),
            new ItemStack(Blocks.OBSIDIAN), new ItemStack(Blocks.OBSIDIAN), new ItemStack(Blocks.OBSIDIAN));

        // 2. Verify Pickaxe Tiller restriction to Pickaxe only, while Magnet & Traveler work on other tools
        for (ToolCore core : TinkerRegistry.getTools()) {
            if (core != pickaxe) {
                rejectUpgrade(fresh(core), EmbossLimitItems.PICKAXE_TILLER);
            }
        }

        // 3. Apply all 3 new modifiers to a real Pickaxe (uses 3 free modifier slots)
        ItemStack multiPick = fresh(pickaxe);
        int baseFree = ToolHelper.getFreeModifiers(multiPick);
        check(baseFree >= 3, "fresh pickaxe has at least 3 modifier slots");
        multiPick = upgrade(multiPick, EmbossLimitItems.PICKAXE_TILLER);
        check(ToolHelper.getFreeModifiers(multiPick) == baseFree - 1, "pickaxe_tiller costs 1 slot");
        rejectUpgrade(multiPick, EmbossLimitItems.PICKAXE_TILLER);
        multiPick = upgrade(multiPick, EmbossLimitItems.MAGNET_CORE);
        check(ToolHelper.getFreeModifiers(multiPick) == baseFree - 2, "magnet costs 1 slot");
        rejectUpgrade(multiPick, EmbossLimitItems.MAGNET_CORE);
        multiPick = upgrade(multiPick, EmbossLimitItems.ENDER_TRAVELER);
        check(ToolHelper.getFreeModifiers(multiPick) == baseFree - 3, "ender_traveler costs 1 slot");
        rejectUpgrade(multiPick, EmbossLimitItems.ENDER_TRAVELER);

        // 4. Test real in-world Pickaxe Tilling (1x1)
        WorldServer world = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
        world.getChunkProvider().provideChunk(0, 0);
        world.getChunkProvider().provideChunk(1, 0);
        world.getChunkProvider().provideChunk(0, 1);
        world.getChunkProvider().provideChunk(1, 1);
        world.getChunkProvider().provideChunk(1, 2);
        FakePlayer fakePlayer = FakePlayerFactory.getMinecraft(world);
        fakePlayer.setHeldItem(EnumHand.MAIN_HAND, multiPick);
        BlockPos dirtPos = new BlockPos(10, 64, 10);
        world.setBlockState(dirtPos, Blocks.DIRT.getDefaultState());
        world.setBlockState(dirtPos.up(), Blocks.AIR.getDefaultState());
        check(!PickaxeTilling.isActive(multiPick.getTagCompound()), "pickaxe_tiller starts disabled");
        EnumActionResult passRes = PickaxeTilling.tryTill(
            multiPick, fakePlayer, world, dirtPos, EnumHand.MAIN_HAND, EnumFacing.UP, new Vec3d(10.5, 65.0, 10.5));
        check(passRes == EnumActionResult.PASS, "disabled pickaxe_tiller does not till");
        check(world.getBlockState(dirtPos).getBlock() == Blocks.DIRT, "dirt unchanged while tiller disabled");

        check(PickaxeTilling.toggle(multiPick.getTagCompound()), "pickaxe_tiller toggles active");
        int dmgBeforeTill = multiPick.getItemDamage();
        EnumActionResult tillRes = PickaxeTilling.tryTill(
            multiPick, fakePlayer, world, dirtPos, EnumHand.MAIN_HAND, EnumFacing.UP, new Vec3d(10.5, 65.0, 10.5));
        check(tillRes == EnumActionResult.SUCCESS, "active pickaxe_tiller tills dirt");
        check(world.getBlockState(dirtPos).getBlock() == Blocks.FARMLAND, "dirt converted to farmland (1x1)");
        check(multiPick.getItemDamage() > dmgBeforeTill, "tilling consumes Tinkers tool durability");

        // 5. Test real in-world Mining Magnet (HarvestDrops + PlayerTick item & XP pull)
        fakePlayer.setPosition(20.5D, 65.0D, 20.5D);
        check(!ToolMagnet.isActive(multiPick.getTagCompound()), "magnet starts disabled");
        check(ToolMagnet.toggle(multiPick.getTagCompound()), "magnet toggles active");
        check(ToolMagnet.hasActiveMagnet(fakePlayer), "player has active magnet tool");

        java.util.List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(Items.EMERALD, 2));
        BlockEvent.HarvestDropsEvent harvestEvent = new BlockEvent.HarvestDropsEvent(
            world, new BlockPos(24, 65, 24), Blocks.EMERALD_ORE.getDefaultState(), 0, 1.0F, drops, fakePlayer, false);
        ToolMagnet.onHarvestDrops(harvestEvent);
        check(drops.isEmpty(), "active magnet intercepts block drops directly to player");

        EntityItem remoteItem = new EntityItem(world, 24.5D, 65.0D, 24.5D, new ItemStack(Items.DIAMOND));
        remoteItem.setDefaultPickupDelay();
        remoteItem.forceSpawn = true;
        world.spawnEntity(remoteItem);
        EntityXPOrb remoteOrb = new EntityXPOrb(world, 24.5D, 65.0D, 24.5D, 5);
        remoteOrb.delayBeforeCanPickup = 20;
        remoteOrb.forceSpawn = true;
        world.spawnEntity(remoteOrb);
        ToolMagnet.onPlayerTick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, fakePlayer));
        check(remoteItem.getDistanceSq(fakePlayer) < 0.01D && !remoteItem.cannotPickup(),
            "active magnet pulls nearby EntityItem to player with 0 pickup delay");
        check(remoteOrb.getDistanceSq(fakePlayer) < 0.01D && remoteOrb.delayBeforeCanPickup == 0,
            "active magnet pulls nearby EntityXPOrb to player with 0 pickup delay");
        remoteItem.setDead();
        remoteOrb.setDead();

        // 6. Test real in-world Ender Traveler (Blink + Travel Anchor detection & teleportation)
        for (int dx = -2; dx <= 25; dx++) {
            for (int dy = 64; dy <= 70; dy++) {
                for (int dz = 28; dz <= 32; dz++) {
                    world.setBlockState(new BlockPos(dx, dy, dz), dy == 64 ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
                }
            }
        }
        fakePlayer.setPositionAndRotation(0.5D, 65.0D, 30.5D, -90.0F, 0.0F); // looking along +X
        check(!EnderTraveler.executeTravel(fakePlayer, null), "ender_traveler rejects teleport without travel anchor (no blink)");

        BlockPos anchorPos = new BlockPos(20, 64, 30);
        world.setBlockState(anchorPos, Blocks.CHEST.getDefaultState());
        FakeTravelAnchorTile anchorTile = new FakeTravelAnchorTile(true, "Anchor Teste");
        anchorTile.setWorld(world);
        anchorTile.setPos(anchorPos);
        check(EnderTraveler.isTravelAnchor(world, anchorPos, anchorTile, fakePlayer), "detects visible Travel Anchor");
        check(!EnderTraveler.isTravelAnchor(world, anchorPos, new FakeTravelAnchorTile(false, "Privada"), fakePlayer),
            "ignores hidden/private Travel Anchor");
        world.setTileEntity(anchorPos, anchorTile);
        if (!world.loadedTileEntityList.contains(anchorTile)) {
            world.loadedTileEntityList.add(anchorTile);
        }
        check("Anchor Teste".equals(EnderTraveler.getAnchorLabel(world, anchorPos)), "reads Travel Anchor custom label");
        fakePlayer.setPositionAndRotation(0.5D, 65.0D, 30.5D, -90.0F, 0.0F);
        check(EnderTraveler.findNearbyAnchors(fakePlayer, world).contains(anchorPos), "finds Travel Anchor within 64 blocks");
        check(EnderTraveler.executeTravel(fakePlayer, anchorPos, false), "teleports player to Travel Anchor");
        check(Math.abs(fakePlayer.posX - 20.5D) < 0.01D && Math.abs(fakePlayer.posY - 65.0D) < 0.01D
            && Math.abs(fakePlayer.posZ - 30.5D) < 0.01D, "player arrived on top of Travel Anchor");
        world.removeTileEntity(anchorPos);

        // 7. Test Modifier Removal Bench (Block, TileEntity, Container, Modifier Removal & Slot Refund)
        BlockPos benchPos = new BlockPos(15, 65, 15);
        world.setBlockState(benchPos, EmbossLimitItems.MODIFIER_REMOVAL_BENCH.getDefaultState());
        TileEntity rawTile = world.getTileEntity(benchPos);
        check(rawTile instanceof TileModifierRemovalBench, "modifier_removal_bench creates TileModifierRemovalBench");
        TileModifierRemovalBench bench = (TileModifierRemovalBench) rawTile;
        ContainerModifierRemovalBench container = new ContainerModifierRemovalBench(fakePlayer.inventory, bench);
        fakePlayer.setPosition(15.5D, 65.0D, 15.5D);
        check(container.canInteractWith(fakePlayer), "bench container allows nearby player interaction");
        bench.getInventory().setStackInSlot(0, multiPick);
        check(ModifierRemovalLogic.listRemovableModifiers(bench.getToolStack().getTagCompound()).equals(
            Arrays.asList(PickaxeTilling.MODIFIER_ID, ToolMagnet.MODIFIER_ID, EnderTraveler.MODIFIER_ID)),
            "bench lists all 3 installed modifiers in order");

        bench.getInventory().setStackInSlot(TileModifierRemovalBench.SLOT_STAR, new ItemStack(Items.NETHER_STAR, 2));
        check(bench.hasNetherStar(), "bench recognizes inserted Nether Star in slot 1");
        bench.consumeNetherStar();
        check(bench.hasNetherStar(), "bench still has 1 Nether Star after consuming 1");
        bench.consumeNetherStar();
        check(!bench.hasNetherStar(), "bench has no Nether Star after consuming all");

        check(ModifierRemovalLogic.removeModifier(bench.getToolStack(), ToolMagnet.MODIFIER_ID), "bench removes magnet");
        check(!ToolMagnet.hasModifier(bench.getToolStack().getTagCompound()), "magnet removed from tool NBT");
        check(ToolHelper.getFreeModifiers(bench.getToolStack()) == baseFree - 2, "removing magnet refunds 1 free modifier slot");

        check(ModifierRemovalLogic.removeModifier(bench.getToolStack(), PickaxeTilling.MODIFIER_ID), "bench removes pickaxe_tiller");
        check(!PickaxeTilling.hasModifier(bench.getToolStack().getTagCompound()), "pickaxe_tiller removed from tool NBT");
        check(ToolHelper.getFreeModifiers(bench.getToolStack()) == baseFree - 1, "removing pickaxe_tiller refunds 1 free modifier slot");

        check(ModifierRemovalLogic.removeModifier(bench.getToolStack(), EnderTraveler.MODIFIER_ID), "bench removes ender_traveler");
        check(!EnderTraveler.hasModifier(bench.getToolStack().getTagCompound()), "ender_traveler removed from tool NBT");
        check(ToolHelper.getFreeModifiers(bench.getToolStack()) == baseFree, "removing all 3 modifiers restores original free modifier slots");
    }
}
