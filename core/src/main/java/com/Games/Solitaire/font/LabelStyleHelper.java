package com.Games.Solitaire.font;

import com.Games.Solitaire.helpers.Utils;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;


public class LabelStyleHelper {
    public static Label.LabelStyle getStyle(FontType fontType, float size, String color, float colorAlpha){
        return new Label.LabelStyle(FontPool.obtain(fontType,size), Utils.getColor(color, colorAlpha));
    }
    public static Label.LabelStyle getStyle(FontType fontType, float size){
        return getStyle(fontType, size, "#FFFFFF", 1);
    }
    public static Label.LabelStyle getStyle(FontType fontType, float size, String color){
        return getStyle(fontType, size, color, 1);
    }

    public static Label.LabelStyle getStyle(FontType fontType, float size, Color color){
        return new Label.LabelStyle(FontPool.obtain(fontType,size), color);
    }
}
