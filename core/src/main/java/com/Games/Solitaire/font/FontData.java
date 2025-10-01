package com.Games.Solitaire.font;

import static com.Games.Solitaire.helpers.Utils.getValue;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


public class FontData {
//    private TextureRegion bigTexture;
//    private Array<TextureRegion> bigTextureList;
////    private TextureRegion smallTexture;
//    private Array<TextureRegion> smallTextureList;
////    private Texture sTexture, bTexture;
//    private Array<Texture> sTextureList, bTextureList;
//    private FileHandle handle;

    private BitmapFont font;

    private Map<Float, Font> scaledFontMap = Collections.synchronizedMap(new HashMap<>());
    private Map<Float, Font> customScaledFontMap = Collections.synchronizedMap(new HashMap<>());


    protected FontData(FontType type) {
        font = new BitmapFont(Gdx.files.internal("fonts/" + type.value() + "/" + type.value() + ".fnt"), false);

//        bTextureList= new Array<>();
//        sTextureList= new Array<>();
//        bigTextureList = new Array<>();
//        smallTextureList = new Array<>();
////        bTexture = new Texture("fonts/" + type.value() + "/" + type.value() + ".png");
////        bTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
////        bigTexture = new TextureRegion(bTexture);
////        sTexture = new Texture("fonts/" + type.value() + "/" + type.value() + ".png");
////        sTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Linear);
////        smallTexture = new TextureRegion(sTexture);
//        int textureIndex = 0;
//        while (true) {
//            String textureFileName;
//            if(textureIndex!=0){
//                textureFileName = "fonts/" + type.value() + "/" + type.value() + textureIndex + ".png";
//            }else{
//                textureFileName = "fonts/" + type.value() + "/" + type.value() + ".png";
//            }
//            if (Gdx.files.internal(textureFileName).exists()) {
//                Texture texture = new Texture(textureFileName);
//                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
//                bTextureList.add(texture);
//                TextureRegion bigTexture1 = new TextureRegion(texture);
//                bigTextureList.add(bigTexture1);
//                texture = new Texture(textureFileName);
//                texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Linear);
//                sTextureList.add(texture);
//                TextureRegion smallTexture1 = new TextureRegion(texture);
//                smallTextureList.add(smallTexture1);
//                textureIndex++;
//            } else {
//                if(textureIndex==0) {
//                    textureIndex++;
//                    continue;
//                }
//                break;
//            }
//        }
//        handle = Gdx.files.internal("fonts/" + type.value() + "/" + type.value() + ".fnt");
    }

//    protected Array<TextureRegion>  getTextures(float size) {
//        if (size < 32) {
//            return smallTextureList;
//        } else {
//            return bigTextureList;
//        }
//    }

    public Font getFont(float size, ShaderProgram distanceShader) {
        float scale = getValue(getScale(size));
        if (scaledFontMap.containsKey(scale)) {
            Font font1 = scaledFontMap.get(scale);
            font1.getData().setScale(scale);
            return font1;
        } else {
            ScaledBitmapFontData scaledBitmapFontData = new ScaledBitmapFontData(font.getData());
            scaledBitmapFontData.setScale(scale);
            Font scaledFont = new Font(scaledBitmapFontData, font.getRegions(), size, distanceShader);
            scaledFontMap.put(scale, scaledFont);
            return scaledFont;
        }
    }

    public Font getFont(float size, ShaderProgram distanceShader, float dScale) {
        float scale = getValue(getScale(size));
        Font scaledFont;
        if (customScaledFontMap.containsKey(scale)) {
            scaledFont = customScaledFontMap.get(scale);
        } else {
            ScaledBitmapFontData scaledBitmapFontData = new ScaledBitmapFontData(font.getData());
            scaledBitmapFontData.setScale(scale);
            scaledFont = new Font(scaledBitmapFontData, font.getRegions(), size, distanceShader);
            customScaledFontMap.put(scale, scaledFont);
        }
        scaledFont.getData().setScale(dScale);
        return scaledFont;
    }

    protected float getSmoothing(float size) {
        float scale = size / 32.0f;
        return 0.25f / (4 * scale);
    }

    protected float getScale(float size) {
        if (size <= 0f) {
            size = 1;
        }
        return size / 16.0f;
    }

//    protected FileHandle getData() {
//        return handle;
//    }
//    protected BitmapFont.BitmapFontData getBitMapFontData() {
//        return new BitmapFont.BitmapFontData(handle,false);
//    }

    public void dispose() {
        font.dispose();
        for (Font f : scaledFontMap.values()) {
            f.dispose();
        }
        for (Font f : customScaledFontMap.values()) {
            f.dispose();
        }
        scaledFontMap.clear();
        customScaledFontMap.clear();
//        sTexture.dispose();
//        bTexture.dispose();
//        for (Texture t :
//                sTextureList) {
//            t.dispose();
//        }
//        for (Texture t :
//                bTextureList) {
//            t.dispose();
//        }
    }
}
