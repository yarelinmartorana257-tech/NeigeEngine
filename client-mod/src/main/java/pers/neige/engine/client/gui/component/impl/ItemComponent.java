package pers.neige.engine.client.gui.component.impl;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pers.neige.engine.client.action.ActionManager;
import pers.neige.engine.client.action.ScriptRuntime;
import pers.neige.engine.client.gui.component.GuiBounds;
import pers.neige.engine.client.gui.component.GuiComponent;
import pers.neige.engine.client.gui.component.GuiComponentContext;
import lombok.NonNull;

public final class ItemComponent extends GuiComponent {
    private final boolean tooltipItem;
    private final @NonNull String stackVariable;

    public ItemComponent(@NonNull JsonObject object, @NonNull ScriptRuntime runtime, @NonNull ActionManager actions) {
        super(object, runtime, actions);
        tooltipItem = "<tooltip-item>".equals(jsonValue(object, "item", null));
        stackVariable = jsonValue(object, "stack-variable", null) instanceof String key ? key : "";
    }

    public @NonNull String stackVariable() { return stackVariable; }

    @Override
    public void render(@NonNull GuiComponentContext context, @NonNull GuiGraphicsExtractor graphics,
                       @NonNull GuiBounds bounds,
                       int mouseX, int mouseY) {
        if (!stackVariable.isEmpty() && context.drawDisplayItem(graphics, bounds, stackVariable)) return;
        if (tooltipItem) context.drawTooltipItem(graphics, bounds, item(context), count(context));
        else context.drawItem(graphics, bounds, item(context), count(context));
    }

    @Override
    public boolean isInteractive() {
        return true;
    }
}
