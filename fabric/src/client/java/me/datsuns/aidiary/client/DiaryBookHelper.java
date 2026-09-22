package me.datsuns.aidiary.client;

import me.datsuns.aidiary.DiaryEntry;
import me.datsuns.aidiary.DiaryStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class DiaryBookHelper {
    public static final String BOOK_TITLE = "AI Diary";

    private DiaryBookHelper() {
    }

    public static Path getHistoryPath(Minecraft client) {
        Path gameDir = client.gameDirectory.toPath();
        if (client.getSingleplayerServer() != null) {
            Path worldDir = client.getSingleplayerServer().getWorldPath(LevelResource.ROOT);
            return worldDir.resolve("aidiary").resolve("history.json");
        } else if (client.getCurrentServer() != null) {
            ServerData serverData = client.getCurrentServer();
            String name = serverData.name != null ? serverData.name : "Server";
            String ip = serverData.ip != null ? serverData.ip : "unknown";
            String sanitized = sanitizeFileName(name + "_" + ip);
            return gameDir.resolve("aidiary").resolve("servers").resolve(sanitized).resolve("history.json");
        } else {
            return gameDir.resolve("aidiary").resolve("default").resolve("history.json");
        }
    }

    public static boolean isDiaryBook(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.WRITTEN_BOOK)) {
            return false;
        }
        WrittenBookContent content = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (content != null && BOOK_TITLE.equals(content.title().raw())) {
            return true;
        }
        return BOOK_TITLE.equals(stack.getHoverName().getString());
    }

    public static ItemStack createDiaryBook() {
        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(BOOK_TITLE).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough(BOOK_TITLE),
                "Gemini AI",
                0,
                List.of(Filterable.passThrough(Component.literal("AI Diary\n\nRight-click to view generated diaries."))),
                true
        ));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
                Component.literal("Right-click to read your adventure diary").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        )));
        return stack;
    }

    public static final int BOOK_PAGE_WIDTH = 114;
    public static final int MAX_BODY_LINES_PER_PAGE = 11;

    public static void ensureBookInInventory(Minecraft client) {
        net.minecraft.server.MinecraftServer server = client.getSingleplayerServer();
        if (server == null || client.player == null) {
            return;
        }
        java.util.UUID uuid = client.player.getUUID();
        server.execute(() -> {
            net.minecraft.server.level.ServerPlayer serverPlayer = server.getPlayerList().getPlayer(uuid);
            if (serverPlayer == null) {
                return;
            }
            int size = serverPlayer.getInventory().getContainerSize();
            for (int i = 0; i < size; i++) {
                ItemStack item = serverPlayer.getInventory().getItem(i);
                if (isDiaryBook(item)) {
                    return;
                }
            }
            serverPlayer.getInventory().add(createDiaryBook());
            serverPlayer.inventoryMenu.broadcastChanges();
        });
    }

    public static void openDiaryScreen(Minecraft client) {
        Path path = getHistoryPath(client);
        List<DiaryEntry> entries = DiaryStorage.loadEntries(path);

        List<Component> pages = new ArrayList<>();
        if (entries.isEmpty()) {
            pages.add(Component.literal("=== AI Diary ===\n\nまだ日記が記録されていません。\n(No diary recorded yet.)")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            for (DiaryEntry entry : entries) {
                pages.addAll(createPagesForEntry(client, entry));
            }
        }

        BookViewScreen.BookAccess access = new BookViewScreen.BookAccess(pages);
        DiaryBookViewScreen screen = new DiaryBookViewScreen(access, pages.size() - 1);
        client.gui.setScreen(screen);
    }

    private static List<Component> createPagesForEntry(Minecraft client, DiaryEntry entry) {
        List<Component> entryPages = new ArrayList<>();
        List<String> wrappedLines = wrapText(client, entry.getText(), BOOK_PAGE_WIDTH);

        if (wrappedLines.isEmpty()) {
            entryPages.add(Component.literal("--- Day " + entry.getDay() + " ---\n\n(No content)").withStyle(ChatFormatting.BLACK));
            return entryPages;
        }

        int totalPages = (wrappedLines.size() + MAX_BODY_LINES_PER_PAGE - 1) / MAX_BODY_LINES_PER_PAGE;
        for (int p = 0; p < totalPages; p++) {
            int start = p * MAX_BODY_LINES_PER_PAGE;
            int end = Math.min(start + MAX_BODY_LINES_PER_PAGE, wrappedLines.size());

            StringBuilder sb = new StringBuilder();
            if (totalPages == 1) {
                sb.append("--- Day ").append(entry.getDay()).append(" ---\n\n");
            } else {
                sb.append("--- Day ").append(entry.getDay()).append(" (").append(p + 1).append("/").append(totalPages).append(") ---\n\n");
            }
            for (int lineIdx = start; lineIdx < end; lineIdx++) {
                sb.append(wrappedLines.get(lineIdx));
                if (lineIdx < end - 1) {
                    sb.append("\n");
                }
            }
            entryPages.add(Component.literal(sb.toString()).withStyle(ChatFormatting.BLACK));
        }
        return entryPages;
    }

    private static List<String> wrapText(Minecraft client, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        String[] paragraphs = text.split("\r?\n");
        for (String para : paragraphs) {
            if (para.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder cur = new StringBuilder();
            for (int i = 0; i < para.length(); i++) {
                char c = para.charAt(i);
                String test = cur.toString() + c;
                if (client.font.width(test) > maxWidth) {
                    lines.add(cur.toString());
                    cur = new StringBuilder().append(c);
                } else {
                    cur.append(c);
                }
            }
            if (cur.length() > 0) {
                lines.add(cur.toString());
            }
        }
        return lines;
    }

    public static class DiaryBookViewScreen extends BookViewScreen {
        private final int initialPage;

        public DiaryBookViewScreen(BookAccess access, int initialPage) {
            super(access);
            this.initialPage = initialPage;
        }

        @Override
        protected void init() {
            super.init();
            if (this.initialPage > 0) {
                this.setPage(this.initialPage);
            }
        }
    }

    public static Component createOpenDiaryButton() {
        return Component.translatable("aidiary.chat.open_diary")
                .withStyle(style -> style
                        .withColor(ChatFormatting.GOLD)
                        .withUnderlined(true)
                        .withClickEvent(new ClickEvent.RunCommand("/aidiary open")));
    }

    private static String sanitizeFileName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|\\s]", "_");
    }
}
