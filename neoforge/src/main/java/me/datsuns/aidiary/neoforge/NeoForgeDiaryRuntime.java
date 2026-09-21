package me.datsuns.aidiary.neoforge;

import me.datsuns.aidiary.DiaryGenerator;
import me.datsuns.aidiary.ModConstants;
import me.datsuns.aidiary.Stats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class NeoForgeDiaryRuntime {
    private static final NeoForgeDiaryRuntime INSTANCE = new NeoForgeDiaryRuntime();

    private final Stats stats = new Stats();
    private DiaryGenerator diaryGenerator = new DiaryGenerator("");
    private long currentDay = -1;
    private boolean hasPreviousPosition;
    private Vec3 previousPosition = Vec3.ZERO;
    private CompletableFuture<String> pendingDiary;
    private boolean registered;

    private NeoForgeDiaryRuntime() {
    }

    public static NeoForgeDiaryRuntime getInstance() {
        return INSTANCE;
    }

    public void initialize(String apiKey) {
        this.diaryGenerator = new DiaryGenerator(apiKey);
        if (!this.registered) {
            NeoForge.EVENT_BUS.register(this);
            this.registered = true;
        }
    }

    public void updateApiKey(String apiKey) {
        this.diaryGenerator = new DiaryGenerator(apiKey);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        trackMovement(player);
        trackBiome(player);

        long day = player.level().getOverworldClockTime() / ModConstants.TICKS_PER_DAY;
        if (this.currentDay == -1) {
            this.currentDay = day;
            return;
        }
        if (day != this.currentDay) {
            this.currentDay = day;
            Stats.Snapshot snapshot = this.stats.snapshot();
            this.stats.reset();
            triggerDiaryGeneration(day, snapshot);
        }
    }

    private void trackMovement(LocalPlayer player) {
        Vec3 current = player.position();
        if (!this.hasPreviousPosition) {
            this.previousPosition = current;
            this.hasPreviousPosition = true;
            return;
        }
        this.stats.addDistance(current.distanceTo(this.previousPosition));
        this.previousPosition = current;
    }

    private void trackBiome(LocalPlayer player) {
        player.level().getBiome(player.blockPosition()).unwrapKey().ifPresent(key -> {
            this.stats.addVisitedBiome(key.toString());
        });
    }

    private void triggerDiaryGeneration(long day, Stats.Snapshot snapshot) {
        if (!this.diaryGenerator.hasApiKey()) {
            ModConstants.LOGGER.error("Gemini API key is not set");
            return;
        }
        if (this.pendingDiary != null && !this.pendingDiary.isDone()) {
            ModConstants.LOGGER.warn("Diary generation already running, skipping day {}", day);
            return;
        }
        String languageLabel = Component.translatable("diary.text.language").getString();
        this.pendingDiary = this.diaryGenerator.requestDiary(day, snapshot, languageLabel);
        this.pendingDiary.whenComplete((text, throwable) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (throwable != null) {
                minecraft.execute(() -> {
                    this.pendingDiary = null;
                    notifyFailure(throwable.getCause() != null ? throwable.getCause().getMessage() : throwable.getMessage());
                });
                return;
            }
            minecraft.execute(() -> {
                this.pendingDiary = null;
                deliverDiary(day, text);
            });
        });
    }

    private void deliverDiary(long day, String diaryText) {
        if (diaryText == null || diaryText.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();

        // 日記履歴を保存
        me.datsuns.aidiary.DiaryStorage.saveEntry(
                me.datsuns.aidiary.client.DiaryBookHelper.getHistoryPath(minecraft),
                new me.datsuns.aidiary.DiaryEntry(day, System.currentTimeMillis(), diaryText)
        );

        // 設定がONかつシングルプレイ時、インベントリに日記本がなければ自動配布
        if (NeoForgeConfig.getGiveDiaryBook()) {
            me.datsuns.aidiary.client.DiaryBookHelper.ensureBookInInventory(minecraft);
        }

        if (minecraft.player == null) {
            return;
        }
        for (String chunk : this.diaryGenerator.chunkForChat(diaryText)) {
            minecraft.player.sendSystemMessage(Component.literal(chunk));
        }
        minecraft.player.sendSystemMessage(me.datsuns.aidiary.client.DiaryBookHelper.createOpenDiaryButton());
    }

    @SubscribeEvent
    public void onRightClickItem(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (me.datsuns.aidiary.client.DiaryBookHelper.isDiaryBook(event.getItemStack())) {
            if (event.getLevel().isClientSide()) {
                me.datsuns.aidiary.client.DiaryBookHelper.openDiaryScreen(Minecraft.getInstance());
            }
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRegisterClientCommands(net.neoforged.neoforge.client.event.RegisterClientCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("aidiary")
                .then(net.minecraft.commands.Commands.literal("open")
                        .executes(context -> {
                            Minecraft.getInstance().execute(() -> {
                                me.datsuns.aidiary.client.DiaryBookHelper.openDiaryScreen(Minecraft.getInstance());
                            });
                            return 1;
                        })));
    }

    private void notifyFailure(String reason) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        String message = reason == null ? "Gemini request failed." : reason;
        minecraft.player.sendSystemMessage(Component.literal("[AI Diary] " + message));
    }
}