package com.ascendiacore.gui.widget.slot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.ascendiacore.gui.base.draw.Icon;
import com.ascendiacore.gui.base.draw.RecordingCanvas;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.property.Value;
import com.ascendiacore.gui.widget.slot.model.SlotStyle;

class SlotTest {
    private static final SlotStyle STYLE = new SlotStyle("test:slot", 0x80FFFFFF);
    private static final String FIRST = "test:first";
    private static final String SECOND = "test:second";
    private static final int LEFT = 40;
    private static final int TOP = 30;
    private static final int ROOM_WIDTH_PIXELS = 58;
    private static final int ROOM_HEIGHT_PIXELS = 28;
    private static final int ROOM_SLOT_LEFT = LEFT + 20;
    private static final int ROOM_SLOT_TOP = TOP + 5;
    private static final int OUTSIDE = -1;

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void emptySlotDrawsItsSpriteAlone() {
        place(Slot.empty(STYLE)).draw(canvas, OUTSIDE, OUTSIDE);
        assertEquals(List.of(frame(LEFT, TOP)), canvas.sprites());
        assertEquals(List.of(), canvas.overlays());
    }

    @Test
    void iconSitsInsideTheBorderAndFollowsItsRule() {
        Value<Icon> icon = Value.of(Icon.sprite(FIRST));
        Slot slot = place(new Slot(STYLE, icon));
        slot.draw(canvas, OUTSIDE, OUTSIDE);
        icon.set(Icon.sprite(SECOND));
        slot.draw(canvas, OUTSIDE, OUTSIDE);
        assertEquals(List.of(frame(LEFT, TOP), icon(FIRST), frame(LEFT, TOP), icon(SECOND)), canvas.sprites());
    }

    @Test
    void hoverLightensTheInsideAfterTheIconIsDrawn() {
        List<Integer> overlaysBeforeIcon = new ArrayList<>();
        Slot slot = place(Slot.of(STYLE, (target, x, y) -> overlaysBeforeIcon.add(canvas.overlays().size())));
        slot.draw(canvas, LEFT, TOP);
        assertEquals(List.of(0), overlaysBeforeIcon);
        assertEquals(List.of(new RecordingCanvas.Fill(LEFT + Slot.BORDER_PIXELS, TOP + Slot.BORDER_PIXELS, Icon.SIZE_PIXELS,
                Icon.SIZE_PIXELS, STYLE.hoverColor())), canvas.overlays());
    }

    @Test
    void slotInALargerRoomKeepsItsSizeInTheMiddleAndIsHoveredThereAlone() {
        Slot slot = Slot.empty(STYLE);
        slot.setPosition(LEFT, TOP);
        slot.setSize(ROOM_WIDTH_PIXELS, ROOM_HEIGHT_PIXELS);
        slot.draw(canvas, ROOM_SLOT_LEFT - 1, ROOM_SLOT_TOP);
        assertEquals(List.of(frame(ROOM_SLOT_LEFT, ROOM_SLOT_TOP)), canvas.sprites());
        assertEquals(List.of(), canvas.overlays());
        slot.draw(canvas, ROOM_SLOT_LEFT, ROOM_SLOT_TOP);
        assertEquals(1, canvas.overlays().size());
    }

    @Test
    void naturalSizeIsTheIconAndItsBorder() {
        assertEquals(new Size(18, 18), Slot.empty(STYLE).naturalSize(canvas));
    }

    private static Slot place(Slot slot) {
        slot.setPosition(LEFT, TOP);
        slot.setSize(Slot.SIZE_PIXELS, Slot.SIZE_PIXELS);
        return slot;
    }

    private static RecordingCanvas.Sprite frame(int left, int top) {
        return new RecordingCanvas.Sprite(STYLE.sprite(), left, top, Slot.SIZE_PIXELS, Slot.SIZE_PIXELS);
    }

    private static RecordingCanvas.Sprite icon(String sprite) {
        return new RecordingCanvas.Sprite(sprite, LEFT + Slot.BORDER_PIXELS, TOP + Slot.BORDER_PIXELS, Icon.SIZE_PIXELS,
                Icon.SIZE_PIXELS);
    }
}
