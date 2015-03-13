package com.lastquestionsoft.lastquestion.ai;

import java.util.Iterator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ArrayMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.AnswerStatus;
import com.lastquestionsoft.lastquestion.constants.DiplomacyInfoType;
import com.lastquestionsoft.lastquestion.constants.DiplomaticAgreement;
import com.lastquestionsoft.lastquestion.constants.RaceProperty;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.races.DiplomacyInfo;
import com.lastquestionsoft.lastquestion.races.GenDiploMessage;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.races.Minor;
import com.lastquestionsoft.lastquestion.races.Race;
import com.lastquestionsoft.lastquestion.races.Race.RaceSpecialAbilities;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class MajorAI extends DiplomacyAI {
	private String favoriteMinor;	//favorite minor of the race

	public MajorAI(ResourceManager manager, Race race) {
		super(manager, race);
		favoriteMinor = "";
	}
	@Override
	public AnswerStatus reactOnOffer(DiplomacyInfo info) {
		if(race == null)
			return AnswerStatus.NOT_REACTED;

		if(!race.getRaceId().equals(info.toRace)) {
			Gdx.app.debug("MajorAI", String.format("ReactOnOffer(): Warning: Race-ID %s difference from Info-ID %s", race.getRaceId(), info.toRace));
			return AnswerStatus.NOT_REACTED;
		}

		Race fromRace = manager.getRaceController().getRace(info.fromRace);
		if(fromRace == null)
			return AnswerStatus.NOT_REACTED;
		if(fromRace.isMajor())
			return reactOnMajorOffer(info);
		else if(fromRace.isMinor())
			return reactOnMinorOffer(info);

		return AnswerStatus.NOT_REACTED;
	}
	@Override
	public DiplomacyInfo makeOffer(String otherRaceID) {
		if(race == null)
			return null;

		if(race.isMajor())
			return makeMajorOffer(otherRaceID);
		else if(race.isMinor())
			return makeMinorOffer(otherRaceID);
		else
			return null;
	}
	public void calcFavoriteMinors() {
		favoriteMinor = "";
		Major ourRace = Major.toMajor(race);
		if(ourRace == null)
			return;
		class MinorList implements Comparable<MinorList>{
			public String id;
			public int relation;
			public MinorList(String id, int relation) {
				this.id = id;
				this.relation = relation;
			}
			@Override
			public int compareTo(MinorList o) {
				if(relation < o.relation)
					return -1;
				else if(relation == o.relation)
					return 0;
				else
					return 1;
			}
		}

		Array<MinorList> favoriteMinors = new Array<MinorList>();
		ObjectMap<String, Minor> minors = manager.getRaceController().getMinors();
		for(Iterator<ObjectMap.Entry<String, Minor>> iter = minors.entries().iterator(); iter.hasNext(); ) {
			ObjectMap.Entry<String, Minor> e = iter.next();
			Minor minor = e.value;
			if(ourRace.isRaceContacted(minor.getRaceId()) && !minor.isSubjugated())//do we know the other race?
				if(minor.getRelation(ourRace.getRaceId()) < 95 & minor.getAgreement(ourRace.getRaceId()).getType() < DiplomaticAgreement.MEMBERSHIP.getType()) { //is the relationship smaller than 95 and no member?
					//is the acceptance with other majors to high?
					boolean highAcceptance = false;
					ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
					for(int i = 0; i < majors.size; i++) {
						String otherMajorId = majors.getKeyAt(i);
						if(!otherMajorId.equals(ourRace.getRaceId()))
							if((minor.isMemberTo(otherMajorId) && minor.getAcceptancePoints(otherMajorId) > 3000) || minor.getAcceptancePoints(otherMajorId) > 4000) {
								highAcceptance = true;
								break;
							}
					}

					//if the minor has already a high acceptance with others then it can't be a favorite
					if(highAcceptance)
						continue;
					favoriteMinors.add(new MinorList(minor.getRaceId(), minor.getRelation(ourRace.getRaceId())));
				}
		}
		favoriteMinors.sort();
		favoriteMinors.reverse();

		//10% chance of picking the 3rd
		if(favoriteMinors.size >= 3 && (int)(Math.random()*10) == 0)
			favoriteMinor = favoriteMinors.get(2).id;
		//33% chance of the 2nd
		else if(favoriteMinors.size >= 2 && (int)(Math.random()*3) == 0)
			favoriteMinor = favoriteMinors.get(1).id;
		else if(favoriteMinors.size > 0)
			favoriteMinor = favoriteMinors.get(0).id;
		Gdx.app.log("MajorAI", String.format("Favorite Minorrace of Major: %s is %s", race.getRaceId(), favoriteMinor));
	}
	/**
	 * This function calculates how the AI responds to a minor offer
	 * @param info
	 * @return
	 */
	private AnswerStatus reactOnMinorOffer(DiplomacyInfo info) {
		if(info.type == DiplomaticAgreement.WAR)
			return AnswerStatus.ACCEPTED;

		//to 89% we accept, 9% not reacted and 2% rejected
		int result = (int)(Math.random()*100);
		if(result > 10)
			return AnswerStatus.ACCEPTED;
		if(result > 1)
			return AnswerStatus.NOT_REACTED;
		return AnswerStatus.DECLINED;
	}
	/**
	 * This function calculates how an AI responds to an offer of another major
	 * @param info
	 * @return
	 */
	private AnswerStatus reactOnMajorOffer(DiplomacyInfo info) {
		//here we calculated the relation change by  a present
		if(info.type == DiplomaticAgreement.PRESENT) {
			reactOnDowry(info);
			return AnswerStatus.ACCEPTED;
		}

		//check if the offer is accepted
		int neededRelation = 100;
		//First we calculate the value that has to be reached by random. The higher this value the less likely to accept the offer. This value depends on the offer and our race type
		if(info.type == DiplomaticAgreement.NAP) {
			neededRelation = 35;
			if(race.isRaceProperty(RaceProperty.HOSTILE))
				neededRelation += 30;
			if(race.isRaceProperty(RaceProperty.WARLIKE))
				neededRelation += 20;
			if(race.isRaceProperty(RaceProperty.SECRET))
				neededRelation += 10;
			if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
				neededRelation -= 10;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation -= 15;
			if(race.isRaceProperty(RaceProperty.PACIFIST))
				neededRelation -= 25;
		} else if(info.type == DiplomaticAgreement.TRADE) {
			neededRelation = 55;
			if(race.isRaceProperty(RaceProperty.HOSTILE))
				neededRelation += 30;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation += 20;
			if(race.isRaceProperty(RaceProperty.SECRET))
				neededRelation += 5;
			if(race.isRaceProperty(RaceProperty.PRODUCER))
				neededRelation -= 10;
			if(race.isRaceProperty(RaceProperty.FINANCIAL))
				neededRelation -= 25;
		} else if(info.type == DiplomaticAgreement.FRIENDSHIP) {
			neededRelation = 70;
			if(race.isRaceProperty(RaceProperty.HOSTILE))
				neededRelation += 20;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation += 15;
			if(race.isRaceProperty(RaceProperty.WARLIKE))
				neededRelation += 10;
			if(race.isRaceProperty(RaceProperty.SECRET))
				neededRelation += 5;
			if(race.isRaceProperty(RaceProperty.FINANCIAL))
				neededRelation -= 10;
			if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
				neededRelation -= 20;
			if(race.isRaceProperty(RaceProperty.PACIFIST))
				neededRelation -= 25;
		} else if(info.type == DiplomaticAgreement.DEFENCEPACT) {
			neededRelation= 70;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation += 10;
			if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
				neededRelation -= 5;
			if(race.isRaceProperty(RaceProperty.AGRARIAN))
				neededRelation -= 10;
			if(race.isRaceProperty(RaceProperty.FINANCIAL))
				neededRelation -= 15;
		} else if(info.type == DiplomaticAgreement.COOPERATION) {
			neededRelation = 80;
			if(race.isRaceProperty(RaceProperty.HOSTILE))
				neededRelation += 20;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation += 15;
			if(race.isRaceProperty(RaceProperty.SECRET))
				neededRelation += 10;
			if(race.isRaceProperty(RaceProperty.AGRARIAN))
				neededRelation -= 5;
			if(race.isRaceProperty(RaceProperty.FINANCIAL))
				neededRelation -= 10;
			if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
				neededRelation -= 15;
			if(race.isRaceProperty(RaceProperty.PACIFIST))
				neededRelation -= 20;
		} else if(info.type == DiplomaticAgreement.ALLIANCE) {
			neededRelation = 90;
			if(race.isRaceProperty(RaceProperty.HOSTILE))
				neededRelation += 15;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation += 10;
			if(race.isRaceProperty(RaceProperty.SECRET))
				neededRelation += 5;
			if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
				neededRelation -= 5;
			if(race.isRaceProperty(RaceProperty.FINANCIAL))
				neededRelation -= 10;
			if(race.isRaceProperty(RaceProperty.PACIFIST))
				neededRelation -= 15;
		} else if(info.type == DiplomaticAgreement.WARPACT) {
			int relationValue = race.getRelation(info.warpactEnemy);

			//if it's a sneaky race then the relation is only a quarter of it's worth
			if(race.isRaceProperty(RaceProperty.SNEAKY) && relationValue > 0)
				relationValue /= 4;

			neededRelation = 40 + relationValue;
			if(race.isRaceProperty(RaceProperty.PACIFIST))
				neededRelation += 270;
			if(race.isRaceProperty(RaceProperty.AGRARIAN))
				neededRelation += 20;
			if(race.isRaceProperty(RaceProperty.SOLOING))
				neededRelation += 15;
			if(race.isRaceProperty(RaceProperty.SCIENTIFIC))
				neededRelation += 10;
			if(race.isRaceProperty(RaceProperty.SECRET))
				neededRelation += 5;
			if(race.isRaceProperty(RaceProperty.FINANCIAL))
				neededRelation -= 5;
			if(race.isRaceProperty(RaceProperty.SNEAKY))
				neededRelation -= 15;
			if(race.isRaceProperty(RaceProperty.WARLIKE))
				neededRelation -= 25;
			if(race.isRaceProperty(RaceProperty.HOSTILE))
				neededRelation -= 40;
		} else if(info.type == DiplomaticAgreement.REQUEST)
			return calcDiplomacyRequest(info);

		//if a gift was included, improve the relation
		int oldRelation = race.getRelation(info.fromRace);
		reactOnDowry(info);

		//if we have also made an offer that's higher or equal in the last 2 rounds then we can accept it as is
		if(info.type.getType() > DiplomaticAgreement.NONE.getType() && info.flag == DiplomacyInfoType.DIPLOMACY_OFFER.getType()) {
			DiplomacyInfo lastOffer = race.getLastOffer(info.fromRace);
			if(lastOffer != null)
				if(info.type.getType() <= lastOffer.type.getType())
					return AnswerStatus.ACCEPTED;
		}

		//here we compare the ship strengths of the races - if the other race is stronger, we have a higher chance of accepting
		int ourShipPower = manager.getStatistics().getShipPower(info.toRace);
		int theirShipPower = manager.getStatistics().getShipPower(info.fromRace);

		if(ourShipPower > 0) {
			float compare = (float)theirShipPower/(float)ourShipPower;
			if(compare > 1.0f) {
				int minus = (int)(compare * (Math.random()*6 + 5));
				neededRelation -= minus;
			}
		}

		int relation = race.getRelation(info.fromRace);
		double multi = (relation + 125.0)/100.0;
		double value = relation * multi;
		int random = (int)value;
		random = Math.max(random, 1);
		int temp = 0;
		for(int i = 0; i < 5; i++)
			temp += (int)(Math.random()*random + 1);
		random = temp/5;

		//If the offer comes from a weak race and we are also weak, we probably will accept the offer. This is because we shouldn't make weak races even weaker, but rather they should cooperate to battle a stronger threat
		if((int)(Math.random()*2) == 0) {
			int maxShipPower = 0;
			ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
			for(int i = 0; i < majors.size; i++) {
				int shipPower = manager.getStatistics().getShipPower(majors.getKeyAt(i));
				maxShipPower = Math.max(maxShipPower, shipPower);
			}

			//if our ship power and the power of the race who made the offer are less than half of the max ship power, we'll take the offer
			if(theirShipPower < maxShipPower * 0.5f)
				if(ourShipPower < maxShipPower * 0.5f)
					neededRelation = 0;
		}

		if(random >= neededRelation)
			return AnswerStatus.ACCEPTED;

		//restore relationship
		int currentRelation = race.getRelation(info.fromRace);
		if(currentRelation > oldRelation)
			race.setRelation(info.fromRace, oldRelation - currentRelation);

		if((int)(Math.random()*10) > 0)
			return AnswerStatus.DECLINED;
		else
			return AnswerStatus.NOT_REACTED;
	}
	/**
	 * This function calculates how a major reacts to a demand
	 * @param info
	 * @return
	 */
	private AnswerStatus calcDiplomacyRequest(DiplomacyInfo info) {
		//First we check if the relationship between our two races and what type of treaties do we have. The better the relationship and higher the treaty the higher the chacne
		//Also we have to have more by a percentage than the average resources. Also we check where we have the most resources and if we can accept then it will be accepted.

		//10% chance of not reacting at all
		if((int)(Math.random() * 10) == 0)
			return AnswerStatus.NOT_REACTED;

		Major major = Major.toMajor(race);
		if(major == null)
			return AnswerStatus.NOT_REACTED;

		int relation = major.getRelation(info.fromRace);
		int agreement = major.getAgreement(info.fromRace).getType();

		AnswerStatus answer = AnswerStatus.ACCEPTED;
		//(14- (our relationship/10 + treaty))/10, 14 is the maximum that can be reached
		double value = (14 - ((double)relation/10 + agreement))/10;

		//here we also compare our relative ship strengths
		int ourShipPower = manager.getStatistics().getShipPower(info.toRace);
		int theirShipPower = manager.getStatistics().getShipPower(info.fromRace);
		if(ourShipPower > 10) {
			float compare = (float)theirShipPower/(float)ourShipPower;
			if(compare > 1.0f)
				value -= compare;
			else
				value += compare;
		}

		value = Math.max(value, 0);
		//the lower the value the higher the chance of accepting
		value += 1;

		if(info.credits > 0) {

			int credits = 0;
			int races = 0;

			ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
			for(int i = 0; i < majors.size; i++) {
				Major m = majors.getValueAt(i);
				credits += m.getEmpire().getCredits();
				races++;
			}

			if(races != 0)
				credits /= races;

			//check if we have more than the average credits
			if(major.getEmpire().getCredits() > (credits*value))
				answer = AnswerStatus.ACCEPTED;
			else
				answer = AnswerStatus.DECLINED;
		}

		//if resources are asked
		if(answer == AnswerStatus.ACCEPTED) {
			int res = -1;
			for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.DERITIUM.getType(); i++) {
				if(info.resources[i] != 0)
					res = i;
			}

			if(res != -1) {
				if(major.getEmpire().getStorage()[res] > (manager.getStatistics().getAverageResourceStorages()[res] * value)) {
					//now we can normally accept, but first we have to go trough our systems and check if we have enough of the resource
					int maxRes = 0;
					IntPoint coord = new IntPoint();
					for(int i = 0; i < manager.getUniverseMap().getStarSystems().size; i++) {
						StarSystem ss = manager.getUniverseMap().getStarSystems().get(i);
						if(ss.getOwnerId().equals(info.toRace)) {
							maxRes = Math.max(maxRes, ss.getResourceStore(res));
							coord = ss.getCoordinates();
						}
					}

					if(!coord.equals(new IntPoint()) && maxRes >= info.resources[res]) {
						manager.getUniverseMap().getStarSystemAt(coord).addResourceStore(res, -info.resources[res]);
					} else
						answer = AnswerStatus.DECLINED;
				} else
					answer = AnswerStatus.DECLINED;
			}
		}

		//now we can also subtract the credits
		if(answer == AnswerStatus.ACCEPTED && info.credits > 0)
			major.getEmpire().setCredits(-info.credits);
		return answer;
	}
	/**
	 * This function creates an offer to a minor
	 * @param raceID
	 * @return
	 */
	private DiplomacyInfo makeMinorOffer(String raceID) {
		Major ourRace = Major.toMajor(race);
		if(ourRace == null)
			return null;

		Minor minor = Minor.toMinor(manager.getRaceController().getRace(raceID));
		if(minor == null)
			return null;

		DiplomaticAgreement offer = DiplomaticAgreement.NONE;
		DiplomacyInfo info = new DiplomacyInfo();
		if(ourRace.isRaceContacted(raceID) && !minor.isSubjugated()) {
			int theirRelationToUs = minor.getRelation(ourRace.getRaceId());
			DiplomaticAgreement agreement = ourRace.getAgreement(raceID);

			//if our relationship is high enough and we don't have the type of treaty then it's possible that we will make an offer
			//if we can make an offer but we can't because of treaties with other majors then we will try to bribe them if it's our favorite and the relationship is high enough
			DiplomaticAgreement othersAgreement = DiplomaticAgreement.NONE;
			String corruptedMajor = "";

			boolean isAlienDiplomacy = false;
			if(ourRace.hasSpecialAbility(RaceSpecialAbilities.SPECIAL_ALIEN_DIPLOMACY.getAbility()) || minor.hasSpecialAbility(RaceSpecialAbilities.SPECIAL_ALIEN_DIPLOMACY.getAbility()))
				isAlienDiplomacy = true;

			ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
			for(int i = 0; i < majors.size; i++) {
				String otherID = majors.getKeyAt(i);
				DiplomaticAgreement temp = minor.getAgreement(otherID);
				if(!ourRace.getRaceId().equals(otherID) && temp.getType() > othersAgreement.getType()) {
					othersAgreement = temp;
					corruptedMajor = otherID;
				}
			}

			if(theirRelationToUs > 90 && agreement.getType() < DiplomaticAgreement.MEMBERSHIP.getType() && othersAgreement.getType() < DiplomaticAgreement.COOPERATION.getType())
				offer = DiplomaticAgreement.MEMBERSHIP;
			else if(theirRelationToUs > 85 && agreement.getType() < DiplomaticAgreement.ALLIANCE.getType() && othersAgreement.getType() < DiplomaticAgreement.COOPERATION.getType())
				offer = DiplomaticAgreement.ALLIANCE;
			else if(theirRelationToUs > 80 && agreement.getType() < DiplomaticAgreement.COOPERATION.getType() && othersAgreement.getType() < DiplomaticAgreement.COOPERATION.getType())
				offer = DiplomaticAgreement.COOPERATION;
			else if(theirRelationToUs > 70 && agreement.getType() < DiplomaticAgreement.FRIENDSHIP.getType() && othersAgreement.getType() < DiplomaticAgreement.ALLIANCE.getType())
				offer = DiplomaticAgreement.FRIENDSHIP;
			else if(theirRelationToUs > 55 && agreement.getType() < DiplomaticAgreement.TRADE.getType() && othersAgreement.getType() < DiplomaticAgreement.MEMBERSHIP.getType())
				offer = DiplomaticAgreement.TRADE;

			//now we check the race type and if for example we are hostile then we might declare war
			//also check whether the minor has an ally, because if our relation to the other major is good then we won't declare war
			if(othersAgreement.getType() < DiplomaticAgreement.MEMBERSHIP.getType() && offer == DiplomaticAgreement.NONE) {
				int minRel = 0;
				if(ourRace.isRaceProperty(RaceProperty.HOSTILE))
					minRel += 25;
				if(ourRace.isRaceProperty(RaceProperty.WARLIKE))
					minRel += 15;
				if(ourRace.isRaceProperty(RaceProperty.SNEAKY))
					minRel += 5;
				if(ourRace.isRaceProperty(RaceProperty.FINANCIAL))
					minRel -= 5;
				if(ourRace.isRaceProperty(RaceProperty.SCIENTIFIC))
					minRel -= 5;
				if(ourRace.isRaceProperty(RaceProperty.PACIFIST))
					minRel -= 55;

				if(theirRelationToUs < minRel && agreement != DiplomaticAgreement.WAR)
					offer = DiplomaticAgreement.WAR;

				//check for allies
				if(offer == DiplomaticAgreement.WAR) {
					for(int i = 0; i < majors.size; i++) {
						String otherID = majors.getKeyAt(i);
						if(!otherID.equals(ourRace.getRaceId()) && minor.getAgreement(otherID) == DiplomaticAgreement.ALLIANCE)
							if(ourRace.getRelation(otherID) > (int)(Math.random()*21) + 40) {
								offer = DiplomaticAgreement.NONE;
								break;
							}
					}
				}
			}

			//set the important parameters
			info.flag = DiplomacyInfoType.DIPLOMACY_OFFER.getType();
			info.fromRace = ourRace.getRaceId();
			info.toRace = raceID;
			info.sendRound = manager.getCurrentRound() - 1;

			if(!isAlienDiplomacy) {
				//now we have a treaty
				boolean isFavorite = minor.getRaceId().equals(favoriteMinor);
				//if it's a favorite then we also give gifts
				if(!isAlienDiplomacy && isFavorite && offer.getType() > DiplomaticAgreement.NONE.getType()) {
					DiplomacyInfo temp = giveDowry(info);
					if(temp != null)
						info = temp;
				}

				//if we made no offer, or we can't make any offer then we might give a present or a bribe
				if(!isAlienDiplomacy && isFavorite && offer == DiplomaticAgreement.NONE && theirRelationToUs <= 91) {
					DiplomacyInfo temp = giveDowry(info);
					if(temp != null) {
						offer = DiplomaticAgreement.PRESENT;
						info = temp;
					}
				}

				//if we can't make a present to the favorite race then maybe we can bribe it
				if(isFavorite && offer == DiplomaticAgreement.NONE) {
					//we can only bribe if we have at least Friendship with the minor or it has an alliance with someone
					if(othersAgreement.getType() >= DiplomaticAgreement.ALLIANCE.getType()) {
						DiplomacyInfo temp = giveDowry(info);
						if(temp != null) {
							offer = DiplomaticAgreement.CORRUPTION;
							info.corruptedRace = corruptedMajor;
						}
					} else if(minor.getAgreement(ourRace.getRaceId()).getType() >= DiplomaticAgreement.FRIENDSHIP.getType()
							&& minor.getAgreement(ourRace.getRaceId()) != DiplomaticAgreement.MEMBERSHIP
							&& othersAgreement.getType() > DiplomaticAgreement.NONE.getType()) {
						//here we must find a target for the corruption
						Array<String> corrupted = new Array<String>();
						for(int i = 0; i < majors.size; i++) {
							String otherId = majors.getKeyAt(i);
							if(!otherId.equals(ourRace.getRaceId()) && minor.getAgreement(otherId).getType() > DiplomaticAgreement.NONE.getType())
								corrupted.add(otherId);
						}
						if(corrupted.size != 0) {
							corruptedMajor = corrupted.get((int)(Math.random()*corrupted.size));
							DiplomacyInfo temp = giveDowry(info);
							if(temp != null) {
								offer = DiplomaticAgreement.CORRUPTION;
								info.corruptedRace = corruptedMajor;
							}
						}
					}
				}
			} else {
				//in alien diplomacy only friendship and war can be offered
				if(offer.getType() >= DiplomaticAgreement.FRIENDSHIP.getType()) {
					if(agreement.getType() < DiplomaticAgreement.FRIENDSHIP.getType())
						offer = DiplomaticAgreement.FRIENDSHIP;
					else
						offer = DiplomaticAgreement.NONE;
				}
				if(offer != DiplomaticAgreement.WAR && offer != DiplomaticAgreement.FRIENDSHIP)
					offer = DiplomaticAgreement.NONE;
			}
		}

		if(offer != DiplomaticAgreement.NONE) {
			info.type = offer;
			info = GenDiploMessage.generateMajorOffer(manager, info);
			Gdx.app.log("MajorAI", String.format("Major: %s makes offer %d to Minor %s", info.fromRace, info.type.getdbName(), info.toRace));
			return info;
		} else
			return null;
	}
	/**
	 * @param raceID
	 * @return
	 */
	private DiplomacyInfo makeMajorOffer(String raceID) {
		Major ourRace = Major.toMajor(race);
		if(ourRace == null)
			return null;

		Major theirRace = Major.toMajor(manager.getRaceController().getRace(raceID));
		if(theirRace == null)
			return null;

		DiplomacyInfo info = new DiplomacyInfo();
		if(ourRace.isRaceContacted(raceID)) {
			//TODO: from here
		}

		if(info.type != DiplomaticAgreement.NONE) {
			info = GenDiploMessage.generateMajorOffer(manager, info);
			Gdx.app.log("MajorAI", String.format("Major: %s makes offer %d to Major %s", info.fromRace, info.type.getdbName(), info.toRace));
			return info;
		} else
			return null;
	}
	/**
	 * The function calculates what extra the major gives with an offer
	 * @param info
	 * @return
	 */
	private DiplomacyInfo giveDowry(DiplomacyInfo info) {
		boolean giveDowry = false;
		Major ourRace = Major.toMajor(race);
		if(ourRace == null)
			return null;

		Race toRace = manager.getRaceController().getRace(info.toRace);
		if(toRace == null)
			return null;

		//first the major gives only money, but only if it was 10% more than the global average
		int credits = 0;
		int counter = 0;
		ArrayMap<String, Major> majors = manager.getRaceController().getMajors();
		for(int i = 0; i < majors.size; i++) {
			Major m = majors.getValueAt(i);
			if(m != null && m.getEmpire().countSystems() > 0) {
				credits += m.getEmpire().getCredits();
				counter++;
			}
		}

		if(counter > 0)
			credits /= counter;

		if((toRace.isMinor() && ourRace.getEmpire().getCredits() > 3000 && (int)(Math.random()*3) == 0)
				|| (ourRace.getEmpire().getCredits() >= (int)(credits * 1.2f) && ourRace.getEmpire().getCredits() > 1000)
				|| (ourRace.getEmpire().getCredits() > 25000 && (int)(Math.random()*2) > 0)) {
			credits = (int)(Math.random() * (ourRace.getEmpire().getCredits() + 1));
			credits = (credits/250) * 250; //round to 250
			if(credits > 5000)
				credits = 5000;
			if(credits > 0) {
				info.credits = credits;
				ourRace.getEmpire().setCredits(-credits);
				giveDowry = true;
			}
		}

		//resources can be given only if we have a trade agreement
		if(ourRace.getAgreement(info.toRace).getType() >= DiplomaticAgreement.TRADE.getType()) {
			//we give resources only if we have 10% more than the global average
			//first decide the resource, this is based on the average techlevel of the universe. in the beginning only Titanium will be gifted, later other resources can be added
			int whichRes = ResourceTypes.TITAN.getType();
			do {
				whichRes = (int)(Math.random()*manager.getStatistics().getAverageTechLevel() + 1);
			} while(whichRes > ResourceTypes.DERITIUM.getType());

			//check if we have more than 20% of the resource as the average
			boolean canGive = true;
			if(ourRace.getEmpire().getStorage()[whichRes] >= (int)(manager.getStatistics().getAverageResourceStorages()[whichRes] * 1.2))
				canGive = true;

			if(canGive) {
				int mostRes = 0;
				IntPoint pt = new IntPoint();
				for(int i = 0; i < manager.getUniverseMap().getStarSystems().size; i++) {
					StarSystem ss = manager.getUniverseMap().getStarSystems().get(i);
					if(ss.getOwnerId().equals(ourRace.getRaceId())) {
						mostRes = Math.max(ss.getResourceStore(whichRes), mostRes);
						pt = ss.getCoordinates();
					}
				}

				int giveRes = (int)(Math.random()*(mostRes + 1));
				if(whichRes != ResourceTypes.DERITIUM.getType())
					giveRes = (giveRes/1000) * 1000;

				if(giveRes > 20000)
					giveRes = 20000;
				if(giveRes > 0) {
					info.resources[whichRes] = giveRes;
					info.coord = pt;
					manager.getUniverseMap().getStarSystemAt(pt).setResourceStore(whichRes, -giveRes);
					giveDowry = true;
				}
			}
		}

		if(giveDowry)
			return info;
		else
			return null;
	}
	@Override
	protected void reactOnDowry(DiplomacyInfo info) {
		//TODO:
	}
}
