package com.Games.Solitaire;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.utils.Array;

public class Deck extends Group {
    private final Array<Cards> cards = new Array<>();

    public Deck() {
        buildDeck();
    }

    private void buildDeck() {
        String[] suits = {"Clubs", "Diamond", "Heart", "Spades"};
        String[] ranks = {
            "A", "2", "3", "4", "5", "6", "7",
            "8", "9", "10", "J", "Q", "K"
        };

        float screenHeight = Gdx.graphics.getHeight();
        float screenWidth = Gdx.graphics.getWidth();
        float size = Math.min(screenHeight, screenWidth) * .16f;

        for (String suit : suits) {
            for (String rank : ranks) {
                Cards card = new Cards(suit, rank, size * .7f, size);
                card.showBack(); // Start face down
                cards.add(card);
                addActor(card);
            }
        }
    }

    public Array<Cards> getCards() {
        return cards;
    }

    public void shuffle() {
        cards.shuffle();
        clearChildren();
        for (Cards card : cards) {
            addActor(card);
        }
    }

    public Cards drawCard() {
        if (cards.size == 0) return null;
        Cards top = cards.pop();
        top.remove();
        return top;
    }

    public Cards peekCard() {
        if (cards.size == 0) return null;
        return cards.peek();
    }

    public void addToBottom(Cards card) {
        if (card == null) return;
        card.showBack();
        cards.insert(0, card);
        addActor(card);
    }

    public void add(Cards card) {
        if (card == null) return;
        card.showBack();
        cards.add(card);
        addActor(card);
    }

    public void reset() {
        clearChildren();
        cards.clear();
        buildDeck();
    }

    public int size() {
        return cards.size;
    }

    public void dispose() {
        Cards.disposeShared();
    }
}
