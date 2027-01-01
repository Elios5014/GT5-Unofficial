package tectech.thing.gui;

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
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.PageButton;
import com.cleanroommc.modularui.widgets.PagedWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.common.CommonWidgets;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Group;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Reading;

public class MTEStellarSensorGui extends MTEHatchBaseGui<MTEStellarSensor> {

    private static final int LIST_WIDTH = 190, LIST_HEIGHT = 123, TAB_WIDTH = 36;
    private static final IDrawable CHOSEN = new Rectangle().color(0x6030D0FF),
        HOVERED = new Rectangle().color(0x30FFFFFF);

    public MTEStellarSensorGui(MTEStellarSensor sensor) {
        super(sensor);
    }

    @Override
    protected int getBasePanelWidth() {
        return 206;
    }

    @Override
    protected int getBasePanelHeight() {
        return 228;
    }

    /** Every reading with its value, on a page for each group, so that the player picks one at a glance. */
    @Override
    protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
        EnumSyncValue<Reading, ?> reading = new EnumSyncValue<>(Reading.class, machine::getReading, machine::setReading)
            .allowC2S();
        syncManager.syncValue("reading", reading);
        BooleanSyncValue analog = new BooleanSyncValue(machine::isAnalog, machine::setAnalog).allowC2S();
        syncManager.syncValue("analog", analog);
        IntSyncValue signal = new IntSyncValue(machine::getSignal);
        syncManager.syncValue("signal", signal);

        PagedWidget.Controller tabs = new PagedWidget.Controller();
        PagedWidget<?> pages = new PagedWidget<>().size(LIST_WIDTH, LIST_HEIGHT)
            .controller(tabs);
        Flow buttons = Flow.row()
            .coverChildren()
            .childPadding(2);
        for (Group group : Group.VALUES) {
            buttons.child(
                new PageButton(group.ordinal(), tabs).size(TAB_WIDTH, 14)
                    .overlay(
                        IKey.lang(group.key())
                            .scale(0.8F)));
            ListWidget<IWidget, ?> list = new ListWidget<>().size(LIST_WIDTH, LIST_HEIGHT);
            for (Reading choice : Reading.VALUES) {
                if (choice.group != group) continue;
                DoubleSyncValue value = new DoubleSyncValue(() -> machine.getValue(choice));
                syncManager.syncValue("value" + choice.ordinal(), value);
                list.child(createChoice(choice, reading, value));
            }
            pages.addPage(list);
        }
        // The client only learns the reading once the GUI is open
        reading
            .setChangeListener(() -> { if (tabs.isInitialised()) tabs.setPage(reading.getValue().group.ordinal()); });

        BooleanSupplier measures = () -> !reading.getValue()
            .isSwitch();
        return super.createContentSection(panel, syncManager).child(
            Flow.column()
                .coverChildren()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(3)
                .child(buttons)
                .child(pages)
                .child(
                    Flow.row()
                        .coverChildren()
                        .childPadding(4)
                        .child(
                            new ToggleButton().value(analog)
                                .overlay(true, GTGuiTextures.OVERLAY_BUTTON_CHECKMARK)
                                .overlay(false, GTGuiTextures.OVERLAY_BUTTON_CROSS)
                                .size(16)
                                .setEnabledIf(ignored -> measures.getAsBoolean()))
                        .child(
                            IKey.lang("tt.stellar_sensor.analog")
                                .asWidget()
                                .setEnabledIf(ignored -> measures.getAsBoolean())))
                .child(
                    Flow.row()
                        .coverChildren()
                        .collapseDisabledChild()
                        .childPadding(3)
                        .child(
                            IKey.dynamic(
                                () -> StatCollector.translateToLocal(
                                    "tt.stellar_sensor." + (analog.getBoolValue() ? "from" : "above")))
                                .asWidget()
                                .width(32))
                        .child(createLimit(machine::getThreshold, machine::setThreshold))
                        .child(
                            createRow(
                                IKey.lang("tt.stellar_sensor.to")
                                    .asWidget(),
                                createLimit(machine::getFull, machine::setFull))
                                    .setEnabledIf(ignored -> analog.getBoolValue()))
                        .child(
                            IKey.dynamic(() -> reading.getValue().unit)
                                .asWidget())
                        .setEnabledIf(ignored -> measures.getAsBoolean()))
                .child(
                    createRow(
                        CommonWidgets.createInvertButtonRow(
                            new BooleanSyncValue(machine::isInverted, machine::setInverted).allowC2S()),
                        IKey.dynamic(
                            () -> StatCollector
                                .translateToLocalFormatted("tt.stellar_controller.signal", signal.getIntValue()))
                            .asWidget())));
    }

    /** In the unit of the reading. It takes formulas and suffixes, such as 2e15 or 4k. */
    private static TextFieldWidget createLimit(DoubleSupplier getter, DoubleConsumer setter) {
        return new TextFieldWidget().numbersDouble()
            .size(58, 14)
            .value(new DoubleSyncValue(getter, setter).allowC2S());
    }

    private static IWidget createChoice(Reading choice, EnumSyncValue<Reading, ?> reading, DoubleSyncValue value) {
        BooleanSupplier chosen = () -> reading.getValue() == choice;
        return new ButtonWidget<>().size(LIST_WIDTH - 6, 11)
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
