package economy;

import java.util.LinkedList;
import java.util.List;

import bwapi.Color;
import bwapi.CoordinateType;
import bwapi.Game;
import bwapi.Unit;
import bwapi.UnitType;
import javaBot.Reference;

public class MicroEconomy {
	
	public static void assignGas(Game game, Unit unit) {
		
	}
	
	
	public static void assignMinerals(MineralsOld minerals, List<Unit> resourceList, 
			List<Unit> workerList) {
		
		Unit worker; 

		for (int i = 0; i < workerList.size(); i++) {
			worker = workerList.get(i); 
			assignMinerals(minerals,resourceList, worker);
			
		}
	}
	
	public static void assignMinerals(MineralsOld minerals, List<Unit> resourceList, 
			Unit worker) {
					
		Unit resourceUnit;	
		int maxSlots = 0;
		int slotWeight = 0; 
		
		int minDistance = Integer.MAX_VALUE;
		int newDistance = Integer.MAX_VALUE;
		int minDistanceSpot = -1;			 
		
		for (int i = 0; i < resourceList.size(); i++) {
			resourceUnit = resourceList.get(i);
			//maxSlots = minerals.slotsAvailable(resourceUnit); 
			//if (maxSlots > 0) {
				// add distance + slots as a crude heuristic...
				//if (maxSlots==1) {
					slotWeight = maxSlots; 
				//}
				newDistance = worker.getDistance(resourceUnit) + slotWeight;
				if (newDistance<minDistance) {
					minDistance = newDistance;
					minDistanceSpot = i; 
				}
			//}
			
		}
		
		if (minDistanceSpot>-1) {
			minerals.assignWorkers(resourceList.get(minDistanceSpot), worker);
			
		}else {
			System.out.println("Minimum Distance Spot: "+ minDistanceSpot); 
			System.out.println("MicroEconomy Assign Minerals -1 Error");
		}
		
	}
	
	public static void assignWorker(Game game, Unit unitBase, Unit worker, MineralsOld minerals) {
		if (spaceForMineralWorker(game, unitBase)>0) {
			List<Unit> resourceList = checkSurroundingMinerals(game, unitBase);
			
			assignMinerals(minerals, resourceList, worker);
		}else {
			if (spaceForGasWorker(game, unitBase)>0) {
				
			}
		}
		
	}
	
	public static int checkGasActivity(Game game, Unit unit){
		List<Unit> unitList = checkSiteWorkers(game,unit); 
		int counter = 0; 
		for (int i = 0; i < unitList.size(); i++) {
			if (unitList.get(i).isGatheringGas()) {
				counter = counter + 1; 
			}
		}
		
		return counter; 
	}
	
	public static int checkMineralActivity(Game game, Unit unitBase){
		List<Unit> unitList = checkSiteWorkers(game,unitBase); 
		int counter = 0; 
		for (int i = 0; i < unitList.size(); i++) {
			if (unitList.get(i).isGatheringMinerals()) {
				counter = counter + 1; 
			}
		}
		
		return counter; 
	}
	
	public static List<Unit> checkSiteWorkers(Game game, Unit unitBase){
		int radius = Reference.radius(); // 320
		List<Unit> surroundingUnitsList = unitBase.getUnitsInRadius(radius);
		List<Unit> desiredUnitsList = new LinkedList<Unit>(); 
		
		for (int i = 0; i < surroundingUnitsList.size(); i++) {
			if (surroundingUnitsList.get(i).getPlayer()==game.self()) {
				if (surroundingUnitsList.get(i).getType().isWorker() ) {
					desiredUnitsList.add(surroundingUnitsList.get(i)); 				
				}
			}				
		}
		
		return desiredUnitsList; 
	}
	
	public static List<Unit> checkSurroundingGas(Game game, Unit unit) {
		int radius = Reference.radius(); // 320
		List<Unit> surroundingUnitsList = unit.getUnitsInRadius(radius);
		List<Unit> surroundingResourceList = new LinkedList<Unit>(); 
		
		for (int i = 0; i < surroundingUnitsList.size(); i++) {
			if (surroundingUnitsList.get(i).getType()==UnitType.Resource_Vespene_Geyser || 
					(surroundingUnitsList.get(i).getType().isRefinery() && 
							surroundingUnitsList.get(i).getPlayer()==game.self())) {
				surroundingResourceList.add(surroundingUnitsList.get(i));
			}			
		}
		return surroundingResourceList; 
	}
	
	public static List<Unit> checkSurroundingMinerals(Game game, Unit unit) {
		int radius = 320; 
		List<Unit> surroundingUnitsList = unit.getUnitsInRadius(radius);
		game.drawCircle(CoordinateType.Map,unit.getX(),unit.getY(),radius,Color.Orange);
		List<Unit> surroundingResourceList = new LinkedList<Unit>(); 
		
		for (int i = 0; i < surroundingUnitsList.size(); i++) {
			if (surroundingUnitsList.get(i).getType().isMineralField()) {
				surroundingResourceList.add(surroundingUnitsList.get(i));
			}			
		}
		return surroundingResourceList; 
	}
	
	public static int checkSurroundingNumberOfGasSources(Game game, Unit unit) {
		
		List<Unit> gasSources = checkSurroundingGas(game,unit); 
		return gasSources.size(); 
		
	}
	
	public static int checkSurroundingNumberOfMineralPatches(Game game, Unit unit) {
		
		List<Unit> mineralPatches = checkSurroundingMinerals(game,unit); 
		return mineralPatches.size(); 
		
	}
	
	public static List<Unit> checkSurroundingResource(Game game, Unit unitBase) {
		int radius = Reference.radius(); // 320
		List<Unit> surroundingUnitsList = unitBase.getUnitsInRadius(radius);
		List<Unit> surroundingResourceList = new LinkedList<Unit>(); 
		
		for (int i = 0; i < surroundingUnitsList.size(); i++) {
			if (surroundingUnitsList.get(i).getType()==UnitType.Resource_Vespene_Geyser || 
					(surroundingUnitsList.get(i).getType().isRefinery() && 
							surroundingUnitsList.get(i).getPlayer()==game.self())) {
				surroundingResourceList.add(surroundingUnitsList.get(i));
			}
			
			if (surroundingUnitsList.get(i).getType().isMineralField()) {
				surroundingResourceList.add(surroundingUnitsList.get(i));
			}
		}
		return surroundingResourceList; 
	}
	
	public static boolean isSiteSpaceAvailable(Game game, Unit unitBase) {
		/*
		int numOfWorkers = MicroEconomy.checkGasActivity(game, unitBase);
		int numOfSpaces = 3*MicroEconomy.checkSurroundingNumberOfGasSources(game, unitBase);
		
		numOfWorkers = numOfWorkers + MicroEconomy.checkMineralActivity(game, unitBase);
		numOfSpaces = (int)( (float) numOfSpaces + 
				2.5 * (float) MicroEconomy.checkSurroundingNumberOfMineralPatches(game, unitBase));
		
		
		if (numOfSpaces > numOfWorkers) {
			return true;
		}else {
			return false;
		}
		*/
		int space = spaceForGasWorker(game,unitBase);
		space = space + spaceForMineralWorker(game,unitBase);
		
		if (space>0) {
			return true;
		}else {
			return false; 
		}
		
	}
	
	private static int spaceForGasWorker(Game game, Unit unitBase) {
		int numOfWorkers = MicroEconomy.checkGasActivity(game, unitBase);
		int numOfSpaces = 3*MicroEconomy.checkSurroundingNumberOfGasSources(game, unitBase);
		
		return numOfSpaces - numOfWorkers ; 
	}
	
	private static int spaceForMineralWorker(Game game, Unit unitBase) {
		int numOfWorkers = MicroEconomy.checkMineralActivity(game, unitBase);
		int numOfSpaces = (int)( (float) 
				2.5 * (float) MicroEconomy.checkSurroundingNumberOfMineralPatches(game, unitBase));
		
		return numOfSpaces  - numOfWorkers ; 
	}
	
	private static int spaceForRepairWorker(Game game, Unit unitBase) {
		int numOfWorkers = 0;
		int numOfSpaces = 0; 
		return numOfSpaces - numOfWorkers ; 
	}
}
