package com.Games.Solitaire.font;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class FontUtils {

    /**
     * returns Roboto regular type Label style
     * @param size is a label size
     * @param hexColorCode is hex color code for label
    * */
    public static Label.LabelStyle getRobotoRegularLabelStyle(float size, String hexColorCode) {
        return new Label.LabelStyle(FontPool.obtain(FontType.FONT, size), Color.valueOf(hexColorCode));
    }
    public static Label.LabelStyle getRobotoMediumLabelStyle(float size, String hexColorCode) {
        return new Label.LabelStyle(FontPool.obtain(FontType.FONT, size), Color.valueOf(hexColorCode));
    }

    public static Label.LabelStyle getRobotoBoldLabelStyle(float size, String hexColorCode) {
        return new Label.LabelStyle(FontPool.obtain(FontType.FONT, size), Color.valueOf(hexColorCode));
    }
    public static Label.LabelStyle getRobotoLightLabelStyle(float size, String hexColorCode) {
        return new Label.LabelStyle(FontPool.obtain(FontType.FONT, size), Color.valueOf(hexColorCode));
    }
}
