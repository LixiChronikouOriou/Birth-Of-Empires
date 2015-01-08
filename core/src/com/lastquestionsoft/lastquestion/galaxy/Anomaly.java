package com.lastquestionsoft.lastquestion.galaxy;

import com.badlogic.gdx.utils.ArrayMap;
import com.lastquestionsoft.lastquestion.ResourceManager;
import com.lastquestionsoft.lastquestion.constants.AnomalyType;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.starsystem.StarSystem;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class Anomaly {
	private AnomalyType type;
	private boolean flipHorz; //TODO: check if needed?
	private transient ResourceManager resourceManager;
	public Anomaly() {
		type = AnomalyType.fromInt((int)(Math.random()*15));
		//wormholes are less frequent
		if(type == AnomalyType.WORMHOLE)
			type = AnomalyType.fromInt((int)(Math.random()*15));
		flipHorz = ((int)(Math.random()*2) == 1);
	}
	public Anomaly(ResourceManager manager) {
		this();
		resourceManager = manager;
	}
	public void setResourceManager(ResourceManager manager) {
		resourceManager = manager;
	}
	public AnomalyType getType() {
		return type;
	}
	/**
	 * @return a weight which is included in the pathfinding through the sector
	 */
	public double getWaySearchWeight() {
		switch(type) {
			// nebulas
			case RADIONEBULA:		return 5.0;
			case METNEBULA:			return 0.0;
			case DEUTNEBULA:		return 5.0;
			case IONSTORM:			return 5.0;
			case BINEBULA:			return 0.0;
			case TORIONGASNEBULA:	return 0.0;
			// neutron stars
			case NEUTRONSTAR:		return 10.0;
			case RADIOPULSAR:		return 25.0;
			case XRAYPULSAR:		return 50.0;
			case MAGNETAR:			return 100.0;
			// distortions
			case GRAVDISTORTION:	return 10.0;
			case CONTINUUMRIP:		return 100.0;
			case BLACKHOLE:			return 0.0;
			// other
			case QUASAR:			return 0.0;
			case WORMHOLE:			return 0.0;
		}
		return 0;
	}
	public boolean getFlipHorz() {
		return flipHorz;
	}
	/**
	 * Reduces the scanpower in this and neighboring systems
	 * @param pt coordinate on map
	 */
	public void reduceScanPower(IntPoint pt) {
		if(type == AnomalyType.BLACKHOLE || type == AnomalyType.RADIOPULSAR || type == AnomalyType.XRAYPULSAR || type == AnomalyType.MAGNETAR) {
			ArrayMap<String, Major> majors = resourceManager.getRaceController().getMajors();

			for(int i = 0; i < majors.size; i++) {
				int range = 1;
				StarSystem system = resourceManager.getUniverseMap().getStarSystemAt(pt);
				system.putScannedSquare(range, -50, majors.getValueAt(i), false, false, true);
			}
		}
	}
	public boolean isShipScannerDeactivated() {
		return (type == AnomalyType.NEUTRONSTAR || type == AnomalyType.RADIOPULSAR || type == AnomalyType.XRAYPULSAR || type == AnomalyType.MAGNETAR || type == AnomalyType.DEUTNEBULA || type == AnomalyType.IONSTORM);
	}
	//TODO: lots of stuff :D
}
