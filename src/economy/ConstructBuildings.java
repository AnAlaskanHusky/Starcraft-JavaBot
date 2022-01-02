package economy;

import java.util.*;

import bwapi.*;
import bwem.*; 
import bwta.BWTA;
import bwta.BaseLocation;
import javaBot.BuildOrder;
import javaBot.GameStatus;
import javaBot.GameMaps;
import javaBot.Reference;
import javaBot.Site;

public class ConstructBuildings {
	
	private static void buildAddon(Game game, GameStatus gameStatus, 
			BuildOrder buildOrder, int orderPosition, UnitType unitType, 
			GameMaps gameMaps, boolean expansionStatus) {
		List<Integer> buildingList = gameStatus.getUnitTrainingBuildings(unitType);
		int builderID = -1; 
		Unit builder = null; 
		for (int i = 0; i < buildingList.size(); i++) {
			builderID = buildingList.get(i);
			builder = game.getUnit(builderID); 
			if (builder.isCompleted() && !Reference.hasAddon(builder)) {
				if (!buildOrder.isWorkerAssigned(builderID)) {
					buildOrder.assignWorker(orderPosition, builderID);
					TilePosition buildTile = FindBuildingTile.getAddOnTile(game, builder, unitType, gameMaps, expansionStatus, buildOrder);
					if (buildTile != null) {
						buildOrder.assignTile(orderPosition, buildTile);
						int diff1 = builder.getTilePosition().getX() + 4 - buildTile.getX();
						int diff2 = builder.getTilePosition().getY() + 1 -	buildTile.getY();
						
						if (diff1+diff2 == 0) {
							builder.buildAddon(unitType);
						}else {
							builder.build(unitType, buildTile);
							gameMaps.cancelOccupation(builder.getType(),builder.getTilePosition());
							//TilePosition baseTile = new TilePosition(buildTile.getX() - 4, buildTile.getY() - 1);
							gameMaps.reserveSpace(unitType, buildTile, builderID);
							gameMaps.occupySpace(unitType,buildTile);
						}
						break;
					}
				}
			}				
		}
	}
	
	public static void buildBuilding(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, int orderPosition, GameMaps gameMaps, boolean expansionStatus) {
		
		UnitType unitType = buildOrder.getBuildingQueue(orderPosition);
		// find Worker
		if (!unitType.isAddon()) {
			constructWithWorker(game, gameStatus, buildOrder, orderPosition, unitType, gameMaps, expansionStatus);
		}else {
			buildAddon(game, gameStatus, buildOrder, orderPosition, unitType, gameMaps, expansionStatus);
		}
		
	}
	
	private static void constructWithWorker(Game game, GameStatus gameStatus, 
			BuildOrder buildOrder, int orderPosition, UnitType unitType, 
			GameMaps gameMaps, boolean expansionStatus) {
		int workerID = -1; 
		
		int siteNumber = buildOrder.getBuildingSiteNumber(orderPosition);
		Site site = gameMaps.getSite(siteNumber);
		Site site2 = null;
		int siteUsed = 0; 
		if (site.getOwnerID()==game.self().getID()) {
			if (site.getNumberOfWorkers()>0) {
				workerID = Worker.findWorker(gameStatus, buildOrder, site);
				siteUsed = 1; 
			}else if(gameStatus.getWorkerNumbers()>0){
				// find from another site.
				site2 = Worker.findWorkerSite(game, gameMaps, site);
				workerID= Worker.findWorker(gameStatus, buildOrder, site2);
				siteUsed = 2; 
			}
			// find worker in site
		}else if(gameStatus.getWorkerNumbers()>0){
			// find worker from nearest owned site 
			site2 = Worker.findWorkerSite(game, gameMaps, site);
			workerID= Worker.findWorker(gameStatus, buildOrder, site2);
			siteUsed = 2; 
		}
		
		// global search? 
		
		Site referenceSite = null;
		if (siteUsed == 1) {
			referenceSite = site;
		}else if (siteUsed == 2) {
			referenceSite = site2; 
		}

		if (workerID>-1) {
			Unit worker = game.getUnit(workerID);
			
			// find build Tile
			TilePosition aroundPosition = 
					gameMaps.getSite(buildOrder.getBuildingSiteNumber(orderPosition)).getLocation(); 
			TilePosition buildTile = 
					FindBuildingTile.getBuildTile(game, worker, unitType, aroundPosition, gameMaps,
							expansionStatus, buildOrder);
			
			// save build Tile and Worker ID
					
			if (buildTile != null) {
				site.updateWorkerOnResourceStatus(workerID);
				buildOrder.assignWorker(orderPosition, workerID);
				buildOrder.assignTile(orderPosition, buildTile);		
				gameMaps.occupySpace(unitType, buildTile); 
				gameMaps.reserveSpace(unitType, buildTile, workerID);
				worker.build(unitType,buildTile);
				referenceSite.updateWorkerOnResourceStatus(workerID);
				if (unitType.isRefinery()) {
					referenceSite.assignWorkerToRefinery(game, worker, buildTile); 
				}
			}
		}
		
	}
	


	
	 // Returns a suitable TilePosition to build a given building type near 
	 // specified TilePosition aroundTile, or null if not found. (builder parameter is our worker)

	 
	 public static void pushWorkerToBuild(Game game, Player self, BuildOrder buildOrder, 
			 int orderPosition, GameMaps gameMaps, boolean expansionStatus) {
		 
		 int workerID = buildOrder.getAssignedWorker(orderPosition);
		 Unit worker = game.getUnit(workerID);
		 TilePosition tilePosition = buildOrder.getAssignedTile(orderPosition);
		 UnitType unitType = buildOrder.getBuildingQueue(orderPosition);
		 
		 if (game.isExplored(tilePosition)==false){
			 
			 Position unexploredPosition = new Position(tilePosition.getX(),tilePosition.getY());
			 worker.move(unexploredPosition);
		 }
		 
		 if (game.canBuildHere(tilePosition, unitType)){
			 if (worker.getType().isWorker()) {
				 worker.build(unitType,tilePosition); 
				 
				 
			 }else {
				if (worker.getType().isBuilding()) {
					int diffx = worker.getTilePosition().getX() + 4 - tilePosition.getX();
					int diffy = worker.getTilePosition().getY() + 1 - tilePosition.getY();
					
					if(diffx == 0 && diffy == 0) {
						worker.buildAddon(unitType);
					}else {
						worker.build(unitType,tilePosition);
					}
				}
			 }					 
		 }else{
			 if(!worker.isConstructing() && !worker.isMoving()) {
				TilePosition oldTile = buildOrder.getAssignedTile(orderPosition);
				gameMaps.cancelOccupation(unitType,oldTile);
				TilePosition newTile = null; 
				if (!worker.getType().isBuilding()) {
					TilePosition aroundPosition = 
							gameMaps.getSite(buildOrder.getBuildingSiteNumber(orderPosition)).getLocation(); 
					newTile = FindBuildingTile.getBuildTile(game, worker, unitType, aroundPosition, 
							gameMaps, expansionStatus, buildOrder);
				}else {
					newTile = FindBuildingTile.getBuildTile(game, worker, unitType, worker.getTilePosition(), gameMaps, expansionStatus,
							buildOrder);
				}
				
				if (newTile!=null) {
					buildOrder.assignTile(orderPosition, newTile);					
					worker.build(unitType,newTile);
					gameMaps.cancelReservation(unitType, oldTile);
					gameMaps.reserveSpace(unitType, newTile, workerID);
					gameMaps.occupySpace(unitType, newTile);
				}
			 }
		 }
		 
	 }
	
}
