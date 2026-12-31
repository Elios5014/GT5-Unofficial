package tectech.thing.gui;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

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
        syncManager.syncValue("starMass", mass);
        syncManager.syncValue("starTemperature", temperature);

        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        terminal
            .child(
                IKey.dynamic(
                    () -> EnumChatFormatting.WHITE + StatCollector.translateToLocalFormatted(
                        "tt.gui.stellar_reactor.mass",
                        formatNumber(mass.getDoubleValue()),
                        formatNumber(StellarTier.FUSION.maxMass)))
                    .asWidget()
                    .setEnabledIf(ignored -> temperature.getDoubleValue() > 0))
            .child(
                IKey.dynamic(
                    () -> EnumChatFormatting.WHITE + StatCollector.translateToLocalFormatted(
                        "tt.gui.stellar_reactor.temperature",
                        formatNumber(Math.round(temperature.getDoubleValue()))))
                    .asWidget()
                    .setEnabledIf(ignored -> temperature.getDoubleValue() > 0));
        return terminal;
    }
}
