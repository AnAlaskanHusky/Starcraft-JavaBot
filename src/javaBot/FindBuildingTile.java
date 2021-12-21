package javaBot;


import java.util.*;

import bwapi.*;

import bwem.*; 
import bwta.BWTA;
import bwta.BaseLocation;

public class FindBuildingTile {
	
	public static TilePosition getAddOnTile(Game game, Unit building, UnitType addOn, 
			GameMaps gameMaps, Strategy strategy, BuildOrder buildOrder) {
		TilePosition tilePosition = building.getTilePosition();
		TilePosition addOnPosition = new TilePosition(tilePosition.getX() + 4, tilePosition.getY() + 1);
		
		if (!game.canBuildHere(addOnPosition, addOn)) { 
			addOnPosition = getBuildTile(game, building, addOn, addOnPosition, gameMaps, strategy,buildOrder);
		}
		return addOnPosition; 

	}
	
	 public static TilePosition getBuildTile(Game game, Unit builder, UnitType buildingType, 
			 TilePosition aroundTile, GameMaps gameMaps, Strategy strategy, BuildOrder buildOrder) {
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
			   TilePosition expansionLocation = getExpansionTile(game, gameMaps, strategy, builder);
			   //System.out.println("X: " + expansionLocation.getX()
			   // + " Y: " + expansionLocation.getY()); 
			    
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
	
	 private static TilePosition getExpansionTile(Game game, 
				GameMaps gameMaps, Strategy strategy, Unit builder) {
				
			
		 	TilePosition bestLocation = null;
			//find Base Locations
			
			int siteNumber;
			int playerID;
			TilePosition siteLocation; 
			for (int i = 0; i < gameMaps.getNumberOfSites(); i++ ) {
				siteNumber = gameMaps.getSortedSite(i);
				Site site = gameMaps.getSite(siteNumber);
				playerID = site.getOwnerID();
				siteLocation = site.getLocation();

				// expansion criteria
				if ( game.getPlayer(playerID).isNeutral()){
					if (game.isExplored(site.getLocation())){
						if (gameMaps.isClear(siteLocation, UnitType.Terran_Command_Center)) {
							bestLocation = site.getLocation();
							break;
						}
					}					
				}
			}
			return bestLocation;
			
		 	
		 	
		 	/*
			List<Integer> siteLocations = gameMaps.getSortedSites();
			List<TilePosition> baseLocations = new LinkedList(); 
			for (int i = 0; i < siteLocations.size(); i++) {
				baseLocations.add(gameMaps.getSite(siteLocations.get(i)).getLocation()); 
			}
			 

			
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
			*/
		}
	 
	 
	 private static TilePosition getRefineryTile(Game game, GameMaps gameMaps, BuildOrder buildOrder) {
		 int startingSiteID  = gameMaps.getStartingSite();
		 Site site = gameMaps.getSite(startingSiteID);
		  
		  
		 if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries()> 0){
			 if(site.getOwnerID()==game.self().getID()) {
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
					 if(site.getOwnerID()==game.self().getID()) {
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
	
	
}
