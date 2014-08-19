package com.lastquestionsoft.lastquestion.trade;

import java.util.Arrays;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.lastquestionsoft.lastquestion.constants.ResourceTypes;
import com.lastquestionsoft.lastquestion.galaxy.MapTile;
import com.lastquestionsoft.lastquestion.races.Major;
import com.lastquestionsoft.lastquestion.utils.IntPoint;

public class Trade {
	private class TradeStruct {
		int res;
		int number;
		IntPoint system;
		int price;
		TradeStruct() {
			res = 0;
			number = 0;
			system = new IntPoint(-1, -1);
			price = 0;
		}
	}
	private TradeHistory tradeHistory; 			// trade history object which stores the price history
	private int[] resourcePrice;				// the current price of the resources in the global market
	private int[] resourcePriceAtRoundStart;	// the price of the resource at the start of a turn (it should be set before building, otherwise you could lower the price in the same turn and then buy cheap, then up the price again)
	private Array<TradeStruct> tradeActions;	// the number of resources which we want to buy or sell (negative values mean sell)
	private int quantity;						// the quantity of items traded with each click
	private float tax;							// variable which holds the current tax on trade (race dependent)
	private int[] taxes;						// tax money on resources received for building orders, not the taxes which we make from normal trade
	private static String[] monopolOwner;		// which major race has the monopoly on a resource
	private Double[] monopolBuy;				// do we want to buy a monopoly? it is queried in each turn and if different from null then we want to buy one and represents the price
	public Trade() {
		tradeHistory = new TradeHistory();
		resourcePrice = new int[ResourceTypes.IRIDIUM.getType() + 1];
		resourcePriceAtRoundStart = new int[ResourceTypes.IRIDIUM.getType() + 1];
		tradeActions = new Array<TradeStruct>(false, 10, TradeStruct.class);
		quantity = 0;
		tax = 0.0f;
		taxes = new int[ResourceTypes.IRIDIUM.getType() + 1];
		monopolOwner = new String[ResourceTypes.IRIDIUM.getType() + 1];
		Arrays.fill(monopolOwner, "");
		monopolBuy = new Double[ResourceTypes.IRIDIUM.getType() + 1];
		reset();
	}
	public void reset() {
		tradeHistory.reset();
		for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.IRIDIUM.getType(); i++) {
			if (i == ResourceTypes.TITAN.getType()) { //can't use switch because getType is non-constant! FU Java
				resourcePrice[i] = 800;
			} else if (i == ResourceTypes.DEUTERIUM.getType()) {
				resourcePrice[i] = 500;
			} else if (i == ResourceTypes.DURANIUM.getType()) {
				resourcePrice[i] = 1000;
			} else if (i == ResourceTypes.CRYSTAL.getType()) {
				resourcePrice[i] = 2000;
			} else if (i == ResourceTypes.IRIDIUM.getType()) {
				resourcePrice[i] = 3000;
			}
			resourcePriceAtRoundStart[i] = resourcePrice[i];
			taxes[i] = 0;
			monopolBuy[i] = null;
		}
		quantity = 100;
		tax = 1.0f;
		tradeActions.clear();
	}
	public TradeHistory getTradeHistory() {
		return tradeHistory;
	}
	public int[] getResourcePrice() {
		return resourcePrice;
	}
	public int[] getResourcePriceAtRoundStart() {
		return resourcePriceAtRoundStart;
	}
	public float getTax() {
		return tax;
	}
	public int[] getTaxesFromBuying() {
		return taxes;
	}
	public int getQuantity() {
		return quantity;
	}
	public static String getMonopolOwner(int res) {
		return monopolOwner[res];
	}
	public static String[] getMonopolOwner() {
		return monopolOwner;
	}
	public Double[] getMonopolBuying() {
		return monopolBuy;
	}
	public Array<TradeStruct> getTradeActions() {
		return tradeActions;
	}
	public void setResourcePrice(int res, int price) {
		resourcePrice[res] = price;
	}
	public void setTax(float newTax) {
		tax = newTax;
	}
	public void setQuantity(int newQuantity) {
		quantity = newQuantity;
	}
	public static void setMonopolOwner(int res, String ownerID) {
		monopolOwner[res] = ownerID;
	}
	public void setMonopolBuying(int res, double costs) {
		monopolBuy[res] = new Double(costs);
	}
	public void buyMonopol(int res, double monopolCosts) {
		monopolBuy[res] = monopolCosts;
	}
	/**
	 * Function buys the number of resources for the system, and adds the order into tradeActions.
	 * Afterwards it calculates the price of the resource after buying. Taxes are not yet included here
	 * @param res
	 * @param number
	 * @param system
	 * @param empireCredits
	 * @param notAtMarket
	 * @return
	 */
	public int buyResource(int res, long number, IntPoint system, long empireCredits, boolean notAtMarket) {
		int oldResPrice = resourcePrice[res];
		TradeStruct ts = new TradeStruct();
		ts.res = res;
		ts.number = (int)number;
		ts.system = system;
		ts.price = 0;

		// Each 100 units raises the price on the market
		for(int i = 0; i < Math.ceil(number/100.0f); i++){
			// If bNotAtMarket == true then the resource price is from the beginning of the turn, because
			// if build orders have to be bought, these shouldn't be dependent from the current market prices
			// but from the prices which were in the beginning of the turn. Multiple buying still raises costs
			if(notAtMarket) {
				ts.price += (int)((resourcePriceAtRoundStart[res] * number) / 1000.0);
			} else {
				ts.price += (int)((resourcePrice[res] * number) / 1000.0);
			}

			// for each 100 units the prices gets risen by (1+resourcenumber) * 5
			resourcePrice[res] += ((res+1)*5);
		}
		if ((int)Math.ceil(number / 100.0) != 0)
			ts.price /=  (int)Math.ceil(number / 100.0);

		// Only if notAtMarket == false will the action registered otherwise only the prices will raise on the
		// market and taxes calculated
		if(notAtMarket) {
			taxes[res] += (int)(ts.price * tax) - ts.price;
			return 0;
		}

		// if the price is 0, we set it on 1 (nothing is free)
		if(ts.price == 0)
			ts.price = 1;

		// now we check if we have enough credits for these, otherwise we return 0 and set the price back
		if((int)Math.ceil(ts.price * tax) > empireCredits) {
			resourcePrice[res] = oldResPrice;
			return 0;
		}

		tradeActions.add(ts);
		return (int)Math.ceil(ts.price * tax);
	}
	public int buyResource(int res, long number, IntPoint system, long empireCredits) {
		return buyResource(res, number, system, empireCredits, false);
	}
	/**
	 * Function sells the number of resources from the system, and adds the order into tradeActions.
	 * Afterwards it calculates the price of the resource after selling. Taxes are not yet included here
	 * @param res
	 * @param number
	 * @param system
	 * @param empireCredits
	 * @param notAtMarket
	 * @return
	 */
	public void sellResource(int res, long number, IntPoint system, long empireCredits, boolean notAtMarket) {
		TradeStruct ts = new TradeStruct();
		ts.res = res;
		ts.number = (int)number;
		ts.system = system;
		ts.price = 0;

		// Each 100 units lowers the price on the market
		for(int i = 0; i < Math.ceil(number/100.0f); i++){
			// If bNotAtMarket == true then the resource price is from the beginning of the turn, because
			// if build orders have to be bought, these shouldn't be dependent from the current market prices
			// but from the prices which were in the beginning of the turn. Multiple buying still raises costs
			if(notAtMarket) {
				ts.price -= (int)((resourcePriceAtRoundStart[res] * number) / 1000.0);
			} else {
				ts.price -= (int)((resourcePrice[res] * number) / 1000.0);
			}

			// for each 100 units the prices gets lowered by (1+resourcenumber) * 10
			if ((res+1)*10 > resourcePrice[res])
				resourcePrice[res] = 1;
			else
				resourcePrice[res] -= ((res+1)*10);
		}
		if ((int)Math.ceil(number / 100.0) != 0)
			ts.price /=  (int)Math.ceil(number / 100.0);

		// Only if notAtMarket == false will the action registered otherwise only the prices will be lowered on the
		// market and taxes calculated
		if(notAtMarket) {
			taxes[res] += (int)(ts.price * tax) - ts.price;
			return;
		}

		// if the price is 0, we set it on 1 (nothing is free)
		if(ts.price == 0)
			ts.price = -1;

		tradeActions.add(ts);
	}
	public void sellResource(int res, long number, IntPoint system, long empireCredits) {
		sellResource(res, number, system, empireCredits, false);
	}
	/**
	 * Function calculates all of the trade actions, stores resources or pays out credits
	 * which were received to the empire
	 * @param major
	 * @param system
	 * @param taxes
	 */
	public void CalculateTradeActions(Major major, MapTile system, int[] taxes) {
		// TODO :
	}
	/**
	 * Function calculates the price of the resources in relation with other markets
	 * @param majors
	 * @param currentMajor
	 */
	public void CalculatePrices(ObjectMap<String, Major> majors, Major currentMajor) {
		// TODO:
	}
}
