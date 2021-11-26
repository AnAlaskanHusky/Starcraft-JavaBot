package javaBot;

import java.util.*;

import bwapi.*;
import bwem.*; 
import bwta.BWTA;
import bwta.BaseLocation;

public class ConstructBuildings {
	
	private static void buildAddon(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, int orderPosition, UnitType unitType, 
			GameMaps gameMaps, Strategy strategy) {
		List<Integer> buildingList = gameStatus.getUnitTrainingBuildings(unitType);
		int builderID = -1; 
		Unit builder = null; 
		for (int i = 0; i < buildingList.size(); i++) {
			builderID = buildingList.get(i);
			builder = game.getUnit(builderID); 
			if (builder.isCompleted() && !Reference.hasAddon(builder)) {
				if (!buildOrder.isWorkerAssigned(builderID)) {
					buildOrder.assignWorker(orderPosition, builderID);
					TilePosition buildTile = getAddOnTile(game, builder, unitType, gameMaps, strategy);
					if (buildTile != null) {
						buildOrder.assignTile(orderPosition, buildTile);
						int diff1 = builder.getTilePosition().getX() + 4 - buildTile.getX();
						int diff2 = builder.getTilePosition().getY() + 1 -	buildTile.getY();
						
						if (diff1+diff2 == 0) {
							builder.buildAddon(unitType);
						}else {
							builder.build(unitType, buildTile);
							gameMaps.cancelReservation(builder.getType(),builder.getTilePosition());
							//TilePosition baseTile = new TilePosition(buildTile.getX() - 4, buildTile.getY() - 1);
							gameMaps.reserveSpace(unitType,buildTile);
						}
						break;
					}
				}
			}				
		}
	}
	
	public static void buildBuilding(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, int orderPosition, GameMaps gameMaps, Strategy strategy ) {
		
		UnitType unitType = buildOrder.getBuildingQueue(orderPosition);
		// find Worker
		if (!unitType.isAddon()) {
			constructWithWorker(game, self, gameStatus, buildOrder, orderPosition, unitType, gameMaps,strategy);
		}else {
			buildAddon(game, self, gameStatus, buildOrder, orderPosition, unitType, gameMaps, strategy);
		}
		
	}
	
	private static void constructWithWorker(Game game, Player self, GameStatus gameStatus, 
			BuildOrder buildOrder, int orderPosition, UnitType unitType, 
			GameMaps gameMaps, Strategy strategy) {
		int workerID = -1; 
		
		while(true) {			
			workerID = Reference.findWorker(game, gameStatus);
			if (gameStatus.getNumberOfWorkers()>1) {
				break; 
			}else {
				if (!buildOrder.isWorkerAssigned(workerID)) {
					break; 
				}
			}
		}
		
		Unit worker = game.getUnit(workerID);
		
		// find build Tile
		TilePosition buildTile = getBuildTile(game, worker, unitType, self.getStartLocation(), gameMaps, strategy);
		
		// save build Tile and Worker ID
		buildOrder.assignWorker(orderPosition, workerID);
		buildOrder.assignTile(orderPosition, buildTile);
		gameMaps.reserveSpace(unitType, buildTile);
		
		
		if (buildTile != null) {
			worker.build(unitType,buildTile);			
		}
		
	}
	
	private static TilePosition getAddOnTile(Game game, Unit building, UnitType addOn, 
			GameMaps gameMaps, Strategy strategy) {
		TilePosition tilePosition = building.getTilePosition();
		TilePosition addOnPosition = new TilePosition(tilePosition.getX() + 4, tilePosition.getY() + 1);
		
		if (!game.canBuildHere(addOnPosition, addOn)) { 
			addOnPosition = getBuildTile(game, building, addOn, addOnPosition, gameMaps, strategy);
		}
		return addOnPosition; 

	}
	
	private static TilePosition getExpansionTile(Game game, TilePosition aroundTile, 
			GameMaps gameMaps, Strategy strategy) {
			
		TilePosition bestLocation = null;
		TilePosition candidateTilePosition = null;
		
		//find Base Locations
		BWMap tempMap = gameMaps.getBWMap();
		List<Base> baseLocations = tempMap.getBases();
		
		List<TilePosition> ownBases = strategy.getListOfBases();
		List<TilePosition> allyBases = strategy.getListOfAllyBases();
		List<TilePosition> enemyBases = strategy.getListOfEnemyBases();
		    
		    
		   int minDistance = Integer.MAX_VALUE;
		   int curDistance = Integer.MAX_VALUE;
		   //List<TilePosition> candidatePositions = new LinkedList<>();
		   //bwem.BWMap.getBaseLocations(); 
		   
		   for (int i = 0; i<tempMap.getBases().size(); i++) {
			   int qualifications = 0; 
			   candidateTilePosition = tempMap.getBases().get(i).getLocation(); 
			   
			   for (int j = 0; j<ownBases.size(); j++) {
				   if (Reference.getTileDistance(candidateTilePosition,ownBases.get(j)) > 8) {
					   	qualifications = qualifications +1; 
				   }
			   }
			   
			   if (qualifications>0) {
				   for (int j = 0; j<allyBases.size(); j++) {
					   if (Reference.getTileDistance(candidateTilePosition,allyBases.get(j)) > 8) {
						   	qualifications = qualifications +1; 
					   }
				   }
	   			}
			   
		       if (qualifications>1) {
		   		   for (int j = 0; j<enemyBases.size(); j++) {
		   			   if (Reference.getTileDistance(candidateTilePosition,enemyBases.get(j)) > 8) {
						   	qualifications = qualifications +1; 
					   }
				   }
		       }
			   
		       if (gameMaps.isClear(candidateTilePosition.getX(), 
		    		   candidateTilePosition.getY(), UnitType.Terran_Command_Center)) {
		    	   qualifications = qualifications + 1; 
		       }
		       
			   if (qualifications==4) {
				   curDistance = Reference.getTileDistance(game.self().getStartLocation(),candidateTilePosition);
				    if (curDistance<minDistance){
				    	bestLocation = candidateTilePosition;
				    	minDistance = curDistance;
				    }
				    		
				    //candidatePositions.add(candidateTilePosition);
			   		
			   }
			   
		   }
		   return bestLocation; 
	}
	
	 // Returns a suitable TilePosition to build a given building type near 
	 // specified TilePosition aroundTile, or null if not found. (builder parameter is our worker)
	 private static TilePosition getBuildTile(Game game, Unit builder, UnitType buildingType, 
			 TilePosition aroundTile, GameMaps gameMaps, Strategy strategy) {
	   //System.out.println("trigger build tile");
	   TilePosition ret = null;
	   int maxDist = 3;
	   int stopDist = 40;
	  
	   // Refinery, Assimilator, Extractor
	   if (buildingType.isRefinery()) {
	     for (Unit n : game.neutral().getUnits()) {
	       if ((n.getType() == UnitType.Resource_Vespene_Geyser) && 
	           ( Math.abs(n.getTilePosition().getX() - aroundTile.getX()) < stopDist ) &&
	           ( Math.abs(n.getTilePosition().getY() - aroundTile.getY()) < stopDist ) ) {
	               return n.getTilePosition();
	       }
	     }
	   }
	   
	   // Command Center
	   if (buildingType == UnitType.Terran_Command_Center) {
		   if (strategy.getExpandStatus()==true){
			   TilePosition expansionLocation = getExpansionTile(game, aroundTile, gameMaps, strategy);
			   if (expansionLocation!=null) {
				   return expansionLocation;  
			   }
		   }	   
	   }
	   
	   
	   while ((maxDist < stopDist) && (ret == null)) {
	     for (int i=aroundTile.getX()-maxDist; i<=aroundTile.getX()+maxDist; i++) {
	       
    	   for (int j=aroundTile.getY()-maxDist; j<=aroundTile.getY()+maxDist; j++) {
    		 //System.out.println(i + " " + j);  
	         if (game.canBuildHere(new TilePosition(i,j), buildingType, builder, false)) {
	        	 
		           // units that are blocking the tile
		           //System.out.println("canBuildHere");
		           boolean unitsInWay = false;
		           for (Unit u : game.getAllUnits()) {
		             if (u.getID() == builder.getID()) continue;
		             if ((Math.abs(u.getTilePosition().getX()-i) < 4)  && (Math.abs(u.getTilePosition().getY()-j) < 4)) {
		               unitsInWay = true;
		             }
		           }
		           //System.out.println("Units In Way:" unitsInWay); 
		           if (!unitsInWay) {
	        		  UnitType builderType = builder.getType();
	        		  if (gameMaps.isClear(i, j, buildingType, builder)) {
			        	  if (builderType.isWorker()) {
				        	 //System.out.println(i + " " + j);   
				             return new TilePosition(i, j);
			        	  }else {
			        		  if (builderType.isBuilding()) {
			        			 if (game.canBuildHere(new TilePosition(i-4, j-1), builderType)) {
			        			 //if (builder.canLand(new TilePosition(i-4, j-1))) {
			        				 return new TilePosition(i, j);
			        			 }
			        		  }	        		  
			        	  }
	        		  }
		           }
		           // creep for Zerg
		           if (buildingType.requiresCreep()) {
		             boolean creepMissing = false;
		             for (int k=i; k<=i+buildingType.tileWidth(); k++) {
		               for (int l=j; l<=j+buildingType.tileHeight(); l++) {
		                 if (!game.hasCreep(k, l)) creepMissing = true;
		                 break;
		               }
		             }
		             if (creepMissing) continue; 
		           }
	        	 
	         }
	       }
	     }
	     maxDist += 2;
	   }
	  
	   if (ret == null) game.printf("Unable to find suitable build position for "+buildingType.toString());
	   //System.out.println("Ret:" + ret); 
	   return ret;
	   
	 }
	
	 
	 public static void pushWorker(Game game, Player self, BuildOrder buildOrder, 
			 int orderPosition, GameMaps gameMaps, Strategy strategy) {
		 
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
				gameMaps.cancelReservation(unitType,oldTile);
				TilePosition newTile = null; 
				if (!worker.getType().isBuilding()) {				
					newTile = getBuildTile(game, worker, unitType, self.getStartLocation(), gameMaps, strategy);
					//buildOrder.assignTile(orderPosition, newTile);
					//worker.build(unitType,newTile);
				}else {
					newTile = getBuildTile(game, worker, unitType, worker.getTilePosition(), gameMaps, strategy);
					//buildOrder.assignTile(orderPosition, newTile);					
					//worker.build(unitType,newTile);
					//TilePosition baseTile = new TilePosition(newTile.getX() - 4, newTile.getY() - 1);	
				}
				buildOrder.assignTile(orderPosition, newTile);					
				worker.build(unitType,newTile);
				gameMaps.reserveSpace(unitType, newTile);

			 }
		 }
		 
	 }
	
}
