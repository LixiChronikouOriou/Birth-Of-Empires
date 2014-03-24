package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.Pixmap.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.maps.MapLayers;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.*;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer.*;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.tests.utils.OrthoCamController;
import com.badlogic.gdx.Game;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.utils.DynamicGenerators;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;
import com.lastquestionsoft.lastquestion.utils.GestureCameraController;

public class UniverseRenderer extends DefaultScreen {
	private TiledMap map;
	private TiledMapRenderer renderer;
	private OrthographicCamera camera;
	private GestureCameraController cameraControllerGesture;
	private OrthoCamController cameraControllerOrtho;
	private InputMultiplexer inputs;
	private BitmapFont font;
	private SpriteBatch batchfixed;
	private SpriteBatch batchmoving;
	Pixmap sidebarLeftPixmap;
	Pixmap sidebarRightPixmap;
	Pixmap selectPixmap;
	Sprite sidebarLeft;
	Sprite sidebarRight;
	Image selectImage;
	Texture shipTexture;
	Stage stage;
	boolean needstomove;
	
	public UniverseRenderer(Game game) {		
		super(game);
		needstomove = false;
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();

		stage = new Stage();
		
		camera = new OrthographicCamera(Gdx.graphics.getWidth(),
				Gdx.graphics.getHeight());
		camera.setToOrtho(false, (w / h) * 640, 480);
		camera.update();
		
		cameraControllerGesture = new GestureCameraController(camera);
		cameraControllerOrtho = new OrthoCamController(camera);
		inputs = new InputMultiplexer();
		inputs.addProcessor(new GestureDetector(cameraControllerGesture));
		inputs.addProcessor(cameraControllerOrtho);
		inputs.addProcessor(stage);
		Gdx.input.setInputProcessor(inputs);
		
		font = new BitmapFont();
		batchfixed = new SpriteBatch();
		batchmoving = new SpriteBatch();
			
		UniverseMap universe = new UniverseMap();
		
		TextureAtlas atlas;
		atlas = new TextureAtlas(Gdx.files.internal("data/star/StarMaps.pack"));
		
		// generate random galaxy		
		map = new TiledMap();
		MapLayers layers = map.getLayers();
		TiledMapTileLayer layer = new TiledMapTileLayer(GamePreferences.gridSize*GamePreferences.gridSize,
														GamePreferences.gridSize*GamePreferences.gridSize,
														GamePreferences.spriteSize,
														GamePreferences.spriteSize);
		Pixmap blackpixmap = new Pixmap( GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888 );
		blackpixmap.setColor(0, 0, 0, 0);
		blackpixmap.fill();
		TextureRegion blackTex = new TextureRegion(new Texture(blackpixmap));
		DynamicTextureManager.register(blackTex, blackpixmap);

		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				Cell cell = new Cell();
				if(universe.getStarSystemAt(i, j).hasStar()) {
					Star star = universe.getStarSystemAt(i, j).getStar();
					TextureRegion tiles = atlas.findRegion(star.getStarType().getName());
					
					cell.setTile(new StaticTiledMapTile(tiles));
				} else {
					cell.setTile(new StaticTiledMapTile(blackTex));
				}
				layer.setCell(i, j, cell);
			}		
		layers.add(layer);

		// GRID management
		if(!GamePreferences.drawGrid) {
			layers.add(DynamicGenerators.generateGridLayer());		
		}		
		
		renderer = new OrthogonalTiledMapRenderer(map);
				
		sidebarLeftPixmap = new Pixmap(Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight(), Format.RGBA8888);
		sidebarLeftPixmap.setColor(Color.BLUE);
		sidebarLeftPixmap.fill();		
		Texture sidebarLeftTexture = new Texture(sidebarLeftPixmap);
		sidebarLeft = new Sprite(sidebarLeftTexture);
		sidebarLeft.setPosition(0, 0);

		sidebarRightPixmap = new Pixmap(Gdx.graphics.getWidth()/8, Gdx.graphics.getHeight(), Format.RGBA8888);
		sidebarRightPixmap.setColor(Color.MAGENTA);
		sidebarRightPixmap.fill();
		Texture sidebarRightTexture = new Texture(sidebarRightPixmap);
		sidebarRight = new Sprite(sidebarRightTexture);
		sidebarRight.setPosition(Gdx.graphics.getWidth() - sidebarRight.getWidth(), 0);

		// selection marker
		selectPixmap = new Pixmap(GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888);
		selectPixmap.setColor(Color.RED);
		for(int i = 0; i < 4; i++)
			selectPixmap.drawRectangle(i, i, GamePreferences.spriteSize - i*2, GamePreferences.spriteSize - i*2);	
		Texture selectTexture = new Texture(selectPixmap);
		selectImage = new Image(new TextureRegion(selectTexture));
		DynamicTextureManager.register(selectImage, selectPixmap);
		selectImage.setPosition(GamePreferences.gridSize * GamePreferences.spriteSize / 2,
								 GamePreferences.gridSize * GamePreferences.spriteSize / 2);
		
		
		shipTexture = new Texture(Gdx.files.internal("data/ship/Havron.png"));
		final Image ship = new Image(shipTexture);
		ship.setSize(GamePreferences.spriteSize/2, GamePreferences.spriteSize/2);
		ship.setPosition(GamePreferences.gridSize * GamePreferences.spriteSize / 2,
				 		 GamePreferences.gridSize * GamePreferences.spriteSize / 2);
		ship.setName("Havron");
		stage.addActor(ship);
		stage.addActor(selectImage);		
		stage.getViewport().setCamera(camera);
		
		stage.addListener(new InputListener() {
			@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
				//System.out.println("event=" + event + " x=" + x + " y=" + y + " pointer=" + pointer + " button=" + button);
				int newX = ((int)x/GamePreferences.spriteSize)*GamePreferences.spriteSize;
				int newY = ((int)y/GamePreferences.spriteSize)*GamePreferences.spriteSize;
				Vector2 newPosition = new Vector2(newX, newY); 
				Rectangle universe = new Rectangle(0, 0, GamePreferences.spriteSize * (GamePreferences.gridSize - 1), GamePreferences.spriteSize * (GamePreferences.gridSize - 1));
				if(universe.contains(newPosition)) {
//					System.out.println(newX + " " + newY);
					selectImage.setPosition(newPosition.x, newPosition.y);
				}
				
				if(needstomove == false
					&& x < ship.getX() + GamePreferences.spriteSize
					&& x > ship.getX()
					&& y < ship.getY() + GamePreferences.spriteSize
					&& y > ship.getY()) {
					needstomove = true;
				} else if(needstomove == true && universe.contains(newPosition)) {
					//System.out.println("x=" + ((int)x/128)*128 + " y=" + ((int)y/128)*128);
					ship.setPosition(newPosition.x,
									 newPosition.y);
					needstomove = false;
				}
				return false;
			}
		});
		camera.translate(GamePreferences.gridSize * GamePreferences.spriteSize / 2, GamePreferences.gridSize * GamePreferences.spriteSize / 2, 0);
		camera.zoom = 3;
	}
	
	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1f);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		camera.update();
		renderer.setView(camera);
		renderer.render();
		stage.act(1/30.0f);
		stage.draw();
		batchmoving.begin();
		batchmoving.setProjectionMatrix(camera.combined);
		selectImage.act(delta);
		batchmoving.end();
		batchfixed.begin();
		sidebarLeft.draw(batchfixed);
		sidebarRight.draw(batchfixed);
		font.draw(batchfixed, "FPS: " + Gdx.graphics.getFramesPerSecond(), 10, 20);
		batchfixed.end();
	}
	
	@Override
	public void dispose() {
		batchfixed.dispose();
		batchmoving.dispose();
		sidebarLeftPixmap.dispose();
		sidebarRightPixmap.dispose();
	}
	
	@Override
	public void resize (int width, int height) {
		stage.getViewport().update(width, height, true);
		camera.translate(GamePreferences.gridSize * GamePreferences.spriteSize / 2, GamePreferences.gridSize * GamePreferences.spriteSize / 2, 0);
		camera.zoom = 3;		
	}

	@Override
	public void resume() {
		DynamicTextureManager.reload();
	}
	@Override
	public void show() {
	}
	@Override
	public void hide() {
	}
	
	
}