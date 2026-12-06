package br.filipe.embosslimit.client;

import br.filipe.embosslimit.tconstruct.ToolCosmeticLogic;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;
import slimeknights.tconstruct.library.client.model.BakedToolModel;

/**
 * Client-only IBakedModel wrapper around Tinkers' Construct {@link BakedToolModel}.
 * Intercepts {@link ItemOverrideList#handleItemState} when a tool carries
 * {@link ToolCosmeticLogic#VISUAL_TAG} and feeds a lightweight synthetic ItemStack
 * to the original BakedToolModel, preserving Tinkers' native sprites, perspectives,
 * bow draw animations, and avoiding any Mixin/Coremod dependency.
 */
@SideOnly(Side.CLIENT)
public final class VisualBakedToolModel implements IBakedModel {
    private final BakedToolModel delegate;
    private final VisualOverrideList overrides;

    public VisualBakedToolModel(BakedToolModel delegate) {
        this.delegate = delegate;
        this.overrides = new VisualOverrideList(delegate);
    }

    public BakedToolModel getDelegate() {
        return delegate;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        return delegate.getQuads(state, side, rand);
    }

    @Override
    public boolean isAmbientOcclusion() {
        return delegate.isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return delegate.isGui3d();
    }

    @Override
    public boolean isBuiltInRenderer() {
        return delegate.isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return delegate.getParticleTexture();
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemCameraTransforms getItemCameraTransforms() {
        return delegate.getItemCameraTransforms();
    }

    @Override
    public ItemOverrideList getOverrides() {
        return overrides;
    }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType) {
        return delegate.handlePerspective(cameraTransformType);
    }

    private static final class VisualOverrideList extends ItemOverrideList {
        private final BakedToolModel delegate;
        private final Cache<String, IBakedModel> modelCache = CacheBuilder.newBuilder()
            .maximumSize(256)
            .expireAfterAccess(5, TimeUnit.MINUTES)
            .build();

        VisualOverrideList(BakedToolModel delegate) {
            super(Collections.<ItemOverride>emptyList());
            this.delegate = delegate;
        }

        @Override
        public IBakedModel handleItemState(IBakedModel originalModel, ItemStack stack,
                @Nullable World world, @Nullable EntityLivingBase entity) {
            if (stack == null || stack.isEmpty()) {
                return delegate.getOverrides().handleItemState(delegate, stack, world, entity);
            }
            NBTTagCompound root = stack.getTagCompound();
            if (!ToolCosmeticLogic.hasVisualOverrides(root)) {
                // Fast path: zero allocations for non-customized tools.
                // Always pass delegate (the real BakedToolModel) to avoid ClassCastException.
                return delegate.getOverrides().handleItemState(delegate, stack, world, entity);
            }

            NBTTagCompound renderTag = ToolCosmeticLogic.buildRenderTag(root);
            boolean activeUse = entity != null && entity.isHandActive() && entity.getActiveItemStack() == stack;
            if (!activeUse) {
                String key = ToolCosmeticLogic.buildRenderCacheKey(renderTag);
                IBakedModel cached = modelCache.getIfPresent(key);
                if (cached != null) {
                    return cached;
                }
                ItemStack synthetic = createSyntheticStack(stack, renderTag);
                IBakedModel baked = delegate.getOverrides().handleItemState(delegate, synthetic, world, entity);
                if (baked != null) {
                    modelCache.put(key, baked);
                }
                return baked;
            }

            // Active hand animation (e.g., drawing a Tinkers Bow/Crossbow): bypass static cache.
            ItemStack synthetic = createSyntheticStack(stack, renderTag);
            return delegate.getOverrides().handleItemState(delegate, synthetic, world, entity);
        }

        private static ItemStack createSyntheticStack(ItemStack original, NBTTagCompound renderTag) {
            ItemStack synthetic = new ItemStack(original.getItem(), 1, original.getMetadata());
            synthetic.setTagCompound(renderTag);
            return synthetic;
        }
    }
}
