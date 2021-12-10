// Class contains static methods for determining basic game contents. 
package javaBot;

import java.util.*;

import bwapi.*;
import bwta.BWTA;
import bwta.BaseLocation;

public class Reference {
	
	public static List<Integer> searchMyUnitsFor(Player self, UnitType unitTypeSought){
		List<Integer> unitIDList = new LinkedList<Integer>();
		
		for (Unit myUnit : self.getUnits()) {
			if(myUnit.getType()==unitTypeSought) {
				unitIDList.add(myUnit.getID());
			}
		}
		
		return unitIDList; 
	}
	
	
	public static int checkAvailableSupply(Player self) {
	// determines how much free supply a person has (divide by 2 for in game supply)
		
		int supplyAvailable = 0;
		supplyAvailable = self.supplyTotal() - self.supplyUsed(); 
		return supplyAvailable; 
	}
	
	
	public static boolean checkResourceAvailability(Player self, UnitType sampleUnit) {
	// determines whether a player has enough resources for building or unit.
		/*
		boolean sufficientMinerals = sampleUnit.mineralPrice()>self.minerals(); 
		System.out.print("Minerals Insufficient: " + sufficientMinerals); System.out.println();
		System.out.print("Minerals Price: " + sampleUnit.mineralPrice() ); System.out.println();
		System.out.print("Minerals Possessed: " + self.minerals()); System.out.println();
		System.out.print("Minerals Mined: " + self.gatheredMinerals()); System.out.println();
		System.out.print("Minerals Spent: " + self.spentMinerals()); System.out.println();

		
		boolean sufficientGas = sampleUnit.gasPrice()>self.gas(); 
		System.out.print("Gas Insufficient: " + sufficientGas); System.out.println();
		System.out.print("Gas Price: " + sampleUnit.gasPrice() ); System.out.println();
		System.out.print("Gas Possessed: " + self.gas()); System.out.println();
		System.out.print("Gas Mined: " + self.gatheredGas()); System.out.println();
		System.out.print("Gas Spent: " + self.spentGas()); System.out.println();
		
		boolean sufficientSupply = sampleUnit.supplyRequired() > checkAvailableSupply(self);
		System.out.print("Supply Insufficient: " + sufficientSupply); System.out.println();
		System.out.print("Supply Price: " + sampleUnit.supplyRequired()); System.out.println();
		System.out.print("Supply Used: " + self.supplyUsed()); System.out.println();
		System.out.print("Supply Total: " + self.supplyTotal()); System.out.println();
		*/
		if (sampleUnit.mineralPrice()>self.minerals()) {
			//System.out.print("Insufficient Minerals"); System.out.println();
			return false;
		}
		
		if (sampleUnit.gasPrice()>self.gas()) {
			//System.out.print("Insufficient Gas"); System.out.println();
			return false;
		}
		
		
		if (!sampleUnit.isBuilding()) {
			
			if (sampleUnit.supplyRequired() > checkAvailableSupply(self)) {
				//System.out.print("Insufficient Supply"); System.out.println();
				return false; 
			}
		}
		
		return true;
	}
	
	public static int findWorker(Game game, GameStatus gameStatus, Strategy strategy) {
		
		int unitID = 0; 
		for (int i = 0; i < gameStatus.getWorkerNumbers(); i++) { 
			unitID = gameStatus.getWorkers(i);  				
		
			if(game.getUnit(unitID).isIdle()) {
				for (int j = 0; j < strategy.getReconnaissance().getScoutNumbers(); j++) {
					if (strategy.getReconnaissance().getScout(j)!=unitID) {
						return unitID;
					}
				}
			}			
		}
		
		for (int i = 0; i < gameStatus.getWorkerNumbers(); i++) { 
			unitID = gameStatus.getWorkers(i);  				
			if(game.getUnit(unitID).isGatheringMinerals()) {
				for (int j = 0; j < strategy.getReconnaissance().getScoutNumbers(); j++) {
					if (strategy.getReconnaissance().getScout(j)!=unitID) {
						return unitID;
					}
				}
			}
		}
		
		for (int i = 0; i < gameStatus.getWorkerNumbers(); i++) { 
			unitID = gameStatus.getWorkers(i);  				
			
			if(game.getUnit(unitID).isGatheringGas()) {
				for (int j = 0; j < strategy.getReconnaissance().getScoutNumbers(); j++) {
					if (strategy.getReconnaissance().getScout(j)!=unitID) {
						return unitID;
					}
				}
			}
		}
		
		int firstWorker = gameStatus.getWorkers(0);
		return firstWorker;
	
	}
	
	
	
	public static UnitType getAddonBuilding(UnitType unitType) {
		UnitType newUnitType = null;
		if(unitType.isAddon()){
			String addonName = unitType.toString();
			switch (addonName) {
				case "Terran_Comsat_Station": case "Terran_Nuclear_Silo":
					return UnitType.Terran_Command_Center;
				
				case "Terran_Machine_Shop":
					return UnitType.Terran_Factory;
				
				case "Terran_Control_Tower": 
					return UnitType.Terran_Starport;
					
				case "Terran_Covert_Ops": case "Terran_Physics_Lab": 
					return UnitType.Terran_Science_Facility;

			}
			
			
		}
		
		return newUnitType; 

	}
	
	public static double getDistance(int x1_int, int y1_int, int x2_int, int y2_int) {
		double x1 = Double.valueOf(x1_int);
		double x2 = Double.valueOf(x2_int);
		double y1 = Double.valueOf(y1_int);
		double y2 = Double.valueOf(y2_int);
		
		double distance = Math.pow(x1-x2,2) + Math.pow(y1-y2,2);
		double distanceSqrt = distance;
		distanceSqrt = Math.sqrt(distanceSqrt); 
		distance = distanceSqrt; 
		return distance; 
	}
	
	public static double getTileDistance(TilePosition t1, TilePosition t2) {
		double distance = getDistance(t1.getX(),t1.getY(),t2.getX(),t2.getY()); 
		return distance; 
	}
	
	public static boolean hasAddon(Unit unit) {
		if (unit.getAddon()==null) {
			return false;
		}else {
			return true; 
		}
		
	}
	
	public static boolean isCommandBuilding(UnitType unitType) {
		if (unitType==UnitType.Terran_Command_Center) {
			return true; 
		}else if(unitType==UnitType.Protoss_Nexus){
			return true; 
		}else if(unitType==UnitType.Zerg_Hatchery){
			return true; 
		}else if(unitType==UnitType.Zerg_Lair) {
			return true;
		}else if(unitType==UnitType.Zerg_Hive){
			return true;
		}else {
			return false; 
		}		
	}
	
	public static int radius() {
		// radius in pixels 
		return 320; 
	}
}
