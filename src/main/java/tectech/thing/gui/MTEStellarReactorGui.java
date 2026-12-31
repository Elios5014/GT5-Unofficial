package tectech.thing.gui;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.function.Supplier;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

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
        IntSyncValue vent = new IntSyncValue(multiblock::getVentSeconds);
        DoubleSyncValue efficiency = new DoubleSyncValue(multiblock::getEfficiency);
        syncManager.syncValue("coolantFlow", flow);
        syncManager.syncValue("ventSeconds", vent);
        syncManager.syncValue("starEfficiency", efficiency);

        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        addLine(terminal, temperature, () -> text("mass", mass.getDoubleValue(), StellarTier.FUSION.maxMass));
        addLine(
            terminal,
            temperature,
            () -> color(temperature.getDoubleValue())
                + text("temperature", Math.round(temperature.getDoubleValue()), StellarTier.FUSION.maxTemperature));
        addLine(terminal, temperature, () -> text("coolant", flow.getIntValue()));
        addLine(terminal, temperature, () -> text("efficiency", Math.round(100 * efficiency.getDoubleValue())));
        terminal.child(
            IKey.dynamic(() -> EnumChatFormatting.RED + text("vent", vent.getIntValue()))
                .asWidget()
                .setEnabledIf(ignored -> vent.getIntValue() > 0));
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
    private static EnumChatFormatting color(double temperature) {
        double heat = temperature / StellarTier.FUSION.maxTemperature;
        return heat > 0.9 ? EnumChatFormatting.RED : heat > 0.75 ? EnumChatFormatting.YELLOW : EnumChatFormatting.WHITE;
    }

    private static String text(String key, double... values) {
        Object[] formatted = new Object[values.length];
        for (int i = 0; i < values.length; i++) formatted[i] = formatNumber(values[i]);
        return StatCollector.translateToLocalFormatted("tt.gui.stellar_reactor." + key, formatted);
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
