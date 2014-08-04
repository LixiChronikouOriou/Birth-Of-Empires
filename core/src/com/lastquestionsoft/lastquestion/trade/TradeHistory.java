package com.lastquestionsoft.lastquestion.trade;

import java.util.ArrayList;

import com.lastquestionsoft.lastquestion.constants.ResourceTypes;

/**
 * @author dragon
 * @version 1
 */
public class TradeHistory {
	private ArrayList<ArrayList<Integer>> prices;
	public TradeHistory() {
		prices = new ArrayList<ArrayList<Integer>>(5);
		for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.IRIDIUM.getType(); i++)
			prices.add(new ArrayList<Integer>());
	}
	/**
	 * Function returns all prices of all goods
	 * @return
	 */
	public ArrayList<ArrayList<Integer>> getHistoryPrices() {
		return prices;
	}
	/**
	 * Function returns the price history of the resource specified
	 * @param res
	 * @return
	 */
	public ArrayList<Integer> getHistoryPricesFromRes(int res) {
		return prices.get(res);
	}
	/**
	 * Function save the current prices in the arraylist
	 * @param newprices
	 * @param currentTax
	 */
	public void saveCurrentPrices(int[] newprices, float currentTax) {
		ArrayList<Integer> items;
		for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.IRIDIUM.getType(); i++) {
			items = prices.get(i);
			items.add((int)Math.ceil(newprices[i]*currentTax));
		}
	}
	public int getMinPrice(int res) {
		int min = Integer.MAX_VALUE;
		for(Integer i : prices.get(res))
			if(i < min)
				min = i;
		return min;
	}
	public int getMaxPrice(int res) {
		return getMaxPrice(res, 0, 0);
	}
	public int getMaxPrice(int res, int start, int end) {
		int max = 0;
		if(start == 0 && end == 0)
		{
			for(Integer i : prices.get(res))
				if(i > max)
					max = i;
		} else {
			if(end < prices.get(res).size())
				for(int i = start; i <= end; i++)
					if(prices.get(res).get(i) > max)
						max = prices.get(res).get(i);
		}
		return max;
	}
	public int getAveragePrice(int res) {
		double price = 0.0;
		for(Integer p : prices.get(res))
			price += p;
		if(prices.get(res).size() > 0)
			price /= prices.get(res).size();
		return (int)price;
	}
	public void reset() {
		for(int i = ResourceTypes.TITAN.getType(); i <= ResourceTypes.IRIDIUM.getType(); i++)
			prices.get(i).clear();
	}
}
