package pers.neige.engine.gui;

import io.papermc.paper.util.MCUtil;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pers.neige.engine.common.gui.GuiData;
import pers.neige.engine.common.gui.GuiItemData;
import pers.neige.engine.common.nbt.NbtCodec;
import static org.junit.jupiter.api.Assertions.*;

class GuiDisplayItemTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        var out = System.out;
        var err = System.err;
        try {
            Bootstrap.bootStrap();
        } finally {
            System.setOut(out);
            System.setErr(err);
        }
    }

    @Test
    void paperPreviewPreservesQuantityAndComponentsAfterTheOriginalChanges() throws IOException {
        // Exercise Paper's compressed tag format without requiring a running registry.
        var tag = new CompoundTag();
        tag.putString("id", "minecraft:diamond");
        tag.putInt("count", 7);
        var components = new CompoundTag();
        components.putString("minecraft:custom_name", "Reward");
        var lore = new ListTag();
        lore.add(StringTag.valueOf("Preview"));
        components.put("minecraft:lore", lore);
        tag.put("components", components);
        var encoded = GuiItemData.encode(MCUtil.serializeTagToBytes(tag));
        var gui = new GuiData("shop", "", 100, 100, 0, Map.of("reward", encoded), Map.of(), List.of(), null);
        var original = tag.copy();
        tag.putInt("count", 1);
        components.remove("minecraft:custom_name");

        var value = GuiData.fromNbt(NbtCodec.decode(NbtCodec.encode(gui.toNbt()))).variables().get("reward");
        try (var stream = new ByteArrayInputStream(Base64.getDecoder().decode(value))) {
            var nbt = NbtIo.readCompressed(stream, NbtAccounter.create(524288L));
            assertEquals(original, nbt);
            assertNotEquals(tag, nbt);
        }
    }
}
