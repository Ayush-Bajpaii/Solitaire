package com.Games.Solitaire;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;

public class MoveHistory {
    private final Stage stage;
    private final Deck deck;
    private final Array<Cards> wastePile;
    private final Array<Cards> pyramidCards;
    private final float screenWidth;
    private final float screenHeight;
    private final TextButton resetButton;
    private final Label deckCountLabel;
    private int moveCount;
    private final DeckManager deckManager;

    public static class Move {
        public Cards card1, card2;
        public float x1, y1, x2, y2;
        public boolean card1FromWaste, card2FromWaste;
        public boolean isSpecialRule;
        public int card1Row, card1Col, card2Row, card2Col;
        public String moveType;
        public Array<Cards> wastePileCards;

        public Move(Cards card1, float x1, float y1, boolean card1FromWaste, int card1Row, int card1Col, String moveType) {
            this.card1 = card1;
            this.x1 = x1;
            this.y1 = y1;
            this.card1FromWaste = card1FromWaste;
            this.card1Row = card1Row;
            this.card1Col = card1Col;
            this.moveType = moveType;
            this.wastePileCards = null;
        }

        public Move(Cards card1, Cards card2, float x1, float y1, float x2, float y2,
                    boolean card1FromWaste, boolean card2FromWaste, boolean isSpecialRule,
                    int card1Row, int card1Col, int card2Row, int card2Col, String moveType) {
            this.card1 = card1;
            this.card2 = card2;
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.card1FromWaste = card1FromWaste;
            this.card2FromWaste = card2FromWaste;
            this.isSpecialRule = isSpecialRule;
            this.card1Row = card1Row;
            this.card1Col = card1Col;
            this.card2Row = card2Row;
            this.card2Col = card2Col;
            this.moveType = moveType;
            this.wastePileCards = null;
        }

        public Move(Array<Cards> wastePileCards, String moveType) {
            this.wastePileCards = wastePileCards;
            this.moveType = moveType;
            this.card1 = null;
            this.card2 = null;
            this.x1 = 0;
            this.y1 = 0;
            this.x2 = 0;
            this.y2 = 0;
            this.card1Row = -1;
            this.card1Col = -1;
            this.card2Row = -1;
            this.card2Col = -1;
        }
    }

    public MoveHistory(Stage stage, Deck deck, Array<Cards> wastePile, Array<Cards> pyramidCards,
                       float screenWidth, float screenHeight, TextButton resetButton,
                       Label deckCountLabel, DeckManager deckManager) {
        this.stage = stage;
        this.deck = deck;
        this.wastePile = wastePile;
        this.pyramidCards = pyramidCards;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.resetButton = resetButton;
        this.deckCountLabel = deckCountLabel;
        this.deckManager = deckManager;
        this.moveCount = 0;
    }

    public void setMoveCount(int moveCount) {
        this.moveCount = moveCount;
    }

    public void undo(Array<Move> moveHistory) {
        if (moveHistory.size == 0) {
            Gdx.app.log("MoveHistory", "No moves to undo");
            return;
        }

        Move lastMove = moveHistory.pop();
        float stockX = screenWidth * 0.1f;
        float stockY = screenHeight * 0.1f;
        float wasteX = Math.max(screenHeight, screenWidth) * .2f;
        float wasteY = screenHeight * 0.1f;

        if (lastMove.moveType.equals("draw")) {
            Cards c = lastMove.card1;
            if (c != null && wastePile.contains(c, true)) {
                wastePile.removeValue(c, true);
                stage.addActor(c);
                c.setPosition(lastMove.x1, lastMove.y1);
                c.setColor(1f, 1f, 1f, 1f);
                c.showFront();
                c.addAction(Actions.sequence(
                    Actions.parallel(
                        Actions.moveTo(stockX, stockY, 0.2f, Interpolation.smooth),
                        Actions.fadeIn(0.2f, Interpolation.sine)
                    ),
                    Actions.run(c::showBack),
                    Actions.run(() -> {
                        deck.add(c);
                        deckManager.showRemainingStockWithAnimation();
                        deckManager.updateDeckCount();
                        deckManager.enableDeckTap();
                        resetButton.setVisible(deck.size() == 0 && !wastePile.isEmpty());
                        Gdx.app.log("MoveHistory", "Undo: Restored " + c.getRank() + " to top of deck");
                    })
                ));
                moveCount = Math.max(0, moveCount - 1);
            }
            return;
        }

        if (lastMove.moveType.equals("reset")) {
            Array<Cards> tempWastePile = new Array<>(lastMove.wastePileCards);
            float delay = 0f;

            deck.getCards().clear();
            wastePile.clear();

            for (Cards c : tempWastePile) {
                if (c == null) {
                    Gdx.app.log("MoveHistory", "Null card found in wastePileCards!");
                    continue;
                }
                wastePile.add(c);
                stage.addActor(c);
                c.toFront();
                c.setPosition(stockX, stockY);
                c.setColor(1f, 1f, 1f, 0f);
                c.showBack();
                c.addAction(Actions.sequence(
                    Actions.delay(delay),
                    Actions.parallel(
                        Actions.moveTo(wasteX, wasteY, 0.2f, Interpolation.smooth),
                        Actions.fadeIn(0.2f, Interpolation.sine)
                    ),
                    Actions.run(c::showFront)
                ));
                delay += 0.015f;
            }

            stage.addAction(Actions.sequence(
                Actions.delay(delay + 0.2f),
                Actions.run(() -> {
                    deckManager.updateDeckCount();
                    resetButton.setVisible(deck.size() == 0 && !wastePile.isEmpty());
                    Gdx.app.log("MoveHistory", "Undo: Restored waste pile with " + tempWastePile.size + " cards, deck size: " + deck.size());
                })
            ));
            return;
        }

        if (lastMove.moveType.equals("king")) {
            Cards c = lastMove.card1;
            if (c != null) {
                stage.addActor(c);
                c.setPosition(lastMove.x1, lastMove.y1 - screenHeight);
                c.setRowCol(lastMove.card1Row, lastMove.card1Col);
                c.setColor(1f, 1f, 1f, 0f);
                c.showFront();
                c.addAction(Actions.sequence(
                    Actions.parallel(
                        Actions.moveBy(0, screenHeight, 0.5f, Interpolation.sine),
                        Actions.fadeIn(0.5f, Interpolation.sine)
                    ),
                    Actions.run(() -> c.setColor(1f, 1f, 1f, 1f))
                ));

                if (lastMove.card1FromWaste) {
                    if (!wastePile.contains(c, true)) wastePile.add(c);
                    Gdx.app.log("MoveHistory", "Undo: Restored " + c.getRank() + " to waste pile");
                } else {
                    if (!pyramidCards.contains(c, true)) pyramidCards.add(c);
                    Gdx.app.log("MoveHistory", "Undo: Restored " + c.getRank() + " to pyramid at row=" + lastMove.card1Row + ", col=" + lastMove.card1Col);
                }

                moveCount = Math.max(0, moveCount - 1);
                deckManager.updateDeckCount();
                resetButton.setVisible(deck.size() == 0 && !wastePile.isEmpty());
            }
            return;
        }

        if (lastMove.moveType.equals("pair")) {
            Cards c1 = lastMove.card1;
            Cards c2 = lastMove.card2;
            moveCount = Math.max(0, moveCount - 1);

            if (c1 != null && c2 != null) {
                Cards backCard = (lastMove.card1Row < lastMove.card2Row) ? c1 : c2;
                Cards frontCard = (backCard == c1) ? c2 : c1;

                stage.addActor(backCard);
                float bx = (backCard == c1) ? lastMove.x1 : lastMove.x2;
                float by = (backCard == c1) ? lastMove.y1 : lastMove.y2;
                int brow = (backCard == c1) ? lastMove.card1Row : lastMove.card2Row;
                int bcol = (backCard == c1) ? lastMove.card1Col : lastMove.card2Col;
                boolean bFromWaste = (backCard == c1) ? lastMove.card1FromWaste : lastMove.card2FromWaste;

                backCard.setPosition(bx, by - screenHeight);
                backCard.setRowCol(brow, bcol);
                backCard.setColor(1f, 1f, 1f, 0f);
                backCard.showFront();
                backCard.addAction(Actions.sequence(
                    Actions.parallel(
                        Actions.moveBy(0, screenHeight, 0.5f, Interpolation.sine),
                        Actions.fadeIn(0.5f, Interpolation.sine)
                    ),
                    Actions.run(() -> backCard.setColor(1f, 1f, 1f, 1f))
                ));
                if (bFromWaste) {
                    if (!wastePile.contains(backCard, true)) wastePile.add(backCard);
                } else {
                    if (!pyramidCards.contains(backCard, true)) pyramidCards.add(backCard);
                }

                stage.addActor(frontCard);
                float fx = (frontCard == c1) ? lastMove.x1 : lastMove.x2;
                float fy = (frontCard == c1) ? lastMove.y1 : lastMove.y2;
                int frow = (frontCard == c1) ? lastMove.card1Row : lastMove.card2Row;
                int fcol = (frontCard == c1) ? lastMove.card1Col : lastMove.card2Col;
                boolean fFromWaste = (frontCard == c1) ? lastMove.card1FromWaste : lastMove.card2FromWaste;

                frontCard.setPosition(fx, fy - screenHeight);
                frontCard.setRowCol(frow, fcol);
                frontCard.setColor(1f, 1f, 1f, 0f);
                frontCard.showFront();
                frontCard.addAction(Actions.sequence(
                    Actions.parallel(
                        Actions.moveBy(0, screenHeight, 0.5f, Interpolation.sine),
                        Actions.fadeIn(0.5f, Interpolation.sine)
                    ),
                    Actions.run(() -> frontCard.setColor(1f, 1f, 1f, 1f))
                ));
                if (fFromWaste) {
                    if (!wastePile.contains(frontCard, true)) wastePile.add(frontCard);
                } else {
                    if (!pyramidCards.contains(frontCard, true)) pyramidCards.add(frontCard);
                }

                deckManager.updateDeckCount();
                resetButton.setVisible(deck.size() == 0 && !wastePile.isEmpty());
                Gdx.app.log("MoveHistory", "Undo: Restored pair " +
                    backCard.getRank() + " (behind) & " + frontCard.getRank() + " (front), specialRule=" + lastMove.isSpecialRule);
            }
        }
    }
}
