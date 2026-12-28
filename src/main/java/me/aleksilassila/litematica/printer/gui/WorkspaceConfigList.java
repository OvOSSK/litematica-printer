package me.aleksilassila.litematica.printer.gui;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigBoolean;
import fi.dy.masa.malilib.config.IConfigInteger;
import fi.dy.masa.malilib.config.IConfigOptionList;
import fi.dy.masa.malilib.config.IConfigResettable;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBar;
import fi.dy.masa.malilib.gui.widgets.WidgetBase;
import fi.dy.masa.malilib.gui.widgets.WidgetHoverInfo;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ConfigButtonBoolean;
import fi.dy.masa.malilib.gui.button.ConfigButtonKeybind;
import fi.dy.masa.malilib.gui.button.ConfigButtonOptionList;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import net.minecraft.client.gui.GuiGraphics;
import fi.dy.masa.malilib.util.StringUtils;
import me.aleksilassila.litematica.printer.I18n;
import me.aleksilassila.litematica.printer.utils.PinYinSearchUtils;
import net.minecraft.client.gui.navigation.ScreenRectangle;


import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;

/** Native MaLiLib editors in a grouped list, with a search spanning all pages. */
final class WorkspaceConfigList extends WidgetListConfigOptions {
    private final boolean workspace;

    WorkspaceConfigList(int x, int y, int width, int height, int configWidth, ConfigUi parent, boolean workspace) {
        super(x, y, width, height, configWidth, 0, false, parent);
        this.workspace = workspace;
        if (workspace) {
            WorkspaceLayout layout = parent.workspaceLayout();
            this.widgetSearchBar = new SearchBar(layout.searchX(), 5, layout.searchWidth());
            this.browserEntriesOffsetY = 0;
            this.browserEntryHeight = height < 150 ? 22 : 25;
        }
    }

    void setSearchText(String text) {
        ((SearchBar) this.widgetSearchBar).setText(text);
        this.refreshEntries();
        this.resetScrollbarPosition();
    }

    @Override
    protected void reCreateListEntryWidgets() {
        // Scroll/search discards row controls too, not just page changes.
        ((ConfigUi) this.parent).prepareListRebuild(this);
        super.reCreateListEntryWidgets();
    }

    @Override
    protected Collection<ConfigOptionWrapper> getAllEntries() {
        return this.workspace && this.hasFilter()
                ? ConfigOptionWrapper.createFor(WorkspaceConfigModel.allVisibleConfigs())
                : this.parent.getConfigs();
    }

    @Override
    protected List<String> getEntryStringsForFilter(ConfigOptionWrapper entry) {
        List<String> strings = new ArrayList<>(super.getEntryStringsForFilter(entry));
        IConfigBase config = entry.getConfig();
        if (config != null) {
            strings.addAll(PinYinSearchUtils.getPinYin(config.getConfigGuiDisplayName()));
        }
        return strings;
    }

    @Override
    protected void addFilteredContents(Collection<ConfigOptionWrapper> entries) {
        if (!this.workspace) {
            super.addFilteredContents(entries);
            return;
        }
        Set<IConfigBase> added = new LinkedHashSet<>();
        for (ConfigUi.Tab tab : ConfigUi.Tab.values()) {
            List<ConfigOptionWrapper> matches = entries.stream().filter(entry -> entry.getConfig() != null
                    && tab.getConfigs().contains(entry.getConfig())
                    && this.entryMatchesFilter(entry, this.getFilterText())
                    && added.add(entry.getConfig())).toList();
            if (!matches.isEmpty()) {
                this.listContents.add(new ConfigOptionWrapper(tab.getName()));
                this.listContents.addAll(matches);
            }
        }
    }

    @Override
    public void drawContents(GuiGraphics ctx, int mouseX, int mouseY, float partialTicks) {
        super.drawContents(ctx, mouseX, mouseY, partialTicks);
        if (this.hasFilter() && this.listContents.isEmpty()) {
            ConfigUi.drawText(ctx, this, ConfigUi.fitText(ConfigUi.text("no_results"), this.browserEntryWidth,
                    this::getStringWidth), this.posX + 4, this.posY + this.browserEntriesOffsetY + 8, 0xFFB3B3BA);
        }
    }

    @Override
    public int getMaxNameLengthWrapped(List<ConfigOptionWrapper> entries) {
        int resetWidth = this.getStringWidth(StringUtils.translate("malilib.gui.button.reset.caps")) + 10;
        int available = this.browserEntryWidth - this.configWidth - resetWidth - 14;
        return Math.max(16, this.workspace ? available : Math.min(super.getMaxNameLengthWrapped(entries), available));
    }

    @Override
    protected WidgetConfigOption createListEntryWidget(int x, int y, int index, boolean odd, ConfigOptionWrapper wrapper) {
        return new OptionRow(x, y, this.browserEntryWidth, this.browserEntryHeight,
                this.maxLabelWidth, this.configWidth, wrapper, index, this);
    }

    private static final class SearchBar extends WidgetSearchBar {
        SearchBar(int x, int y, int width) {
            super(x, y, width, 16, 0, MaLiLibIcons.SEARCH, LeftRight.LEFT);
            // Show the field without briefly stealing keyboard/IME focus on each rebuild.
            this.searchOpen = true;
            this.searchBox.setHint(I18n.of("ui.search").getName());
        }

        void setText(String text) {
            this.searchOpen = true;
            this.searchBox.setValue(text);
        }

        // Let the screen handle Escape even while the workspace search is open.
        @Override
        protected boolean onKeyTypedImpl(int key, int scan, int mods) {
            return key != InputConstants.KEY_ESCAPE && super.onKeyTypedImpl(key, scan, mods);
        }
    }

    private static final class OptionRow extends WidgetConfigOption {
        OptionRow(int x, int y, int width, int height, int labelWidth, int configWidth,
                  ConfigOptionWrapper wrapper, int index, WorkspaceConfigList list) {
            super(x, y, width, height, labelWidth, configWidth, wrapper, index, list.parent, list);
        }

        private boolean inWorkspace() {
            return this.parent instanceof WorkspaceConfigList list && list.workspace;
        }

        @Override
        protected ButtonGeneric createResetButton(int x, int y, IConfigResettable config) {
            if (!this.inWorkspace()) return super.createResetButton(x, y, config);
            String label = StringUtils.translate("malilib.gui.button.reset.caps");
            WorkspaceButton button = new WorkspaceButton(x, y, this.getStringWidth(label) + 10, 20, label,
                    WorkspaceButton.Style.RESET);
            button.setEnabled(config.isModified());
            return button;
        }

        @Override
        protected void addConfigTextFieldEntry(int x, int y, int resetX, int width, int height,
                                               IConfigValue config) {
            if (!this.inWorkspace() || !(config instanceof IConfigInteger number)
                    || width < 112) {
                super.addConfigTextFieldEntry(x, y, resetX, width, height, config);
                return;
            }
            // Leave the native slider toggle, reset, validation and pending-edit listener in place.
            super.addConfigTextFieldEntry(x + 22, y, resetX, width - 44, height, config);
            this.addButton(new WorkspaceButton(x, y, 20, 20, "-", WorkspaceButton.Style.NORMAL),
                    (WorkspaceButton.Action) (button, mouse) -> { if (mouse == InputConstants.MOUSE_BUTTON_LEFT) step(this.textField, number, -1); });
            this.addButton(new WorkspaceButton(x + width - 22, y, 20, 20, "+", WorkspaceButton.Style.NORMAL),
                    (WorkspaceButton.Action) (button, mouse) -> { if (mouse == InputConstants.MOUSE_BUTTON_LEFT) step(this.textField, number, 1); });
        }

        private static <T extends GuiTextFieldGeneric> void step(TextFieldWrapper<T> field, IConfigInteger number, int by) {
            int current;
            try {
                current = Integer.parseInt(field.getTextField().getValue());
            } catch (NumberFormatException ignored) {
                return; // Never overwrite an incomplete edit.
            }
            long next = Math.max(number.getMinIntegerValue(), Math.min(number.getMaxIntegerValue(), (long) current + by));
            if (next == current) return;
            field.getTextField().setValue(Long.toString(next));
            field.getListener().onTextChange(field.getTextField());
        }

        @Override
        public void addLabel(int x, int y, int width, int height, int color, String... lines) {
            boolean heading = this.wrapper != null && this.wrapper.getType() == ConfigOptionWrapper.Type.LABEL;
            int available = heading ? this.getWidth() - 8 : width;
            String[] clipped = new String[lines.length];
            for (int i = 0; i < lines.length; i++) clipped[i] = ConfigUi.fitText(lines[i], available, this::getStringWidth);
            super.addLabel(x, y, available, height, heading ? 0xFFF0EFF2 : color, clipped);
        }

        @Override
        public void render(int mouseX, int mouseY, boolean selected, GuiGraphics ctx) {
            if (this.wrapper.getType() == ConfigOptionWrapper.Type.LABEL) {
                ConfigUi.fillRect(ctx, this.getX(), this.getY() + this.getHeight() - 2,
                        this.getWidth() - 4, 1, 0xFF47474E);
            }
            super.render(mouseX, mouseY, selected, ctx);
        }

        @Override
        protected void drawSubWidgets(int mouseX, int mouseY, GuiGraphics ctx) {
            this.hoveredSubWidget = null;
            for (WidgetBase widget : this.subWidgets) {
                boolean button = widget instanceof ButtonBase;
                if (button) ctx.enableScissor(widget.getX(), widget.getY(), widget.getX()+widget.getWidth(), widget.getY()+widget.getHeight());
                try {
                    if (this.inWorkspace() && widget instanceof ConfigButtonBoolean toggle
                            && this.wrapper.getConfig() instanceof IConfigBoolean config) {
                        boolean on = config.getBooleanValue();
                        toggle.setRenderDefaultBackground(false);
                        String status = ConfigUi.text(on ? "enabled" : "disabled");
                        if (this.getStringWidth(status) > toggle.getWidth() - 6) {
                            status = (on ? I18n.MESSAGE_VALUE_ON : I18n.MESSAGE_VALUE_OFF).getName().getString();
                        }
                        toggle.setDisplayString(ConfigUi.fitText(status, toggle.getWidth() - 4, this::getStringWidth));
                        WorkspaceButton.drawFace(ctx, toggle, toggle.isMouseOver(mouseX, mouseY), on ? 0xFF54545C : 0xFF27272C);
                    } else if (this.inWorkspace() && widget instanceof ConfigButtonOptionList option) {
                        option.setRenderDefaultBackground(false);
                        WorkspaceButton.drawFace(ctx, option, option.isMouseOver(mouseX, mouseY), 0xFF38383E);
                    }
                    widget.render(mouseX, mouseY, false, ctx);
                } finally {
                    if (button) ctx.disableScissor();
                }
                if (widget.isMouseOver(mouseX, mouseY)) this.hoveredSubWidget = widget;
            }
        }

        @Override
        public void postRenderHovered(int mouseX, int mouseY, boolean selected, GuiGraphics ctx) {
            IConfigBase config = this.wrapper.getConfig();
            for (WidgetBase widget : this.subWidgets) {
                if (!(widget instanceof ButtonBase button) || !button.isMouseOver(mouseX, mouseY)) continue;
                String fullValue = null;
                if (button instanceof ConfigButtonOptionList && config instanceof IConfigOptionList option) {
                    fullValue = option.getOptionListValue().getDisplayName();
                } else if (button instanceof ConfigButtonKeybind && config instanceof IHotkey hotkey) {
                    fullValue = hotkey.getKeybind().getKeysDisplayString();
                }
                if (fullValue != null && this.getStringWidth(fullValue) > button.getWidth() - 8) {
                    List<String> hover = new ArrayList<>();
                    hover.add(fullValue);
                    hover.addAll(button.getHoverStrings());
                    new WidgetHoverInfo(button.getX(), button.getY(), button.getWidth(), button.getHeight(),
                            String.join("\n", hover)).postRenderHovered(mouseX, mouseY, selected, ctx);
                    return;
                }
            }
            super.postRenderHovered(mouseX, mouseY, selected, ctx);
        }
    }
}
