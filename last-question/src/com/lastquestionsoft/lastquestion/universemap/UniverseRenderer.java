package com.lastquestionsoft.lastquestion.universemap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.Pixmap.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.maps.MapLayers;
import com.badlogic.gdx.maps.tiled.*;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.*;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer.*;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.tests.utils.OrthoCamController;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.Game;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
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
	Sprite selectSprite;
	Texture shipTexture;
	Sprite shipSprite;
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
		camera.setToOrtho(false, (w / h) * 320, 320);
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
		
		// import galaxy shape
		Pixmap galaxyShapeMap = new Pixmap(Gdx.files.internal("data/galaxy/shapes/spiral.png"));
		int[][] bytes = new int[GamePreferences.gridSize][GamePreferences.gridSize];
		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				if(GamePreferences.gridSize >= 32)
					bytes[i][j] = Math.abs(galaxyShapeMap.getPixel((int)((float)i / ((float)GamePreferences.gridSize/32.0f)),
																   (int)((float)j / ((float)GamePreferences.gridSize/32.0f)))) > 100 ? 1 : 0;
		        else
					bytes[i][j] = Math.abs(galaxyShapeMap.getPixel((int)(i * (32.0f/GamePreferences.gridSize)),
							   									   (int)(j * (32.0f/GamePreferences.gridSize)))) > 100 ? 1 : 0;		        	
			}
		galaxyShapeMap.dispose();

		TextureAtlas atlas;
		atlas = new TextureAtlas(Gdx.files.internal("data/star/StarMaps.pack"));
		Array<Sprite> sprites = atlas.createSprites();
		Array<AtlasRegion> reg = atlas.getRegions();
		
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

		for(int i = 0; i < GamePreferences.gridSize; i++)
			for(int j = 0; j < GamePreferences.gridSize; j++) {
				Cell cell = new Cell();
				int weight = (int) (Math.random()*100) + 1; // number between 1 and 100
				if( (bytes[i][j] == 1) && (GamePreferences.starDensity / weight >= 1) ) {							
					int index = (int) (Math.random()*sprites.size); 
					
					Sprite sp = sprites.get(index);												
					TextureRegion tiles = new TextureRegion(sp.getTexture(),
															reg.get(index).getRegionX(),
															reg.get(index).getRegionY(),
															reg.get(index).getRegionWidth(),
															reg.get(index).getRegionHeight());
					
					cell.setTile(new StaticTiledMapTile(tiles));
				} else {
					cell.setTile(new StaticTiledMapTile(new TextureRegion(new Texture(blackpixmap))));
				}
				layer.setCell(i, j, cell);
			}		
		layers.add(layer);
		blackpixmap.dispose();

		// GRID management
		if(GamePreferences.drawGrid) {
			TiledMapTileLayer gridlayer = new TiledMapTileLayer(GamePreferences.gridSize*GamePreferences.gridSize,
																GamePreferences.gridSize*GamePreferences.gridSize,
																GamePreferences.spriteSize,
																GamePreferences.spriteSize);
			Pixmap gridpixmap = new Pixmap( GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888 );
			gridpixmap.setColor(Color.GREEN);
			for(int i = 0; i < 4; i++)
				gridpixmap.drawRectangle(i, i, GamePreferences.spriteSize - i*2, GamePreferences.spriteSize - i*2);	
			
			for(int i = 0; i < GamePreferences.gridSize; i++)
				for(int j = 0; j < GamePreferences.gridSize; j++) {
					Cell cell = new Cell();
					cell.setTile(new StaticTiledMapTile(new TextureRegion(new Texture(gridpixmap))));
					gridlayer.setCell(i, j, cell);
				}
			layers.add(gridlayer);		
			gridpixmap.dispose();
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
		selectSprite = new Sprite(selectTexture);
		selectSprite.setPosition(GamePreferences.gridSize * GamePreferences.spriteSize / 2,
								 GamePreferences.gridSize * GamePreferences.spriteSize / 2);
		selectPixmap.dispose();
		
		shipTexture = new Texture(Gdx.files.internal("data/ship/Havron.png"));
		shipSprite = new Sprite(shipTexture);		
		final Image ship = new Image(shipSprite);
		ship.setSize(GamePreferences.spriteSize/2, GamePreferences.spriteSize/2);
		ship.setPosition(GamePreferences.gridSize * GamePreferences.spriteSize / 2,
				 		 GamePreferences.gridSize * GamePreferences.spriteSize / 2);
		ship.setName("Havron");
		stage.addActor(ship);
		stage.setCamera(camera);
		stage.addListener(new InputListener() {
			@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
				//System.out.println("event=" + event + " x=" + x + " y=" + y + " pointer=" + pointer + " button=" + button);
				selectSprite.setPosition(((int)x/GamePreferences.spriteSize)*GamePreferences.spriteSize,
										 ((int)y/GamePreferences.spriteSize)*GamePreferences.spriteSize);
				if(needstomove == false
					&& x < ship.getX() + GamePreferences.spriteSize
					&& x > ship.getX()
					&& y < ship.getY() + GamePreferences.spriteSize
					&& y > ship.getY()) {
					needstomove = true;
				} else if(needstomove == true) {
					//System.out.println("x=" + ((int)x/128)*128 + " y=" + ((int)y/128)*128);
					ship.setPosition(((int)x/GamePreferences.spriteSize)*GamePreferences.spriteSize,
									 ((int)y/GamePreferences.spriteSize)*GamePreferences.spriteSize);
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
		Gdx.gl.glClear(GL10.GL_COLOR_BUFFER_BIT);
		camera.update();
		renderer.setView(camera);
		renderer.render();
		stage.act(1/30.0f);
		stage.draw();
		batchmoving.begin();
		batchmoving.setProjectionMatrix(camera.combined);
		selectSprite.draw(batchmoving);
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
	}
	
	@Override
	public void resize (int width, int height) {
		stage.setViewport(width, height, false);
		camera.translate(GamePreferences.gridSize * GamePreferences.spriteSize / 2, GamePreferences.gridSize * GamePreferences.spriteSize / 2, 0);
		camera.zoom = 3;		
	}
	
	@Override
	public void show() {
		// TODO Auto-generated method stub

	}

	@Override
	public void hide() {
		// TODO Auto-generated method stub

	}
	
	
}