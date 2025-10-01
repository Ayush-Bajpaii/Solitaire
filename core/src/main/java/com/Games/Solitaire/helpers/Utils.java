package com.Games.Solitaire.helpers;

import com.badlogic.gdx.graphics.Color;

public class Utils {
    private  Utils(){

    }

    public static float getValue( float input){
        return  Math.round(input * 100) / 100.0f;
    }

    public static Color getColor(String colorHex, float colorAlpha) {
        Color color = Color.valueOf(colorHex);
        color.a = colorAlpha;
        return color;
    }
}
