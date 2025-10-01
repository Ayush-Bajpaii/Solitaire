package com.Games.Solitaire;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;

public class DeckManager {
    private final Stage stage;
    private final Deck deck;
    private final Array<Cards> wastePile;
    private final Label deckCountLabel;
    private final TextButton resetButton;
    private final float screenWidth;
    private final float screenHeight;
    private final Array<MoveHistory.Move> moveHistory;
    private final CardSelector cardSelector;
    public DeckManager(Stage stage, Deck deck, Array<Cards> wastePile, Label deckCountLabel,
                       TextButton resetButton, float screenWidth, float screenHeight,
                       Array<MoveHistory.Move> moveHistory, CardSelector cardSelector) {
        this.stage = stage;
        this.deck = deck;
        this.wastePile = wastePile;
        this.deckCountLabel = deckCountLabel;
        this.resetButton = resetButton;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.moveHistory = moveHistory;
        this.cardSelector = cardSelector;
    }
    public CardSelector getCardSelector() {
        return cardSelector;
    }
    public void resetDeck() {
        if (wastePile.isEmpty()) {
            return;
        }

        resetButton.setVisible(false);
        float stockX = screenWidth * 0.1f;
        float stockY = screenHeight * 0.1f;
        float delay = 0f;

        Array<Cards> cardsToReset = new Array<>(wastePile);
        Array<Cards> tempWastePile = new Array<>(wastePile);
        moveHistory.add(new MoveHistory.Move(tempWastePile, "reset"));
        wastePile.clear();

        for (Cards card : cardsToReset) {
            if (card == null) {
                wastePile.removeValue(null, true);
                continue;
            }

            card.addAction(Actions.sequence(
                Actions.delay(delay),
                Actions.parallel(
                    Actions.moveTo(stockX, stockY, 0.15f, Interpolation.smooth),
                    Actions.scaleTo(0.95f, 0.95f, 0.15f, Interpolation.sine),
                    Actions.rotateBy(10f, 0.15f, Interpolation.sine)
                ),
                Actions.run(() -> {
                    card.showBack();
                    card.setScale(1f);
                    card.setRotation(0f);
                    deck.addToBottom(card);
                })
            ));

            delay += 0.015f;
        }

        stage.addAction(Actions.sequence(
            Actions.delay(delay + 0.5f),
            Actions.run(() -> {
                clearStockActors();
                showRemainingStockWithAnimation();
                updateDeckCount();
                resetButton.setVisible(false);
                enableDeckTap();
            })
        ));
    }

    public void showRemainingStockWithAnimation() {
        float stockX = screenWidth * 0.1f;
        float stockY = screenHeight * 0.1f;
        float offset = 0.2f;
        int index = 0;

        clearStockActors();
        float delay = 0f;

        for (Cards card : deck.getCards()) {
            card.setPosition(stockX + index * offset, stockY + index * offset);
            card.setScale(0.8f);
            card.setColor(1, 1, 1, 0);
            card.showBack();
            card.clearListeners();
            stage.addActor(card);

            card.addAction(Actions.sequence(
                Actions.delay(delay),
                Actions.parallel(
                    Actions.fadeIn(0.1f, Interpolation.sine),
                    Actions.scaleTo(1f, 1f, 0.1f, Interpolation.smooth)
                )
            ));

            delay += 0.01f;
            index++;
        }
    }

    public void showFullStock() {
        clearStockActors();
        float stockX = screenWidth * 0.1f;
        float stockY = screenHeight * 0.1f;
        float offset = 0.2f;
        int index = 0;

        for (Cards card : deck.getCards()) {
            card.setPosition(stockX + index * offset, stockY + index * offset);
            card.showBack();
            card.clearListeners();
            card.clearActions();
            stage.addActor(card);
            index++;
        }
    }

    public void drawFromStock() {
        Cards card = deck.drawCard();
        if (card == null) {
            return;
        }

        float wasteX = Math.max(screenHeight, screenWidth) * .2f;
        float wasteY = screenHeight * 0.1f;
        stage.addActor(card);

        moveHistory.add(new MoveHistory.Move(card, wasteX, wasteY, true, -1, -1, "draw"));

        card.clearListeners();
        card.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                cardSelector.selectCard(card);
            }
        });

        card.addAction(Actions.sequence(
            Actions.moveTo(wasteX, wasteY, 0.2f),
            Actions.run(card::showFront),
            Actions.run(() -> {
                wastePile.add(card);
                cardSelector.incrementMoveCount();
            }),
            Actions.run(this::updateDeckCount),
            Actions.run(() -> {
                if (deck.size() == 0) {
                    resetButton.setVisible(true);
                }
            })
        ));
    }

    public void updateDeckCount() {
        deckCountLabel.setText("Deck: " + deck.size());
    }

    public Deck getDeck(){
        return deck;
    }

    public void enableDeckTap() {
        Image deckTouchArea = new Image(new TextureRegionDrawable(new TextureRegion(new Texture("transparent.png"))));
        float size2 = Math.min(screenHeight, screenWidth) * .16f;
        deckTouchArea.setSize(size2 * .7f, size2);
        deckTouchArea.setPosition(screenWidth * 0.1f, screenHeight * 0.1f);

        deckTouchArea.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                drawFromStock();
            }
        });

        stage.addActor(deckTouchArea);
    }

    private void clearStockActors() {
        for (Cards card : deck.getCards()) {
            card.remove();
        }
    }
}
