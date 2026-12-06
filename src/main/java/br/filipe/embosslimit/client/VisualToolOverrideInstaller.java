package br.filipe.embosslimit.client;

import br.filipe.embosslimit.EmbossLimitMod;
import br.filipe.embosslimit.tconstruct.ToolCosmeticLogic;
import java.lang.reflect.Field;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.tconstruct.library.client.model.BakedBowModel;
import slimeknights.tconstruct.library.client.model.BakedToolModel;

/**
 * Installs visual cosmetic subclasses into Tinkers' Construct static override singletons:
 * {@code BakedToolModel$ToolItemOverrideList.INSTANCE} and
 * {@code BakedBowModel$BowItemOverrideList.INSTANCE}.
 *
 * <p>Hooking the static {@code INSTANCE} fields directly guarantees compatibility with both
 * standard Forge model baking and lazy/dynamic resource loaders (such as VintageFix),
 * without wrapping IBakedModel instances and without Mixins or Coremods.
 */
@SideOnly(Side.CLIENT)
public final class VisualToolOverrideInstaller {
    private static final Logger LOG = LogManager.getLogger(EmbossLimitMod.MOD_ID);

    private VisualToolOverrideInstaller() { }

    public static void install() {
        installField(
            ToolModelScope.VisualToolOverrideList.class.getSuperclass(),
            ToolModelScope.VisualToolOverrideList.class,
            new ToolModelScope.VisualToolOverrideList());
        installField(
            BowModelScope.VisualBowOverrideList.class.getSuperclass(),
            BowModelScope.VisualBowOverrideList.class,
            new BowModelScope.VisualBowOverrideList());
    }

    private static void installField(Class<?> ownerClass, Class<?> expectedType, Object replacement) {
        try {
            Field instanceField = ownerClass.getDeclaredField("INSTANCE");
            instanceField.setAccessible(true);
            Object current = instanceField.get(null);
            if (expectedType.isInstance(current)) {
                return;
            }
            instanceField.set(null, replacement);
            LOG.info("Installed visual cosmetic override handler on {}.INSTANCE", ownerClass.getSimpleName());
        } catch (Throwable t) {
            LOG.error("Failed to install visual cosmetic override handler on {}", ownerClass.getName(), t);
        }
    }

    static ItemStack toVisualStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return stack;
        }
        NBTTagCompound root = stack.getTagCompound();
        if (!ToolCosmeticLogic.hasVisualOverrides(root)) {
            return stack;
        }
        ItemStack visual = new ItemStack(stack.getItem(), stack.getCount(), stack.getMetadata());
        visual.setTagCompound(ToolCosmeticLogic.buildRenderTag(root));
        return visual;
    }

    /** Never instantiated; grants JLS protected access to BakedToolModel.ToolItemOverrideList. */
    private abstract static class ToolModelScope extends BakedToolModel {
        private ToolModelScope() {
            super(null, null, null, null, null, null);
        }

        static final class VisualToolOverrideList extends ToolItemOverrideList {
            VisualToolOverrideList() {
                super();
            }

            @Override
            public IBakedModel handleItemState(IBakedModel originalModel, ItemStack stack,
                    @Nullable World world, @Nullable EntityLivingBase entity) {
                return super.handleItemState(originalModel, toVisualStack(stack), world, entity);
            }
        }
    }

    /** Never instantiated; grants JLS protected access to BakedBowModel.BowItemOverrideList. */
    private abstract static class BowModelScope extends BakedBowModel {
        private BowModelScope() {
            super(null, null, null, null, null, null, null);
        }

        static final class VisualBowOverrideList extends BowItemOverrideList {
            VisualBowOverrideList() {
                super();
            }

            @Override
            public IBakedModel handleItemState(IBakedModel originalModel, ItemStack stack,
                    @Nullable World world, @Nullable EntityLivingBase entity) {
                return super.handleItemState(originalModel, toVisualStack(stack), world, entity);
            }
        }
    }
}
