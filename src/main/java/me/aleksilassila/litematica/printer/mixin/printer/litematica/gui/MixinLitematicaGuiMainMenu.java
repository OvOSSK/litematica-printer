package me.aleksilassila.litematica.printer.mixin.printer.litematica.gui;

import fi.dy.masa.litematica.gui.GuiMainMenu;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import net.minecraft.client.gui.GuiGraphics;
import me.aleksilassila.litematica.printer.gui.ButtonListenerChangeMenu;
import me.aleksilassila.litematica.printer.gui.ButtonType;
import me.aleksilassila.litematica.printer.gui.MainMenuButtonPosition;
import me.aleksilassila.litematica.printer.mixin.printer.malilib.GuiBaseAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Rectangle;
import java.util.List;
import java.util.stream.Stream;

@Mixin(value = GuiMainMenu.class, remap = false)
public abstract class MixinLitematicaGuiMainMenu extends GuiBase {
    @Unique private ButtonGeneric litematicaPrinter$button;
    @Unique private int litematicaPrinter$widgetCount;

    @Invoker(remap = false)
    public abstract int callGetButtonWidth();

    @Inject(method = "initGui", at = @At("RETURN"), remap = false)
    private void litematicaPrinter$initButton(CallbackInfo ci) {
        ButtonType type = ButtonType.PRINTER_SETTINGS;
        this.litematicaPrinter$button = addButton(
                new ButtonGeneric(0, 0, callGetButtonWidth(), MainMenuButtonPosition.HEIGHT, type.getDisplayName()),
                new ButtonListenerChangeMenu(type, this));
        this.litematicaPrinter$widgetCount = 0;
        litematicaPrinter$positionButton();
    }

    @Override
    protected void drawWidgets(int mouseX, int mouseY, GuiGraphics ctx) {
        litematicaPrinter$positionButton();
        super.drawWidgets(mouseX, mouseY, ctx);
    }

    @Override
    public boolean onMouseClicked(int mouseX, int mouseY, int button) {
        litematicaPrinter$positionButton();
        return super.onMouseClicked(mouseX, mouseY, button);
    }

    @Unique
    private void litematicaPrinter$positionButton() {
        ButtonGeneric button = this.litematicaPrinter$button;
        if (button == null) return;
        // Other addons can register their buttons after our initGui injection.
        GuiBaseAccessor gui = (GuiBaseAccessor) this;
        List<WidgetBase> widgets = gui.litematicaPrinter$getWidgets();
        var buttons = gui.litematicaPrinter$getButtons();
        int count = widgets.size() + buttons.size();
        if (count == this.litematicaPrinter$widgetCount) return;
        this.litematicaPrinter$widgetCount = count;

        List<Rectangle> occupied = Stream.concat(widgets.stream(), buttons.stream())
                .filter(widget -> widget != button)
                .map(widget -> new Rectangle(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()))
                .toList();
        var slot = MainMenuButtonPosition.find(button.getWidth(), this.width, this.height, occupied);
        button.setPosition(slot.x(), slot.y());
    }
}
