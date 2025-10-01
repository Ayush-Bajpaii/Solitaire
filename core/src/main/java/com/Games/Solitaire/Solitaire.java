package com.Games.Solitaire;

import com.Games.Solitaire.font.FontPool;
import com.badlogic.gdx.Game;

public class Solitaire extends Game {

    @Override
    public void create() {
        FontPool.init();
        setScreen(new GameScreen(this));

    }

    @Override
    public void dispose(){
        FontPool.dispose();
    }
}
