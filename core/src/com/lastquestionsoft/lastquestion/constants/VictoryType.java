package com.lastquestionsoft.lastquestion.constants;

public enum VictoryType {
	VICTORYTYPE_ELIMINATION,	///< only surviving race
	VICTORYTYPE_DIPLOMACY,		///< over 50% of races are members or alliance (at least 10)
	VICTORYTYPE_CONQUEST,		///< over 50% of the inhabited systems are conquered (at least 10)
	VICTORYTYPE_RESEARCH,		///< special research #10 was researched
	VICTORYTYPE_COMBATWINS,		///< current round / 4 ship combat wins (at least 50)
	VICTORYTYPE_SABOTAGE		///< current round * 2 successful sabotage actions (at least 500)
}
