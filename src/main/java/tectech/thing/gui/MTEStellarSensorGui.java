package tectech.thing.gui;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.CycleButtonWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.common.CommonWidgets;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Reading;

public class MTEStellarSensorGui extends MTEHatchBaseGui<MTEStellarSensor> {

    public MTEStellarSensorGui(MTEStellarSensor sensor) {
        super(sensor);
    }

    @Override
    protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
        EnumSyncValue<Reading, ?> reading = new EnumSyncValue<>(Reading.class, machine::getReading, machine::setReading)
            .allowC2S();
        syncManager.syncValue("reading", reading);
        BooleanSyncValue analog = new BooleanSyncValue(machine::isAnalog, machine::setAnalog).allowC2S();
        syncManager.syncValue("analog", analog);
        return super.createContentSection(panel, syncManager).child(
            Flow.column()
                .coverChildren()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(2)
                .child(
                    createRow(
                        new CycleButtonWidget().value(reading)
                            .overlay(GTGuiTextures.OVERLAY_BUTTON_CYCLIC)
                            .size(16),
                        IKey.dynamic(
                            () -> IKey.lang(
                                reading.getValue()
                                    .key())
                                .get())))
                .child(
                    CommonWidgets.createInvertButtonRow(
                        new BooleanSyncValue(machine::isInverted, machine::setInverted).allowC2S()))
                .child(
                    createRow(
                        new ToggleButton().value(analog)
                            .overlay(true, GTGuiTextures.OVERLAY_BUTTON_CHECKMARK)
                            .overlay(false, GTGuiTextures.OVERLAY_BUTTON_CROSS)
                            .size(16),
                        IKey.lang("tt.stellar_sensor.analog")))
                .child(
                    createRow(
                        new TextFieldWidget().formatAsInteger(true)
                            .numbersInt(0, 100)
                            .size(40, 14)
                            .value(new DoubleSyncValue(machine::getThreshold, machine::setThreshold).allowC2S()),
                        IKey.lang("tt.stellar_sensor.threshold")).setEnabledIf(
                            ignored -> !analog.getBoolValue() && !reading.getValue()
                                .isSwitch())));
    }

    private static Flow createRow(IWidget control, IKey label) {
        return Flow.row()
            .coverChildren()
            .childPadding(2)
            .child(control)
            .child(label.asWidget());
    }
}
