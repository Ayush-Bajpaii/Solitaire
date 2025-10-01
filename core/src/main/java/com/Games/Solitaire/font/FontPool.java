package com.Games.Solitaire.font;

import static com.Games.Solitaire.helpers.Utils.getValue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

import java.util.HashMap;

public class FontPool {
    private static FontPool pool;
    private HashMap<String, Font> fontHashMap = new HashMap<String, Font>();
    private HashMap<FontType, FontData> dataHashMap = new HashMap<FontType, FontData>();
    private ShaderProgram distanceShader;
    private float density;

    private FontPool() {
        this.density = Gdx.graphics.getWidth() / 360f;
        this.density = getValue(this.density);
        clear();
        loadShader();
    }



    public static void init() {
        pool = null;
    }

    public static void dispose() {
        if (pool != null) {
            pool.disposePool();
        }
    }

    private static FontPool instance() {
        if (pool == null) {
            pool = new FontPool();
        }
        return pool;
    }

    public static void setDensity(float density) {
        instance().density = density;
    }

    public static Font obtain(FontType type, float size) {
        Font font = instance().getFont(type, size);
        font.setFontStyle(null);
        return font;
    }


    public static Font obtainGame(FontType type, float size) {
        return instance().getGameFont(type, size);
    }
    public static Font obtainGame(FontType type, float size,float scale) {
        return instance().getGameFont(type, size,scale);
    }
    public static Font createNewFont(FontType type, float size) {
        return instance().getNewFont(type, size);
    }

    private void clear() {
        fontHashMap.clear();
        dataHashMap.clear();
    }

    private void loadShader() {
        ShaderProgram.pedantic = false;
        distanceShader = new ShaderProgram(Gdx.files.internal("Shaders/distance.vert"), Gdx.files.internal("Shaders/distance.frag"));
        boolean compiled = distanceShader.isCompiled();
    }


    private synchronized Font getGameFont(FontType type, float size) {
        if (distanceShader == null) loadShader();
        size = getValue(size);
        FontData fontData;
        if (dataHashMap.containsKey(type)) {
            fontData = dataHashMap.get(type);
        } else {
            fontData = new FontData(type);
            dataHashMap.put(type, fontData);
        }
        return fontData.getFont(size,distanceShader);
    }

    private synchronized Font getGameFont(FontType type, float size,float scale) {
        if (distanceShader == null) loadShader();
        size = getValue(size);
        FontData fontData;
        if (dataHashMap.containsKey(type)) {
            fontData = dataHashMap.get(type);
        } else {
            fontData = new FontData(type);
            dataHashMap.put(type, fontData);
        }
        return fontData.getFont(size,distanceShader,scale);
    }

    private synchronized Font getFont(FontType type, float size) {
        if (distanceShader == null) loadShader();
        size = density * size;
        size = getValue(size);
        FontData fontData;
        if (dataHashMap.containsKey(type)) {
            fontData = dataHashMap.get(type);
        } else {
            fontData = new FontData(type);
            dataHashMap.put(type, fontData);
        }
        return fontData.getFont(size,distanceShader);
    }

    private synchronized Font getNewFont(FontType type, float size) {
        if (distanceShader == null) loadShader();
        size = density * size;
        size = getValue(size);
        FontData fontData;
        fontData = new FontData(type);
        return fontData.getFont(size,distanceShader);
    }

    private void disposePool() {
        distanceShader.dispose();
        for (Font font : fontHashMap.values()) {
            if (font != null) {
                font.dispose();
            }
        }

        for (FontData data : dataHashMap.values()) {
            if (data != null) {
                data.dispose();
            }
        }
    }
}
