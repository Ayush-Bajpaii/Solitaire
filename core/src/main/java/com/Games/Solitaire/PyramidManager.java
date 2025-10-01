package com.Games.Solitaire;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;

public class PyramidManager {
    private final Stage stage;
    private final Deck deck;
    private final Array<Cards> pyramidCards;
    private final float screenWidth;
    private final float screenHeight;
    private final CardSelector cardSelector;
    private final DeckManager deckManager;

    public PyramidManager(Stage stage, Deck deck, Array<Cards> pyramidCards,
                          float screenWidth, float screenHeight, CardSelector cardSelector,DeckManager deckManager) {
        this.stage = stage;
        this.deck = deck;
        this.pyramidCards = pyramidCards;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.deckManager = deckManager;
        this.cardSelector = cardSelector;
    }

    public void dealPyramidAnimated() {
        float startY = screenHeight * 0.75f;
        float size = Math.min(screenHeight, screenWidth) * .13f;
        float cardSpacingX = size;
        float cardSpacingY = size * .7f;

        float delay = 0f;
        int cardsDrawn = 0;

        for (int row = 0; row < 7; row++) {
            for (int col = 0; col <= row; col++) {
                final int r = row;
                final int c = col;

                stage.addAction(Actions.sequence(
                    Actions.delay(delay),
                    Actions.run(() -> {
                        Cards card = deck.drawCard();
                        if (card == null) {
                            Gdx.app.log("PyramidManager", "No card drawn from deck at row=" + r + ", col=" + c);
                            return;
                        }

                        float targetX = (screenWidth - size) / 2f - (r * cardSpacingX / 2f) + (c * cardSpacingX);
                        float targetY = startY - (r * cardSpacingY);

                        card.setRowCol(r, c);

                        card.showBack();
                        stage.addActor(card);

                        card.clearListeners();

                        card.addListener(new ClickListener() {
                            @Override
                            public void clicked(InputEvent event, float x, float y) {
                                cardSelector.selectCard(card);
                            }
                        });
                        card.addAction(Actions.sequence(
                            Actions.parallel(
                                Actions.moveTo(targetX, targetY, 0.1f, Interpolation.smooth),
                                Actions.rotateBy(-20f, 0.15f, Interpolation.sine)
                            ),
                            Actions.run(() -> card.setRotation(0f))
                        ));

                        pyramidCards.add(card);
                        deckManager.updateDeckCount();
                        Gdx.app.log("PyramidManager", "Drew card for pyramid at row=" + r + ", col=" + c + ", deck size: " + deck.size());
                    })
                ));

                cardsDrawn++;
                delay += 0.05f;
            }
        }

        float flipStart = delay + 0.2f;
        stage.addAction(Actions.sequence(
            Actions.delay(flipStart),
            Actions.run(() -> {
                for (int i = 0; i < pyramidCards.size; i++) {
                    Cards card = pyramidCards.get(i);
                    card.addAction(Actions.sequence(
                        Actions.delay(i * 0.04f),
                        Actions.run(card::showFront)
                    ));
                }
            })
        ));

        Gdx.app.log("PyramidManager", "Total cards drawn for pyramid: " + cardsDrawn);
    }

    public boolean isFree(Cards card) {
        int row = card.getRow();
        int col = card.getCol();

        if (row == 6) return true;

        boolean coveredLeft = false;
        boolean coveredRight = false;

        for (Cards other : pyramidCards) {
            if (other == null) continue;
            if (other.getRow() == row + 1 && other.getCol() == col) coveredLeft = true;
            if (other.getRow() == row + 1 && other.getCol() == col + 1) coveredRight = true;
        }

        return !coveredLeft && !coveredRight;
    }

    public Array<Cards> getCoveringCards(Cards card) {
        Array<Cards> covers = new Array<>();
        int row = card.getRow();
        int col = card.getCol();

        for (Cards other : pyramidCards) {
            if (other == null) continue;
            if (other.getRow() == row + 1 &&
                (other.getCol() == col || other.getCol() == col + 1)) {
                covers.add(other);
            }
        }
        return covers;
    }
}
