package com.Games.Solitaire;

import com.Games.Solitaire.font.FontPool;
import com.Games.Solitaire.font.LabelStyleHelper;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SplitPane;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.Games.Solitaire.font.FontType;

public class GameScreen implements Screen {
    private Game game;
    private Solitaire solitaire;
    OrthographicCamera camera;
    private FitViewport viewport;
    private Stage stage;
    private Texture texture, buttonTexture;
    private Image image;
    float screenWidth, screenHeight;

    public GameScreen(Solitaire solitaire) {
        this.solitaire = solitaire;

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        camera = new OrthographicCamera(screenWidth, screenHeight);
        camera.setToOrtho(false);
        viewport = new FitViewport(screenWidth, screenHeight, camera);

        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        texture = new Texture("Solitaire_background.png");
        image = new Image(texture);
        image.setSize(screenWidth, screenHeight);

        buttonTexture = new Texture("button.png");
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = FontPool.obtain(FontType.FONT, 6);
        buttonStyle.fontColor = Color.BLACK;
        buttonStyle.up = new TextureRegionDrawable(new TextureRegion(buttonTexture));
        buttonStyle.downFontColor = Color.BLUE;


        TextButton startButton = new TextButton("Start Game", buttonStyle);
        startButton.setColor(Color.CYAN);
        TextButton exitButton = new TextButton("Exit", buttonStyle);
        exitButton.setColor(Color.CYAN);

        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                solitaire.setScreen(new PlayScreen(solitaire, GameScreen.this,game));
                FontPool.init();
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Label.LabelStyle style = LabelStyleHelper.getStyle(FontType.FONT, 20, "#FFFF33");
        Label gameName = new Label("Solitaire", style);

        Label.LabelStyle style1 = LabelStyleHelper.getStyle(FontType.FONT, 3, "#FF2EFF");
        Label footnote = new Label("Play Games for fun", style1);

        Stack stack = new Stack();
        stack.setSize(screenWidth, screenHeight);
        stack.add(image);

        Table parentTable = new Table();
        parentTable.setFillParent(true);

        Table titleTable = new Table();
        titleTable.add(gameName).padBottom(screenHeight * 0.1f);

        float size = Math.max(screenHeight, screenWidth) * .08f;
        Table buttonTable = new Table();
        buttonTable.add(startButton).width(screenWidth * .27f).height(size).padBottom(30).row();
        buttonTable.add(exitButton).width(screenWidth * .27f).height(size).padTop(20);

        Table footnoteTable = new Table();
        footnoteTable.add(footnote);

        parentTable.add(titleTable).expand().top().padTop(screenHeight * 0.08f).row();
        parentTable.add(buttonTable).expandY().top().padBottom(screenHeight * .08f).row();
        parentTable.add(footnoteTable).expand().bottom().padBottom(screenHeight * 0.01f);

        stack.add(parentTable);
        stage.addActor(stack);

    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act();
        stage.draw();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {}
}
