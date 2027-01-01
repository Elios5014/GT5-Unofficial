package tectech.thing.gui;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarMetalworks;

public class MTEStellarMetalworksGui extends MTEMultiBlockBaseGui<MTEStellarMetalworks> {

    public MTEStellarMetalworksGui(MTEStellarMetalworks multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        DoubleSyncValue speed = new DoubleSyncValue(multiblock::getSpeed);
        DoubleSyncValue yield = new DoubleSyncValue(multiblock::getYield);
        StringSyncValue obstacle = new StringSyncValue(multiblock::getObstacle);
        syncManager.syncValue("obstacle", obstacle);
        syncManager.syncValue("starSpeed", speed);
        syncManager.syncValue("starYield", yield);
        ListWidget<IWidget, ?> terminal = super.createTerminalTextWidget(syncManager, parent);
        // A module without a star has neither
        terminal.child(
            IKey.dynamic(
                () -> speed.getDoubleValue() > 0 ? EnumChatFormatting.WHITE + percents("speed", speed)
                    : EnumChatFormatting.YELLOW
                        + StatCollector.translateToLocal("tt.gui.stellar_metalworks." + obstacle.getStringValue()))
                .asWidget());
        terminal.child(
            IKey.dynamic(() -> EnumChatFormatting.WHITE + percents("yield", yield))
                .asWidget()
                .setEnabledIf(ignored -> speed.getDoubleValue() > 0));
        return terminal;
    }

    private static String percents(String key, DoubleSyncValue value) {
        return StatCollector.translateToLocalFormatted(
            "tt.gui.stellar_metalworks." + key,
            NumberFormatUtil.formatNumber(Math.round(100 * value.getDoubleValue())));
    }
}
