package net.pochi.pochimod.attachment;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.bestiary.BestiaryData;
import net.pochi.pochimod.eco.mc.EcoData;
import net.pochi.pochimod.ferm.SoilData;
import net.pochi.pochimod.nutrition.PlayerVitalData;

public class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PochiMod.MOD_ID);

    /**
     * プレイヤーのバイタルデータ（栄養・水分）
     * 死んだときは引き継がず、初期値に戻る（エンドから戻るときは引き継ぐ）
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerVitalData>> PLAYER_VITAL =
            ATTACHMENT_TYPES.register("vital_data",
                    () -> AttachmentType.serializable(PlayerVitalData::new).build());

    /**
     * チャンクの土壌データ（農業システム）
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SoilData>> SOIL_DATA =
            ATTACHMENT_TYPES.register("soil_data",
                    () -> AttachmentType.serializable(SoilData::new).build());

    /**
     * プレイヤーの動物図鑑（登録した動物）
     * 死んでも消えない。持ち主のクライアントにだけ同期する（変えたら player.syncData で送る）
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BestiaryData>> BESTIARY =
            ATTACHMENT_TYPES.register("bestiary",
                    () -> AttachmentType.serializable(BestiaryData::new)
                            .copyOnDeath()
                            .sync((holder, to) -> holder == to, BestiaryData.STREAM_CODEC)
                            .build());

    /**
     * 生態系の AI で動く動物の頭の中身（性格・順位・欲求）。新しい AI で動いた個体にだけ付く
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EcoData>> ECO_MIND =
            ATTACHMENT_TYPES.register("eco_mind",
                    () -> AttachmentType.serializable(EcoData::new).build());

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
