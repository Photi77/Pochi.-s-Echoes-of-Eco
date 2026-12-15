package net.pochi.pochimod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.layer.ModModelLayers;
import net.pochi.pochimod.entity.custom.Chameleon;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * カメレオン。体の上に、直下のブロックの上の面のテクスチャ（草や葉はバイオームの色付き）を半透明で重ねる。
 * 直下のブロックが変わると、前の模様が 1 秒で薄れてから、新しい模様が 2 秒で濃くなる。
 * 見た目だけの処理なので、すべてクライアントで行う（サーバーは何も送らない）。
 */
public class ChameleonRenderer extends SimpleMobRenderer<Chameleon, ChameleonModel> {
    /** 重ねる模様の一番濃いとき（1 にするとカメレオンの模様と目が見えなくなる） */
    private static final float MAX_CAMO = 0.92F;
    /** 1 tick に濃くなる・薄れる量 */
    private static final float FADE_IN = MAX_CAMO / 40, FADE_OUT = MAX_CAMO / 20;

    public ChameleonRenderer(EntityRendererProvider.Context context) {
        super(context, ModModelLayers.CHAMELEON_LAYER, ChameleonModel::new,
                Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/chameleon.png"), 0.4F, 0.3F);
        this.addLayer(new CamoLayer(this));
    }

    public static class State extends FlyPose.State {
        @Nullable Identifier camoTexture;
        int camoColor = 0xFFFFFF;
        float camoAlpha;
        /** 舌を伸ばしている長さ（ブロック） */
        float tongue;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Chameleon entity, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (entity.tickCount != entity.camoTick) {
            entity.camoTick = entity.tickCount;
            updateCamo(entity);
        }
        if (state instanceof State s) {
            s.camoTexture = entity.camoTexture;
            s.camoColor = entity.camoColor;
            s.camoAlpha = entity.camoAmount;
            s.tongue = entity.getTongueExtension(partialTick) * entity.tongueLength;
        }
    }

    /** 1 tick に 1 回：直下のブロックを見て、模様を入れ替えたり濃くしたりする */
    private static void updateCamo(Chameleon entity) {
        if (!(entity.level() instanceof ClientLevel level)) {
            return;
        }
        BlockPos below = entity.getBlockPosBelowThatAffectsMyMovement();
        BlockState state = level.getBlockState(below);
        if (!state.isAir() && state != entity.camoBlock) {
            entity.camoBlock = state;
            Identifier texture = topTexture(state);
            int color = tint(state, level, below);
            if (entity.camoTexture == null) {
                entity.camoTexture = texture;
                entity.camoColor = color;
            } else if (!texture.equals(entity.camoTexture) || color != entity.camoColor) {
                entity.camoNextTexture = texture;
                entity.camoNextColor = color;
            }
        }
        if (entity.camoNextTexture != null) {
            entity.camoAmount -= FADE_OUT;
            if (entity.camoAmount <= 0) {
                entity.camoAmount = 0;
                entity.camoTexture = entity.camoNextTexture;
                entity.camoColor = entity.camoNextColor;
                entity.camoNextTexture = null;
            }
        } else if (entity.camoTexture != null) {
            entity.camoAmount = Math.min(MAX_CAMO, entity.camoAmount + FADE_IN);
        }
    }

    /** ブロックの上の面のテクスチャ（上の面が無いモデルは、壊したときの粒のテクスチャ） */
    private static Identifier topTexture(BlockState state) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        TextureAtlasSprite sprite = null;
        for (BlockStateModelPart part : parts) {
            List<BakedQuad> up = part.getQuads(Direction.UP);
            if (!up.isEmpty()) {
                sprite = up.getFirst().materialInfo().sprite();
                break;
            }
        }
        if (sprite == null) {
            sprite = model.particleMaterial().sprite();
        }
        Identifier name = sprite.contents().name();
        return Identifier.fromNamespaceAndPath(name.getNamespace(), "textures/" + name.getPath() + ".png");
    }

    /** 草や葉のように、バイオームで色の変わるブロックの色（変わらないものは白） */
    private static int tint(BlockState state, ClientLevel level, BlockPos pos) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        for (BlockStateModelPart part : parts) {
            for (BakedQuad quad : part.getQuads(Direction.UP)) {
                int index = quad.materialInfo().tintIndex();
                if (index >= 0) {
                    BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(state, index);
                    return source == null ? 0xFFFFFF : source.colorInWorld(state, level, pos) & 0xFFFFFF;
                }
            }
        }
        return 0xFFFFFF;
    }

    /** 体の模型をもう一度、ブロックのテクスチャで半透明に描く */
    private static class CamoLayer extends RenderLayer<LivingEntityRenderState, ChameleonModel> {
        CamoLayer(RenderLayerParent<LivingEntityRenderState, ChameleonModel> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, LivingEntityRenderState state, float yRot, float xRot) {
            // 舌を伸ばしている一瞬は、模様を重ねない（舌に模様がかぶって見えなくなるので）
            if (!(state instanceof State s) || s.camoTexture == null || s.camoAlpha < 0.01F || state.isInvisible || s.tongue > 0.02F) {
                return;
            }
            collector.order(1).submitModel(this.getParentModel(), state, poseStack, RenderTypes.entityTranslucent(s.camoTexture), light,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), ARGB.color(s.camoAlpha, s.camoColor), null, state.outlineColor);
        }
    }
}
