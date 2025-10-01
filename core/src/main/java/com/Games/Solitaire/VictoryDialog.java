package com.Games.Solitaire;

import com.Games.Solitaire.font.FontPool;
import com.Games.Solitaire.font.FontType;
import com.Games.Solitaire.font.LabelStyleHelper;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;

public class VictoryDialog {
    public static void showVictoryDialog(Stage stage, float screenWidth, float screenHeight,
                                         Solitaire solitaire, Screen previousScreen) {
        stage.setKeyboardFocus(null);
        stage.setScrollFocus(null);

        Label.LabelStyle labelStyle = LabelStyleHelper.getStyle(FontType.FONT, 5, Color.BLACK);

        Texture buttons = new Texture("button.png");
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = new TextureRegionDrawable(new TextureRegion(buttons));
        buttonStyle.font = FontPool.obtain(FontType.FONT, 3);
        buttonStyle.fontColor = Color.YELLOW;
        buttonStyle.downFontColor = Color.BLUE;

        Window.WindowStyle windowStyle = new Window.WindowStyle();
        windowStyle.titleFont = FontPool.obtain(FontType.FONT, 3);
        windowStyle.titleFontColor = Color.WHITE;

        float popUpWidth = Math.max(screenHeight, screenWidth) * .35f;
        float popUpHeight = Math.min(screenHeight, screenWidth) * .33f;

        Dialog victoryDialog = new Dialog("", windowStyle) {
            @Override
            public float getPrefWidth() {
                return popUpWidth;
            }

            @Override
            public float getPrefHeight() {
                return popUpHeight;
            }
        };

        int w = (int) popUpWidth * 2;
        int h = (int) popUpHeight * 2;
        int radius = 80;

        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.YELLOW);

        pixmap.fillRectangle(radius, 0, w - 2 * radius, h);
        pixmap.fillRectangle(0, radius, w, h - 2 * radius);

        pixmap.fillCircle(radius, radius, radius);
        pixmap.fillCircle(w - radius - 1, radius, radius);
        pixmap.fillCircle(radius, h - radius - 1, radius);
        pixmap.fillCircle(w - radius - 1, h - radius - 1, radius);

        Texture pixmapTexture = new Texture(pixmap);
        pixmapTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();

        victoryDialog.setBackground(new TextureRegionDrawable(new TextureRegion(pixmapTexture)));

        victoryDialog.setPosition(
            (screenWidth - popUpWidth) / 2,
            (screenHeight - popUpHeight) / 2
        );

        if (labelStyle == null || labelStyle.font == null) {
            Gdx.app.error("VictoryDialog", "Font not loaded, fallback font used");
            labelStyle = new Label.LabelStyle(new BitmapFont(), Color.valueOf("#FFFF33"));
        }
        Label victoryLabel = new Label("Congrats! You won the game!", labelStyle);
        victoryLabel.setAlignment(Align.center);
        victoryLabel.setWrap(true);
        victoryLabel.setWidth(popUpWidth * 0.9f);

        victoryDialog.getContentTable().add(victoryLabel)
            .width(popUpWidth * 0.9f)
            .padTop(20).expand().center().row();

        TextButton okButton = new TextButton("OK", buttonStyle);
        okButton.setColor(Color.BLACK);
        okButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                victoryDialog.clearActions();
                victoryDialog.setOrigin(Align.center);

                victoryDialog.addAction(Actions.sequence(
                    Actions.parallel(
                        Actions.sequence(
                            Actions.scaleTo(1.1f, 1.1f, 0.1f),
                            Actions.scaleTo(0f, 0f, 0.2f)
                        )
                    ),
                    Actions.run(() -> {
                        victoryDialog.setVisible(false);
                        solitaire.setScreen(previousScreen);
                    })
                ));
            }
        });

        victoryDialog.getContentTable().add(okButton)
            .width(popUpWidth * .30f)
            .height(popUpHeight * .3f)
            .padTop(20)
            .padBottom(30)
            .center();

        victoryDialog.setModal(true);
        victoryDialog.setMovable(false);
        victoryDialog.setResizable(false);

        victoryDialog.show(stage);
    }
}
