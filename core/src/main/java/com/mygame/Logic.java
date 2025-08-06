package com.mygame;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.HashMap;

public class Logic implements Screen {
    int width;
    Deck deck;
    int players;
    int turn = 0;
    int handsize;
    int heapsize;
    HashMap<Integer, ArrayList<Card>> hands = new HashMap<>();
    HashMap<Integer, Heap> heaps = new HashMap<>();
    Stage stage;
    Skin skin;
    TextureAtlas cards;
    int cw, ch;
    int claimed = 0;
    int round = 0;
    ArrayList<Boolean> skip = new ArrayList<>();
    int sw = Gdx.graphics.getWidth(); 
    int sh = Gdx.graphics.getHeight();
    Main.GameState state;
    Main game;
    
    int bw = 600, bh = 600;
    float overlap;
    public Logic(Main game, Main.GameState state, int players, int handsize, int heapsize, Skin skin, TextureAtlas cards, float overlap) {
        this.width = 100;
        this.cards = cards;
        this.deck = new Deck();
        this.handsize = handsize;
        this.heapsize = heapsize;
        this.players = players;
        this.state = state;
        this.stage = new Stage(new FitViewport(this.sw, this.sh));;
        this.skin = skin;
        this.game = game;
        this.state = state;
        this.overlap = overlap;

        for (int i = 0; i < players; i++) {
            this.skip.add(false);
        }
        AtlasRegion cardBounds = cards.findRegion("ClubsAce");
        this.cw = cardBounds.getRegionWidth();
        this.ch = cardBounds.getRegionHeight(); 
    }

    public void show() {
        setup();
        Gdx.input.setInputProcessor(this.stage);
    }

    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0.2f, 1f);
        this.stage.act(Gdx.graphics.getDeltaTime());
        this.stage.draw();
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
        this.stage.dispose();
    }


    public void setup() {
        for (int i = 0; i < players; i++) {
            ArrayList<Card> drew = deck.Draw(handsize, true);
            this.hands.put(i, drew);
        }
        for (int i = 0; i < 4; i++) {
            Heap h = new Heap(this.heapsize);
            this.heaps.put(i, h);
        }
        double hw = (int) this.sw / 2;
        double hh = (int) this.sh / 2; 
        final double s = 1.8;
        Table h = genHeaps((float)this.overlap, (int)(this.sw/ s));
        h.setPosition((float)(hw - h.getWidth() / 2), (float)(hh - h.getHeight() / 2));
        h.setBackground(skin.newDrawable("white", Color.FIREBRICK));
        this.stage.addActor(h);
                  
        for (int i = 0; i < this.players; i++) {
            boolean vert = (i % 2 == 0) ? false : true;
            Table t = construct(vert, i);
            t.pack();
            double tw = t.getWidth();
            double th = t.getHeight();

            switch (i) {
                case 0: 
                    t.setPosition( (float) (hw - tw / 2), (float)(this.sh - th));
                    break;
                case 3:
                     t.setPosition(0, (float) (hh - (th / 2)));
                    break;
                case 2:
                    t.setPosition((float) (hw - tw / 2), 0);
                    break;
                case 1:
                    t.setPosition((float) (this.sw - tw), (float) (hh - (th / 2)));
                    break;
            }
            this.stage.addActor(t);
            
        }
        
        Table player = Logic.this.stage.getRoot().findActor(Integer.toString(0));
        player.setBackground(skin.newDrawable("white", Color.GREEN));
    }

    public Table genHeaps(float overlap, int width) {
        Table base = new Table();
        base.setSize(width,width);

        for (int i = 0; i < 4; i++) {
            Table t = new Table();
            switch(i) {
                case 0: 
                    t.setName("0");
                    break;
                case 1: 
                    t.setName("1");
                    break;
                case 2: 
                    t.setName("2");
                    break;
                case 3: 
                    t.setName("3");
                    break;
            }
            Group g = new Group();
            Heap h = heaps.get(i);
            t.setUserObject(h);
            int s = h.contains.size();
            float ew = this.cw * overlap;
            float tw = ew * (s - 1) + this.cw;
            float quad = (width / 2) - 20;
            float scale = quad / tw;
            for (int j = 0; j < s; j++) {
                Card c = h.contains.get(j);
                float x = j * this.cw * overlap * scale;
                c.setSize(this.cw * scale, this.ch * scale);
                
                c.setPosition(x, 0);
                g.addActor(c);
            } 
            g.setPosition(0,quad - this.ch * scale);
            t.setSize(quad, quad);
            t.addActor(g);
            TextButton button = new TextButton("Take Initiative", this.skin);
            button.setUserObject(i);
            button.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    TextButton btn = (TextButton)event.getListenerActor(); 
                    Table heap = (Table) btn.getParent();
                    Heap l = (Heap) heap.getUserObject();
                    if (l.claim(Logic.this.turn)) {
                        heap.setBackground(Logic.this.skin.newDrawable("white", Color.DARK_GRAY));
                        Table hand = (Table) Logic.this.stage.getRoot().findActor(Integer.toString(turn));
                        hand.setBackground(Logic.this.skin.newDrawable("white", Color.GRAY));

                        
                        Logic.this.skip.set(Logic.this.turn, true);

                       
                        Logic.this.claimed++;
                        
                        if (Logic.this.claimed >= Logic.this.players) {

                            for (int i = 0; i < 4; i++) {
                                Heap h = Logic.this.heaps.get(i);
                                if (h.claimed == -1) continue;
                                h.flipAll(true);
                                h.addToHand();
                                
                                state.hands.put(h.claimed,Logic.this.hands.get(h.claimed));
                            }
                            Logic.this.stage.clear();

                            if (Logic.this.handsize > 1) {
                                Logic.this.heapsize++;
                                Logic.this.handsize--;
                            }
                            Gdx.app.postRunnable(() -> {
                                Logic.this.game.setScreen(Logic.this.state.results());
                            });
                            return;
                        }

                        Logic.this.turn++;
                        
                        Logic.this.turn %= Logic.this.players;
                        while (Logic.this.skip.get(Logic.this.turn)) {
                            Logic.this.turn++;
                            Logic.this.turn %= Logic.this.players;
                        }
                        
                        Turn();
                        
                        Table player = Logic.this.stage.getRoot().findActor(Integer.toString(Logic.this.turn));
                        player.setBackground(skin.newDrawable("white", Color.GREEN));
                    }
                }   
            });
            t.row();
            t.addActor(button);          
            
            switch(i) {
                case 0:
                    t.setPosition(0, width - quad);
                    break;
                case 1:
                    t.setPosition(width - quad, width - quad);
                    break;
                case 2:
                    t.setPosition(width - quad, 0);
                    break;
                case 3:
                    t.setPosition(0, 0);
                    break;
            }
            base.addActor(t);

        }
        return base;
    }
    public Table construct(boolean vertical, int player) {
        float rat = (float) this.width / (float)this.cw;
        Table container = new Table();
        container.setBackground(skin.newDrawable("white", Color.GRAY));
        TextButton button = new TextButton("Stall", this.skin);
        button.setUserObject(player);
        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                TextButton btn = (TextButton)event.getListenerActor();
                int playerId = (Integer)btn.getUserObject();
                if (Logic.this.turn == playerId && Logic.this.round < Logic.this.heapsize) {
                    
                    Table hand = (Table) btn.getParent().getParent();
                    hand.setBackground(Logic.this.skin.newDrawable("white", Color.GRAY));
                    
                    Logic.this.turn++;
                    Turn();
                    Table player = Logic.this.stage.getRoot().findActor(Integer.toString(Logic.this.turn));
                    player.setBackground(skin.newDrawable("white", Color.GREEN));
                    
                } else {
                    System.out.println("invalid button");
                }
            }
        });

        Table top = new Table();
        top.add(button).width((int)(this.width * 1.5) ).height(40);
        container.add(top);
        container.row();
        Table bot = new Table();
        for (Card c : this.hands.get(player)) {
            bot.add(c).uniform().width(this.width).height(this.ch * rat);
            if (vertical) bot.row();
        }
        container.pack();
        container.add(bot);
        container.setName(Integer.toString(player));
        return container;
    }
     public class Heap {
        ArrayList<Card> contains;
        int claimed = -1;
        
        public Heap(int cards) {
            this.contains = deck.Draw(cards, false);
        }

        public boolean claim(int p) {
            if (this.claimed >= 0) return false;
            this.claimed = p;
            return true;
        }

        public void flip(int ind) {
            this.contains.get(ind).flip();
        }

        public void addToHand() {
            ArrayList<Card> t = Logic.this.hands.get(this.claimed);
            if (t == null) return;
            t.addAll(this.contains);
        }

        public void printAll() {
            for (Card c : this.contains) {
                if (c.visible) c.toString();
            }
        }

        public void flipAll(boolean up) {
            for (Card c : this.contains) {
                if (c.visible != up) c.flip();
            }
        }
    }

    public void Turn() {
        if (this.turn > players - 1) {
            for (int i = 0; i < 4; i++) {
                this.heaps.get(i).flip(this.round);
            }
            this.turn = 0;
            this.round++;
        }
    }

    public boolean equals(Card self, Card other) {
        return self.suit == other.suit && self.rank == other.rank;
    }

    public int compareRank(Card self, Card other) {
        return Integer.compare(self.rank.ordinal(), other.rank.ordinal());
    }

    public int compareSuit(Card self, Card other) {
        return Integer.compare(self.suit.ordinal(), other.suit.ordinal());
    }
   

    public class Deck {

        public ArrayList<Card> pile = new ArrayList<>();
        public Deck() {
            for (Card.Suit s : Card.Suit.values()) {
                for (Card.Rank r : Card.Rank.values()) {
                    pile.add(new Card(s, r, Logic.this.cards, false));
                }
            }
        }

        public Card Draw(boolean vis) {
            if (this.pile.size() == 0) return null;
            Collections.shuffle(this.pile);
            Card drew = this.pile.get(0);
            if (vis) drew.flip();
            this.pile.remove(0);
            return drew;
        }

        public ArrayList<Card> Draw(int num, boolean vis) {
            ArrayList<Card> drew = new ArrayList<>();
            for (int i = 0; i < num; i++) {
                Card c = Draw(vis);
                if (c == null) {
                    return drew;
                }
                drew.add(c);
            }
            return drew;
        }


    }

    int[] Player = {
        1,2,3,4
    };
}
