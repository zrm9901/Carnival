package com.mygame;

import java.util.ArrayList;
import java.util.HashMap;

import org.w3c.dom.Text;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    final int players = 3;
    GameState state;
    @Override
    public void create() {

        state = new GameState(this.players, 5, 4, (float)0.7);

        setScreen(state.play());
    }

    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        state.dispose();
    }

    public class GameState {
        HashMap<Integer, ArrayList<Card>> hands = new HashMap<>();
        int[] scores= new int[4];
        Skin skin  = new Skin(Gdx.files.internal("skin/uiskin.json"));
        TextureAtlas cards = new TextureAtlas(Gdx.files.internal("skin/cards.atlas"));
        boolean done = false;
        int handsize;
        int heapsize;
        int oghp;
        int oghd;
        int players;
        float overlap;
        int chips = 100;
        String[]  names = new String[] {
            "zach", "test", "jeff", "mabel"
        };
        
        public GameState(int players, int handsize, int heapsize, float overlap) {
            for (int i = 0; i < players; i++) {
                scores[i] = 0;
            }
            this.players = players;
            this.handsize = handsize;
            this.heapsize = heapsize;
            this.oghd = handsize;
            this.oghp = heapsize;
            this.overlap = overlap;
        }
        public Logic play() {
            return new Logic(Main.this, this,this.players,this.handsize, this.heapsize, this.skin, this.cards, this.overlap);
        }
        public Results results() {
            return new Results(this, Main.this, this.overlap, this.players, this.skin, this.cards);
        }

        public Win win() {
            return new Win(Main.this, this);
        }

        public void dispose() {
            this.skin.dispose();
            this.cards.dispose();
        }

        public boolean tick() {
            this.handsize--;
            this.heapsize++;
            this.chips += 100;
            if (this.handsize > 0) return true;
            return false;
        }
    }
}