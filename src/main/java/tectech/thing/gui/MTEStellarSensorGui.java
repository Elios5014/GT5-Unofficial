package tectech.thing.gui;

import static gregtech.api.metatileentity.BaseTileEntity.TOOLTIP_DELAY;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.DynamicDrawable;
import com.cleanroommc.modularui.drawable.Rectangle;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.BoolValue;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.common.CommonWidgets;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Reading;

public class MTEStellarSensorGui extends MTEHatchBaseGui<MTEStellarSensor> {

    private static final int LIST_WIDTH = 190;
    private static final String LANG = "tt.stellar_sensor.";
    private static final IDrawable CHOSEN = new Rectangle().color(0x6030D0FF),
        HOVERED = new Rectangle().color(0x30FFFFFF);

    public MTEStellarSensorGui(MTEStellarSensor sensor) {
        super(sensor);
    }

    @Override
    protected int getBasePanelWidth() {
        return 204;
    }

    @Override
    protected int getBasePanelHeight() {
        return 220;
    }

    /** What a player wires, with its value, then what it takes to send the chosen one. */
    @Override
    protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
        EnumSyncValue<Reading, ?> reading = new EnumSyncValue<>(Reading.class, machine::getReading, machine::setReading)
            .allowC2S();
        syncManager.syncValue("reading", reading);
        BooleanSyncValue analog = new BooleanSyncValue(machine::isAnalog, machine::setAnalog).allowC2S();
        syncManager.syncValue("analog", analog);
        BooleanSyncValue inverted = new BooleanSyncValue(machine::isInverted, machine::setInverted).allowC2S();
        syncManager.syncValue("inverted", inverted);
        IntSyncValue signal = new IntSyncValue(machine::getSignal);
        syncManager.syncValue("signal", signal);

        Flow list = Flow.column()
            .coverChildren();
        for (Reading choice : Reading.VALUES) {
            if (!choice.listed) continue;
            DoubleSyncValue value = new DoubleSyncValue(() -> machine.getValue(choice));
            syncManager.syncValue("value" + choice.ordinal(), value);
            list.child(createChoice(choice, reading, value));
        }
        BooleanSupplier isSwitch = () -> reading.getValue()
            .isSwitch();
        return super.createContentSection(panel, syncManager).child(
            Flow.column()
                .coverChildren()
                .collapseDisabledChild()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(3)
                .child(list)
                .child(
                    CommonWidgets.createInvertButtonRow(inverted)
                        .setEnabledIf(ignored -> isSwitch.getAsBoolean()))
                .child(
                    createRow(createMode(analog, false), createMode(analog, true))
                        .setEnabledIf(ignored -> !isSwitch.getAsBoolean()))
                .child(
                    createRow(
                        new ToggleButton().value(inverted)
                            .overlay(
                                false,
                                IKey.lang(LANG + "above")
                                    .color(0xFFFFFF))
                            .overlay(
                                true,
                                IKey.lang(LANG + "below")
                                    .color(0xFFFFFF))
                            .size(40, 14),
                        createLimit(machine::getThreshold, machine::setThreshold),
                        unit(reading)).setEnabledIf(ignored -> !isSwitch.getAsBoolean() && !analog.getBoolValue()))
                .child(
                    createRow(
                        label("zero"),
                        createLimit(machine::getFrom, machine::setFrom),
                        label("full"),
                        createLimit(machine::getTo, machine::setTo),
                        unit(reading)).setEnabledIf(ignored -> !isSwitch.getAsBoolean() && analog.getBoolValue()))
                .child(
                    IKey.dynamic(
                        () -> StatCollector
                            .translateToLocalFormatted("tt.stellar_controller.signal", signal.getIntValue()))
                        .asWidget()));
    }

    private static IWidget label(String key) {
        return IKey.lang(LANG + key)
            .asWidget();
    }

    private static IWidget unit(EnumSyncValue<Reading, ?> reading) {
        return IKey.dynamic(
            () -> reading.getValue()
                .isSwitch() ? "" : reading.getValue().unit)
            .asWidget();
    }

    private static IWidget createMode(BooleanSyncValue analog, boolean mode) {
        return new ToggleButton()
            .value(new BoolValue.Dynamic(() -> analog.getBoolValue() == mode, ignored -> analog.setBoolValue(mode)))
            .overlay(IKey.lang(LANG + (mode ? "analog" : "on_off")))
            .size(50, 14);
    }

    /** In the unit of the reading. It takes formulas, such as 2e13. */
    private static TextFieldWidget createLimit(DoubleSupplier getter, DoubleConsumer setter) {
        return new TextFieldWidget().numbersDouble()
            .size(50, 14)
            .value(new DoubleSyncValue(getter, setter).allowC2S());
    }

    private static IWidget createChoice(Reading choice, EnumSyncValue<Reading, ?> reading, DoubleSyncValue value) {
        BooleanSupplier chosen = () -> reading.getValue() == choice;
        return new ButtonWidget<>().size(LIST_WIDTH, 11)
            .background(new DynamicDrawable(() -> chosen.getAsBoolean() ? CHOSEN : IDrawable.EMPTY))
            .hoverBackground(new DynamicDrawable(() -> chosen.getAsBoolean() ? CHOSEN : HOVERED))
            .overlay(
                IKey.lang(choice.key())
                    .alignment(Alignment.CenterLeft)
                    .asIcon()
                    .marginLeft(3),
                IKey.dynamic(() -> choice.text(value.getDoubleValue()))
                    .alignment(Alignment.CenterRight)
                    .asIcon()
                    .marginRight(3))
            .tooltip(tooltip -> tooltip.addLine(IKey.lang(choice.key() + ".tooltip")))
            .tooltipShowUpTimer(TOOLTIP_DELAY)
            .onMousePressed(button -> {
                reading.setValue(choice);
                return true;
            });
    }

    private static Flow createRow(IWidget... widgets) {
        Flow row = Flow.row()
            .coverChildren()
            .childPadding(4);
        for (IWidget widget : widgets) row.child(widget);
        return row;
    }
}
