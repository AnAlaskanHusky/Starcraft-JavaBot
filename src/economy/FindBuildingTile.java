package economy;


import java.util.*;

import bwapi.*;

import bwem.*; 
import bwta.BWTA;
import bwta.BaseLocation;
import economy.BuildOrder;
import javaBot.GameStatus;
import javaBot.GameMaps;
import javaBot.Reference;
import javaBot.Site;

public class FindBuildingTile {
	
	public static TilePosition getAddOnTile(Game game, Unit building, UnitType addOn, 
			GameMaps gameMaps, boolean expansionStatus, BuildOrder buildOrder) {
		TilePosition tilePosition = building.getTilePosition();
		TilePosition addOnPosition = new TilePosition(tilePosition.getX() + 4, tilePosition.getY() + 1);
		
		if (!game.canBuildHere(addOnPosition, addOn)) { 
			addOnPosition = getBuildTile(game, building, addOn, addOnPosition, gameMaps, expansionStatus,buildOrder);
		}
		return addOnPosition; 

	}
	
	 public static TilePosition getBuildTile(Game game, Unit builder, UnitType buildingType, 
			 TilePosition aroundTile, GameMaps gameMaps, boolean expansionStatus, BuildOrder buildOrder) {
	   TilePosition ret = null;
	   int maxDist = 3;
	   int stopDist = 40;
	   
	   
	   // Refinery, Assimilator, Extractor
	   if (buildingType.isRefinery()) {
		 return getRefineryTile(game,gameMaps,buildOrder, builder.getID());  
		 
	   }
	   
	   // Command Center
	   if (buildingType == UnitType.Terran_Command_Center) {
		   if (expansionStatus==true){
			   TilePosition expansionLocation = getExpansionTile(game, gameMaps, builder.getID());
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
	        		  if (!gameMaps.reserved(i, j, buildingType, builder) || gameMaps.reservedBy(i, j) == builder.getID()) {
		        		  if (gameMaps.isClear(i, j, buildingType, builder)) {
				        	  if (builderType.isWorker()) {
					        	 //System.out.println(i + " " + j);   
					             return new TilePosition(i, j);
				        	  }else {
				        		  if (builderType.isBuilding()) {
				        			 if (game.canBuildHere(new TilePosition(i-4, j-1), builderType)) {
				        				 if (!game.hasCreep(new TilePosition(i-4, j-1))) {
				        					 return new TilePosition(i, j);
				        				 }
				        			 }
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
				GameMaps gameMaps, int builderID) {
							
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
				/*
				if (game.self().getID()==playerID) {
					if (game.isExplored(site.getLocation())){
						if (noCreepBlockage(game, gameMaps, UnitType.Terran_Command_Center, siteLocation)) {
							if(!gameMaps.reserved(siteLocation, UnitType.Terran_Command_Center) ||
									gameMaps.reservedBy(siteLocation) == builderID) {
								if (gameMaps.isClear(siteLocation, UnitType.Terran_Command_Center)) {
									bestLocation = site.getLocation();
									break;
								}
							}
						}
					}
				}else 
				*/	
					if ( game.getPlayer(playerID).isNeutral()){
					if (game.isExplored(site.getLocation())){
						if (noCreepBlockage(game, gameMaps, UnitType.Terran_Command_Center, siteLocation)) {
							if(!gameMaps.reserved(siteLocation, UnitType.Terran_Command_Center) ||
									gameMaps.reservedBy(siteLocation) == builderID) {
								if (gameMaps.isClear(siteLocation, UnitType.Terran_Command_Center)) {
									bestLocation = site.getLocation();
									break;
								}
							}
						}
					}					
				}
			}
			return bestLocation;

		}
	 
	 
	 private static TilePosition getRefineryTile(Game game, GameMaps gameMaps, BuildOrder buildOrder, int builderID) {
		 int startingSiteID  = gameMaps.getStartingSite();
		 Site site = gameMaps.getSite(startingSiteID);
		  
		  
		 if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries()> 0){
			 if(site.getOwnerID()==game.self().getID()) {
				 if (site.getNumberOfGasGeysers() - site.getNumberOfRefineries()> 0){
					 TilePosition tilePosition = site.getFreeGeyserPosition(game); 
					 if(!gameMaps.reserved(tilePosition, UnitType.Terran_Refinery)||
								gameMaps.reservedBy(tilePosition) == builderID) {
					 	if (gameMaps.isClear(tilePosition, UnitType.Terran_Refinery)) {
			    	   		return tilePosition;
					 	}
					 }else {
						 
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
							 if(!gameMaps.reserved(tilePosition, UnitType.Terran_Refinery)||
										gameMaps.reservedBy(tilePosition) == builderID) {
							 	if (gameMaps.isClear(tilePosition, UnitType.Terran_Refinery)) {
					    	   		return tilePosition;
					    	   }
							 }
						 }
					 }
				 }
				 
			 }
		 }

		 buildOrder.removeFromQueue(UnitType.Terran_Refinery);
		 
		 return null; 
	 }
	
	 private static boolean noCreepBlockage(Game game, GameMaps gameMaps, UnitType unitType, TilePosition tilePosition) {
		 boolean[][] buildLayout = gameMaps.getBuildLayout(unitType);
		 int col = tilePosition.getX();
		 int row = tilePosition.getY(); 
		 
		 for (int i = 0; i < buildLayout.length; i++) {
			 row = row + i; 
			 for (int j = 0; j < buildLayout[0].length; j++) {
				 col = col + j; 
				 if (game.hasCreep(col,row)) {
					 return false; 
				 }					 
			 }
		 }
		 
		 return true; 
	 }
}
