package tectech.thing.gui;

import static gregtech.api.metatileentity.BaseTileEntity.TOOLTIP_DELAY;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.BoolValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarController;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarController.Control;

public class MTEStellarControllerGui extends MTEHatchBaseGui<MTEStellarController> {

    private static final String LANG = "tt.stellar_controller.";

    public MTEStellarControllerGui(MTEStellarController controller) {
        super(controller);
    }

    @Override
    protected int getBasePanelWidth() {
        return 204;
    }

    @Override
    protected int getBasePanelHeight() {
        return 130;
    }

    /** What to control, then what the signal makes of it now. */
    @Override
    protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
        EnumSyncValue<Control, ?> control = new EnumSyncValue<>(Control.class, machine::getControl, machine::setControl)
            .allowC2S();
        syncManager.syncValue("control", control);
        IntSyncValue signal = new IntSyncValue(machine::getSignal);
        syncManager.syncValue("signal", signal);
        IntSyncValue load = new IntSyncValue(machine::getLoad);
        syncManager.syncValue("load", load);

        Flow controls = Flow.row()
            .coverChildren()
            .childPadding(4);
        for (Control choice : Control.VALUES) controls.child(createChoice(choice, control));
        return super.createContentSection(panel, syncManager).child(
            Flow.column()
                .coverChildren()
                .collapseDisabledChild()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(5)
                .child(controls)
                .child(
                    MTEStellarSensorGui.createScreen(
                        () -> StatCollector.translateToLocalFormatted(LANG + "signal", signal.getIntValue()),
                        () -> orderText(control.getValue(), signal.getIntValue(), load.getIntValue()),
                        () -> ""))
                .child(
                    Flow.row()
                        .coverChildren()
                        .childPadding(4)
                        .child(
                            IKey.lang(LANG + "full_load")
                                .asWidget())
                        .child(
                            new TextFieldWidget().formatAsInteger(true)
                                .numbersInt(1, 100)
                                .value(new IntSyncValue(machine::getFullLoad, machine::setFullLoad).allowC2S())
                                .size(40, 14))
                        .child(
                            IKey.str("%")
                                .asWidget())
                        .setEnabledIf(ignored -> control.getValue() == Control.LOAD))
                .child(
                    IKey.dynamic(
                        () -> StatCollector.translateToLocal(
                            control.getValue()
                                .key() + ".tooltip"))
                        .asWidget()
                        .width(MTEStellarSensorGui.SCREEN_WIDTH)
                        .setEnabledIf(ignored -> control.getValue() != Control.LOAD)));
    }

    /** What the signal asks of the star. Without one, the GUI of the reactor decides. */
    private static String orderText(Control control, int signal, int load) {
        if (signal == 0) return EnumChatFormatting.GRAY + StatCollector.translateToLocal(LANG + "none");
        return EnumChatFormatting.GREEN + StatCollector
            .translateToLocalFormatted(LANG + (control == Control.LOAD ? "order.load" : "order.on"), load);
    }

    private static ToggleButton createChoice(Control choice, EnumSyncValue<Control, ?> control) {
        return new ToggleButton()
            .value(new BoolValue.Dynamic(() -> control.getValue() == choice, ignored -> control.setValue(choice)))
            .overlay(
                IKey.lang(choice.key())
                    .color(0xFFFFFF))
            .size(60, 15)
            .tooltip(tooltip -> tooltip.addLine(IKey.lang(choice.key() + ".tooltip")))
            .tooltipShowUpTimer(TOOLTIP_DELAY);
    }
}
