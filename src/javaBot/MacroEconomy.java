package javaBot;

import bwapi.*;
import java.util.*;

public class MacroEconomy {
	
	
	public static void assignWorkers() {
		
	}
	
	
	public static int calculateRequiredGasWorkers(List<Unit> unitList) {
		return unitList.size()*3;
	}
	
	public static int calculateRequiredMineralWorkers(Game game, List<Integer> unitList) {
		List<Unit> mineralList = null; 
		int numOfMinerals = 0; 
		Unit gameUnit = null; 
		for (int i = 0; i < unitList.size() ; i++) {
			gameUnit = game.getUnit(unitList.get(i));
			mineralList = checkSurroundingMinerals(game, gameUnit);
			numOfMinerals = numOfMinerals + mineralList.size(); 
		}
		
		// visualization
		if (mineralList != null) {
			for (int j = 0; j < mineralList.size(); j++) {
				game.drawCircle(CoordinateType.Map,mineralList.get(j).getX(),
						mineralList.get(j).getY(),10,Color.Orange);	
			}
		}
		float requiredNumberOfWorkers = ((float) numOfMinerals* (float) 2.5);
		return (int) requiredNumberOfWorkers; 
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
	



	
	public static void executeBuildOrder(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, GameMaps gameMaps, Strategy strategy) {
		
		UnitType unitInQueue = null;
		int orderPosition = -1; 
		for (int i = 0; i < buildOrder.getBuildingQueueLength(); i++) {
			unitInQueue = buildOrder.getBuildingQueue(i);
			orderPosition = i; 
			if (unitInQueue != null) {
				if (2*buildOrder.getBuildingSupply(i) <= self.supplyUsed()) {
					if(buildOrder.getAssignedWorker(i)==-1) {
						ConstructBuildings.buildBuilding(game, self, gameStatus, buildOrder, orderPosition, gameMaps, strategy);						
					}else {
						if (!game.getUnit(buildOrder.getAssignedWorker(i)).isConstructing()) {
							ConstructBuildings.pushWorker(game, self, buildOrder, orderPosition, gameMaps, strategy);
						}
					}

				}; 
			}
		}
		
		
		for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
			orderPosition = i; 
			unitInQueue = buildOrder.getUnitQueue(i);
			if (unitInQueue != null) {
				if (2*buildOrder.getUnitSupply(i) <= self.supplyUsed()) {
					ConstructUnits.constructUnit(game, self, gameStatus, buildOrder, unitInQueue, orderPosition, gameMaps, strategy);
				}
			}
		}
		
	}
	
	public static void maintainEconomy(Game game, Player self, GameStatus gameStatus, 
			Minerals minerals, BuildOrder buildOrder) {
		
		maintainWorkers(game, self, gameStatus, buildOrder);
		maintainWorkerActivity(game, gameStatus, minerals);
		maintainGas(game,gameStatus);
	}
	

	private static void maintainGas(Game game, GameStatus gameStatus) {
		Map<Integer,List<Integer>> gasWorkerMap = gameStatus.getGasBuildingWorkerMap();
		
		int numOfWorkers = 0; 
		int workerID = -1; 
		Unit worker; 
		for (Map.Entry<Integer,List<Integer>> map : gasWorkerMap.entrySet()) {
			List<Integer> workerList = map.getValue();			
			numOfWorkers = workerList.size();
			if (numOfWorkers < 3) {
				for(int j = 0; j < (3 - numOfWorkers) ; j++) {
					for (int k = 0; k < gameStatus.getNumberOfWorkers(); k++ ) {
						workerID = gameStatus.getWorkers(k);
						if (!workerList.contains(workerID)) {
							worker = game.getUnit(workerID);
							if (worker.isIdle() || worker.isGatheringMinerals()) {
								worker.gather(game.getUnit(map.getKey()));
								gameStatus.addGasWorker(map.getKey(), workerID);
								break;
							}
						}
					}					
				}
			}
		}
	}
	
	private static void maintainWorkerActivity(Game game, GameStatus gameStatus, Minerals minerals) {
		int workerID = 0;
		Unit worker = null; 
		for (int i = 0; i < gameStatus.getNumberOfWorkers(); i++) {
			workerID = gameStatus.getWorkers(i);
			worker = game.getUnit(workerID);
			if (worker.isIdle()) {
				minerals.assignWorker(game, workerID);
				if (!worker.isGatheringMinerals()) {
					//worker.move(game.getStartLocations().get(2).toPosition());

				}
			}
		}
	}
	
	public static void maintainWorkers(Game game, Player self, GameStatus gameStatus, BuildOrder buildOrder){
		
		int desiredSCVs = gameStatus.getDesiredNumberOfWorkers();
		int neededWorkers = 0; 
		neededWorkers = calculateRequiredMineralWorkers(game, gameStatus.getUnitTypeList(UnitType.Terran_Command_Center));
		
		if (neededWorkers > desiredSCVs) {
			gameStatus.setDesiredNumberOfWorkers(neededWorkers);
		}
		
		desiredSCVs = gameStatus.getDesiredNumberOfWorkers();
		
		int numWorkers = gameStatus.getNumberOfWorkers();
		if (numWorkers < desiredSCVs ) {
			
			for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
				if (buildOrder.getUnitQueue(i)==UnitType.Terran_SCV) {
					numWorkers = numWorkers + 1; 
				}
			}
		}
		
		if (numWorkers < desiredSCVs) {
			buildOrder.addToUnitQueue(UnitType.Terran_SCV, 0);			
		}
	}
	
}
