package com.lastquestionsoft.lastquestion.galaxy;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectMap.Entry;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Registration;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.serializers.DefaultSerializers;
import com.lastquestionsoft.lastquestion.GamePreferences;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.PlanetSize;
import com.lastquestionsoft.lastquestion.constants.PlanetType;
import com.lastquestionsoft.lastquestion.constants.PlanetZone;
import com.lastquestionsoft.lastquestion.constants.StarType;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.races.StarMap;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;
import com.lastquestionsoft.lastquestion.utils.Pair;
import com.lastquestionsoft.lastquestion.utils.ShapeReader;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public class UniverseMap {
	private Array<StarSystem> starSystems;
	private ShipMap shipMap;
	private final ResourceManager resourceManager; ///< this extends the resourceManager so it's safe to use
	private int turnCounter;
	private UniverseRenderer renderer;
    private Kryo kryo;

	public UniverseMap(ResourceManager res) {
		this.resourceManager = res;
		renderer = null;
		starSystems = new Array<StarSystem>(false, GamePreferences.gridSizeX * GamePreferences.gridSizeY);
		shipMap = new ShipMap(starSystems, false);
		turnCounter = 1;
        kryo = new Kryo();
        kryo.setRegistrationRequired(true);
        int serializerID = 0;
        kryo.register(Array.class, new Serializer<Array>() {
            {
                setAcceptsNull(true);
            }

            private Class genericType;

            public void setGenerics (Kryo kryo, Class[] generics) {
                if (kryo.isFinal(generics[0])) genericType = generics[0];
            }

            public void write (Kryo kryo, Output output, Array array) {
                int length = array.size;
                output.writeInt(length, true);
                if (length == 0) return;
                if (genericType != null) {
                    Serializer serializer = kryo.getSerializer(genericType);
                    genericType = null;
                    for (Object element : array)
                        kryo.writeObjectOrNull(output, element, serializer);
                } else {
                    for (Object element : array)
                        kryo.writeClassAndObject(output, element);
                }
            }

            public Array read (Kryo kryo, Input input, Class<Array> type) {
                Array array = new Array();
                kryo.reference(array);
                int length = input.readInt(true);
                array.ensureCapacity(length);
                if (genericType != null) {
                    Class elementClass = genericType;
                    Serializer serializer = kryo.getSerializer(genericType);
                    genericType = null;
                    for (int i = 0; i < length; i++)
                        array.add(kryo.readObjectOrNull(input, elementClass, serializer));
                } else {
                    for (int i = 0; i < length; i++)
                        array.add(kryo.readClassAndObject(input));
                }
                return array;
            }
        }, serializerID++);
        kryo.register(StarSystem.class);
        kryo.register(IntPoint.class, serializerID++);
        kryo.register(Planet.class, serializerID++);
        kryo.register(StarType.class, new DefaultSerializers.EnumSerializer(StarType.class), serializerID++);
        kryo.register(boolean[].class, serializerID++); // found in Planets for example
        kryo.register(PlanetSize.class, new DefaultSerializers.EnumSerializer(PlanetSize.class), serializerID++);
        kryo.register(PlanetType.class, new DefaultSerializers.EnumSerializer(PlanetType.class), serializerID++);
        prepareData();
	}
    public void saveUniverse() {
        System.out.println("Saving universe");
        try {
            Output output = new Output(new FileOutputStream("file.bin"));
            kryo.writeObject(output, starSystems);
            output.close();
        } catch (IOException e) {};
    }
    private void loadUniverse() {
        System.out.println("Loading universe");
        try {
            Input input = new Input(new FileInputStream("file.bin"));
            starSystems.clear();
            starSystems = kryo.readObject(input, Array.class);
            input.close();
        } catch (IOException e) {};
        for(int i = 0; i < starSystems.size; i++)
            starSystems.get(i).setResourceManager(resourceManager);
    }
	public void setRetRenderer(UniverseRenderer renderer) {
		this.renderer = renderer;
	}
	private void prepareData() {
		if(!GamePreferences.gameLoaded) {
			if(GamePreferences.seeAllofMap) {
				// all races should know if eachother
				ArrayMap<String, Race> races = resourceManager.getRaceController().getRaces();
				for(Iterator<Entry<String, Race>> iter = races.entries().iterator(); iter.hasNext();) {
					Entry<String, Race> e1 = iter.next();
					for(int i = 0; i < races.size; i++) {
						String secondRaceId = races.getKeyAt(i);
						Race secondRace = races.getValueAt(i);
						if((!e1.key.equals(secondRaceId)) && (e1.value.isMajor()) && (secondRace.isMajor())) {
							e1.value.setIsRaceContacted(secondRaceId, true);
						}
					}
				}
			}
			// TODO: shipmap init
			// TODO: buildings
			generateSectors();
			resourceManager.getShipNameGenerator().Init(resourceManager);
			applyShipsAtStartup();
		} else {
            System.out.println("LOADING");
            loadUniverse();
			// TODO: set player race
		}
	}

	public StarSystem getStarSystemAt(IntPoint p) {
		return getStarSystemAt(p.x, p.y);
	}
	public StarSystem getStarSystemAt(int x, int y) {
		return starSystems.get(x + y*GamePreferences.gridSizeX);
	}
	private void generateSectors() {
		StarMap.AllocateStatics();
		int[][] shape = new int[GamePreferences.gridSizeX][GamePreferences.gridSizeY];
		if(GamePreferences.generateFromShape){
			shape = ShapeReader.getShapeFromFile("data/galaxy/shapes/spiral.png");
		} else {
			for(int j = 0; j < GamePreferences.gridSizeY; j++)
				for(int i = 0; i < GamePreferences.gridSizeX; i++)
					shape[i][j] = 1;
		}
		// first generate sectors with stars in them
		for(int j = 0; j < GamePreferences.gridSizeY; j++)
			for(int i = 0; i < GamePreferences.gridSizeX; i++) {
				StarSystem st = new StarSystem("Sector at " + i + "," + j, new IntPoint(i,j), resourceManager);
				starSystems.add(st);
			}
		ArrayMap<String, Major> majors = resourceManager.getRaceController().getMajors();

		// minimum distance between homesystems of major races
		int minDiff = (int)Math.sqrt((double)GamePreferences.gridSizeX * GamePreferences.gridSizeY)/4+2 - majors.size;
		// minimum 4 squares distance
		minDiff = Math.max(minDiff, 4);
		ObjectMap<String, IntPoint> raceCoordinates = new ObjectMap<String, IntPoint>();
		int stopAt = Math.max((int)(Math.sqrt(GamePreferences.gridSizeX * GamePreferences.gridSizeY) * 2.5), 20);
		for(int i = 0; i < majors.size;) {
			String currentRaceId = majors.getKeyAt(i);
			boolean restart = false;
			int count = 0;
			IntPoint coord;
			do {
				coord = new IntPoint((int)(Math.random() * GamePreferences.gridSizeX),  (int)(Math.random() * GamePreferences.gridSizeY));

				if(shape[coord.x][coord.y] == 0) {
					coord = new IntPoint(-1, -1);
					continue;
				}

				for(int j = 0; j < i; j++) {
					IntPoint theirCoord = raceCoordinates.get(majors.getKeyAt(j));
					if( (Math.abs(coord.x - theirCoord.x) < minDiff &&
						Math.abs(coord.y - theirCoord.y) < minDiff) ) {
						coord = new IntPoint(-1, -1);
						break;
					}
				}
				if(++count > stopAt)
					restart = true;
			} while(coord.equals(new IntPoint(-1, -1)) && restart == false);

			raceCoordinates.put(currentRaceId, coord);
//			System.out.println(currentRaceId + ":" + coord.x + "-" + coord.y);
			i++;
			if(restart) {
				raceCoordinates.clear();
				i = 0;
			}
		}

		ObjectMap<String, Minor> minors = resourceManager.getRaceController().getMinors();
		Array<String> minorRaceSystemNames = new Array<String>();
		for(Iterator<Entry<String, Minor>> iter = minors.entries().iterator(); iter.hasNext();){
			Entry<String, Minor> e = iter.next();
			if(!e.value.isAlien())
				minorRaceSystemNames.add(e.value.getHomeSystemName());
		}

		StarNameGenerator gen = resourceManager.getStarNameGenerator();
		gen.InitMinorRacesNames(minorRaceSystemNames);

		if(GamePreferences.generateFromShape)
			GamePreferences.starDensity = Math.min(GamePreferences.starDensity, 100);

		for(Iterator<Entry<String, Major>> iter = majors.entries().iterator(); iter.hasNext(); ){
			Entry<String, Major> e = iter.next();
			Major race = e.value;
			IntPoint raceCoord = raceCoordinates.get(e.key);
			StarSystem system = getStarSystemAt(raceCoord.x, raceCoord.y);

			system.setHomeOf(e.key);
			system.setName(race.getHomeSystemName());
			race.setRaceCoordinates(raceCoord);
			system.setSunsystem(true);
			system.setFullKnown(e.key);
			system.setColonyOwner(e.key);
 			system.createPlanets(e.key);
 			//TODO changeowner
 			//TODO setresource TITAN: 1000
 			//TODO setresource deritium : 3

 			int nextSunSystems = 0;
 			while (nextSunSystems < 2) {
 				IntPoint dist = new IntPoint(((int)(Math.random()*3) - 1), ((int)(Math.random()*3) - 1));
 				IntPoint pt = new IntPoint(raceCoord.x + dist.x, raceCoord.y + dist.y);

 				if(pt.inRect(0, 0, GamePreferences.gridSizeX, GamePreferences.gridSizeY))
 				{

 					if(!getStarSystemAt(pt.x, pt.y).isSunSystem()) {
 						getStarSystemAt(pt.x, pt.y).generateSector(100, GamePreferences.minorDensity);
 						nextSunSystems++;
 					}
 				}
 			}

 			// scan around the home system
 			for(int y = -1; y <= 1; y++)
 				for(int x = -1; x <= 1; x++)
 				{
 					IntPoint pt = new IntPoint(raceCoord.x + x, raceCoord.y + y);
 					if(pt.equals(raceCoord))
 						continue;
 					if(pt.inRect(0, 0, GamePreferences.gridSizeX, GamePreferences.gridSizeY))
 						getStarSystemAt(pt.x, pt.y).setScanned(e.key);
 				}
		}

		Array<IntPoint> sectorsToGenerate = new Array<IntPoint>();
		for(int y = 0; y < GamePreferences.gridSizeY; y++)
			for(int x = 0; x < GamePreferences.gridSizeX; x++)
				if((!getStarSystemAt(x, y).isSunSystem()) && (shape[x][y] == 1))
					sectorsToGenerate.add(new IntPoint(x, y));
		while(sectorsToGenerate.size != 0) {
			int sector = (int)(Math.random()*sectorsToGenerate.size);
			int x = sectorsToGenerate.get(sector).x;
			int y = sectorsToGenerate.get(sector).y;
			sectorsToGenerate.removeIndex(sector);

			//generate sector,
			//the probabilities depend from the systems next to this
			//if there is a major race nearby, no system will be generated as these already have sectors nearby
			int sunSystems = 0;
			int minorRaces = 0;
			int anomalies = 0;
			for(int j = -1; j <= 1; j++)
				for(int i = -1; i <= 1; i++) {
					IntPoint pt = new IntPoint(x + i, y + j);
					if(pt.inRect(0, 0, GamePreferences.gridSizeX, GamePreferences.gridSizeY)) {
						if(getStarSystemAt(pt.x, pt.y).isSunSystem()){
							if(getStarSystemAt(pt.x, pt.y).getMinorRace() != null)
								minorRaces++;
							sunSystems++;
						} else if(getStarSystemAt(pt.x, pt.y).getAnomaly() != null) {
							anomalies++;
						}

						for(Iterator<Entry<String, IntPoint>> iter = raceCoordinates.entries().iterator(); iter.hasNext(); ) {
							Entry<String, IntPoint> e = iter.next();
							if(e.value.x == x + i && e.value.y == y + j) {
								sunSystems	+= 100;
								anomalies	+= 100;
							}
						}
					}
				}

			int sunSystemProb = GamePreferences.starDensity - sunSystems * 15;
			int minorRaceProb = GamePreferences.minorDensity - minorRaces * 15;
			if(minorRaceProb < 0)
				minorRaceProb = 0;
			if(sunSystemProb > 0)
				getStarSystemAt(x, y).generateSector(sunSystemProb, minorRaceProb);

			//generate possible anomaly
			if(!getStarSystemAt(x, y).isSunSystem()) {
//TODO				if((int)(Math.random()*100) >= (100 - (GamePreferences.anomalyDensity - anomalies * 10)))
//					getStarSystemAt(x, y).createAnomaly();
			}
		}

		Array<String> usedMinors = new Array<String>();
		for(int y = 0 ; y < GamePreferences.gridSizeY; y++){
			for(int x = 0; x < GamePreferences.gridSizeX; x++) {
				if(getStarSystemAt(x, y).getMinorRace() != null){
					Minor minor = (Minor)getStarSystemAt(x, y).isHomeOf();
					minor.setRaceCoordinates(new IntPoint(x, y));
//TODO:					getStarSystemAt(x, y).ChangeOwner(minor.getRaceId)
// TODO spaceflight
					usedMinors.add(minor.getRaceId());
				}
			}
		}
		Array<String> delMinors = new Array<String>();
		for(Iterator<Entry<String, Minor>> iter = minors.entries().iterator(); iter.hasNext();){
			Entry<String, Minor> e = iter.next();
			if(!usedMinors.contains(e.key, false))
				if(!e.value.isAlien())
					delMinors.add(e.key);
		}
		for(String m : delMinors)
			resourceManager.getRaceController().RemoveRace(m);

		System.out.println("DONE");
	}
	private void applyShipsAtStartup() {
		FileHandle handle = Gdx.files.internal("data/ships/startships.txt");
		String input = handle.readString();
		String[] inputs = input.split("\n");
		for(String s : inputs) {
			if(s.startsWith("//") || s.trim().equals(""))
				continue;
			String[] info = s.split(":");
			String owner = info[0].trim();
			String systemName = info[1].trim();
			String[] shipTypes = info[2].split(",");
			boolean foundSector = false;
			for(int y = 0; y < GamePreferences.gridSizeY; y++) {
				for(int x = 0; x < GamePreferences.gridSizeX; x++)
					if(getStarSystemAt(x, y).getName().equals(systemName)) {
						foundSector = true;
						for(String st : shipTypes) {
							for(int i = 0; i < resourceManager.getShipInfos().size; i++)
							{
								ShipInfo inf = resourceManager.getShipInfos().get(i);
								if(inf.getShipClass().equals(st.trim())) {
									buildShip(inf.getID(), new IntPoint(x, y), owner);
									break;
								}
							}
						}
					}
				if(foundSector)
					break;
			}
		}
		//TODO: Alien races!
	}
	public int buildShip(int id, IntPoint coord, String ownerID) {
		Race owner = resourceManager.getRaceController().getRace(ownerID);
		id -= 10000;
		ShipInfo info = resourceManager.getShipInfos().get(id);
		Ships ship = new Ships(info);
		ship.setCoordinates(coord);
		ship.setOwner(ownerID);
		ship.setName(resourceManager.getShipNameGenerator().generateShipName(ownerID, owner.getName(), info.isStation()));
		int ret = shipMap.add(ship);

		if(!owner.isMajor())
			return ret;

		ship.addSpecialResearchBoni(owner);
		//TODO: ((Major)owner).getShipHistory().addShip(..)
		return ret;
	}
	public void processTurn() {
		for(Iterator<Entry<String, Race>> iter = resourceManager.getRaceController().getRaces().entries().iterator(); iter.hasNext(); ){
			Entry<String, Race> e = iter.next();
			System.out.println(e.key + ":" + e.value.getCoordinates().x + "-" + e.value.getCoordinates().y);
		}
		for(int y = 0; y < GamePreferences.gridSizeY; y++)
			for(int x = 0; x < GamePreferences.gridSizeX; x++) {
				StarSystem ss = getStarSystemAt(x, y);
				ss.resetImages();
				drawImages(ss);
			}
		turnCounter++;
	}
	public void drawImages(StarSystem starSystem) {
		if(renderer != null) {
			ArrayList<Pair<String, IntPoint>> shipSymbol = starSystem.shipSymbolInSector((Major)resourceManager.getRaceController().getRace(GamePreferences.playerRace));
			if(shipSymbol.size() != 0) {
				for(int k = 0; k < shipSymbol.size(); k++) {
					Image shipSymbolImage = new Image();
					String path = shipSymbol.get(k).getFirst();
					IntPoint co = shipSymbol.get(k).getSecond();
					TextureRegion tex = renderer.symbolTexures.findRegion(path);
					shipSymbolImage.setDrawable(new TextureRegionDrawable(tex));
					shipSymbolImage.setBounds(co.x, co.y, 50, 50);
					starSystem.addImage(shipSymbolImage);
					renderer.universeStage.addActor(shipSymbolImage);
				}
			}
		}
	}
}
