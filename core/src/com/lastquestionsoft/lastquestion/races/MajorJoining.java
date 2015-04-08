package com.lastquestionsoft.lastquestion.races;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectFloatMap;
import com.badlogic.gdx.utils.ObjectSet;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.Difficulties;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.SystemOwningStatus;
import com.lastquestionsoft.lastquestion.general.EmpireNews;
import com.lastquestionsoft.lastquestion.general.EmpireNews.EmpireNewsType;
import com.lastquestionsoft.lastquestion.general.GameStatistics;
import com.lastquestionsoft.lastquestion.general.StringDB;
import com.lastquestionsoft.lastquestion.ships.ShipMap;
import com.lastquestionsoft.lastquestion.ships.Ships;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;
import com.lastquestionsoft.lastquestion.utils.Pair;

public class MajorJoining {
	private transient ResourceManager manager;
	private int timesOccured;
	private int startTurn;
	private int risingTurns;
	private int pause;
	private int randomizeBy;
	private ObjectSet<String> joined;

	public MajorJoining() {
		this(null);
	}
	public MajorJoining(ResourceManager manager) {
		this.manager = manager;
		timesOccured = 0;
		startTurn = 120;
		risingTurns = 140;
		pause = 80;
		randomizeBy = 20;
		joined = new ObjectSet<String>();
	}
	public void setResourceManager(ResourceManager manager) {
		this.manager = manager;
	}
	private int randomizeBy(int amount) {
		int sign = (int)(Math.random() * 2) == 0 ? 1 : -1;
		return sign * ((int)(Math.random() * (amount + 1)));
	}
	public void Calculate() {
		int turn = manager.getCurrentRound();
		GameStatistics stats =  manager.getStatistics();
		RaceController raceCtrl = manager.getRaceController();
		ShipMap shipMap = manager.getUniverseMap().getShipMap();
		Array<StarSystem> systems = manager.getUniverseMap().getStarSystems();
		Difficulties difficulty = manager.getGamePreferences().difficulty;

		if(turn == 2)
			startTurn += randomizeBy(randomizeBy);

		ObjectFloatMap<String> marks = stats.getSortedMarks();

		Major bestAI = null;
		Major worstAI = null;
		int countOfAIs = 0;
		int countOfHumans = 0;
		float humanAverageMark = 0.0f;
		Array<Pair<Major, Float>> majors = new Array<Pair<Major, Float>>();
		for(ObjectFloatMap.Entries<String> iter = marks.entries().iterator(); iter.hasNext(); ) {
			ObjectFloatMap.Entry<String> e = iter.next();
			Major major = Major.toMajor(raceCtrl.getRace(e.key));
			majors.add(new Pair<Major, Float>(major, e.value));
			if(major.isHumanPlayer()) {
				++countOfHumans;
				humanAverageMark += e.value;
			} else {
				++countOfAIs;
				worstAI = major;
				if(bestAI == null) {
					if(!joined.contains(major.getRaceId()) || (int)(Math.random() * 100) >= 70)
						bestAI = major;
				}
			}
		}

		humanAverageMark /= countOfHumans;
		if(countOfAIs < 2)
			return;
		if(bestAI == null ||  bestAI == worstAI)
			return;

		if(turn >= 20)
			calcStartTurnChangeDueToHumansStrength(humanAverageMark, majors.size, difficulty);

		if(!shouldHappenNow(turn))
			return;

		joined.add(bestAI.getRaceId());
		timesOccured++;
		startTurn = turn + pause + randomizeBy(randomizeBy);

		int credits = worstAI.getEmpire().getCredits();
		if(credits > 0)
			bestAI.getEmpire().setCredits(credits);

		for(int i = 0; i < shipMap.getSize(); i++) {
			Ships ship = shipMap.getAt(i);
			if(ship.getOwnerId().equals(worstAI.getRaceId())) {
				ship.setOwner(bestAI.getRaceId());
				ship.setFlagShip(false);
				ship.unsetCurrentOrder();
				ship.setCombatTacticsAccordingToType();
				ship.setTargetCoord(new IntPoint());
			}
		}

		for(int i = 0; i < systems.size; i++) {
			StarSystem ss = systems.get(i);
			if(!ss.isMajorized() || !ss.getOwnerId().equals(worstAI.getRaceId()))
				continue;

			boolean taken = ss.isTaken();
			ss.changeOwner(bestAI.getRaceId(), taken ? SystemOwningStatus.OWNING_STATUS_TAKEN : SystemOwningStatus.OWNING_STATUS_COLONIZED_MEMBERSHIP_OR_HOME, false);
			ss.setFullKnown(bestAI.getRaceId());
			Race homeOf = raceCtrl.getRace(ss.homeOfID());
			if(homeOf != null && homeOf.isMinor()) {
				Minor minor = Minor.toMinor(homeOf);
				minor.setOwner(bestAI.getRaceId());

				if(!taken) {
					minor.setRelation(bestAI.getRaceId(), minor.getRelation(worstAI.getRaceId()));
					minor.setAgreement(worstAI.getRaceId(), DiplomaticAgreement.NONE);
					minor.setAgreement(bestAI.getRaceId(), DiplomaticAgreement.MEMBERSHIP);
				}
			}
		}

		EmpireNews message1 = new EmpireNews();
		String msgText = StringDB.getString("MAJOR_JOINING_PART_ONE", false, worstAI.getRaceNameWithArticle(), bestAI.getRaceNameWithArticle());
		message1.CreateNews(msgText, EmpireNewsType.DIPLOMACY);
		EmpireNews message2 = new EmpireNews();
		msgText = StringDB.getString("MAJOR_JOINING_PART_TWO", false, worstAI.getHomeSystemName(), bestAI.getRaceNameWithArticle());
		message2.CreateNews(msgText, EmpireNewsType.DIPLOMACY);
		for(int i = 0; i < majors.size; i++) {
			majors.get(i).getFirst().getEmpire().addMsg(message1);
			majors.get(i).getFirst().getEmpire().addMsg(message2);
		}
	}
	private boolean shouldHappenNow(int turn) {
		if(timesOccured >= manager.getGamePreferences().majorJoinTimesShouldOccur)
			return false;
		if(turn < startTurn)
			return false;
		if(turn > startTurn + risingTurns)
			return true;

		int prob = (int)(100.0f *  (Math.pow(2.0f, Math.pow((turn - startTurn) / (float)risingTurns, 3.0f)) - 1));
		return (int)(Math.random() * 100) < prob;
	}
	private void calcStartTurnChangeDueToHumansStrength(float humanAverageMark, int countOfMajors, Difficulties difficulty) {
		float fraction = 0.0f;
		int turnChange = 0;
		if(difficulty == Difficulties.EASY) {
			fraction = 0.15f;
			turnChange = 1;
		} else if(difficulty == Difficulties.NORMAL) {
			fraction = 0.3f;
			turnChange = 1;
		} else if(difficulty == Difficulties.HARD) {
			fraction = 0.45f;
			turnChange = 2;
		} else if(difficulty == Difficulties.IMPOSSIBLE) {
			fraction = 0.6f;
			turnChange = 2;
		}

		if(humanAverageMark > fraction * countOfMajors)
			return;

		startTurn -= turnChange;
		startTurn = Math.max(startTurn, 1);
	}
}
