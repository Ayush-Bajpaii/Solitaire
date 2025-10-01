package com.Games.Solitaire;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;

public class GameLogic {
    private final Stage stage;
    private final DeckManager deckManager;
    private final PyramidManager pyramidManager;
    private final CardSelector cardSelector;
    private final Array<Cards> pyramidCards;
    private final Array<MoveHistory.Move> moveHistory;
    private final PlayScreen playScreen;

    public GameLogic(Stage stage, Deck deck, Array<Cards> wastePile, Label deckCountLabel,
                     TextButton resetButton, Label movesLabel, float screenWidth, float screenHeight,
                     PlayScreen playScreen, Solitaire solitaire, Screen previousScreen) {
        this.stage = stage;
        this.pyramidCards = new Array<>();
        this.moveHistory = new Array<>();
        this.playScreen = playScreen;
        this.cardSelector = new CardSelector(stage, wastePile, pyramidCards, moveHistory, screenWidth, screenHeight, solitaire, previousScreen, null,playScreen);
        this.deckManager = new DeckManager(stage, deck, wastePile, deckCountLabel, resetButton, screenWidth, screenHeight, moveHistory, cardSelector);
        this.pyramidManager = new PyramidManager(stage, deck, pyramidCards, screenWidth, screenHeight, cardSelector,deckManager);
        cardSelector.setPyramidManager(pyramidManager);
    }

    public int getMoveCount() {
        return cardSelector.getMoveCount();
    }

    public Array<Cards> getPyramidCards() {
        return pyramidCards;
    }

    public Array<MoveHistory.Move> getMoveHistory() {
        return moveHistory;
    }
    public DeckManager getDeckManager() {
        return deckManager;
    }

    public void resetDeck() {
        deckManager.resetDeck();
    }

    public void showFullStock() {
        deckManager.showFullStock();
    }

    public void dealPyramidAnimated() {
        pyramidManager.dealPyramidAnimated();
        stage.addAction(Actions.sequence(
            Actions.delay(28 * 0.05f + 0.2f + 28 * 0.04f + 0.5f),
            Actions.run(() -> {
                deckManager.updateDeckCount();
                Gdx.app.log("GameLogic", "Post-pyramid deck count update: " + deckManager.getDeck().size());
            }),
            Actions.run(deckManager::enableDeckTap)
        ));
    }
}
