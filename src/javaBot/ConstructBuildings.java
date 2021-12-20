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
					TilePosition buildTile = getAddOnTile(game, builder, unitType, gameMaps, strategy, buildOrder);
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
			workerID = Reference.findWorker(game, gameStatus, strategy);
			if (gameStatus.getWorkerNumbers()>1) {
				break; 
			}else {
				if (!buildOrder.isWorkerAssigned(workerID)) {
					break; 
				}
			}
		}
		
		Unit worker = game.getUnit(workerID);
		
		// find build Tile
		TilePosition buildTile = getBuildTile(game, worker, unitType, self.getStartLocation(), gameMaps,
				strategy, buildOrder);
		
		// save build Tile and Worker ID
		
		if (buildTile != null) {
			buildOrder.assignWorker(orderPosition, workerID);
			buildOrder.assignTile(orderPosition, buildTile);		
			gameMaps.reserveSpace(unitType, buildTile);
			worker.build(unitType,buildTile);			
		}
		
	}
	
	private static TilePosition getAddOnTile(Game game, Unit building, UnitType addOn, 
			GameMaps gameMaps, Strategy strategy, BuildOrder buildOrder) {
		TilePosition tilePosition = building.getTilePosition();
		TilePosition addOnPosition = new TilePosition(tilePosition.getX() + 4, tilePosition.getY() + 1);
		
		if (!game.canBuildHere(addOnPosition, addOn)) { 
			addOnPosition = getBuildTile(game, building, addOn, addOnPosition, gameMaps, strategy,buildOrder);
		}
		return addOnPosition; 

	}
	
	
	
	 // Returns a suitable TilePosition to build a given building type near 
	 // specified TilePosition aroundTile, or null if not found. (builder parameter is our worker)
	 private static TilePosition getBuildTile(Game game, Unit builder, UnitType buildingType, 
			 TilePosition aroundTile, GameMaps gameMaps, Strategy strategy, BuildOrder buildOrder) {
	   //System.out.println("trigger build tile");
	   TilePosition ret = null;
	   int maxDist = 3;
	   int stopDist = 40;
	  
	   // Refinery, Assimilator, Extractor
	   if (buildingType.isRefinery()) {
		 return getRefineryTile(game,gameMaps,buildOrder);  
		 
	 }
	   
	   // Command Center
	   if (buildingType == UnitType.Terran_Command_Center) {
		   if (strategy.getExpandStatus()==true){
			   TilePosition expansionLocation = getExpansionTile(game, aroundTile, gameMaps, strategy, builder);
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
	
	 private static TilePosition getExpansionTile(Game game, TilePosition aroundTile, 
				GameMaps gameMaps, Strategy strategy, Unit builder) {
				
			TilePosition bestLocation = null;
			
			//find Base Locations
			List<TilePosition> baseLocations = gameMaps.getListOfBaseSorted();			    
			int xPos = 0;
			int xPosGraph = 0; 
			int yPos = 0;
			int yPosGraph = 0; 
			
			int radius = 320;
			int mineralFields = 0; 
			int gasFields = 0;
			int failCriteria = 0;
			for (int i = 0; i<baseLocations.size();i++) {
				xPos = baseLocations.get(i).getX();
				xPosGraph = 32*xPos; 
				yPos = baseLocations.get(i).getY();
				yPosGraph = 32*yPos; 
				// seeing stuff that you shouldn't? 
				List<Unit> unitList = game.getUnitsInRadius(xPosGraph, yPosGraph, radius);
				
				//game.drawCircle(CoordinateType.Map,xPosGraph,yPosGraph,radius+5,Color.White);	
				game.drawCircleMap(xPosGraph, yPosGraph, radius+5, Color.White);
				// check resources at location 
				mineralFields = 0; 
				gasFields = 0; 
				failCriteria = 0; 
				
				
				if (!game.isExplored(baseLocations.get(i))){
					continue; 
				}
				
				for (int j=0; j<unitList.size();j++) {
					
					if(unitList.get(j).getType()==UnitType.Resource_Mineral_Field ||
							unitList.get(j).getType()==UnitType.Resource_Mineral_Field_Type_2 ||
							unitList.get(j).getType()==UnitType.Resource_Mineral_Field_Type_3) {
						mineralFields = mineralFields + 1; 
					}else {
						if(unitList.get(j).getType()==UnitType.Resource_Vespene_Geyser) {
							if(unitList.get(j).getResources()>500) {
								gasFields = gasFields + 1; 
							}
							
						}
					}	
				
					// how to assume area is fine? 
					
				}
				
				// if no available resources, skip area
				if (game.elapsedTime()>900)	{
					if (mineralFields < 3 && gasFields == 0) {
						failCriteria = failCriteria + 1; 
						continue; 
					}
				}
				
				for (int j = 0; j< unitList.size(); j++) {
					
					  
					if (unitList.get(j).getPlayer()!=game.self()) {
						if (!unitList.get(j).getPlayer().isNeutral()) {
							// if enemy is in radius, skip candidate...
							failCriteria = failCriteria + 1; 
							break; 
						}
					}else {
						// if we've expanded here, pick next spot.
						if (unitList.get(j).getType()==UnitType.Terran_Command_Center) {
							failCriteria = failCriteria + 1; 
							break; 					
						}
					}
				}
				
				if (!gameMaps.isClear(xPos, yPos, UnitType.Terran_Command_Center)) {
					failCriteria = failCriteria + 1; 
				}
				
				if (failCriteria == 0) {
					
					bestLocation = baseLocations.get(i); 
					break; 
				}
			}   
			   
			if (bestLocation==null) {
				
			}
			return bestLocation; 
		}
	 
	 
	 private static TilePosition getRefineryTile(Game game, GameMaps gameMaps, BuildOrder buildOrder) {
		 int startingSiteID  = gameMaps.getStartingSite();
		 Site site = gameMaps.getSite(startingSiteID);
		  
		  
		 if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries()> 0){
			 if(site.getOwner()==game.self().getID()) {
				 if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries()> 0){
					 TilePosition tilePosition = site.getFreeGeyserPosition(game); 
					 if (gameMaps.isClear(tilePosition, UnitType.Terran_Refinery)) {
			    	   		return tilePosition;
			    	   }
				 }
			 }
		 }else {
			 for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
				  
				 if (i !=startingSiteID) {
					 site = gameMaps.getSite(i);
					 if(site.getOwner()==game.self().getID()) {
						 if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries()> 0){
							 TilePosition tilePosition = site.getFreeGeyserPosition(game); 
							 if (gameMaps.isClear(tilePosition, UnitType.Terran_Refinery)) {
					    	   		return tilePosition;
					    	   }
						 }
					 }
				 }
				 
			 }
		 }
		 /*
		 for (Unit selfUnits : game.self().getUnits()) {
			 if (selfUnits.getType()==UnitType.Terran_Command_Center) {
				 for (Unit n : game.getUnitsInRadius(selfUnits.getPosition(), 320)) {
				       if ((n.getType() == UnitType.Resource_Vespene_Geyser)) {
					            
				    	   if (gameMaps.isClear(n.getTilePosition(),
				    			   UnitType.Terran_Refinery)) {
				    	   		return n.getTilePosition();
				    	   }
		    	   		}							 
				 }
				 
			 }
		 }
		 */
		 buildOrder.removeFromQueue(UnitType.Terran_Refinery);
		 
		 return null; 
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
					newTile = getBuildTile(game, worker, unitType, self.getStartLocation(), 
							gameMaps, strategy, buildOrder);
					//buildOrder.assignTile(orderPosition, newTile);
					//worker.build(unitType,newTile);
				}else {
					newTile = getBuildTile(game, worker, unitType, worker.getTilePosition(), gameMaps, strategy,
							buildOrder);
					//buildOrder.assignTile(orderPosition, newTile);					
					//worker.build(unitType,newTile);
					//TilePosition baseTile = new TilePosition(newTile.getX() - 4, newTile.getY() - 1);	
				}
				if (newTile!=null) {
					buildOrder.assignTile(orderPosition, newTile);					
					worker.build(unitType,newTile);
					gameMaps.reserveSpace(unitType, newTile);
				}
			 }
		 }
		 
	 }
	
}
