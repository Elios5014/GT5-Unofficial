package tectech.thing.gui;

import static tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor.text;

import java.util.function.Supplier;

import net.minecraft.util.EnumChatFormatting;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarReactor;
import tectech.thing.metaTileEntity.multi.stellar.StellarTier;

public class MTEStellarReactorGui extends MTEMultiBlockBaseGui<MTEStellarReactor> {

    public MTEStellarReactorGui(MTEStellarReactor multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        DoubleSyncValue mass = new DoubleSyncValue(multiblock::getStarMass);
        DoubleSyncValue temperature = new DoubleSyncValue(multiblock::getStarTemperature);
        IntSyncValue flow = new IntSyncValue(multiblock::getCoolantFlow);
        syncManager.syncValue("starMass", mass);
        syncManager.syncValue("starTemperature", temperature);
        DoubleSyncValue maxTemperature = new DoubleSyncValue(multiblock::getMaxTemperature);
        syncManager.syncValue("starMaxTemperature", maxTemperature);
        IntSyncValue vent = new IntSyncValue(multiblock::getVentSeconds);
        DoubleSyncValue efficiency = new DoubleSyncValue(multiblock::getEfficiency);
        syncManager.syncValue("coolantFlow", flow);
        syncManager.syncValue("ventSeconds", vent);
        syncManager.syncValue("starEfficiency", efficiency);
        DoubleSyncValue energy = new DoubleSyncValue(multiblock::getStoredEnergy);
        syncManager.syncValue("starEnergy", energy);

        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        addLine(terminal, temperature, () -> text("mass", mass.getDoubleValue(), StellarTier.FUSION.maxMass));
        addLine(
            terminal,
            temperature,
            () -> color(temperature.getDoubleValue() / maxTemperature.getDoubleValue())
                + text("temperature", Math.round(temperature.getDoubleValue()), maxTemperature.getDoubleValue()));
        addLine(terminal, temperature, () -> text("coolant", flow.getIntValue()));
        addLine(
            terminal,
            temperature,
            () -> vent.getIntValue() > 0 ? EnumChatFormatting.RED + text("vent", vent.getIntValue())
                : text("efficiency", Math.round(100 * efficiency.getDoubleValue())));
        addLine(terminal, temperature, () -> text("energy", energy.getDoubleValue(), StellarTier.ENERGY_CAPACITY));
        return terminal;
    }

    /** The star only has something to show while the core is hot. */
    private static void addLine(ListWidget<IWidget, ?> terminal, DoubleSyncValue temperature, Supplier<String> line) {
        terminal.child(
            IKey.dynamic(() -> EnumChatFormatting.WHITE + line.get())
                .asWidget()
                .setEnabledIf(ignored -> temperature.getDoubleValue() > 0));
    }

    /** Warns before the core vents. */
    private static EnumChatFormatting color(double heat) {
        return heat > 0.9 ? EnumChatFormatting.RED : heat > 0.75 ? EnumChatFormatting.YELLOW : EnumChatFormatting.WHITE;
    }

    @Override
    protected Flow createLeftPanelGapRow(ModularPanel parent, PanelSyncManager syncManager) {
        IntSyncValue valve = new IntSyncValue(multiblock::getCoolantValve, multiblock::setCoolantValve).allowC2S();
        return super.createLeftPanelGapRow(parent, syncManager).child(
            new TextFieldWidget().formatAsInteger(true)
                .numbersInt(0, MTEStellarReactor.MAX_COOLANT_FLOW)
                .defaultNumber(0)
                .value(valve)
                .size(40, 14)
                .marginLeft(4)
                .tooltip(t -> t.addLine(IKey.lang("tt.gui.stellar_reactor.valve"))));
    }
}
