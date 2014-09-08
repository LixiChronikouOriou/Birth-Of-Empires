package com.lastquestionsoft.lastquestion.galaxy;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.HAlignment;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.maps.MapLayers;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer.Cell;
import com.badlogic.gdx.maps.tiled.renderers.BatchTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.tests.utils.OrthoCamController;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.lastquestionsoft.lastquestion.DefaultScreen;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ScreenManager;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.universemap.ui.LeftSideBar;
import com.lastquestionsoft.lastquestion.universemap.ui.RightSideBar;
import com.lastquestionsoft.lastquestion.universemap.ui.UISidebar;
import com.lastquestionsoft.lastquestion.utils.DynamicGenerators;
import com.lastquestionsoft.lastquestion.utils.DynamicTextureManager;
import com.lastquestionsoft.lastquestion.utils.GestureCameraController;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class UniverseRenderer extends DefaultScreen {
	private TiledMap map;
	private TiledMapRenderer renderer;
	private OrthographicCamera camera;
	private OrthographicCamera uicamera;
	private GestureCameraController cameraControllerGesture;
	private OrthoCamController cameraControllerOrtho;
	private InputMultiplexer inputs;
	private BitmapFont font;
	private BitmapFontCache cache;
	private SpriteBatch batchfixed;
	LeftSideBar sidebarLeft;
	UISidebar sidebarRight;
	//selection stuff
	Stack selectStack;
	Pixmap selectPixmapBlue;
	Image selectImageBlue;
	Pixmap selectPixmapRed;
	Image selectImageRed;

	Stage universeStage;
	Texture universeBackgroundTexture;
	Sprite universeBackground;
	boolean needstomove;
	IntPoint oldPosition;
	int gridVisible;
	TiledMapTileLayer gridLayer;
	TiledMapTileLayer namesLayer;
	TextureAtlas atlas;
	private final UniverseMap universeMap;

	public UniverseRenderer(ScreenManager screenManager) {
		super(screenManager);
		needstomove = false;
		float w = Gdx.graphics.getWidth();
		float h = Gdx.graphics.getHeight();

		universeStage = new Stage();
		sidebarLeft = new LeftSideBar(screenManager, this);
		sidebarRight = new RightSideBar(screenManager, this);
		uicamera = new OrthographicCamera(w, h);
		uicamera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		uicamera.update();
		sidebarLeft.getStage().getViewport().setCamera(uicamera);
		sidebarRight.getStage().getViewport().setCamera(uicamera);

		camera = new OrthographicCamera(w, h);
		camera.setToOrtho(false, (w / h) * GamePreferences.sceneWidth, GamePreferences.sceneHeight);
		camera.update();

		cameraControllerGesture = new GestureCameraController(camera);
		cameraControllerOrtho = new OrthoCamController(camera);
		inputs = new InputMultiplexer();
		inputs.addProcessor(sidebarLeft.getStage());
		inputs.addProcessor(sidebarRight.getStage());
		inputs.addProcessor(new GestureDetector(cameraControllerGesture));
		inputs.addProcessor(cameraControllerOrtho);
		inputs.addProcessor(universeStage);
		setInputProcessor(inputs);

		batchfixed = new SpriteBatch();

		universeBackgroundTexture = new Texture(Gdx.files.internal("data/stars_bg.jpg"));
		universeBackground = new Sprite(universeBackgroundTexture);

		universeMap = new UniverseMap(screenManager);
        screenManager.setUniverseMap(universeMap);
		universeMap.setRetRenderer(this);
        String fontName = getResourceManager().getRaceController().getPlayerRace().getRaceDesign().fontName;
        font = screenManager.getRacialFont(fontName, Gdx.graphics.getHeight()/36);

		atlas = new TextureAtlas(Gdx.files.internal("data/star/StarMaps.pack"));

		// generate random galaxy
		cache = new BitmapFontCache(font, true);
		map = new TiledMap();
		MapLayers layers = map.getLayers();
		TiledMapTileLayer layer = new TiledMapTileLayer(GamePreferences.gridSizeX,
														GamePreferences.gridSizeY,
														GamePreferences.spriteSize,
														GamePreferences.spriteSize);
		Pixmap blackpixmap = new Pixmap( GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888 );
		blackpixmap.setColor(0, 0, 0, 0);
		blackpixmap.fill();
		TextureRegion blackTex = new TextureRegion(new Texture(blackpixmap));
		DynamicTextureManager.register(blackTex, blackpixmap);

		for(int j = 0; j < GamePreferences.gridSizeY; j++)
			for(int i = 0; i < GamePreferences.gridSizeX; i++) {
				Cell cell = new Cell();
				StarSystem starSystem = universeMap.getStarSystemAt(i, j);
				if(starSystem.isSunSystem()) {
					TextureRegion tiles = atlas.findRegion(starSystem.getStarType().getName());

					cell.setTile(new StaticTiledMapTile(tiles));
					/*cache.addWrappedText(star.getName(), i * GamePreferences.spriteSize + (GamePreferences.spriteSize - font.getWrappedBounds(star.getName(), GamePreferences.spriteSize - 10).width)/2,
														 j * GamePreferences.spriteSize + (GamePreferences.spriteSize - font.getWrappedBounds(star.getName(), GamePreferences.spriteSize - 10).height)/3,
														 GamePreferences.spriteSize - 10);*/
					if(starSystem.getMinorRace() != null)
						cache.setColor(Color.LIGHT_GRAY);
					else cache.setColor(Color.WHITE);
					for(Iterator<Entry<String, Race>> iter = screenManager.getRaceController().getRaces().entries().iterator(); iter.hasNext();){
						Entry<String, Race> e = iter.next();
						if(e.value.isMajor() && (starSystem.isHomeOf() == e.value))
							cache.setColor(((Major)e.value).getRaceDesign().clrSector);
					}

					cache.addWrappedText(starSystem.getName(), i * GamePreferences.spriteSize, j * GamePreferences.spriteSize + (GamePreferences.spriteSize - font.getWrappedBounds(starSystem.getName(), GamePreferences.spriteSize - 10).height)/3, GamePreferences.spriteSize, HAlignment.CENTER);
				} else {
					cell.setTile(new StaticTiledMapTile(blackTex));
				}
				universeMap.drawImages(starSystem);
				layer.setCell(i, j, cell);
			}
		layers.add(layer);
		for(int i = 0; i < getResourceManager().getRaceController().getMajors().size; i++){
			if(getResourceManager().getRaceController().getMajors().getValueAt(i).isHumanPlayer())
				oldPosition = getResourceManager().getRaceController().getMajors().getValueAt(i).getCoordinates();
        }

		gridLayer = DynamicGenerators.generateGridLayer();
		gridVisible = -1;

		renderer = new OrthogonalTiledMapRenderer(map);

		// selection marker
		selectStack = new Stack();
		selectPixmapBlue = new Pixmap(GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888);
		selectPixmapBlue.setColor(Color.BLUE);
		for(int i = 0; i < 4; i++)
			selectPixmapBlue.drawRectangle(i, i, GamePreferences.spriteSize - i*2, GamePreferences.spriteSize - i*2);
		selectImageBlue = new Image(new TextureRegion(new Texture(selectPixmapBlue)));
		DynamicTextureManager.register(selectImageBlue, selectPixmapBlue);

		selectPixmapRed = new Pixmap(GamePreferences.spriteSize, GamePreferences.spriteSize, Format.RGBA8888);
		selectPixmapRed.setColor(Color.RED);
		for(int i = 0; i < 4; i++)
			selectPixmapRed.drawRectangle(i, i, GamePreferences.spriteSize - i*2, GamePreferences.spriteSize - i*2);
		selectImageRed = new Image(new TextureRegion(new Texture(selectPixmapRed)));
		DynamicTextureManager.register(selectImageRed, selectPixmapRed);

		selectStack.setBounds(selectImageBlue.getX(), selectImageBlue.getY(), selectImageBlue.getWidth(), selectImageBlue.getHeight());
		selectStack.add(selectImageBlue);
		selectStack.add(selectImageRed);
		selectStack.setPosition(oldPosition.x * GamePreferences.spriteSize,
								oldPosition.y * GamePreferences.spriteSize);
		selectImageRed.setVisible(false);

		sidebarRight.setStarSystemInfo(universeMap.getStarSystemAt((int)selectStack.getX()/GamePreferences.spriteSize, (int)selectStack.getY()/GamePreferences.spriteSize));
		((RightSideBar) sidebarRight).showStarSystemInfo();

		universeStage.addActor(selectStack);
		universeStage.getViewport().setCamera(camera);
        sidebarLeft.showInfo(0);

		universeStage.addListener(new InputListener() {
			@Override
			public boolean touchDown (InputEvent event, float x, float y, int pointer, int button) {
				//System.out.println("event=" + event + " x=" + x + " y=" + y + " pointer=" + pointer + " button=" + button);
				int newX = ((int)x/GamePreferences.spriteSize)*GamePreferences.spriteSize;
				int newY = ((int)y/GamePreferences.spriteSize)*GamePreferences.spriteSize;
				IntPoint newPos = new IntPoint(newX/GamePreferences.spriteSize, newY/GamePreferences.spriteSize);
				Vector2 newPosition = new Vector2(newX, newY);
				Rectangle universeRect = new Rectangle(0, 0, GamePreferences.spriteSize * (GamePreferences.gridSizeX - 1), GamePreferences.spriteSize * (GamePreferences.gridSizeY - 1));
				if(universeRect.contains(newPosition)) {
					//System.out.println(universeMap.getStarSystemAt(newX/GamePreferences.spriteSize, newY/GamePreferences.spriteSize).getCoordinates().toString());
					selectStack.setPosition(newPosition.x, newPosition.y);
					sidebarRight.setStarSystemInfo(universeMap.getStarSystemAt(newX/GamePreferences.spriteSize, newY/GamePreferences.spriteSize));
					((RightSideBar) sidebarRight).showStarSystemInfo();
                }

				if(needstomove == false
					&& oldPosition.equals(newPos)) {
					needstomove = true;
					selectImageRed.setVisible(true);
					selectImageBlue.setVisible(false);
					((RightSideBar) sidebarRight).hideStarSystemInfo();
					((RightSideBar) sidebarRight).showShips();
				} else if(needstomove == true && universeRect.contains(newPosition)) {
					//System.out.println("x=" + ((int)x/128)*128 + " y=" + ((int)y/128)*128);
					needstomove = false;
					selectImageRed.setVisible(false);
					selectImageBlue.setVisible(true);
					((RightSideBar) sidebarRight).showStarSystemInfo();
					((RightSideBar) sidebarRight).hideShips();
				}
				oldPosition = new IntPoint(newPos);
				return false;
			}
		});
		camera.translate(-camera.position.x  + oldPosition.x * GamePreferences.spriteSize, -camera.position.y + oldPosition.y * GamePreferences.spriteSize, 0);
		camera.zoom = 2;
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1f);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		// GRID management
		if(GamePreferences.drawGrid) {
			if(gridVisible == -1) {
				((BatchTiledMapRenderer)renderer).getMap().getLayers().add(gridLayer);
				gridVisible = ((BatchTiledMapRenderer)renderer).getMap().getLayers().getCount() - 1;
			}
		} else {
			if(gridVisible > -1) {
				((BatchTiledMapRenderer)renderer).getMap().getLayers().remove(gridVisible);
				gridVisible = -1;
			}
		}

		batchfixed.begin();
		universeBackground.draw(batchfixed);
		batchfixed.end();

		camera.update();
		renderer.setView(camera);
		renderer.render();
		if(GamePreferences.showStarSystemNames) {
			universeStage.getBatch().begin();
			cache.draw(universeStage.getBatch());
			universeStage.getBatch().end();
		}

		universeStage.act(1/30.0f);
		universeStage.draw();

		sidebarLeft.getStage().act(1/30.0f);
		sidebarLeft.getStage().draw();

		sidebarRight.getStage().act(1/30.0f);
		sidebarRight.getStage().draw();

		batchfixed.begin();
		CharSequence str ="FPS: " + Gdx.graphics.getFramesPerSecond();
		((ScreenManager)game).getScaledFont().draw(batchfixed, str, 0, font.getBounds(str).height+2);
		batchfixed.end();
	}
	@Override
	public void dispose() {
		batchfixed.dispose();
		sidebarLeft.dispose();
		sidebarRight.dispose();
		font.dispose();
		atlas.dispose();
		selectPixmapBlue.dispose();
		selectPixmapRed.dispose();
		universeStage.dispose();
		universeBackgroundTexture.dispose();
		map.dispose();
		System.out.println("disposing universerenderer");
	}

	@Override
	public void resize (int width, int height) {
		Vector3 oldposition = camera.position.cpy();
		universeStage.getViewport().update(width, height, true);
		sidebarLeft.getStage().getViewport().update(width, height, true);
		sidebarRight.getStage().getViewport().update(width, height, true);
		camera.translate(oldposition.x - camera.position.x, oldposition.y - camera.position.y, 0);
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

	public void updateScreen() {
		cache.clear();
		for(int j = 0; j < GamePreferences.gridSizeY; j++)
			for(int i = 0; i < GamePreferences.gridSizeX; i++) {
				StarSystem starSystem = universeMap.getStarSystemAt(i, j);
                if(starSystem.isSunSystem()) {
                    if (starSystem.getMinorRace() != null)
                        cache.setColor(Color.LIGHT_GRAY);
                    else cache.setColor(Color.WHITE);
                    for (Iterator<Entry<String, Race>> iter = ((ScreenManager) game).getRaceController().getRaces().entries().iterator(); iter.hasNext(); ) {
                        Entry<String, Race> e = iter.next();
                        if (e.value.isMajor() && (starSystem.isHomeOf() == e.value))
                            cache.setColor(((Major) e.value).getRaceDesign().clrSector);
                    }

                    cache.addWrappedText(starSystem.getName(), i * GamePreferences.spriteSize, j * GamePreferences.spriteSize + (GamePreferences.spriteSize - font.getWrappedBounds(starSystem.getName(), GamePreferences.spriteSize - 10).height) / 3, GamePreferences.spriteSize, HAlignment.CENTER);
                }
			}
        sidebarLeft.showInfo(0);
	}

}