package it.polimi.ingsw.client.gui.dataformat;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DataFormat;

/**
 * This class defines a set of custom data formats for use within the clipboard or other
 * data-transfer-related contexts.
 */
public class MyDataFormats {

    public static final DataFormat FAKE_EMPTY = new DataFormat("application/fake-empty");
    public static final DataFormat TIMER_FORMAT = new DataFormat("application/timer");
    public static final DataFormat COMPONENT_SET = new DataFormat("application/component-set");
    public static final DataFormat COMPONENT_REMOVE = new DataFormat("application/component-remove");
    public static final DataFormat COMPONENT_REMOVE_FROM_HAND = new DataFormat("application/component-remove-from-hand");
    public static final DataFormat COMPONENT_PLACE_BOOKED = new DataFormat("application/component-place-booked");
    public static final DataFormat ALIEN_ADD = new DataFormat("application/alien-add");
    public static final DataFormat CREW_MEMBER_ADD = new DataFormat("application/crew-member-add");
    public static final DataFormat GOODS_SET = new DataFormat("application/goods-set");
    public static final DataFormat GOODS_MOVE = new DataFormat("application/goods-remove");
    public static final DataFormat ACTIVATE = new DataFormat("application/activate");

/*================================PUBBLIC METHODS AREA==================================*/
    public static void clearClipboard() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.put(FAKE_EMPTY, "");
        clipboard.setContent(content);
    }

}
