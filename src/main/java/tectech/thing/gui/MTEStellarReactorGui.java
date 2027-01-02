package tectech.thing.gui;

import static gregtech.api.metatileentity.BaseTileEntity.TOOLTIP_DELAY;
import static tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor.perSecond;
import static tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor.text;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.GuiTextures;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.LongSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.GTWidgetThemes;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.DwarfStar;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarMetalworks;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor;
import tectech.thing.metaTileEntity.multi.stellar.StellarTier;

public class MTEStellarReactorGui extends MTEMultiBlockBaseGui<MTEStellarReactor> {

    private static final String LANG = "tt.gui.stellar_reactor.";
    private static final int PANEL_WIDTH = 190, PADDING = 5, LINE_WIDTH = PANEL_WIDTH - 2 * PADDING;

    private final DwarfStar star;

    public MTEStellarReactorGui(MTEStellarReactor multiblock) {
        super(multiblock);
        star = multiblock.getStar();
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        BooleanSyncValue lit = new BooleanSyncValue(star::isLit);
        BooleanSyncValue condensing = new BooleanSyncValue(multiblock::isCondensing);
        DoubleSyncValue mass = new DoubleSyncValue(multiblock::getStarMass);
        DoubleSyncValue maxMass = new DoubleSyncValue(() -> multiblock.getTier().maxMass);
        DoubleSyncValue temperature = new DoubleSyncValue(multiblock::getStarTemperature);
        DoubleSyncValue idealTemperature = new DoubleSyncValue(multiblock::getIdealTemperature);
        DoubleSyncValue pressure = new DoubleSyncValue(star::pressureRatio);
        DoubleSyncValue maxTemperature = new DoubleSyncValue(multiblock::getMaxTemperature);
        DoubleSyncValue efficiency = new DoubleSyncValue(multiblock::getEfficiency);
        DoubleSyncValue energy = new DoubleSyncValue(multiblock::getStoredEnergy);
        DoubleSyncValue instability = new DoubleSyncValue(() -> star.instability);
        LongSyncValue flow = new LongSyncValue(() -> perSecond(multiblock.getCoolantFlow()));
        LongSyncValue export = new LongSyncValue(multiblock::getExport);
        IntSyncValue collapse = new IntSyncValue(multiblock::getCollapseSeconds);
        IntSyncValue horizon = new IntSyncValue(multiblock::getHorizonMade);
        syncManager.syncValue("starLit", lit);
        syncManager.syncValue("starCondensing", condensing);
        syncManager.syncValue("starMass", mass);
        syncManager.syncValue("starMaxMass", maxMass);
        syncManager.syncValue("starTemperature", temperature);
        syncManager.syncValue("starIdealTemperature", idealTemperature);
        syncManager.syncValue("starPressure", pressure);
        syncManager.syncValue("starMaxTemperature", maxTemperature);
        syncManager.syncValue("starEfficiency", efficiency);
        syncManager.syncValue("starEnergy", energy);
        syncManager.syncValue("starInstability", instability);
        syncManager.syncValue("coolantFlow", flow);
        syncManager.syncValue("starExport", export);
        syncManager.syncValue("collapseSeconds", collapse);
        syncManager.syncValue("starHorizon", horizon);

        // The star only has something to show while the core is hot
        BooleanSupplier hot = () -> temperature.getDoubleValue() > 0;
        BooleanSupplier small = () -> hot.getAsBoolean() && !lit.getBoolValue();
        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        addLine(
            terminal,
            () -> collapse.getIntValue() > 0,
            () -> EnumChatFormatting.RED + text("overheat", collapse.getIntValue()));
        addLine(
            terminal,
            hot,
            () -> condensing.getBoolValue() ? text("horizon", horizon.getIntValue())
                : text("export", export.getLongValue()));
        addLine(terminal, lit::getBoolValue, () -> instabilityText(instability.getDoubleValue()));
        addLine(terminal, hot, () -> {
            double yield = efficiency.getDoubleValue();
            return lit.getBoolValue() && yield > 1 ? text("efficiency_surplus", Math.round(100 * (yield - 1)))
                : text("efficiency", Math.round(100 * yield));
        });
        addLine(
            terminal,
            lit::getBoolValue,
            () -> text(
                "temperature_ideal",
                Math.round(temperature.getDoubleValue()),
                Math.round(idealTemperature.getDoubleValue())));
        addLine(terminal, lit::getBoolValue, () -> text("pressure", Math.round(100 * pressure.getDoubleValue())));
        addLine(
            terminal,
            small,
            () -> color(temperature.getDoubleValue() / maxTemperature.getDoubleValue())
                + text("temperature", Math.round(temperature.getDoubleValue()), maxTemperature.getDoubleValue()));
        addLine(terminal, hot, () -> text("mass", mass.getDoubleValue(), maxMass.getDoubleValue()));
        // The panel of a lit star shows its flows, and it never lacks energy
        addLine(terminal, small, () -> text("coolant", flow.getLongValue()));
        addLine(terminal, small, () -> text("energy", energy.getDoubleValue(), StellarTier.ENERGY_CAPACITY));
        BooleanSyncValue full = new BooleanSyncValue(() -> multiblock.nextTier() == StellarTier.STAR);
        syncManager.syncValue("starFull", full);
        for (int i = 0; i < 4; i++) {
            int dock = i;
            IntSyncValue berth = new IntSyncValue(() -> multiblock.readBerth(dock));
            syncManager.syncValue("starBerth" + i, berth);
            addLine(terminal, full::getBoolValue, () -> berthText(dock, berth.getIntValue()));
        }
        return terminal;
    }

    /** @param berth see {@link MTEStellarReactor#readBerth} */
    private String berthText(int dock, int berth) {
        String key = LANG + "berth.";
        String module = berth == 0 ? EnumChatFormatting.GRAY + StatCollector.translateToLocal(key + "free")
            : StatCollector.translateToLocal(MTEStellarMetalworks.Process.VALUES[berth / 2 - 1].key());
        if (berth > 0 && berth % 2 == 0) module = StatCollector.translateToLocalFormatted(key + "waiting", module);
        if (berth % 2 == 1) module = EnumChatFormatting.GREEN + module;
        return StatCollector.translateToLocalFormatted(
            key + multiblock.getBerthSide(dock)
                .name()
                .toLowerCase(Locale.ROOT),
            module);
    }

    private static void addLine(ListWidget<IWidget, ?> terminal, BooleanSupplier visible, Supplier<String> line) {
        terminal.child(
            IKey.dynamic(() -> EnumChatFormatting.WHITE + line.get())
                .asWidget()
                .setEnabledIf(ignored -> visible.getAsBoolean()));
    }

    /** Red when it overheats, which slows the crafts down. */
    private static EnumChatFormatting color(double heat) {
        return heat > StellarTier.OVERHEATING ? EnumChatFormatting.RED
            : heat > StellarTier.OVERHEATING - 0.1 ? EnumChatFormatting.YELLOW : EnumChatFormatting.WHITE;
    }

    private static String instabilityText(double instability) {
        EnumChatFormatting color = instability >= StellarTier.CRITICAL_INSTABILITY ? EnumChatFormatting.RED
            : instability > 0 ? EnumChatFormatting.YELLOW : EnumChatFormatting.GREEN;
        return color + text("instability", Math.round(100 * instability));
    }

    @Override
    protected Flow createRightPanelGapRow(ModularPanel parent, PanelSyncManager syncManager) {
        BooleanSyncValue anchored = new BooleanSyncValue(multiblock::hasAllAnchors);
        syncManager.syncValue("starAnchored", anchored);
        IPanelHandler starPanel = syncManager
            .syncedPanel("starPanel", true, (panelSyncManager, handler) -> createStarPanel(panelSyncManager, parent));
        return super.createRightPanelGapRow(parent, syncManager).child(
            new ButtonWidget<>().size(18)
                .setEnabledIf(ignored -> anchored.getBoolValue())
                .overlay(GuiTextures.GEAR)
                .onMousePressed(button -> {
                    if (starPanel.isPanelOpen()) starPanel.closePanel();
                    else starPanel.openPanel();
                    return true;
                })
                .tooltip(t -> t.addLine(IKey.lang(LANG + "star")))
                .tooltipShowUpTimer(TOOLTIP_DELAY));
    }

    private ModularPanel createStarPanel(PanelSyncManager syncManager, ModularPanel parent) {
        EnumSyncValue<DwarfStar.State, ?> state = new EnumSyncValue<>(DwarfStar.State.class, () -> star.state);
        IntSyncValue cooldown = new IntSyncValue(() -> star.cooldown);
        BooleanSyncValue ready = new BooleanSyncValue(multiblock::canIgnite);
        BooleanSyncValue fusing = new BooleanSyncValue(multiblock::isFusing);
        BooleanSyncValue full = new BooleanSyncValue(() -> multiblock.nextTier() == StellarTier.STAR);
        BooleanSyncValue canCondense = new BooleanSyncValue(multiblock::canCondense);
        LongSyncValue coolant = new LongSyncValue(() -> perSecond(star.coolant));
        LongSyncValue coolantTarget = new LongSyncValue(
            () -> perSecond(
                star.isLit() ? star.coolantTarget
                    : multiblock.nextTier()
                        .coolantTarget(1, 0, 0, 0, 0, 0)));
        LongSyncValue dtr = new LongSyncValue(() -> perSecond(star.dtr));
        LongSyncValue dtrTarget = new LongSyncValue(
            () -> perSecond(
                star.isLit() ? star.dtrTarget
                    : multiblock.nextTier()
                        .dtrTarget(1, 0, 0, 0, 0, 0)));
        DoubleSyncValue window = new DoubleSyncValue(star::window);
        DoubleSyncValue settledCoolant = new DoubleSyncValue(() -> multiblock.getSettledFlows()[0]);
        DoubleSyncValue settledDtr = new DoubleSyncValue(() -> multiblock.getSettledFlows()[1]);
        syncManager.syncValue("state", state);
        syncManager.syncValue("cooldown", cooldown);
        syncManager.syncValue("ready", ready);
        syncManager.syncValue("fusing", fusing);
        BooleanSyncValue paused = new BooleanSyncValue(multiblock::isPaused);
        syncManager.syncValue("paused", paused);
        syncManager.syncValue("full", full);
        syncManager.syncValue("canCondense", canCondense);
        syncManager.syncValue("coolant", coolant);
        syncManager.syncValue("coolantTarget", coolantTarget);
        syncManager.syncValue("dtr", dtr);
        syncManager.syncValue("dtrTarget", dtrTarget);
        syncManager.syncValue("window", window);
        syncManager.syncValue("settledCoolant", settledCoolant);
        syncManager.syncValue("settledDtr", settledDtr);
        IntSyncValue craft = new IntSyncValue(multiblock::getChosenCraft, multiblock::setChosenCraft).allowC2S();
        syncManager.syncValue("chosenCraft", craft);
        BooleanSyncValue on = new BooleanSyncValue(star::isKeptOn, multiblock::setStarOn).allowC2S();
        BooleanSyncValue condense = new BooleanSyncValue(multiblock::wantsCondensing, multiblock::setCondensing)
            .allowC2S();
        BooleanSupplier lit = () -> state.getValue() != DwarfStar.State.OUT;

        return new ModularPanel("starPanel").relative(parent)
            .leftRel(1)
            .topRel(0)
            .size(PANEL_WIDTH, 230)
            .child(
                Flow.column()
                    .full()
                    .collapseDisabledChild()
                    .padding(PADDING)
                    .crossAxisAlignment(Alignment.CrossAxis.START)
                    .childPadding(3)
                    .child(
                        IKey.str(EnumChatFormatting.UNDERLINE + StatCollector.translateToLocal(LANG + "star"))
                            .asWidget()
                            .textAlign(Alignment.Center)
                            .size(LINE_WIDTH, 14))
                    .child(
                        IKey.dynamic(
                            () -> paused.getBoolValue() ? text("state.paused")
                                : stateText(
                                    state.getValue(),
                                    cooldown.getIntValue(),
                                    ready.getBoolValue(),
                                    fusing.getBoolValue(),
                                    full.getBoolValue()))
                            .asWidget()
                            .size(LINE_WIDTH, 28))
                    .child(
                        createRow(
                            "ignite",
                            new ToggleButton().value(on)
                                .overlay(true, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_ON)
                                .overlay(false, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_OFF)
                                .size(16)))
                    .child(createRow("load", createField(star::getLoad, multiblock::setStarLoad)))
                    .child(
                        createRow(
                            "condense",
                            new ToggleButton().value(condense)
                                .overlay(true, GTGuiTextures.OVERLAY_BUTTON_CHECKMARK)
                                .overlay(false, GTGuiTextures.OVERLAY_BUTTON_CROSS)
                                .size(16)).setEnabledIf(ignored -> canCondense.getBoolValue()))
                    .child(createRow("aim", createCraftButton(craft)).setEnabledIf(ignored -> full.getBoolValue()))
                    .child(
                        Flow.column()
                            .size(LINE_WIDTH, 84)
                            .padding(5, 4)
                            .childPadding(3)
                            .widgetTheme(GTWidgetThemes.BACKGROUND_TERMINAL)
                            .child(
                                createScreenRow(() -> "", () -> text("flows")).tooltip(
                                    t -> t.addLine(IKey.lang(LANG + "mix.tooltip"))
                                        .addLine(IKey.lang(LANG + "mix.tooltip.1"))))
                            .child(createCoreLine(syncManager, "white", DwarfStar.WHITE, lit))
                            .child(createCoreLine(syncManager, "black", DwarfStar.BLACK, lit))
                            .child(createCoreLine(syncManager, "universium", DwarfStar.UNIVERSIUM, lit))
                            .child(
                                createFlowLine("coolant_target", lit, coolant, coolantTarget, settledCoolant, window))
                            .child(createFlowLine("dtr_target", lit, dtr, dtrTarget, settledDtr, window)))
                    .child(
                        IKey.lang(LANG + "flows.hint")
                            .asWidget()));
    }

    private static String stateText(DwarfStar.State state, int cooldown, boolean ready, boolean fusing, boolean full) {
        if (state != DwarfStar.State.OUT) return text(
            "state." + state.name()
                .toLowerCase(Locale.ROOT));
        return cooldown > 0 ? text("state.cooldown", cooldown)
            : text(ready ? "state.ready" : fusing ? "state.fusing" : full ? "state.out_full" : "state.out");
    }

    private static long percent(DoubleSyncValue share) {
        return Math.round(100 * share.getDoubleValue());
    }

    /** A name on the left, and what the machine says of it on the right. */
    private static Flow createScreenRow(Supplier<String> name, Supplier<String> value) {
        return Flow.row()
            .size(LINE_WIDTH - 10, 9)
            .mainAxisAlignment(Alignment.MainAxis.SPACE_BETWEEN)
            .child(
                IKey.dynamic(name)
                    .color(0xA0A0A0)
                    .asWidget())
            .child(
                IKey.dynamic(value)
                    .color(0xFFFFFF)
                    .asWidget());
    }

    /** What arrives and what the star wants of a core. Green when they are close, like the other flows. */
    private IWidget createCoreLine(PanelSyncManager syncManager, String name, int core, BooleanSupplier lit) {
        DoubleSyncValue share = new DoubleSyncValue(() -> star.mix[core]);
        DoubleSyncValue nextShare = new DoubleSyncValue(() -> star.offered[core]);
        DoubleSyncValue arrival = new DoubleSyncValue(() -> star.arrival(core));
        DoubleSyncValue wanted = new DoubleSyncValue(() -> multiblock.getWantedFlow(core));
        syncManager.syncValue(name + "Share", share);
        syncManager.syncValue(name + "NextShare", nextShare);
        syncManager.syncValue(name + "Arrival", arrival);
        syncManager.syncValue(name + "Wanted", wanted);
        String key = "mix." + name;
        return createScreenRow(() -> text(key), () -> {
            double flow = arrival.getDoubleValue(), target = wanted.getDoubleValue();
            if (!lit.getAsBoolean()) return text("flow.out", tenths(target));
            boolean close = Math.abs(flow - target) <= Math.max(0.1, 0.15 * target);
            // Too much is only lost
            return (close ? EnumChatFormatting.GREEN : flow > target ? EnumChatFormatting.GOLD : EnumChatFormatting.RED)
                + text("flow", tenths(flow), tenths(target));
        }).tooltipAutoUpdate(true)
            .tooltipDynamic(t -> {
                t.addLine(regulatorText(wanted.getDoubleValue(), 100));
                if (lit.getAsBoolean()) t.addLine(text("mix.share", percent(share), percent(nextShare)));
                t.addLine(IKey.lang(LANG + key + ".tooltip"));
            });
    }

    /**
     * How to set a Fluid Regulator for a flow.
     *
     * @param ticks at least, more for a flow that is too small for whole liters
     */
    private static String regulatorText(double flow, int ticks) {
        while (flow * ticks / 20 < 5 && ticks < 1600) ticks *= 2;
        return text("regulator", Math.round(flow * ticks / 20), ticks);
    }

    private static double tenths(double value) {
        return Math.round(10 * value) / 10D;
    }

    /** Green when the flow is in the safe window. */
    private static IWidget createFlowLine(String key, BooleanSupplier lit, LongSyncValue flow, LongSyncValue target,
        DoubleSyncValue settled, DoubleSyncValue window) {
        return createScreenRow(() -> text(key), () -> {
            if (!lit.getAsBoolean()) return text("flow.first", target.getLongValue());
            double error = Math.abs(flow.getLongValue() - target.getLongValue());
            boolean safe = error <= window.getDoubleValue() * target.getLongValue();
            return (safe ? EnumChatFormatting.GREEN : EnumChatFormatting.RED)
                + text("flow", flow.getLongValue(), target.getLongValue());
        }).tooltipAutoUpdate(true)
            .tooltipDynamic(t -> {
                t.addLine(regulatorText(target.getLongValue(), 20));
                if (lit.getAsBoolean()) t.addLine(
                    text(
                        "safe_window",
                        Math.ceil(target.getLongValue() * (1 - window.getDoubleValue())),
                        Math.floor(target.getLongValue() * (1 + window.getDoubleValue()))));
                t.addLine(IKey.lang(LANG + key + ".tooltip"))
                    .addLine(text("growth", Math.round(settled.getDoubleValue())))
                    .addLine(IKey.lang(LANG + "growth.tooltip"));
            });
    }

    private static Flow createRow(String key, Widget<?> widget) {
        // The control hides its row from the pointer
        widget.tooltip(t -> t.addLine(IKey.lang(LANG + key + ".tooltip")));
        return Flow.row()
            .coverChildren()
            .childPadding(4)
            .child(widget)
            .child(
                IKey.lang(LANG + key)
                    .asWidget())
            .tooltip(t -> t.addLine(IKey.lang(LANG + key + ".tooltip")));
    }

    /** Left click for the next craft, right click for the previous one. */
    private static ButtonWidget<?> createCraftButton(IntSyncValue craft) {
        return new ButtonWidget<>().size(60, 14)
            .overlay(IKey.dynamic(() -> {
                int chosen = craft.getIntValue();
                return chosen == 0 ? text("aim.auto")
                    : StatCollector.translateToLocal(MTEStellarMetalworks.Process.VALUES[chosen - 1].key());
            }))
            .onMousePressed(button -> {
                int count = MTEStellarMetalworks.Process.VALUES.length + 1;
                craft.setIntValue(Math.floorMod(craft.getIntValue() + (button == 1 ? -1 : 1), count));
                return true;
            });
    }

    /** A percentage. */
    private static TextFieldWidget createField(IntSupplier getter, IntConsumer setter) {
        return new TextFieldWidget().formatAsInteger(true)
            .numbersInt(0, 100)
            .defaultNumber(0)
            .value(new IntSyncValue(getter, setter).allowC2S())
            .size(40, 14);
    }
}
