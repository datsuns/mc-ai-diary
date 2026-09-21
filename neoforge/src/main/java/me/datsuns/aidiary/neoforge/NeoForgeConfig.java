package me.datsuns.aidiary.neoforge;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NeoForgeConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    private static final ConfigValues CLIENT_VALUES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CLIENT_VALUES = new ConfigValues(builder);
        CLIENT_SPEC = builder.build();
    }

    private NeoForgeConfig() {
    }

    public static String getGeminiApiKey() {
        return CLIENT_VALUES.geminiApiKey.get();
    }

    public static void setGeminiApiKey(String key) {
        CLIENT_VALUES.geminiApiKey.set(key);
        CLIENT_SPEC.save();
    }

    public static boolean getGiveDiaryBook() {
        return CLIENT_VALUES.giveDiaryBook.get();
    }

    public static void setGiveDiaryBook(boolean value) {
        CLIENT_VALUES.giveDiaryBook.set(value);
        CLIENT_SPEC.save();
    }

    private static final class ConfigValues {
        private final ModConfigSpec.ConfigValue<String> geminiApiKey;
        private final ModConfigSpec.BooleanValue giveDiaryBook;

        ConfigValues(ModConfigSpec.Builder builder) {
            this.geminiApiKey = builder
                    .comment("Gemini API key used to generate diary entries.")
                    .define("GeminiApikey", "");
            this.giveDiaryBook = builder
                    .comment("Whether to automatically give the diary book item in singleplayer.")
                    .define("giveDiaryBook", false);
        }
    }
}
