package pers.neige.engine.common;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pers.neige.engine.common.gui.GuiComponentData;
import pers.neige.engine.common.gui.GuiItemData;
import pers.neige.engine.common.nbt.NbtCodec;
import static org.junit.jupiter.api.Assertions.*;

class GuiItemDataTest {
    @Test
    void itemReferencesAVariableWithoutBindingAnInventorySlot() throws Exception {
        var wire = new GuiComponentData("preview", "", "item",
            Map.of("stack-variable", GuiItemData.variable("reward"), "item", "minecraft:paper", "count", 3), Map.of());
        var data = GuiComponentData.fromNbt(NbtCodec.decode(NbtCodec.encode(wire.toNbt())));
        assertEquals("reward", data.value("stack-variable"));
        assertEquals("minecraft:paper", data.value("item"));
        assertEquals(3, data.value("count"));
        assertEquals("", data.value("identifier"));
    }

    @Test
    void rejectsReservedOrInvalidKeys() {
        assertEquals("x".repeat(64), GuiItemData.variable("x".repeat(64)));
        for (Object key : List.of("slots", "session", "update-sequence", "", " ", "x".repeat(65), 42)) {
            assertThrows(IllegalArgumentException.class, () -> GuiItemData.variable(key));
        }
    }

    @Test
    void byteLimitMatchesExistingClientDecoder() {
        byte[] item = new byte[12288];
        item[0] = 31;
        item[1] = (byte) 139;
        String value = GuiItemData.encode(item);
        assertEquals(16384, value.length());
        assertEquals(GuiItemData.MAX_ENCODED, value.length());
        assertArrayEquals(item, Base64.getDecoder().decode(value));
        assertThrows(IllegalArgumentException.class, () -> GuiItemData.encode(new byte[12289]));
    }
}
