package com.mygame;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont.Glyph;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygame.Main.GameState;

public class Win  implements Screen {
    GameState state;
    String winner = "placeholder";
    int score = -1;
    Stage stage;
    BitmapFont font;
    SpriteBatch batch ;
    Main game;
    GlyphLayout text = new GlyphLayout();
    public Win(Main game, Main.GameState state) {
        this.state = state;
        this.font = new BitmapFont();
        this.batch = new SpriteBatch();
        this.stage = new Stage();
        this.game = game;
        
        for (int i = 0; i < state.players; i++) {
            if (state.scores[i] > this.score) {
                this.score = state.scores[i];
                this.winner = state.names[i];
            }
        }
        TextButton button = new TextButton("Restart?", state.skin);

        button.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Win.this.state.heapsize = state.oghp;
                Win.this.state.handsize = state.oghd;
                Gdx.app.postRunnable(() -> {
                    Win.this.game.setScreen(Win.this.state.play());
                });
            }   
        });
        button.setPosition(Gdx.graphics.getWidth() /2  - button.getWidth(), Gdx.graphics.getHeight() / 2 - button.getHeight());
        this.stage.addActor(button);
        text.setText(this.font, this.winner + ": " + this.score);
        Gdx.input.setInputProcessor(stage);
    }

    public void show() {

    }
    public void render(float dt) {
        ScreenUtils.clear(0f, 0.2f, 0f, 1f);
        this.stage.act(dt);
        this.stage.draw();
        this.batch.begin();
        this.font.draw(this.batch, this.text, Gdx.graphics.getWidth() / 2, Gdx.graphics.getHeight() / 2 + 30);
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
}
