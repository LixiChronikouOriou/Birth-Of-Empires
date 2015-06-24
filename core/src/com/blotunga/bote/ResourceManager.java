package com.blotunga.bote;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Arrays;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.TextureAtlasLoader;
import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;
import com.badlogic.gdx.utils.Array;
import com.blotunga.bote.ai.AIPrios;
import com.blotunga.bote.ai.SectorAI;
import com.blotunga.bote.constants.GameConstants;
import com.blotunga.bote.constants.PlanetType;
import com.blotunga.bote.constants.PlayerRaces;
import com.blotunga.bote.constants.ResourceTypes;
import com.blotunga.bote.constants.ShipRange;
import com.blotunga.bote.constants.ShipSize;
import com.blotunga.bote.constants.ShipSpecial;
import com.blotunga.bote.constants.ShipType;
import com.blotunga.bote.galaxy.Anomaly;
import com.blotunga.bote.galaxy.UniverseMap;
import com.blotunga.bote.general.ClientWorker;
import com.blotunga.bote.general.GameStatistics;
import com.blotunga.bote.general.SoundManager;
import com.blotunga.bote.general.StringDB;
import com.blotunga.bote.races.MajorJoining;
import com.blotunga.bote.races.RaceController;
import com.blotunga.bote.ships.BeamWeapons;
import com.blotunga.bote.ships.ShipInfo;
import com.blotunga.bote.ships.TorpedoWeapons;
import com.blotunga.bote.starsystem.BuildingInfo;
import com.blotunga.bote.starsystem.GlobalBuildings;
import com.blotunga.bote.starsystem.StarSystem;
import com.blotunga.bote.troops.TroopInfo;
import com.blotunga.bote.utils.IntPoint;
import com.blotunga.bote.utils.ShipNameGenerator;
import com.blotunga.bote.utils.StarNameGenerator;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

public abstract class ResourceManager extends Game {
	private RaceController raceController;
	private StarNameGenerator starNameGenerator;
	private ShipNameGenerator shipNameGenerator;
	private UniverseMap universeMap;
	private Array<ShipInfo> shipInfos;
	private Array<TroopInfo> troopInfos;
	private Array<BuildingInfo> buildingInfos;
	private GlobalBuildings globalBuildings;
	private int currentRound;
	private double starDate;
    private GameStatistics statistics;
    private TextureAtlas symbolTextures;
    private AssetManager assetManager;
	private double[] badMapModifiers;	///< some sectors are dangerous so should not be crossed except by purpose
    private GamePreferences gamePreferences;
    private GameSettings gameSettings;
	private String[] monopolOwner;		// which major race has the monopoly on a resource
	private SectorAI sectorAI;
	private AIPrios aiPrios;
	private boolean endRoundPressed;
	private RandomEventCtrl randomEventCtrl;
	private MajorJoining majorJoining;
	private transient Music music;
	private transient ClientWorker clientWorker;
    private transient SoundManager soundMgr;
    private transient FileHandleResolver fhResolver;

    private boolean initialized;
    public ResourceManager() {
    	this(null);
    }
	public ResourceManager(FileHandleResolver fhResolver) {
		this.fhResolver = fhResolver;
		initialized = false;
        symbolTextures = null;
        assetManager = new AssetManager();
        FileHandleResolver resolver = new InternalFileHandleResolver();
        assetManager.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
        assetManager.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));
        if(GameConstants.RunFromGooglePlay && fhResolver != null) {
            assetManager.setLoader(TextureAtlas.class, ".pack", new TextureAtlasLoader(fhResolver));
            assetManager.setLoader(Texture.class, ".png", new TextureLoader(fhResolver));
            assetManager.setLoader(Texture.class, ".jpg", new TextureLoader(fhResolver));
        }
		monopolOwner = new String[ResourceTypes.IRIDIUM.getType() + 1];
		randomEventCtrl = new RandomEventCtrl(this);
		majorJoining = new MajorJoining(this);
		endRoundPressed = false;
		soundMgr = new SoundManager(this);
		clientWorker = new ClientWorker();
    }
	public void Init() {
		if(!initialized) {
			currentRound = 1;
			starDate = 121000.0;
	        gamePreferences = new GamePreferences();
	        gameSettings = new GameSettings();
	        loadGameSettings();
	        statistics = new GameStatistics();
			raceController = new RaceController(this);
			starNameGenerator = new StarNameGenerator();
			shipNameGenerator = new ShipNameGenerator();
			raceController.init();
			shipInfos = new Array<ShipInfo>(false, 16);
			readShipInfosFromFile();
			troopInfos = new Array<TroopInfo>(false, 16);
			readTroopInfosFromFile();
			buildingInfos=  new Array<BuildingInfo>(false, 16);
			readBuildingInfosFromFile();
            globalBuildings	= new GlobalBuildings();
            universeMap = null;
            symbolTextures = assetManager.get("graphics/symbols/symbols.pack");
    		Arrays.fill(monopolOwner, "");
    		sectorAI = new SectorAI(this);
    		aiPrios = new AIPrios(this);
    		initialized = true;
		}
	}
	public void uninit() { //we set this when we hide the main menu so that we can reinit for a new game
		initialized = false;
	}
	public boolean isInitialized() {
		return initialized;
	}
	private void readShipInfosFromFile() {
		FileHandle handle = Gdx.files.internal("data/ships/shiplist.txt");
		String content = handle.readString();
		String[] inputs = content.split("\n");
		boolean torpedo = false;
		String[] data = new String[40];
		String[] torpedoData = new String[9];
		String[] beamData = new String[12];
		Array<TorpedoWeapons> torpedoes= new Array<TorpedoWeapons>(false, 3);
		Array<BeamWeapons> beams= new Array<BeamWeapons>(false, 3);

		if(inputs.length != 0) {
			int i = 0;
			int j = 0;
			int weapons = 0;
			for(String input : inputs) {
				input = input.trim();
				if(!input.equals("$END_OF_SHIPDATA$")) {
					if(input.equals("$Torpedo$")) {
						weapons = 9;	// 9 records for a torpedo
						torpedo = true;
					} else if (input.equals("$Beam$")) {
						weapons = 12;	// 12 lines for beam weapons
						torpedo = false;
					} else if (torpedo == true && weapons > 0) {
						torpedoData[9-weapons] = input;
						weapons--;
						if(weapons == 0) {
							TorpedoWeapons torpedoWeapon = new TorpedoWeapons();
							int k = 0;
							torpedoWeapon.modifyTorpedoWeapon(Integer.parseInt(torpedoData[k++]), Integer.parseInt(torpedoData[k++]), Integer.parseInt(torpedoData[k++]), Integer.parseInt(torpedoData[k++]),
															torpedoData[k++], Integer.parseInt(torpedoData[k++]) != 0, Integer.parseInt(torpedoData[k++]));
							torpedoWeapon.getFireArc().setValues(Integer.parseInt(torpedoData[k++]), Integer.parseInt(torpedoData[k++]));
							torpedoes.add(torpedoWeapon);
						}
					} else if(torpedo == false && weapons > 0) {
						beamData[12-weapons] = input;
						weapons--;
						if(weapons == 0) {
							BeamWeapons beamWeapon = new BeamWeapons();
							beamWeapon.modifyBeamWeapon(Integer.parseInt(beamData[0]), Integer.parseInt(beamData[1]), Integer.parseInt(beamData[2]), beamData[3], Integer.parseInt(beamData[4]) != 0,
														Integer.parseInt(beamData[5]) != 0, Integer.parseInt(beamData[6]), Integer.parseInt(beamData[7]), Integer.parseInt(beamData[8]), Integer.parseInt(beamData[9]));
							beamWeapon.getFireArc().setValues(Integer.parseInt(beamData[10]), Integer.parseInt(beamData[11]));
							beams.add(beamWeapon);
						}
					} else {
						data[i] = input;
						i++;
					}
				} else {
					ShipInfo shipInfo = new ShipInfo(this);
					int k = 0;
					shipInfo.setRace(Integer.parseInt(data[k++]));
					if(shipInfo.getRace() == PlayerRaces.UNKNOWNRACE.getType())
						shipInfo.setRace(PlayerRaces.MINORNUMBER.getType());
					shipInfo.setID(j);
					shipInfo.setShipClass(data[k++]);
					shipInfo.setDescription(data[k++]);
					shipInfo.setType(ShipType.fromInt(Integer.parseInt(data[k++])));
					shipInfo.setSize(ShipSize.fromInt(Integer.parseInt(data[k++])));
					shipInfo.setManeuverabilty(Integer.parseInt(data[k++]));
					shipInfo.setBioTech(Integer.parseInt(data[k++]));
					shipInfo.setEnergyTech(Integer.parseInt(data[k++]));
					shipInfo.setCompTech(Integer.parseInt(data[k++]));
					shipInfo.setPropulsionTech(Integer.parseInt(data[k++]));
					shipInfo.setConstructionTech(Integer.parseInt(data[k++]));
					shipInfo.setWeaponTech(Integer.parseInt(data[k++]));
					shipInfo.setNeededIndustry(Integer.parseInt(data[k++]));
					shipInfo.setNeededTitan(Integer.parseInt(data[k++]));
					shipInfo.setNeededDeuterium(Integer.parseInt(data[k++]));
					shipInfo.setNeededDuranium(Integer.parseInt(data[k++]));
					shipInfo.setNeededCrystal(Integer.parseInt(data[k++]));
					shipInfo.setNeededIridium(Integer.parseInt(data[k++]));
					shipInfo.setNeededDeritium(Integer.parseInt(data[k++]));
					shipInfo.setOnlyInSystem(data[k++]);
					int baseHull = Integer.parseInt(data[k++]);
					int hullMaterial = Integer.parseInt(data[k++]);
					shipInfo.getHull().modifyHull(Integer.parseInt(data[k++]) != 0, baseHull, hullMaterial, Integer.parseInt(data[k++]) != 0, Integer.parseInt(data[k++]) != 0);
					shipInfo.getShield().modifyShield(Integer.parseInt(data[k++]), Integer.parseInt(data[k++]), Integer.parseInt(data[k++]) != 0);
					shipInfo.setSpeed(Integer.parseInt(data[k++]));
					shipInfo.setRange(ShipRange.fromInt(Integer.parseInt(data[k++])));
					shipInfo.setScanPower(Integer.parseInt(data[k++]));
					shipInfo.setScanRange(Integer.parseInt(data[k++]));
					shipInfo.setStealthGrade(Integer.parseInt(data[k++]));
					shipInfo.setStorageRoom(Integer.parseInt(data[k++]));
					shipInfo.setColonizePoints(Integer.parseInt(data[k++]));
					shipInfo.setStationBuildPoints(Integer.parseInt(data[k++]));
					shipInfo.setMaintenanceCosts(Integer.parseInt(data[k++]));
					shipInfo.setSpecial(0, ShipSpecial.fromInt(Integer.parseInt(data[k++])));
					shipInfo.setSpecial(1, ShipSpecial.fromInt(Integer.parseInt(data[k++])));
					shipInfo.setObsoletesClass(data[k++]);
					shipInfo.calculateFinalCosts();
					shipInfo.setStartOrder();
					shipInfo.setStartTactics();
					shipInfo.getTorpedoWeapons().addAll(torpedoes);
					shipInfo.getBeamWeapons().addAll(beams);
					shipInfos.add(shipInfo);
					torpedoes.clear();
					beams.clear();
					i = 0;
					j++;
				}
			}
		}
	}
	private void readTroopInfosFromFile() {
		FileHandle handle = Gdx.files.internal("data/troops/troops.txt");
		String content = handle.readString();
		String[] inputs = content.split("\n");
		String[] data = new String[22];
		int i = 0;
		for(String input : inputs) {
			input = input.trim();
			if(!input.startsWith("//") && !input.isEmpty()) {
				data[i++] = input;
				if(i == 22) {
					i = 0;
					String owner = data[i++];
					String name = StringDB.getString(data[i++]);
					String desc = StringDB.getString(data[i++]);
					String fileName = data[i++];
					fileName = fileName.substring(0, fileName.lastIndexOf('.')); // trim extension
					int offense = Integer.parseInt(data[i++]);
					int defense = Integer.parseInt(data[i++]);
					int cost = Integer.parseInt(data[i++]);
					int[] techs = new int[6];
					for(int j = 0; j < techs.length; j++)
						techs[j] = Integer.parseInt(data[i++]);
					int[] res = new int[5];
					for(int j = 0; j < res.length; j++)
						res[j] = Integer.parseInt(data[i++]);

					int neededIndustry = Integer.parseInt(data[i++]);
					int ID = Integer.parseInt(data[i++]);
					int size = Integer.parseInt(data[i++]);
					int moralValue = Integer.parseInt(data[i++]);

					TroopInfo ti = new TroopInfo(name, desc, fileName, offense, defense, cost, techs, res, neededIndustry, ID, owner, size, moralValue);
					troopInfos.add(ti);
					i = 0;
				}
			}
		}
	}
	private void readBuildingInfosFromFile() {
		buildingInfos.clear();
		FileHandle handle = Gdx.files.internal("data/buildings/buildings.txt");
		String content = handle.readString();
		String[] inputs = content.split("\n");
		String[] data = new String[140];
		int i =0;
		for(int j = 0; j < inputs.length; j++) {
			data[i++] = inputs[j].trim();
			if(i == 140) {
				i = 0;
				BuildingInfo info = new BuildingInfo();
				info.setRunningNumber(Integer.parseInt(data[i++]));
				info.setOwnerOfBuilding(Integer.parseInt(data[i++]));
				info.setBuildingName(data[i++]);
				i++;	//3 is german name
				info.setBuildingDescription(data[i++]);
				i++;	//5 is german text
				info.setUpgradeable(Integer.parseInt(data[i++]) != 0);
				String tmp = data[i++];
				tmp = tmp.substring(0, tmp.lastIndexOf('.'));
				info.setGraphicFileName(tmp);
				info.setMaxInSystem(Integer.parseInt(data[i++]), Integer.parseInt(data[i++]));
				info.setMaxInEmpire(Integer.parseInt(data[i++]), Integer.parseInt(data[i++]));
				info.setOnlyHomePlanet(Integer.parseInt(data[i++]) != 0);
				info.setOnlyOwnColony(Integer.parseInt(data[i++]) != 0);
				info.setOnlyMinorRace(Integer.parseInt(data[i++]) != 0);
				info.setOnlyTakenSystem(Integer.parseInt(data[i++]) != 0);
				info.setOnlyInSystemWithName(data[i++]);
				info.setMinInhabitants(Integer.parseInt(data[i++]));
				info.setMinInSystem(Integer.parseInt(data[i++]), Integer.parseInt(data[i++]));
				info.setMinInEmpire(Integer.parseInt(data[i++]), Integer.parseInt(data[i++]));
				info.setOnlyRace(Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_A.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_B.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_C.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_E.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_F.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_G.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_H.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_I.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_J.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_K.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_L.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_M.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_N.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_O.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_P.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_Q.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_R.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_S.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_T.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setPlanetTypes(PlanetType.PLANETCLASS_Y.getPlanetClass(),  Integer.parseInt(data[i++]) != 0);
				info.setBioTech(Integer.parseInt(data[i++]));
				info.setEnergyTech(Integer.parseInt(data[i++]));
				info.setComputerTech(Integer.parseInt(data[i++]));
				info.setPropulsionTech(Integer.parseInt(data[i++]));
				info.setConstructionTech(Integer.parseInt(data[i++]));
				info.setWeaponTech(Integer.parseInt(data[i++]));
				info.setNeededIndustry(Integer.parseInt(data[i++]));
				info.setNeededEnergy(Integer.parseInt(data[i++]));
				info.setNeededTitan(Integer.parseInt(data[i++]));
				info.setNeededDeuterium(Integer.parseInt(data[i++]));
				info.setNeededDuranium(Integer.parseInt(data[i++]));
				info.setNeededCrystal(Integer.parseInt(data[i++]));
				info.setNeededIridium(Integer.parseInt(data[i++]));
				info.setNeededDeritium(Integer.parseInt(data[i++]));
				info.setFoodProd(Integer.parseInt(data[i++]));
				info.setIndustryPointsProd(Integer.parseInt(data[i++]));
				info.setEnergyProd(Integer.parseInt(data[i++]));
				info.setSecurityPointsProd(Integer.parseInt(data[i++]));
				info.setResearchPointsProd(Integer.parseInt(data[i++]));
				info.setTitanProd(Integer.parseInt(data[i++]));
				info.setDeuteriumProd(Integer.parseInt(data[i++]));
				info.setDuraniumProd(Integer.parseInt(data[i++]));
				info.setCrystalProd(Integer.parseInt(data[i++]));
				info.setIridiumProd(Integer.parseInt(data[i++]));
				info.setDeritiumProd(Integer.parseInt(data[i++]));
				info.setCreditsProd(Integer.parseInt(data[i++]));
				info.setMoraleProd(Integer.parseInt(data[i++]));
				info.setMoraleProdEmpire(Integer.parseInt(data[i++]));
				info.setFoodBonus(Integer.parseInt(data[i++]));
				info.setIndustryBonus(Integer.parseInt(data[i++]));
				info.setEnergyBonus(Integer.parseInt(data[i++]));
				info.setSecurityBonus(Integer.parseInt(data[i++]));
				info.setResearchBonus(Integer.parseInt(data[i++]));
				info.setTitanBonus(Integer.parseInt(data[i++]));
				info.setDeuteriumBonus(Integer.parseInt(data[i++]));
				info.setDuraniumBonus(Integer.parseInt(data[i++]));
				info.setCrystalBonus(Integer.parseInt(data[i++]));
				info.setIridiumBonus(Integer.parseInt(data[i++]));
				info.setDeritiumBonus(Integer.parseInt(data[i++]));
				info.setAllResourceBonus(Integer.parseInt(data[i++]));
				info.setCreditsBonus(Integer.parseInt(data[i++]));
				info.setBioTechBonus(Integer.parseInt(data[i++]));
				info.setEnergyTechBonus(Integer.parseInt(data[i++]));
				info.setComputerTechBonus(Integer.parseInt(data[i++]));
				info.setPropulsionTechBonus(Integer.parseInt(data[i++]));
				info.setConstructionTechBonus(Integer.parseInt(data[i++]));
				info.setWeaponTechBonus(Integer.parseInt(data[i++]));
				info.setInnerSecurityBonus(Integer.parseInt(data[i++]));
				info.setEconomySpyBonus(Integer.parseInt(data[i++]));
				info.setEconomySabotageBonus(Integer.parseInt(data[i++]));
				info.setResearchSpyBonus(Integer.parseInt(data[i++]));
				info.setResearchSabotageBonus(Integer.parseInt(data[i++]));
				info.setMilitarySpyBonus(Integer.parseInt(data[i++]));
				info.setMilitarySabogateBonus(Integer.parseInt(data[i++]));
				info.setShipYard(Integer.parseInt(data[i++]) != 0);
				info.setBuildableShipSizes(ShipSize.fromInt(Integer.parseInt(data[i++])));
				info.setShipYardSpeed(Integer.parseInt(data[i++]));
				info.setBarrack(Integer.parseInt(data[i++]) != 0);
				info.setBarrackSpeed(Integer.parseInt(data[i++]));
				info.setHitPoints(Integer.parseInt(data[i++]));
				info.setShieldPower(Integer.parseInt(data[i++]));
				info.setShieldPowerBonus(Integer.parseInt(data[i++]));
				info.setShipDefend(Integer.parseInt(data[i++]));
				info.setShipDefendBonus(Integer.parseInt(data[i++]));
				info.setGroundDefend(Integer.parseInt(data[i++]));
				info.setGroundDefendBonus(Integer.parseInt(data[i++]));
				info.setScanPower(Integer.parseInt(data[i++]));
				info.setScanPowerBonus(Integer.parseInt(data[i++]));
				info.setScanRange(Integer.parseInt(data[i++]));
				info.setScanRangeBonus(Integer.parseInt(data[i++]));
				info.setShipTraining(Integer.parseInt(data[i++]));
				info.setTroopTraining(Integer.parseInt(data[i++]));
				info.setResistance(Integer.parseInt(data[i++]));
				info.setAddedTradeRoutes(Integer.parseInt(data[i++]));
				info.setIncomeOnTradeRoutes(Integer.parseInt(data[i++]));
				info.setShipRecycling(Integer.parseInt(data[i++]));
				info.setBuildingBuildSpeed(Integer.parseInt(data[i++]));
				info.setUpdateBuildSpeed(Integer.parseInt(data[i++]));
				info.setShipBuildSpeed(Integer.parseInt(data[i++]));
				info.setTroopBuildSpeed(Integer.parseInt(data[i++]));
				info.setPredecessorId(Integer.parseInt(data[i++]));
				info.setAlwaysOnline(Integer.parseInt(data[i++]) != 0);
				info.setWorker(Integer.parseInt(data[i++]) != 0);
				info.setNeverReady(Integer.parseInt(data[i++]) != 0);
				info.setBuildingEquivalent(0, 0);
				for(int p = PlayerRaces.MAJOR1.getType(); p <= PlayerRaces.MAJOR6.getType(); p++)
					info.setBuildingEquivalent(p, Integer.parseInt(data[i++]));
				for(int res = ResourceTypes.TITAN.getType(); res <= ResourceTypes.DERITIUM.getType(); res++)
					info.setResourceDistributor(res, Integer.parseInt(data[i++]) != 0);
				info.setNeededSystems(Integer.parseInt(data[i++]));
				buildingInfos.add(info);
				i = 0;
			}
		}
	}
	public RaceController getRaceController() {
		return raceController;
	}
	public StarNameGenerator getStarNameGenerator() {
		return starNameGenerator;
	}
	public UniverseMap getUniverseMap() {
		return universeMap;
	}
	public Array<ShipInfo> getShipInfos() {
		return shipInfos;
	}
	public Array<TroopInfo> getTroopInfos() {
		return troopInfos;
	}
	public Array<BuildingInfo> getBuildingInfos() {
		return buildingInfos;
	}
	public BuildingInfo getBuildingInfo(int id) {
		return buildingInfos.get(id - 1);
	}
    public void setUniverseMap(UniverseMap universeMap) {
        this.universeMap = universeMap;
    }
    public GlobalBuildings getGlobalBuildings() {
    	return globalBuildings;
    }
	public int getCurrentRound() {
		return currentRound;
	}
	public void incCurrentRound() {
		currentRound++;
	}
	public void incStarDate(double val) {
		starDate += val;
	}
	public double getStarDate() {
		return starDate;
	}
	public GameStatistics getStatistics() {
		return statistics;
	}
	public void saveResourceManager(Kryo kryo, Output output) {
		output.writeInt(currentRound);
		output.writeDouble(starDate);
		kryo.writeObject(output, globalBuildings);
		kryo.writeObject(output, shipInfos);
		kryo.writeObject(output, shipNameGenerator);
		kryo.writeObject(output, monopolOwner);
		kryo.writeObject(output, majorJoining);
	}
	@SuppressWarnings("unchecked")
	public void loadResourceManager(Kryo kryo, Input input) {
		currentRound = input.readInt();
		starDate = input.readDouble();
		globalBuildings = kryo.readObject(input, GlobalBuildings.class);
		shipInfos = kryo.readObject(input, Array.class);
		for(int i = 0; i < shipInfos.size; i++)
			shipInfos.get(i).setResourceManager(this);
		shipNameGenerator = kryo.readObject(input, ShipNameGenerator.class);
		monopolOwner = kryo.readObject(input, String[].class);
		majorJoining = kryo.readObject(input, MajorJoining.class);
		majorJoining.setResourceManager(this);
	}
	public ShipNameGenerator getShipNameGenerator() {
		return shipNameGenerator;
	}
    public TextureAtlas.AtlasRegion getSymbolTextures(String name) {
    	TextureAtlas.AtlasRegion region = symbolTextures.findRegion(name);
    	if(region == null)
    		region = symbolTextures.findRegion("Default");
    	return region;
    }
    public AssetManager getAssetManager() {
    	return assetManager;
    }
    public void setGameLoaded(String path) {
    	gamePreferences.gameLoaded = path;
    }
    public boolean isGameLoaded() {
    	return !gamePreferences.gameLoaded.isEmpty();
    }
    public void setGridSizeX(int gridSizeX) {
    	gamePreferences.gridSizeX = gridSizeX;
    }
    public int getGridSizeX() {
    	return gamePreferences.gridSizeX;
    }
    public void setGridSizeY(int gridSizeY) {
    	gamePreferences.gridSizeY = gridSizeY;
    }
    public int getGridSizeY() {
    	return gamePreferences.gridSizeY;
    }
    public void setGamePreferences(GamePreferences gamePreferences) {
    	this.gamePreferences = new GamePreferences(gamePreferences);
    }
    public GamePreferences getGamePreferences() {
    	return gamePreferences;
    }
    public void saveGameSettings() {
        try {
        	Output output = new Output(new FileOutputStream(Gdx.files.getLocalStoragePath() + "/settings.ini"));
        	Kryo kryo = new Kryo();
        	kryo.writeObject(output, gameSettings);
        	output.close();
        } catch (IOException e) {
        } catch(KryoException e) {
        };    	
    }
    public GameSettings loadGameSettings() {
        try {
        	Input input = new Input(new FileInputStream(Gdx.files.getLocalStoragePath() + "/settings.ini"));
        	Kryo kryo = new Kryo();
        	gameSettings = kryo.readObject(input, GameSettings.class);
        	input.close();
        } catch (IOException e) {
        } catch(KryoException e) {
        };    	
    	return gameSettings;
    }
    public GameSettings getGameSettings() {
    	return gameSettings;
    }
    public void initBadMapModifiers() {
		badMapModifiers = new double[getGridSizeX() * getGridSizeY()];
		Arrays.fill(badMapModifiers, 0.0);
    }
    public double[] getBadMapModifiers() {
    	return badMapModifiers;
    }
    public void setBadMapModifiers(double[] badMapModifiers) {
    	this.badMapModifiers = badMapModifiers;
    }
	public void synchronizeWithAnomalies(Array<StarSystem> systems) {
		for(int i = 0; i < systems.size; i++) {
			Anomaly a = systems.get(i).getAnomaly();
			if(systems.get(i).getAnomaly() != null)
				badMapModifiers[i] = a.getWaySearchWeight();
		}
	}
	public int coordsToIndex(int x, int y){
		return x + getGridSizeX()*y;
	}
	public int coordsToIndex(IntPoint p) {
		return coordsToIndex(p.x, p.y);
	}
	public String getMonopolOwner(int res) {
		return monopolOwner[res];
	}
	public String[] getMonopolOwners() {
		return monopolOwner;
	}
	public void setMonopolOwner(int res, String ownerID) {
		monopolOwner[res] = ownerID;
	}
	public SectorAI getSectorAI() {
		return sectorAI;
	}
	public AIPrios getAIPrios() {
		return aiPrios;
	}
	public RandomEventCtrl getRandomEventCtrl() {
		return randomEventCtrl;
	}
	public MajorJoining getMajorJoining() {
		return majorJoining;
	}
	public void setMusic(String musicPath) {
		if(GameConstants.RunFromGooglePlay)
			this.music = Gdx.audio.newMusic(fhResolver.resolve(musicPath));
		else
			this.music  = Gdx.audio.newMusic(Gdx.files.internal(musicPath));
	}
	public Music getMusic() {
		return music;
	}
	public ClientWorker getClientWorker() {
		return clientWorker;
	}
	public SoundManager getSoundManager() {
		return soundMgr;
	}
    public Texture loadTextureImmediate(String filePath) {
		TextureParameter param = new TextureParameter();
		param.genMipMaps = true;
		param.minFilter = TextureFilter.MipMapLinearLinear;
		param.magFilter = TextureFilter.Linear;
		String path = filePath.substring(0, filePath.lastIndexOf('/'));
		String fileName = filePath.substring(filePath.lastIndexOf('/'), filePath.length());
		if(!GameConstants.RunFromGooglePlay && !Gdx.files.internal(path + "/" + fileName).exists()) {
			System.err.println("Missing file: " + filePath);
			path += "/" + "ImageMissing.png";
		} else
			path += "/" + fileName;
		if(!assetManager.isLoaded(path)) {
			assetManager.load(path, Texture.class, param);
    		assetManager.finishLoading();
		}
    	return assetManager.get(path);
    }
    public BitmapFont getRacialFont(String raceFontName, int size) {
    	//HACK//FIXME: to force the best font so far - fonts have to be edited to have roughly the same width
    	raceFontName = "League Gothic";
    	//HACK to compensate for some sizes
        if(raceFontName.equals("LilyUPC"))
    		size += 4;
    	if(raceFontName.equals("League Gothic"))
    		size += 2;
        if(raceFontName.equals("Final Frontier"))
            size -= 3;
        if(raceFontName.equals("Mandala"))
            size -= 3;
        if(raceFontName.equals("Liberation Serif"))
            size -= 1;
        if(raceFontName.equals("KlingonDagger"))
            size -= 4;
    	if(size < 1) size = 1;
        if(!getAssetManager().isLoaded(raceFontName + "size" + size + ".ttf")) {
            FreeTypeFontLoaderParameter param = new FreeTypeFontLoaderParameter();
            param.fontFileName = "fonts/" + raceFontName + ".ttf";
            param.fontParameters.size = size;
            param.fontParameters.genMipMaps = true;
            param.fontParameters.minFilter = TextureFilter.MipMapLinearLinear;
            param.fontParameters.magFilter = TextureFilter.Linear;
            getAssetManager().load(raceFontName + "size" + size + ".ttf", BitmapFont.class, param);
            getAssetManager().finishLoading();
        }
        BitmapFont font = getAssetManager().get(raceFontName + "size" + size + ".ttf", BitmapFont.class);
        return font;
    }
    public void setEndRoundPressed(boolean pressed) {
    	endRoundPressed = pressed;
    }
    public boolean isEndRoundPressed() {
    	return endRoundPressed;
    }
    public FileHandleResolver getResolver() {
    	return fhResolver;
    }
    public void memInfo() {
	    Runtime runtime = Runtime.getRuntime();

	    NumberFormat format = NumberFormat.getInstance();

	    StringBuilder sb = new StringBuilder();
	    long maxMemory = runtime.maxMemory();
	    long allocatedMemory = runtime.totalMemory();
	    long freeMemory = runtime.freeMemory();

	    sb.append("free memory: " + format.format(freeMemory / 1024) + "<br/>");
	    sb.append("allocated memory: " + format.format(allocatedMemory / 1024) + "<br/>");
	    sb.append("max memory: " + format.format(maxMemory / 1024) + "<br/>");
	    sb.append("total free memory: " + format.format((freeMemory + (maxMemory - allocatedMemory)) / 1024) + "<br/>");
	    System.out.println(sb);
	}
    @Override
    public void dispose() {
        super.dispose();
        assetManager.dispose();
        if(music != null && music.isPlaying())
        	music.dispose();
    }
}
