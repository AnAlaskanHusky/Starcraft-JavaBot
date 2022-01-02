package intelligence;

import bwapi.*;
import java.util.*;
import economy.Worker;

import economy.BuildOrder;
import javaBot.CodePattern;
import javaBot.GameStatus;
import javaBot.GameMaps;
import javaBot.Site;

public class Reconnaissance {
	
	private List<Integer> listOfScouts = new LinkedList<Integer>();
	private boolean initialScoutStatus = false; 
	private List<Unit> enemyUnits = new LinkedList<Unit>();
	private List<UnitType> enemyBuildings = new LinkedList<UnitType>();
	private List<Position> enemyBuildingLocations = new LinkedList<Position>();
	
	
	public void addScouts(int unitID){
		listOfScouts.add(unitID); 
	}
	
	private void addEnemyUnit(Player self, Unit unit) {
		if (unit.getPlayer().isEnemy(self)) {
			
			if (unit.getType().isBuilding()) {
				enemyBuildings.add(unit.getType()); 
				enemyBuildingLocations.add(unit.getPosition()); 
			}else {
				enemyUnits.add(unit); 
			}			
		}		
	}
	
	
	public int getScout(int num){
		return listOfScouts.get(num); 
	}
	
	public int getScoutNumbers(){
		return listOfScouts.size(); 
	}
	
	public boolean getInitialScoutStatus() {
		return initialScoutStatus; 
	}
	
	public void initialScout(Game game, GameStatus gameStatus, GameMaps gameMaps, 
			BuildOrder buildOrder) {
		/*
		Unit scout = null; 
		Site startingSite = gameMaps.getSite(gameMaps.getStartingSite()); 
		int workerID = Worker.findWorker(gameStatus, buildOrder, startingSite); 		
		scout = game.getUnit(workerID); 		
		gameStatus.addScout(workerID);
		System.out.println(workerID + " assigned scout"); 
		System.out.println(workerID + " Is Scout " + gameStatus.isScout(workerID));
		*/ 
		/*
		for (int i = 0; i < startingSite.getNumberOfWorkers(); i++) {
						
			if(game.getUnit(gameStatus.getWorkers(i)).isIdle()) {
				scout = game.getUnit(gameStatus.getWorkers(i));
				break; 
			}else{
				if(game.getUnit(gameStatus.getWorkers(i)).isGatheringMinerals()) {
					scout = game.getUnit(gameStatus.getWorkers(i));
					break;
				}
			}			
		}
		*/
		
		Unit scout = game.getUnit(gameStatus.getScout(0)); 
		Position scoutPosition; 
		List<TilePosition> sortedStart = gameMaps.getListOfStartLocationSorted(); 
		
		int startingPosition = 0; 
		for (int i = 0; i<game.getStartLocations().size(); i++) {
			if (game.getStartLocations().get(i).getX() == game.self().getStartLocation().getX()) {
				if (game.getStartLocations().get(i).getY()==
						game.self().getStartLocation().getY())
						startingPosition = i; 
						break;
			}
		}
		
		// check Natural Expansion First
		
		Position naturalPosition = 
				new Position(gameMaps.getSite(gameMaps.getSortedSite(1)).getLocation()); 
		scout.move(naturalPosition);
		
		//int counter = 0; 
		for (int i = startingPosition; i<game.getStartLocations().size(); i++) {
			scoutPosition = new Position(game.getStartLocations().get(i));
			if (i!=startingPosition) {
				//if (counter==0) {
					//if (!scout.isConstructing()) {
					//	scout.move(scoutPosition);
					//}else {
					//	scout.move(scoutPosition, true);
					//}
						
				//}
				scout.move(scoutPosition , true);
				//counter = counter + 1;
			}
		}
		
		for (int i = 0; i < startingPosition; i++) {
			scoutPosition = new Position(game.getStartLocations().get(i));
			scout.move(scoutPosition , true);
		}
		
		/*
		for (int i = 0; i<sortedStart.size(); i++){
			if (sortedStart.get(i)!=game.self().getStartLocation()) {
				//xPos = game.getStartLocations().get(i).getX();
				//yPos = game.getStartLocations().get(i).getY();
				//scoutPosition = new Position(xPos,yPos); 
				
				// effective ? (is this the optimal scout order? ) 
				scoutPosition = new Position(sortedStart.get(i));
				//scoutPosition = new Position(game.getStartLocations().get(i));
				
				if (counter==0) {
					scout.move(scoutPosition);
				}else {
					scout.move(scoutPosition , true);
				}				 
			}
			counter = counter + 1; 
		}
		*/
		
		// have Scout Return to Base
		int xPos = game.self().getStartLocation().getX(); 
		int yPos = game.self().getStartLocation().getY();		
		scout.move(new Position(xPos,yPos),true);
		
		setInitialScoutStatus(true);
		addScouts(scout.getID());
		//startingSite.assignWorkerToSite(workerID);
	}
	
	
	public boolean isScout (int unitID) {
		for (int i = 0; i<listOfScouts.size(); i++) {
			if(listOfScouts.get(i)==unitID) {
				return true; 
			}
		}
		
		return false; 
	}
	
	public void pickInitialScout(Game game, GameStatus gameStatus, GameMaps gameMaps, 
			BuildOrder buildOrder) {
		//Unit scout = null; 
		Site startingSite = gameMaps.getSite(gameMaps.getStartingSite()); 
		int workerID = Worker.findWorker(gameStatus, buildOrder, startingSite); 		
		//scout = game.getUnit(workerID); 		
		gameStatus.addScout(workerID);
		System.out.println(workerID + " assigned scout"); 
		System.out.println(workerID + " Is Scout " + gameStatus.isScout(workerID));
		//startingSite.unassignWorkerFromSite(game.getUnit(workerID));
	}
	
	private void removeEnemyUnit(Player self, Unit unit) {
		if (unit.getPlayer().isEnemy(self)) {
			
			if (unit.getType().isBuilding()) {
				enemyBuildings.remove(unit.getType()); 
				enemyBuildingLocations.remove(unit.getPosition()); 
			}else {
				enemyUnits.remove(unit); 
			}			
		}		
	}
	
	public void removeScouts(int unitID){
		
		if(listOfScouts.contains(unitID)) {
			CodePattern.removeIntFromList(listOfScouts, unitID);
		}
		/*
		for (int i = 0; i<listOfScouts.size(); i++) {
			if (listOfScouts.get(i)==unitID) {
				listOfScouts.remove(i);
				break;
			}
		}
		*/		 
	}
	
	private void setInitialScoutStatus(boolean status) {
		initialScoutStatus = status; 
		 
	}
	
	public void update(Unit unit) {
		if (!unit.exists()) {
			removeScouts(unit.getID());
		}
	}
	
	public void updateEnemyUnits(Player self, Unit unit) {
		if(unit.exists()) {
			addEnemyUnit(self,unit);
		}else {
			removeEnemyUnit(self,unit); 
		}
	}
	
}
