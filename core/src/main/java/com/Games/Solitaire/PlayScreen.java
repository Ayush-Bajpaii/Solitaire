package com.Games.Solitaire;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.Games.Solitaire.font.FontPool;
import com.Games.Solitaire.font.FontType;
import com.Games.Solitaire.font.LabelStyleHelper;

public class PlayScreen implements Screen {
    private final Solitaire solitaire;
    private final float screenWidth, screenHeight;
    private final Stage stage;
    private final Screen previousScreen;
    private final Deck deck;
    private Label deckCountLabel;
    private TextButton resetButton, undoButton;
    private final Array<Cards> wastePile = new Array<>();
    private final GameLogic gameLogic;
    private final MoveHistory moveHistory;
    private Label timeLabel;
    private Label movesLabel;
    private float elapsedTime;
    private Game game;

    private boolean isGameActive = true;


    public PlayScreen(Solitaire solitaire, Screen previousScreen, Game game) {
        this.solitaire = solitaire;
        this.previousScreen = previousScreen;
        this.game = game;
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();

        float size = Math.max(screenHeight, screenWidth) * .05f;

        OrthographicCamera camera = new OrthographicCamera(screenWidth, screenHeight);
        camera.setToOrtho(false);
        FitViewport viewport = new FitViewport(screenWidth, screenHeight, camera);
        stage = new Stage(viewport);
        Gdx.input.setInputProcessor(stage);

        Texture backgroundTexture = new Texture("Green_Background.png");
        Image image = new Image(backgroundTexture);
        image.setSize(screenWidth, screenHeight);

        Texture buttonTexture = new Texture("button.png");
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = new TextureRegionDrawable(new TextureRegion(buttonTexture));
        buttonStyle.font = FontPool.obtain(FontType.FONT, 4);
        buttonStyle.fontColor = Color.BLACK;
        buttonStyle.downFontColor = Color.BLUE;

        TextButton backButton = new TextButton("Back", buttonStyle);
        backButton.setColor(Color.YELLOW);
        backButton.setSize(screenWidth * .2f, size);

        float posX = Math.max(screenHeight, screenWidth) * .2f;

        resetButton = new TextButton("Reset", buttonStyle);
        resetButton.setColor(Color.YELLOW);
        resetButton.setPosition(posX, screenHeight * 0.07f - 40);
        resetButton.setVisible(false);
        resetButton.setSize(screenWidth * .08f, size * .6f);

        undoButton = new TextButton("Undo", buttonStyle);
        undoButton.setColor(Color.YELLOW);

        undoButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                moveHistory.undo(gameLogic.getMoveHistory());
                Gdx.app.log("PlayScreen", "Undo button clicked");
            }
        });

        Label.LabelStyle labelStyle = LabelStyleHelper.getStyle(FontType.FONT, 4, "#FFFF33");
        timeLabel = new Label("Time: 0", labelStyle);
        movesLabel = new Label("Moves: 0", labelStyle);

        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (previousScreen != null) {
                    solitaire.setScreen(previousScreen);
                }
            }
        });

        TextButton newGame = new TextButton("New Game", buttonStyle);
        newGame.setColor(Color.YELLOW);

        newGame.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                solitaire.setScreen(new PlayScreen(solitaire, previousScreen, game));
                Gdx.app.log("PlayScreen", "New PlayScreen created for new game");
            }
        });

        float labelSize = Math.min(screenHeight, screenWidth) * .15f;

        Table table = new Table();
        table.setFillParent(true);
        table.top();
        table.add(backButton).width(screenWidth * .15f).height(size).padLeft(20).padRight(10).padTop(10).left();
        table.add(timeLabel).width(labelSize).padRight(screenHeight * .20f).padLeft(20).padTop(20).left();
        table.add(movesLabel).width(labelSize).padLeft(5).padRight(10).padTop(20).expandX().right();
        table.add(newGame).width(screenWidth * .15f).height(size).padRight(20).padTop(10).right().expandX().row();

        table.add().expand();
        table.add().expand();
        table.add().expand();
        table.add(undoButton).width(screenWidth * .1f).height(size * .6f).padRight(20).padTop(10).bottom().right().padBottom(20);

        deck = new Deck();
        deck.shuffle();

        stage.addActor(image);
        Group uiGroup = new Group();
        uiGroup.setSize(screenWidth, screenHeight);

        stage.addActor(uiGroup);

        uiGroup.addActor(resetButton);
        uiGroup.addActor(table);

        Label.LabelStyle deckCountStyle = LabelStyleHelper.getStyle(FontType.FONT, 4, "#F8F1E7");
        deckCountLabel = new Label("Deck: " + deck.size(), deckCountStyle);
        deckCountLabel.setPosition(screenWidth * 0.1f, screenHeight * 0.07f - 40);
        uiGroup.addActor(deckCountLabel);

        gameLogic = new GameLogic(stage, deck, wastePile, deckCountLabel, resetButton, movesLabel, screenWidth, screenHeight, this, solitaire, previousScreen);
        moveHistory = new MoveHistory(stage, deck, wastePile, gameLogic.getPyramidCards(), screenWidth, screenHeight, resetButton, deckCountLabel, gameLogic.getDeckManager());

        gameLogic.showFullStock();
        gameLogic.dealPyramidAnimated();

        resetButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                gameLogic.resetDeck();
            }
        });
    }

    public void onVictory() {
        isGameActive = false;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (isGameActive) {
            elapsedTime += delta;
            int minutes = (int) elapsedTime / 60;
            int seconds = (int) elapsedTime % 60;
            timeLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
        }
        movesLabel.setText("Moves: " + gameLogic.getMoveCount());

        stage.act();
        stage.draw();
    }

    public Game getGame() {
        return game;
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        elapsedTime = 0;
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
