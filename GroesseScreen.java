package de.itemgroesse;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GroesseScreen extends Screen {
    public GroesseScreen() {
        super(Component.translatable("itemgroesse.menu"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 40;
        addRenderableWidget(new StringWidget(x, y, 200, 20, title, font));
        addRenderableWidget(new Slider(x, y + 25));
        addRenderableWidget(Button.builder(Component.translatable("key.itemgroesse.reset"), b -> {
            ItemGroesse.scale = 1.0F;
            rebuildWidgets();
        }).bounds(x, y + 50, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x, y + 75, 200, 20).build());
    }

    @Override
    public void removed() {
        ItemGroesse.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // Regler von 25 % (0.0) bis 500 % (1.0)
    private static class Slider extends AbstractSliderButton {
        Slider(int x, int y) {
            super(x, y, 200, 20, Component.empty(), (ItemGroesse.scale - 0.25) / 4.75);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("itemgroesse.scale", Math.round(ItemGroesse.scale * 100)));
        }

        @Override
        protected void applyValue() {
            ItemGroesse.scale = (float) (0.25 + value * 4.75);
        }
    }
}
