package com.lastquestionsoft.lastquestion;

import java.text.NumberFormat;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.lastquestionsoft.lastquestion.constants.PlayerRaces;
import com.lastquestionsoft.lastquestion.constants.ShipRange;
import com.lastquestionsoft.lastquestion.constants.ShipSize;
import com.lastquestionsoft.lastquestion.constants.ShipSpecial;
import com.lastquestionsoft.lastquestion.constants.ShipType;
import com.lastquestionsoft.lastquestion.galaxy.UniverseMap;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.races.RaceController;
import com.lastquestionsoft.lastquestion.ships.BeamWeapons;
import com.lastquestionsoft.lastquestion.ships.ShipInfo;
import com.lastquestionsoft.lastquestion.ships.TorpedoWeapons;
import com.lastquestionsoft.lastquestion.troops.TroopInfo;
import com.lastquestionsoft.lastquestion.utils.ShipNameGenerator;
import com.lastquestionsoft.lastquestion.utils.StarNameGenerator;

public abstract class ResourceManager extends Game {
	private RaceController raceController;
	private StarNameGenerator starNameGenerator;
	private ShipNameGenerator shipNameGenerator;
	private UniverseMap universeMap;
	private int currentRound;
	private Array<ShipInfo> shipInfos;
	private Array<TroopInfo> troopInfos;

	private boolean initialized;
	public ResourceManager() {
		initialized = false;
		currentRound = 0;
	}
	public void Init() {
		if(!initialized) {
			raceController = new RaceController(this);
			starNameGenerator = new StarNameGenerator();
			shipNameGenerator = new ShipNameGenerator();
			raceController.Init();
			shipInfos = new Array<ShipInfo>(false, 16);
			readShipInfosFromFile();
			troopInfos = new Array<TroopInfo>(false, 16);
			readTroopInfosFromFile();
			universeMap = new UniverseMap(this);
		}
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
			if(!input.startsWith("//") && !input.equals("")) {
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
	public int getCurrentRound() {
		return currentRound;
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
	public ShipNameGenerator getShipNameGenerator() {
		return shipNameGenerator;
	}
}
