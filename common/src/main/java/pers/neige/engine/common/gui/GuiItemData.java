package pers.neige.engine.common.gui;

import java.util.Base64;
import lombok.NonNull;

/** Wire limits for read-only, gzip-compressed item NBT in a GUI session variable. */
public final class GuiItemData {
    public static final int MAX_KEY = 64;
    public static final int MAX_BYTES = 12 * 1024;
    public static final int MAX_ENCODED = MAX_BYTES / 3 * 4;

    private GuiItemData() {}

    public static @NonNull String variable(Object key) {
        if (!(key instanceof String name) || name.isBlank() || name.length() > MAX_KEY
            || "slots".equals(name) || "session".equals(name) || "update-sequence".equals(name)) {
            throw new IllegalArgumentException("stack-variable requires a non-reserved GUI variable name (1–64 characters)");
        }
        return name;
    }

    public static @NonNull String encode(@NonNull byte[] compressed) {
        if (compressed.length > MAX_BYTES) throw new IllegalArgumentException("Display item exceeds 12 KiB");
        return Base64.getEncoder().encodeToString(compressed);
    }
}
