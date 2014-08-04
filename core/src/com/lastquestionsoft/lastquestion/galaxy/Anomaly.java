package com.lastquestionsoft.lastquestion.galaxy;

import com.lastquestionsoft.lastquestion.constants.AnomalyType;

public class Anomaly {
	private AnomalyType type;

	public AnomalyType getType() {
		return type;
	}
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
	//TODO: lots of stuff :D
}
