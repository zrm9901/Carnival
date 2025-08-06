package com.mygame;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Collections;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygame.Card.Rank;
import com.mygame.Card.Suit;
import com.mygame.Logic.Heap;
import com.mygame.Main.GameState;

public class Results implements Screen {
    ArrayList<Card> temp = new ArrayList<>();
    int players;
    GameState state;
    float overlap;
    Skin skin; 
    TextureAtlas cards;
    int cw;
    int ch;
    float sw, sh;
    Stage stage;
    float tw;
    float quad;
    float ew;
    int s;
    BitmapFont font;
    SpriteBatch batch ;
    HashMap<Integer, Hands> hnds;
    Main game;
    public Results(GameState state, Main game, float overlap, int players,Skin skin, TextureAtlas cards) {
        this.game = game;
        this.state = state;
        this.players = players;
        this.overlap = overlap;
        this.skin = skin;
        this.cards = cards;
        TextureRegion b = cards.findRegion("ClubsAce");
        this.cw = b.getRegionWidth();
        this.ch = b.getRegionHeight();
        this.sh = Gdx.graphics.getHeight();
        this.sw = Gdx.graphics.getWidth();
        this.stage = new Stage();
        this.s = state.hands.get(0).size();

        this.ew = this.cw * this.overlap;
        this.tw = this.ew * (this.s - 1) + this.cw;
        this.quad = (this.sh / 2) - 20;
        this.batch = new SpriteBatch();
        this.font = new BitmapFont();
        Gdx.input.setInputProcessor(stage);

    }

    public Group Hands(int player) {
        Group g = new Group();
        ArrayList<Card> h = this.state.hands.get(player);
        System.out.println(h);
        float scale = this.quad / this.tw;
        for (int j = 0; j < this.s; j++) {
            Card c = h.get(j);
            float x = j * this.cw * this.overlap * scale;
            c.setSize(this.cw * scale, this.ch * scale);
            c.setPosition(x, 0);
            g.addActor(c);
        } 
        return g;
            
    }
    public void show() {
        
        HashMap<Integer, Hands> outcomes = new HashMap<>();
        this.hnds = outcomes;
        for (int i = 0; i < this.players; i++) {
            outcomes.put(i, BestHand(state.hands.get(i)));
            Group t = Hands(i);
            switch(i) {
                case 0:
                    t.setPosition(0,  this.sh - this.quad);
                    break;
                case 1:
                    t.setPosition(this.sw - quad, this.sh - quad);
                    break;
                case 2:
                    t.setPosition(this.sw - quad, 0);
                    break;
                case 3:
                    t.setPosition(0, 0);
                    break;
            }
            this.stage.addActor(t);
        }


        int maxOrdinal = Integer.MAX_VALUE;
        List<Integer> winners = new ArrayList<>();

        for (Map.Entry<Integer, Hands> entry : outcomes.entrySet()) {
            int ord = entry.getValue().ordinal();
            if (ord < maxOrdinal) {
                maxOrdinal = ord;
                winners.clear();
                winners.add(entry.getKey());
            } else if (ord == maxOrdinal) {
                winners.add(entry.getKey());
            }
        }

        for (int i : winners) {
            state.scores[i]+=state.chips;
        }

        TextButton button = (state.handsize > 0) ? new TextButton("Next Round",this.skin) : new TextButton("Overall Results",this.skin);
        button.setPosition(sw / 2, sh - 100);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                System.out.println("clicked");
                GameState state = Results.this.state;
                state.hands = new HashMap<>();
                Gdx.app.postRunnable(() -> {
                    Results.this.game.setScreen((state.handsize > 0) ? state.play() : state.win());
                });
                
                
            }   
        });
        this.stage.addActor(button);
        this.state.tick();
    }

    public void render(float delta) {
        ScreenUtils.clear(0.2f, 0f, 0f, 1f);
        this.stage.act(delta);
        this.stage.draw();
        double x = 150;
        this.batch.begin();
        for (int i = 0; i < this.players; i++) {
            int score = state.scores[i];
            font.draw(batch, "Player " + (i + 1) + " Score: " + score, (float) x * i, (float) sh - 20);
            if (this.hnds != null) {
                font.draw(batch, "Player " + (i + 1) + " Hand: " + this.hnds.get(i), (float) 50, (float) sh - (20 * i + 50));
            }
        }

        this.batch.end();
    }

    public void resize(int width, int height) {

    }
    public void pause() {

    }
    public void resume() {

    }
    public void hide() {

    }
    public void dispose() {
    }

    public void SuitSort(ArrayList<Card> hand) {
        hand.sort(Comparator.comparing((Card c) -> c.suit.ordinal()).thenComparingInt(c -> c.rank.ordinal()));
    }
     public void RankSort(ArrayList<Card> hand) {
        hand.sort(Comparator.comparing((Card c)  -> c.rank.ordinal()).thenComparingInt(c -> c.suit.ordinal()));
    }

    enum Hands {
        StraightFlush,FourOfAKind,FullHouse,Flush,Straight, ThreeOfAKind, OnePair,HighCard
    }

    public Hands BestHand(ArrayList<Card> hand) {
        hand.sort((a, b) -> b.rank.ordinal() - a.rank.ordinal());

        ArrayList<Hands> found = new ArrayList<>();

        Map<Rank, Integer> rankCounts = new HashMap<>();
        Map<Suit, Integer> suitCounts = new HashMap<>();
        for (Card c : hand) {
            rankCounts.put(c.rank, rankCounts.getOrDefault(c.rank, 0) + 1);
            suitCounts.put(c.suit, suitCounts.getOrDefault(c.suit, 0) + 1);
        }

        Suit flushSuit = null;
        for (Map.Entry<Suit, Integer> entry : suitCounts.entrySet()) {
            if (entry.getValue() >= 5) {
                flushSuit = entry.getKey();
                break;
            }
        }

        List<Card> flushCards = new ArrayList<>();
        if (flushSuit != null) {
            for (Card c : hand) {
                if (c.suit == flushSuit) flushCards.add(c);
            }
        }

        List<Rank> ranks = hand.stream().map(c -> c.rank).distinct().toList();
        if (hasStraight(ranks)) found.add(Hands.Straight);
        if (!flushCards.isEmpty()) {
            List<Rank> flushRanks = flushCards.stream().map(c -> c.rank).distinct().toList();
            if (hasStraight(flushRanks)) found.add(Hands.StraightFlush);
        }

        if (flushSuit != null) found.add(Hands.Flush);

        int pairs = 0, trips = 0, quads = 0;
        for (int count : rankCounts.values()) {
            if (count == 4) quads++;
            else if (count == 3) trips++;
            else if (count == 2) pairs++;
        }

        if (quads > 0) found.add(Hands.FourOfAKind);
        if (trips > 0 && pairs > 0) found.add(Hands.FullHouse);
        else if (trips > 0) found.add(Hands.ThreeOfAKind);
        else if (pairs == 1) found.add(Hands.OnePair);
        else found.add(Hands.HighCard);

        found.sort(Comparator.comparing(Hands::ordinal));
        return found.get(0);
    }

    private boolean hasStraight(List<Rank> ranks) {
        List<Integer> values = ranks.stream().map(Rank::ordinal).toList();

        int count = 1;
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i - 1) - values.get(i) == 1) {
                count++;
                if (count >= 5) return true;
            } else if (values.get(i - 1) != values.get(i)) {
                count = 1;
            }
        }

        return values.contains(Rank.Ace.ordinal()) &&
            values.contains(Rank.Two.ordinal()) &&
            values.contains(Rank.Three.ordinal()) &&
            values.contains(Rank.Four.ordinal()) &&
            values.contains(Rank.Five.ordinal());
    }

}
