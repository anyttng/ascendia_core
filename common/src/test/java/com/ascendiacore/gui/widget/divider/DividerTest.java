package com.ascendiacore.gui.widget.divider;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ascendiacore.gui.base.draw.RecordingCanvas;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.widget.divider.model.DividerMode;
import com.ascendiacore.gui.widget.divider.model.DividerStyle;

class DividerTest {
    private static final DividerStyle STYLE = new DividerStyle("test:plain", "test:capped");
    private static final int LEFT = 40;
    private static final int TOP = 30;
    private static final int WIDTH_PIXELS = 104;
    private static final int ROW_HEIGHT_PIXELS = 21;
    private static final int OUTSIDE = -1;

    @Test
    void plainLineIsOnePixelHighInTheMiddleOfItsRow() {
        assertEquals(List.of(new RecordingCanvas.Sprite("test:plain", LEFT, TOP + 10, WIDTH_PIXELS, 1)),
                draw(DividerMode.PLAIN));
    }

    @Test
    void cappedLineIsFivePixelsHighInTheMiddleOfItsRow() {
        assertEquals(List.of(new RecordingCanvas.Sprite("test:capped", LEFT, TOP + 8, WIDTH_PIXELS, 5)),
                draw(DividerMode.CAPPED));
    }

    @Test
    void naturalSizeIsItsOwnWidthAndTheHeightOfItsMode() {
        assertEquals(new Size(WIDTH_PIXELS, 1), divider(DividerMode.PLAIN).naturalSize(new RecordingCanvas()));
        assertEquals(new Size(WIDTH_PIXELS, 5), divider(DividerMode.CAPPED).naturalSize(new RecordingCanvas()));
    }

    private static List<RecordingCanvas.Sprite> draw(DividerMode mode) {
        RecordingCanvas canvas = new RecordingCanvas();
        divider(mode).draw(canvas, OUTSIDE, OUTSIDE);
        return canvas.sprites();
    }

    private static Divider divider(DividerMode mode) {
        Divider divider = new Divider(STYLE, mode);
        divider.setPosition(LEFT, TOP);
        divider.setSize(WIDTH_PIXELS, ROW_HEIGHT_PIXELS);
        return divider;
    }
}
