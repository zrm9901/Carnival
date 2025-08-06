package com.mygame;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public class Card extends Image {
    public final Suit suit;
    public final Rank rank;
    public boolean visible = false;
    public TextureRegion front, back;

    public Card(Suit suit, Rank rank, TextureAtlas cards, boolean visible) {
        super();
        this.suit = suit;
        this.rank = rank;
        this.back = cards.findRegion((this.suit == Suit.Clubs || this.suit == Suit.Spades) ? "BlackBack" : "RedBack");
        this.front = cards.findRegion(this.toString());
        this.visible = visible;
        this.setDrawable(new TextureRegionDrawable(visible ? front : back));

    }

    @Override
    public String toString() {
        return suit + "" + rank;
    }

    public void flip() {
        this.setDrawable(new TextureRegionDrawable((this.visible) ? this.back : this.front));
        this.visible = !this.visible;
    }
    
    public enum Suit {
        Clubs, Diamonds, Hearts, Spades;
    }

    public enum Rank {
        Two, Three, Four, Five, Six, Seven, Eight, Nine, Ten, Jack, Queen, King, Ace;
    }

}