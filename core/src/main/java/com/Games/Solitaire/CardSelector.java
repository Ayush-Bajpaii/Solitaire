package com.Games.Solitaire;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Array;

public class CardSelector {
    private final Stage stage;
    private final Array<Cards> wastePile;
    private final Array<Cards> pyramidCards;
    private final Array<Cards> selectedCards;
    private final Array<MoveHistory.Move> moveHistory;
    private final float screenHeight,screenWidth;
    private final Solitaire solitaire;
    private final Screen previousScreen;
    private int moveCount;
    private PyramidManager pyramidManager;
    private final PlayScreen playScreen;

    public CardSelector(Stage stage, Array<Cards> wastePile, Array<Cards> pyramidCards,
                        Array<MoveHistory.Move> moveHistory,float screenWidth ,float screenHeight,
                        Solitaire solitaire, Screen previousScreen, PyramidManager pyramidManager, PlayScreen playScreen) {
        this.stage = stage;
        this.wastePile = wastePile;
        this.pyramidCards = pyramidCards;
        this.moveHistory = moveHistory;
        this.screenHeight = screenHeight;
        this.screenWidth = screenWidth;
        this.playScreen = playScreen;
        this.solitaire = solitaire;
        this.previousScreen = previousScreen;
        this.pyramidManager = pyramidManager;
        this.selectedCards = new Array<>();
        this.moveCount = 0;
    }

    public void setPyramidManager(PyramidManager pyramidManager) {
        this.pyramidManager = pyramidManager;
    }

    public void incrementMoveCount() {
        moveCount++;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void selectCard(Cards card) {
        if (card == null) return;
        if (selectedCards.size >= 2) return;

        boolean isWasteTop = !wastePile.isEmpty() && card == wastePile.peek();
        int cardIndex = pyramidCards.indexOf(card, true);
        boolean isInPyramid = cardIndex != -1;
        boolean isFreePyramid = isInPyramid && pyramidManager.isFree(card);

        if (isInPyramid) {
            Array<Cards> covers = pyramidManager.getCoveringCards(card);

            if (covers.size > 1) {
                return;
            }

            if (covers.size == 1) {
                Cards other = covers.first();
                if (card.getValue() + other.getValue() == 13 && pyramidManager.getCoveringCards(other).isEmpty()) {
                    if (!selectedCards.contains(card, true)) {
                        selectedCards.add(card);
                        card.setColor(Color.GREEN);
                    } else {
                        selectedCards.removeValue(card, true);
                        card.setColor(1f, 1f, 1f, 1f);
                    }
                    if (selectedCards.size == 2) {
                        checkPair(selectedCards.get(0), selectedCards.get(1));
                    }
                    return;
                }
                return;
            }

            for (Cards other : pyramidCards) {
                if (other.getRow() == card.getRow() - 1 &&
                    (other.getCol() == card.getCol() || other.getCol() == card.getCol() - 1)) {
                    if (card.getValue() + other.getValue() == 13) {
                        if (!selectedCards.contains(card, true)) {
                            selectedCards.add(card);
                            card.setColor(Color.GREEN);
                        } else {
                            selectedCards.removeValue(card, true);
                            card.setColor(1f, 1f, 1f, 1f);
                        }
                        if (selectedCards.size == 2) {
                            checkPair(selectedCards.get(0), selectedCards.get(1));
                        }
                        return;
                    }
                }
            }

            if (pyramidCards.isEmpty()) {
                VictoryDialog.showVictoryDialog(stage, screenWidth, screenHeight, solitaire, previousScreen);
                playScreen.onVictory();


            }
        }

        if (card.getValue() == 13 && (isWasteTop || isFreePyramid)) {
            moveCount++;
            moveHistory.add(new MoveHistory.Move(card, card.getX(), card.getY(),
                isWasteTop, card.getRow(), card.getCol(), "king"));

            if (isInPyramid) pyramidCards.removeValue(card, true);
            if (isWasteTop) wastePile.removeValue(card, true);

            card.addAction(Actions.sequence(
                Actions.parallel(
                    Actions.moveBy(0, -screenHeight, 0.5f, Interpolation.sine),
                    Actions.fadeOut(0.5f)
                ),
                Actions.run(card::remove)
            ));

            resetSelection();
            if (pyramidCards.isEmpty()) {
                VictoryDialog.showVictoryDialog(stage, screenWidth, screenHeight, solitaire, previousScreen);
                playScreen.onVictory();
            }
            return;
        }

        if (isWasteTop || isFreePyramid) {
            if (!selectedCards.contains(card, true)) {
                selectedCards.add(card);
                card.setColor(Color.GREEN);
            } else {
                selectedCards.removeValue(card, true);
                card.setColor(1f, 1f, 1f, 1f);
            }
        }

        if (selectedCards.size == 2) {
            checkPair(selectedCards.get(0), selectedCards.get(1));
        }
    }

    private void checkPair(Cards c1, Cards c2) {
        if (c1 == null || c2 == null) return;

        int sum = c1.getValue() + c2.getValue();

        boolean c1Free = pyramidCards.contains(c1, true) && pyramidManager.isFree(c1);
        boolean c2Free = pyramidCards.contains(c2, true) && pyramidManager.isFree(c2);
        boolean c1Waste = !wastePile.isEmpty() && c1 == wastePile.peek();
        boolean c2Waste = !wastePile.isEmpty() && c2 == wastePile.peek();

        boolean specialRule = false;
        if (sum == 13) {
            Array<Cards> covers1 = pyramidManager.getCoveringCards(c1);
            Array<Cards> covers2 = pyramidManager.getCoveringCards(c2);

            if ((covers2.size == 1 && covers2.contains(c1, true) && pyramidManager.getCoveringCards(c1).isEmpty()) ||
                (covers1.size == 1 && covers1.contains(c2, true) && pyramidManager.getCoveringCards(c2).isEmpty())) {
                specialRule = true;
            }
        }

        if (sum == 13 && ((c1Free && c2Free) || (c1Waste && c2Free) || (c2Waste && c1Free) || specialRule)) {
            moveCount++;
            moveHistory.add(new MoveHistory.Move(c1, c2, c1.getX(), c1.getY(), c2.getX(), c2.getY(),
                c1Waste, c2Waste, specialRule,
                c1.getRow(), c1.getCol(), c2.getRow(), c2.getCol(), "pair"));

            pyramidCards.removeValue(c1, true);
            pyramidCards.removeValue(c2, true);
            wastePile.removeValue(c1, true);
            wastePile.removeValue(c2, true);

            c1.addAction(Actions.sequence(
                Actions.parallel(
                    Actions.moveBy(0, -screenHeight, 0.5f, Interpolation.sine),
                    Actions.fadeOut(0.5f)
                ),
                Actions.run(c1::remove)
            ));
            c2.addAction(Actions.sequence(
                Actions.parallel(
                    Actions.moveBy(0, -screenHeight, 0.5f, Interpolation.sine),
                    Actions.fadeOut(0.5f)
                ),
                Actions.run(c2::remove)
            ));

            resetSelection();

            if (pyramidCards.isEmpty()) {
                VictoryDialog.showVictoryDialog(stage, screenWidth, screenHeight, solitaire, previousScreen);
                playScreen.onVictory();
            }
        } else {
            resetSelection();
        }
    }

    private void resetSelection() {
        for (Cards card : selectedCards) {
            card.setColor(1f, 1f, 1f, 1f);
        }
        selectedCards.clear();
    }
}
