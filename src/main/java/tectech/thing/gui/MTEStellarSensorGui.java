package tectech.thing.gui;

import static gregtech.api.metatileentity.BaseTileEntity.TOOLTIP_DELAY;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.drawable.FluidDrawable;
import com.cleanroommc.modularui.drawable.ItemDrawable;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.BoolValue;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.DoubleSyncValue;
import com.cleanroommc.modularui.value.sync.EnumSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;
import com.cleanroommc.modularui.widgets.ToggleButton;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.cleanroommc.modularui.widgets.textfield.TextFieldWidget;

import gregtech.api.enums.Materials;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.GTWidgetThemes;
import gregtech.api.modularui2.common.CommonWidgets;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import tectech.thing.CustomItemList;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Advice;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Reading;
import tectech.thing.metaTileEntity.multi.stellar.MTEStellarSensor.Subject;

public class MTEStellarSensorGui extends MTEHatchBaseGui<MTEStellarSensor> {

    private static final int CHOICE_WIDTH = 93;
    /** As wide as the two choices. */
    static final int SCREEN_WIDTH = 2 * CHOICE_WIDTH + 4;
    private static final String LANG = "tt.stellar_sensor.";

    /** What the buttons show, or null for the subject of the chosen reading. Looking around changes no signal. */
    private Subject page;

    public MTEStellarSensorGui(MTEStellarSensor sensor) {
        super(sensor);
    }

    @Override
    protected int getBasePanelWidth() {
        return 204;
    }

    @Override
    protected int getBasePanelHeight() {
        return 172;
    }

    /** A matter or the star, what to read of it, then how the signal follows it. */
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

        DoubleSyncValue value = new DoubleSyncValue(machine::getValue);
        syncManager.syncValue("value", value);

        Flow subjects = Flow.row()
            .coverChildren()
            .childPadding(4);
        ParentWidget<?> pages = new ParentWidget<>().size(SCREEN_WIDTH, 15);
        for (Subject subject : Subject.VALUES) {
            subjects.child(createSubject(subject, reading));
            pages.child(createPage(subject, reading));
        }
        BooleanSupplier isSwitch = () -> reading.getValue()
            .isSwitch();
        return super.createContentSection(panel, syncManager).child(
            Flow.column()
                .coverChildren()
                .collapseDisabledChild()
                .crossAxisAlignment(Alignment.CrossAxis.START)
                .childPadding(3)
                .child(subjects)
                .child(
                    IKey.dynamic(() -> StatCollector.translateToLocal(getPage(reading).key()))
                        .asWidget())
                .child(pages)
                .child(
                    createScreen(
                        () -> StatCollector.translateToLocal(
                            reading.getValue()
                                .key()),
                        () -> {
                            Advice advice = reading.getValue()
                                .advise(value.getDoubleValue());
                            return (advice == null ? EnumChatFormatting.WHITE : advice.color) + reading.getValue()
                                .text(value.getDoubleValue());
                        },
                        () -> {
                            Advice advice = reading.getValue()
                                .advise(value.getDoubleValue());
                            return advice == null ? "" : advice.color + StatCollector.translateToLocal(advice.key());
                        }))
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

    /** A dark screen with a name, a big value and a word on it. */
    static IWidget createScreen(Supplier<String> name, Supplier<String> value, Supplier<String> detail) {
        return Flow.column()
            .size(SCREEN_WIDTH, 44)
            .padding(5, 4)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .widgetTheme(GTWidgetThemes.BACKGROUND_TERMINAL)
            .child(
                IKey.dynamic(name)
                    .color(0xA0A0A0)
                    .asWidget()
                    .height(10))
            .child(
                Flow.row()
                    .fullWidth()
                    .height(26)
                    .mainAxisAlignment(Alignment.MainAxis.SPACE_BETWEEN)
                    .child(
                        IKey.dynamic(value)
                            .scale(2)
                            .asWidget()
                            .height(18))
                    .child(
                        IKey.dynamic(detail)
                            .asWidget()
                            .height(10)));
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

    private Subject getPage(EnumSyncValue<Reading, ?> reading) {
        return page != null ? page : reading.getValue().subject;
    }

    private IWidget createSubject(Subject subject, EnumSyncValue<Reading, ?> reading) {
        return new ToggleButton()
            .value(new BoolValue.Dynamic(() -> getPage(reading) == subject, ignored -> page = subject))
            .overlay(
                icon(subject).asIcon()
                    .size(16))
            .size(20)
            .tooltip(tooltip -> tooltip.addLine(IKey.lang(subject.key())))
            .tooltipShowUpTimer(TOOLTIP_DELAY);
    }

    private static IDrawable icon(Subject subject) {
        return switch (subject) {
            case COOLANT -> new FluidDrawable().setFluid(Materials.Eternity.getMolten(1));
            case DTR -> new FluidDrawable().setFluid(Materials.DTR.getFluid(1));
            case WHITE -> new FluidDrawable().setFluid(Materials.WhiteDwarfMatter.getMolten(1));
            case BLACK -> new FluidDrawable().setFluid(Materials.BlackDwarfMatter.getMolten(1));
            case UNIVERSIUM -> new FluidDrawable().setFluid(Materials.Universium.getMolten(1));
            case STAR -> new ItemDrawable(CustomItemList.Machine_Multi_StellarReactor.get(1));
            case SAFETY -> GTGuiTextures.BUTTON_BOXED_EXCLAMATION_POINT_18x18;
        };
    }

    private IWidget createPage(Subject subject, EnumSyncValue<Reading, ?> reading) {
        Flow choices = Flow.row()
            .coverChildren()
            .childPadding(4);
        for (Reading choice : Reading.VALUES) {
            if (choice.subject == subject) choices.child(createChoice(choice, reading));
        }
        return choices.setEnabledIf(ignored -> getPage(reading) == subject);
    }

    private static ToggleButton createChoice(Reading choice, EnumSyncValue<Reading, ?> reading) {
        return new ToggleButton()
            .value(new BoolValue.Dynamic(() -> reading.getValue() == choice, ignored -> reading.setValue(choice)))
            .overlay(
                IKey.lang(choice.key() + ".button")
                    .color(0xFFFFFF))
            .size(CHOICE_WIDTH, 15)
            .tooltip(tooltip -> tooltip.addLine(IKey.lang(choice.key() + ".tooltip")))
            .tooltipShowUpTimer(TOOLTIP_DELAY);
    }

    private static Flow createRow(IWidget... widgets) {
        Flow row = Flow.row()
            .coverChildren()
            .childPadding(4);
        for (IWidget widget : widgets) row.child(widget);
        return row;
    }
}
