package javaBot;

import bwapi.*;
import java.util.*;

public class MacroEconomy {
	
	
	public static void assignWorkers() {
		
	}
	
	
	public static void executeBuildOrder(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, GameMaps gameMaps) {
		
		UnitType unitInQueue = null;
		int orderPosition = -1; 
		for (int i = 0; i < buildOrder.getBuildingQueueLength(); i++) {
			unitInQueue = buildOrder.getBuildingQueue(i);
			orderPosition = i; 
			if (unitInQueue != null) {
				if (2*buildOrder.getBuildingSupply(i) <= self.supplyUsed()) {
					if(buildOrder.getAssignedWorker(i)==-1) {
						ConstructBuildings.buildBuilding(game, self, gameStatus, buildOrder, orderPosition, gameMaps);						
					}else {
						if (!game.getUnit(buildOrder.getAssignedWorker(i)).isConstructing()) {
							ConstructBuildings.pushWorker(game, self, buildOrder, orderPosition, gameMaps);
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
					ConstructUnits.constructUnit(game, self, gameStatus, buildOrder, unitInQueue, orderPosition, gameMaps);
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
		
		int desiredSCVs = 30; 
		int numWorkers = gameStatus.getNumberOfWorkers();
		if (numWorkers < desiredSCVs ) {
			
			for (int i = 0; i < buildOrder.getUnitQueueLength(); i++) {
				if (buildOrder.getUnitQueue(i)==UnitType.Terran_SCV) {
					numWorkers = numWorkers + 1; 
				}
			}
			
			

			
			/*
			Unit commandCenter; 
			for (int unitID: gameStatus.listOfCommandCenters) {
				commandCenter = game.getUnit(unitID);
				
				if (!commandCenter.isTraining()) {
					if (Reference.checkResourceAvailability(self, UnitType.Terran_SCV)){
						commandCenter.train(UnitType.Terran_SCV);						
					}					
				}
				
			}
			*/
		}
		
		if (numWorkers < desiredSCVs) {
			buildOrder.addToUnitQueue(UnitType.Terran_SCV, 0);
			//for (int i = 0; i < (desiredSCVs - numWorkers); i++ ) {
			//	buildOrder.addToUnitQueue(UnitType.Terran_SCV, 0);
			//}
			
		}
	}
	
}
