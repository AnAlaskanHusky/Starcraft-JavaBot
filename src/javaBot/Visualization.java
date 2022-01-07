package javaBot;

import java.util.List;
import economy.MacroEconomyNew;

import bwapi.Color;
import bwapi.Game;
import bwapi.Unit;
import bwapi.UnitType;

public class Visualization {
	public void activate(Game game, GameStatus gameStatus, GameMaps gameMaps, Strategy strategy) {
		List<Integer> buildingList = gameStatus.getListOfBuildings();
		UnitType unitType; 
		MacroEconomyNew macroEconomyNew = strategy.getMacroEconomy();
		boolean[][] buildableLocations = gameMaps.getBuildableLocations();
		int[][] reservedLocations = gameMaps.getReservedLocations();
		
		//Unit unit; 
		int row0 = 0; 
		int rows = 0;
		int col0 = 0; 
		int cols = 0; 
		
		for (int i = 0; i<buildableLocations.length; i++) {
			row0 = 32*i; 
			for (int j = 0; j<buildableLocations[0].length; j++) {
				col0 = 32*j;
				if (buildableLocations[i][j] == false) {
					
					game.drawBoxMap(col0,row0,col0+32,row0+32,Color.White);
				}
				
				if (reservedLocations[i][j]!=-1) {
					game.drawCircleMap(col0, row0, 10, Color.Cyan);
				}
			}
		}
		
		Unit worker; 
        int workerID; 
        for (int i = 0; i < game.self().getUnits().size(); i++) {
        	worker = game.self().getUnits().get(i);
        	if (worker.getType().isWorker()) {
        		workerID = worker.getID(); 
	        	if (game.getUnit(workerID).isGatheringGas()) {
					Unit gasWorker = game.getUnit(workerID);
					
					game.drawCircleMap(gasWorker.getPosition(), 10, Color.Red);
					
				}
        	}
        }
        baseOwnership(game, gameMaps); 
        siteInfo(game, gameMaps, gameMaps.getStartingSite()); 
        

        game.drawTextScreen(20,10, "Clock: " + game.elapsedTime());
    	game.drawTextScreen(20, 20, game.self().getName() + " has " + game.self().minerals() + " minerals");
        game.drawTextScreen(20, 30, "APM: " + game.getAPM());
        
        game.drawTextScreen(20, 40, "Desired Number of Workers: " + macroEconomyNew.getDesiredNumberOfWorkers());
        game.drawTextScreen(20, 50, "Total Workers: " + gameStatus.getWorkerNumbers());
        game.drawTextScreen(20, 60, "Idle Workers: " + macroEconomyNew.numberOfIdleWorkers());
        game.drawTextScreen(20, 70, "Map Width: " + game.mapWidth());
        game.drawTextScreen(20, 80, "Map Height: " + game.mapHeight());
        game.drawTextScreen(20, 90, "Game Stage: " + strategy.getGameStage());
        game.drawTextScreen(20, 100, "Expansion Status: " + strategy.getExpandStatus());
        game.drawTextScreen(20, 110, "Marines: " + strategy.getMilitary().getUnitTypeCount(UnitType.Terran_Marine));
        
        int workerID2; 
        for (int i = 0; i < strategy.getBuildOrder().getBuildingQueueLength(); i++) {
        	workerID2 = strategy.getBuildOrder().getAssignedWorker(i);
        	if (workerID2 > -1 ) {
        		game.drawCircleMap(game.getUnit(workerID2).getPosition(), 14, Color.White);
        	}
        }
         
	}

	private void baseOwnership(Game game, GameMaps gameMaps) {
        Site site; 
        String owner; 
	    int selfID = game.self().getID();
	    int neutralID = game.neutral().getID(); 

        for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
        	site = gameMaps.getSite(i); 
        	if (site.getOwnerID()==selfID) {
        		owner = "self"; 
        	}else if (site.getOwnerID()==neutralID) {
        		owner = "neutral";
        	}else if(game.self().isEnemy(game.getPlayer(site.getOwnerID()))){
        		owner = "enemy";
        	}else{
        		owner = "unknown";
        	}
        	
        
            game.drawTextScreen(350, (40+ 10*(i+1)), "Site " + site.getSiteNumber() + ": " + owner + " " + site.getOwnerID());
            game.drawTextScreen(445, (40+ 10*(i+1)), "Workers " + site.getNumberOfWorkers());

            game.drawTextScreen(510, (40+ 10*(i+1)), "Minerals " + site.getNumberOfMineralWorkers());
            game.drawTextScreen(570, (40+ 10*(i+1)), "Gas " + site.numberOfGasWorkers());
        }
	}
	
	private void siteInfo(Game game, GameMaps gameMaps, int siteID) {
		String activity; 
		Site site = gameMaps.getSite(siteID);
		int workerID; 
        if (site.getSiteNumber()==siteID) {
        	for(int j = 0; j < site.getNumberOfWorkers(); j++) {
        		workerID = site.getWorker(j); 
        		if (workerID > -1) {
	        		if(game.getUnit(workerID).isGatheringGas()) {
	        			activity = "gas";
	        		}else if(game.getUnit(workerID).isGatheringMinerals()) {
	        			activity = "minerals";
	        		}else if(game.getUnit(workerID).isConstructing()) {
	        			activity = "building"; 
	        		}else if (game.getUnit(workerID).isIdle()){
	        			activity = "idle"; 
	        		}else{
	        			activity = "unknown";              					
	        		}           		
	        		
	        		game.drawTextScreen(250, (10+ 10*(j+1)), "Worker " + workerID + ": " + activity);
	        		game.drawCircleMap(game.getUnit(workerID).getPosition(), 12, Color.Cyan);
        		}
        	}
        	
        }
    
	}
}
