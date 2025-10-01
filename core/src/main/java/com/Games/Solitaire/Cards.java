package com.Games.Solitaire;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.Games.Solitaire.font.FontPool;
import com.Games.Solitaire.font.FontType;

public class Cards extends Image {
    private final String name;
    private final String suit;
    private final String rank;
    private final Texture suitTexture;
    private static Texture backTexture; // Shared back texture
    private static SpriteBatch batch; // Shared batch
    private static ShapeRenderer shapeRenderer; // Shared renderer
    private static BitmapFont font; // Shared font
    private boolean faceUp;
    private int row = -1;
    private int col = -1;
    private final float cardWidth;
    private final float cardHeight;
    private final float cornerRadius;

    public Cards(String suit, String rank, float cardWidth, float cardHeight) {
        super(); // Initialize without drawable
        this.suit = suit;
        this.rank = rank;
        this.name = rank + "_Of_" + suit;
        this.cardWidth = cardWidth;
        this.cardHeight = cardHeight;
        this.cornerRadius = cardWidth * 0.15f; // 15% of width for rounded corners
        this.faceUp = true;

        // Load suit texture based on suit
        switch (suit.toLowerCase()) {
            case "clubs":
                suitTexture = new Texture("img_club.png");
                break;
            case "diamond":
                suitTexture = new Texture("img_diamond.png");
                break;
            case "heart":
                suitTexture = new Texture("img_heart.png");
                break;
            case "spades":
                suitTexture = new Texture("img_spade.png");
                break;
            default:
                throw new IllegalArgumentException("Unknown suit: " + suit);
        }

        if (backTexture == null) {
            backTexture = new Texture("Back_red.png");
        }
        if (batch == null) {
            batch = new SpriteBatch();
        }
        if (shapeRenderer == null) {
            shapeRenderer = new ShapeRenderer();
        }

        if (font == null) {
            font = FontPool.obtain(FontType.FONT, 4);
        }

        setSize(cardWidth, cardHeight);
    }

    @Override
    public void draw(Batch parentBatch, float parentAlpha) {
        float x = getX();
        float y = getY();
        float borderThickness = 1f;

        // End the stage batch to use our own
        parentBatch.end();

        shapeRenderer.setProjectionMatrix(parentBatch.getProjectionMatrix());

        if (faceUp) {
            // 1️⃣ Draw outer border (black)
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.BLACK);

            // Outer rounded rectangle as 4 circles + center & side rectangles
            shapeRenderer.rect(x + cornerRadius, y + cornerRadius, cardWidth - 2 * cornerRadius, cardHeight - 2 * cornerRadius); // Center
            shapeRenderer.rect(x, y + cornerRadius, cornerRadius, cardHeight - 2 * cornerRadius); // Left
            shapeRenderer.rect(x + cardWidth - cornerRadius, y + cornerRadius, cornerRadius, cardHeight - 2 * cornerRadius); // Right
            shapeRenderer.rect(x + cornerRadius, y, cardWidth - 2 * cornerRadius, cornerRadius); // Bottom
            shapeRenderer.rect(x + cornerRadius, y + cardHeight - cornerRadius, cardWidth - 2 * cornerRadius, cornerRadius); // Top

            shapeRenderer.circle(x + cornerRadius, y + cornerRadius, cornerRadius, 32); // Bottom-left
            shapeRenderer.circle(x + cardWidth - cornerRadius, y + cornerRadius, cornerRadius,32); // Bottom-right
            shapeRenderer.circle(x + cornerRadius, y + cardHeight - cornerRadius, cornerRadius, 32); // Top-left
            shapeRenderer.circle(x + cardWidth - cornerRadius, y + cardHeight - cornerRadius, cornerRadius, 32); // Top-right
            shapeRenderer.end();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            Color c = getColor();
            shapeRenderer.setColor(c.r, c.g, c.b, c.a);

            float innerCorner = cornerRadius - borderThickness;
            float innerX = x + borderThickness;
            float innerY = y + borderThickness;
            float innerWidth = cardWidth - 2 * borderThickness;
            float innerHeight = cardHeight - 2 * borderThickness;

            // Inner rectangles
            shapeRenderer.rect(innerX + innerCorner, innerY + innerCorner, innerWidth - 2 * innerCorner, innerHeight - 2 * innerCorner); // Center
            shapeRenderer.rect(innerX, innerY + innerCorner, innerCorner, innerHeight - 2 * innerCorner); // Left
            shapeRenderer.rect(innerX + innerWidth - innerCorner, innerY + innerCorner, innerCorner, innerHeight - 2 * innerCorner); // Right
            shapeRenderer.rect(innerX + innerCorner, innerY, innerWidth - 2 * innerCorner, innerCorner); // Bottom
            shapeRenderer.rect(innerX + innerCorner, innerY + innerHeight - innerCorner, innerWidth - 2 * innerCorner, innerCorner); // Top

            // Corner circles
            shapeRenderer.circle(innerX + innerCorner, innerY + innerCorner, innerCorner, 32); // Bottom-left
            shapeRenderer.circle(innerX + innerWidth - innerCorner, innerY + innerCorner, innerCorner, 32); // Bottom-right
            shapeRenderer.circle(innerX + innerCorner, innerY + innerHeight - innerCorner, innerCorner, 32); // Top-left
            shapeRenderer.circle(innerX + innerWidth - innerCorner, innerY + innerHeight - innerCorner, innerCorner, 32); // Top-right

            shapeRenderer.end();

            batch.setProjectionMatrix(parentBatch.getProjectionMatrix());
            batch.begin();

            Color suitColor = (suit.equalsIgnoreCase("heart") || suit.equalsIgnoreCase("diamond")) ? Color.RED : Color.BLACK;
            font.setColor(suitColor);

            font.draw(batch, rank, x + 10, y + cardHeight * .9f);
            batch.setColor(suitColor);
            batch.draw(suitTexture, x + 45, y + cardHeight * .75f, 18, 18);

            batch.draw(suitTexture, x + (cardWidth - 30)/ 2f , y +( cardHeight - 30) / 2f , 30, 30);

            batch.end();
        } else {
            batch.setProjectionMatrix(parentBatch.getProjectionMatrix());
            batch.begin();
            batch.setColor(Color.WHITE);
            batch.draw(backTexture, x, y, cardWidth, cardHeight);
            batch.end();
        }

        parentBatch.begin();
    }

    @Override
    public void setColor(Color color) {
        super.setColor(color);
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
    }

    public String getCardName() {
        return name;
    }

    public String getSuit() {
        return suit;
    }

    public String getRank() {
        return rank;
    }

    public boolean isFaceUp() {
        return faceUp;
    }

    public int getValue() {
        switch (rank) {
            case "A":
                return 1;
            case "J":
                return 11;
            case "Q":
                return 12;
            case "K":
                return 13;
            default:
                try {
                    return Integer.parseInt(rank);
                } catch (NumberFormatException e) {
                    return 0;
                }
        }
    }

    public void showFront() {
        faceUp = true;
    }

    public void showBack() {
        faceUp = false;
    }

    public void setRowCol(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public static void disposeShared() {
        if (backTexture != null) {
            backTexture.dispose();
            backTexture = null;
        }
        if (batch != null) {
            batch.dispose();
            batch = null;
        }
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
            shapeRenderer = null;
        }
        if (font != null) {
            font = null;
        }
    }
}
