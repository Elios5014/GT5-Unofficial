package tectech.thing.gui;

import static tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor.text;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import net.minecraft.util.EnumChatFormatting;

import com.cleanroommc.modularui.api.IPanelHandler;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.ItemDrawable;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.LongSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import tectech.thing.CustomItemList;
import tectech.thing.metaTileEntity.multi.stellar.DwarfStar;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor;
import tectech.thing.metaTileEntity.multi.stellar.StellarTier;

public class MTEStellarReactorGui extends MTEMultiBlockBaseGui<MTEStellarReactor> {

    private final DwarfStar star;

    public MTEStellarReactorGui(MTEStellarReactor multiblock) {
        super(multiblock);
        star = multiblock.getStar();
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        DoubleSyncValue mass = new DoubleSyncValue(multiblock::getStarMass);
        DoubleSyncValue temperature = new DoubleSyncValue(multiblock::getStarTemperature);
        LongSyncValue flow = new LongSyncValue(() -> Math.round(multiblock.getCoolantFlow()));
        syncManager.syncValue("starMass", mass);
        syncManager.syncValue("starTemperature", temperature);
        DoubleSyncValue maxTemperature = new DoubleSyncValue(multiblock::getMaxTemperature);
        syncManager.syncValue("starMaxTemperature", maxTemperature);
        IntSyncValue collapse = new IntSyncValue(multiblock::getCollapseSeconds);
        DoubleSyncValue efficiency = new DoubleSyncValue(multiblock::getEfficiency);
        syncManager.syncValue("coolantFlow", flow);
        syncManager.syncValue("collapseSeconds", collapse);
        syncManager.syncValue("starEfficiency", efficiency);
        DoubleSyncValue energy = new DoubleSyncValue(multiblock::getStoredEnergy);
        syncManager.syncValue("starEnergy", energy);

        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        BooleanSyncValue lit = new BooleanSyncValue(star::isLit);
        LongSyncValue export = new LongSyncValue(multiblock::getExport);
        DoubleSyncValue instability = new DoubleSyncValue(() -> star.instability);
        DoubleSyncValue maxMass = new DoubleSyncValue(() -> multiblock.getTier().maxMass);
        syncManager.syncValue("starLit", lit);
        BooleanSyncValue condensing = new BooleanSyncValue(multiblock::isCondensing);
        IntSyncValue horizon = new IntSyncValue(multiblock::getHorizonMade);
        syncManager.syncValue("starCondensing", condensing);
        syncManager.syncValue("starHorizon", horizon);
        syncManager.syncValue("starMaxMass", maxMass);
        syncManager.syncValue("starExport", export);
        syncManager.syncValue("starInstability", instability);
        addLine(terminal, temperature, () -> text("mass", mass.getDoubleValue(), maxMass.getDoubleValue()));
        addLine(
            terminal,
            temperature,
            () -> color(temperature.getDoubleValue() / maxTemperature.getDoubleValue())
                + text("temperature", Math.round(temperature.getDoubleValue()), maxTemperature.getDoubleValue()));
        addLine(terminal, temperature, () -> text("coolant", flow.getLongValue()));
        addLine(
            terminal,
            temperature,
            () -> collapse.getIntValue() > 0 ? EnumChatFormatting.RED + text("overheat", collapse.getIntValue())
                : text("efficiency", Math.round(100 * efficiency.getDoubleValue())));
        addLine(
            terminal,
            temperature,
            () -> condensing.getBoolValue() ? text("horizon", horizon.getIntValue())
                : lit.getBoolValue() ? text("export", export.getLongValue())
                    : text("energy", energy.getDoubleValue(), StellarTier.ENERGY_CAPACITY));
        terminal.child(
            IKey.dynamic(() -> instabilityText(instability.getDoubleValue()))
                .asWidget()
                .setEnabledIf(ignored -> lit.getBoolValue()));
        return terminal;
    }

    /** The star only has something to show while the core is hot. */
    private static void addLine(ListWidget<IWidget, ?> terminal, DoubleSyncValue temperature, Supplier<String> line) {
        terminal.child(
            IKey.dynamic(() -> EnumChatFormatting.WHITE + line.get())
                .asWidget()
                .setEnabledIf(ignored -> temperature.getDoubleValue() > 0));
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
    protected Flow createLeftPanelGapRow(ModularPanel parent, PanelSyncManager syncManager) {
        IPanelHandler starPanel = syncManager
            .syncedPanel("starPanel", true, (panelSyncManager, handler) -> createStarPanel(panelSyncManager, parent));
        BooleanSyncValue anchored = new BooleanSyncValue(multiblock::hasAllAnchors);
        syncManager.syncValue("starAnchored", anchored);
        return super.createLeftPanelGapRow(parent, syncManager).child(
            new ButtonWidget<>().marginLeft(4)
                .setEnabledIf(ignored -> anchored.getBoolValue())
                .overlay(new ItemDrawable(CustomItemList.StellarSensor.get(1)))
                .onMousePressed(button -> {
                    if (starPanel.isPanelOpen()) starPanel.closePanel();
                    else starPanel.openPanel();
                    return true;
                })
                .tooltip(t -> t.addLine(IKey.lang("tt.gui.stellar_reactor.star"))));
    }

    private ModularPanel createStarPanel(PanelSyncManager syncManager, ModularPanel parent) {
        EnumSyncValue<DwarfStar.State, ?> state = new EnumSyncValue<>(DwarfStar.State.class, () -> star.state);
        IntSyncValue cooldown = new IntSyncValue(() -> star.cooldown);
        BooleanSyncValue ready = new BooleanSyncValue(multiblock::canIgnite);
        LongSyncValue coolant = new LongSyncValue(() -> Math.round(star.coolant));
        LongSyncValue coolantTarget = new LongSyncValue(() -> Math.round(star.coolantTarget));
        LongSyncValue dtr = new LongSyncValue(() -> Math.round(star.dtr));
        LongSyncValue dtrTarget = new LongSyncValue(() -> Math.round(star.dtrTarget));
        syncManager.syncValue("state", state);
        syncManager.syncValue("cooldown", cooldown);
        BooleanSyncValue full = new BooleanSyncValue(() -> multiblock.nextTier() == StellarTier.STAR);
        syncManager.syncValue("ready", ready);
        syncManager.syncValue("full", full);
        syncManager.syncValue("coolant", coolant);
        syncManager.syncValue("coolantTarget", coolantTarget);
        syncManager.syncValue("dtr", dtr);
        syncManager.syncValue("dtrTarget", dtrTarget);
        DoubleSyncValue white = new DoubleSyncValue(() -> star.mix[DwarfStar.WHITE]);
        DoubleSyncValue black = new DoubleSyncValue(() -> star.mix[DwarfStar.BLACK]);
        DoubleSyncValue universium = new DoubleSyncValue(() -> star.mix[DwarfStar.UNIVERSIUM]);
        DoubleSyncValue ideal = new DoubleSyncValue(multiblock::getIdealWhiteShare);
        DoubleSyncValue window = new DoubleSyncValue(star::window);
        syncManager.syncValue("mixWhite", white);
        syncManager.syncValue("mixBlack", black);
        syncManager.syncValue("mixUniversium", universium);
        syncManager.syncValue("idealWhite", ideal);
        syncManager.syncValue("window", window);
        BooleanSyncValue on = new BooleanSyncValue(
            () -> star.state == DwarfStar.State.LIT || star.state == DwarfStar.State.HOLDING,
            multiblock::setStarOn).allowC2S();
        BooleanSyncValue condense = new BooleanSyncValue(multiblock::wantsCondensing, multiblock::setCondensing)
            .allowC2S();
        BooleanSyncValue canCondense = new BooleanSyncValue(multiblock::canCondense);
        syncManager.syncValue("canCondense", canCondense);

        return new ModularPanel("starPanel").relative(parent)
            .leftRel(1)
            .topRel(0)
            .size(176, 191)
            .child(
                Flow.column()
                    .full()
                    .padding(5)
                    .crossAxisAlignment(Alignment.CrossAxis.START)
                    .childPadding(3)
                    .child(
                        IKey.dynamic(
                            () -> stateText(
                                state.getValue(),
                                cooldown.getIntValue(),
                                ready.getBoolValue(),
                                full.getBoolValue()))
                            .asWidget()
                            .size(166, 18))
                    .child(createRow("load", createField(star::getLoad, star::setLoad)))
                    .child(mixLine("mix.white", white, state, 10))
                    .child(mixLine("mix.black", black, state, 10))
                    .child(mixLine("mix.universium", universium, state, 10))
                    .child(mixLine("mix.ideal", ideal, state, 10))
                    .child(flowLine("coolant_target", coolant, coolantTarget, window))
                    .child(flowLine("dtr_target", dtr, dtrTarget, window))
                    .child(
                        createRow(
                            "ignite",
                            new ToggleButton().value(on)
                                .overlay(true, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_ON)
                                .overlay(false, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_OFF)
                                .size(16)))
                    .child(
                        createRow(
                            "condense",
                            new ToggleButton().value(condense)
                                .overlay(true, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_ON)
                                .overlay(false, GTGuiTextures.OVERLAY_BUTTON_POWER_SWITCH_OFF)
                                .size(16)).setEnabledIf(ignored -> canCondense.getBoolValue())));
    }

    private static String stateText(DwarfStar.State state, int cooldown, boolean ready, boolean full) {
        if (state != DwarfStar.State.OUT) return text(
            "state." + state.name()
                .toLowerCase());
        return cooldown > 0 ? text("state.cooldown", cooldown)
            : text(ready ? "state.ready" : full ? "state.out_full" : "state.out");
    }

    /** A share of the mix, hidden without a star, or without a recipe for the ideal one. */
    private static IWidget mixLine(String key, DoubleSyncValue share, EnumSyncValue<DwarfStar.State, ?> state,
        int height) {
        return IKey.dynamic(() -> EnumChatFormatting.WHITE + text(key, Math.round(100 * share.getDoubleValue())))
            .asWidget()
            .size(166, height)
            .setEnabledIf(ignored -> state.getValue() != DwarfStar.State.OUT && share.getDoubleValue() > 0);
    }

    /** Green when the flow is in the safe window. */
    private static IWidget flowLine(String key, LongSyncValue flow, LongSyncValue target, DoubleSyncValue window) {
        return IKey.dynamic(() -> {
            double error = Math.abs(flow.getLongValue() - target.getLongValue());
            boolean safe = error <= window.getDoubleValue() * target.getLongValue();
            return (safe ? EnumChatFormatting.DARK_GREEN : EnumChatFormatting.DARK_RED)
                + text(key, flow.getLongValue(), target.getLongValue());
        })
            .asWidget()
            .size(166, 18);
    }

    private static Flow createRow(String key, IWidget widget) {
        return Flow.row()
            .coverChildren()
            .childPadding(4)
            .child(widget)
            .child(
                IKey.lang("tt.gui.stellar_reactor." + key)
                    .asWidget());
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
