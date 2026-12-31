package tectech.thing.gui;

import java.util.function.BooleanSupplier;

import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.DynamicDrawable;
import com.cleanroommc.modularui.drawable.Rectangle;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.common.CommonWidgets;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Reading;

public class MTEStellarSensorGui extends MTEHatchBaseGui<MTEStellarSensor> {

    private static final int LIST_WIDTH = 160;
    private static final IDrawable CHOSEN = new Rectangle().color(0x6030D0FF),
        HOVERED = new Rectangle().color(0x30FFFFFF);

    public MTEStellarSensorGui(MTEStellarSensor sensor) {
        super(sensor);
    }

    @Override
    protected int getBasePanelHeight() {
        return 206;
    }

    /** Every reading with its value, so that the player picks one instead of clicking through them. */
    @Override
    protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
        EnumSyncValue<Reading, ?> reading = new EnumSyncValue<>(Reading.class, machine::getReading, machine::setReading)
            .allowC2S();
        syncManager.syncValue("reading", reading);
        BooleanSyncValue analog = new BooleanSyncValue(machine::isAnalog, machine::setAnalog).allowC2S();
        syncManager.syncValue("analog", analog);
        ListWidget<IWidget, ?> list = new ListWidget<>().size(LIST_WIDTH, 76);
        for (Reading choice : Reading.VALUES) {
            IntSyncValue value = new IntSyncValue(() -> machine.getValue(choice));
            syncManager.syncValue("value" + choice.ordinal(), value);
            list.child(createChoice(choice, reading, value));
        }
        return super.createContentSection(panel, syncManager).child(
            Flow.column()
                .coverChildren()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(3)
                .child(list)
                .child(
                    Flow.row()
                        .coverChildren()
                        .childPadding(4)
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
                                    .size(28, 14)
                                    .value(
                                        new DoubleSyncValue(machine::getThreshold, machine::setThreshold).allowC2S()),
                                IKey.lang("tt.stellar_sensor.threshold")).setEnabledIf(
                                    ignored -> !analog.getBoolValue() && !reading.getValue()
                                        .isSwitch())))
                .child(
                    CommonWidgets.createInvertButtonRow(
                        new BooleanSyncValue(machine::isInverted, machine::setInverted).allowC2S())));
    }

    private static IWidget createChoice(Reading choice, EnumSyncValue<Reading, ?> reading, IntSyncValue value) {
        BooleanSupplier chosen = () -> reading.getValue() == choice;
        return new ButtonWidget<>().size(LIST_WIDTH - 6, 11)
            .background(new DynamicDrawable(() -> chosen.getAsBoolean() ? CHOSEN : IDrawable.EMPTY))
            .hoverBackground(new DynamicDrawable(() -> chosen.getAsBoolean() ? CHOSEN : HOVERED))
            .overlay(
                IKey.lang(choice.key())
                    .alignment(Alignment.CenterLeft)
                    .asIcon()
                    .marginLeft(3),
                IKey.dynamic(() -> valueText(choice, value.getIntValue()))
                    .alignment(Alignment.CenterRight)
                    .asIcon()
                    .marginRight(3))
            .onMousePressed(button -> {
                reading.setValue(choice);
                return true;
            });
    }

    private static String valueText(Reading choice, int value) {
        if (value < 0) return "--";
        return choice.isSwitch() ? StatCollector.translateToLocal("tt.stellar_sensor." + (value > 0 ? "yes" : "no"))
            : value + "%";
    }

    private static Flow createRow(IWidget control, IKey label) {
        return Flow.row()
            .coverChildren()
            .childPadding(2)
            .child(control)
            .child(label.asWidget());
    }
}
