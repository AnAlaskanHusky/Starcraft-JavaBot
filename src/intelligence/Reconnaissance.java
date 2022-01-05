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
	
	private boolean scoutingStatus = false; 
	
	private List<Integer> listOfScouts = new LinkedList<Integer>();
	private List<Position> initialScoutLocations = new LinkedList<Position>();
	private int initialScoutPosition = 0; 
	private List<TilePosition> initialScoutLocationTiles = new LinkedList<TilePosition>();

	//private List<Boolean> initialScoutLocationsScouted = new LinkedList<Boolean>();
	private boolean initialScoutStatus = false; 
	private List<Unit> enemyUnits = new LinkedList<Unit>();
	private List<UnitType> enemyBuildings = new LinkedList<UnitType>();
	private List<Position> enemyBuildingLocations = new LinkedList<Position>();
	private String stage = "initial"; 
	
	public void addScouts(int unitID){
		if (!listOfScouts.contains(unitID)) {
			listOfScouts.add(unitID); 
		}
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
	
	public boolean getScoutingStatus() {
		return scoutingStatus;
	}
	
	public void initialize(Game game, GameMaps gameMaps){
		int startingPosition = gameMaps.getStartLocationSortedSelf();
		
		// Natural 
		Position naturalPosition = 
				new Position(gameMaps.getSite(gameMaps.getSortedSite(1)).getLocation()); 
		initialScoutLocations.add(naturalPosition); 
		
		
		Position scoutPosition; 		
		for (int i = startingPosition; i<game.getStartLocations().size(); i++) {
			scoutPosition = new Position(game.getStartLocations().get(i));
			if (i!=startingPosition) {				
				initialScoutLocations.add(scoutPosition); 
			}
		}
		
		for (int i = 0; i < startingPosition; i++) {
			scoutPosition = new Position(game.getStartLocations().get(i));
			initialScoutLocations.add(scoutPosition);
		}
		
		// Own Starting Position
		Position ownStartingPosition = 
				new Position(gameMaps.getSite(gameMaps.getSortedSite(0)).getLocation()); 
		initialScoutLocations.add(ownStartingPosition); 
		
		for (int i = 0; i < initialScoutLocations.size(); i++) {
			//initialScoutLocationsScouted.add(false); 
			initialScoutLocationTiles.add(new TilePosition(initialScoutLocations.get(i))); 
		}		
	}
	
	private void initialScout(Game game, GameStatus gameStatus, GameMaps gameMaps, 
			BuildOrder buildOrder) {
		
		Unit scout = selectInitialScout(game, gameStatus, gameMaps, buildOrder);
		if (scout != null) {
			if (scout.exists()) {
				int currentSpot = moveInitialScout(game, gameMaps, scout); 
				setInitialScoutStatus(true);
				pushInitialScout(game, scout, currentSpot); 
			}
		}
		//Position scoutPosition; 
		//List<TilePosition> sortedStart = gameMaps.getListOfStartLocationSorted(); 
		//int startingPosition = gameMaps.getStartLocationSortedSelf();
		
		/*
		int startingPosition = 0; 
		for (int i = 0; i<game.getStartLocations().size(); i++) {
			if (game.getStartLocations().get(i).getX() == game.self().getStartLocation().getX()) {
				if (game.getStartLocations().get(i).getY()==
						game.self().getStartLocation().getY())
						startingPosition = i; 
						break;
			}
		}
		*/
		
		// check Natural Expansion First
		
		//Position naturalPosition = 
		//		new Position(gameMaps.getSite(gameMaps.getSortedSite(1)).getLocation()); 
		//scout.move(naturalPosition);
		
		//int counter = 0; 
		/*
		for (int i = startingPosition; i<game.getStartLocations().size(); i++) {
			scoutPosition = new Position(game.getStartLocations().get(i));
			if (i!=startingPosition) {
				scout.move(scoutPosition , true);
				//counter = counter + 1;
			}
		}
		
		for (int i = 0; i < startingPosition; i++) {
			scoutPosition = new Position(game.getStartLocations().get(i));
			scout.move(scoutPosition , true);
		}
		*/
		
		// have Scout Return to Base
		
		//int xPos = game.self().getStartLocation().getX(); 
		//int yPos = game.self().getStartLocation().getY();		
		//scout.move(new Position(xPos,yPos),true);
		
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
	
	private boolean isWorkerScouting(Unit scout) {
		if(scout.isMoving()) {
			if(!scout.isGatheringGas() && !scout.isGatheringMinerals()) {
				return true; 
			}
		}
		return false; 
	}
	
	public void maintain(Game game, GameStatus gameStatus, GameMaps gameMaps, BuildOrder buildOrder) {
		if (scoutingStatus) {
			if (stage=="initial") {
				initialScout(game, gameStatus, gameMaps, buildOrder); 
			}
		}
	}
	
	public int moveInitialScout(Game game, GameMaps gameMaps, Unit scout) {
	
		Position scoutPosition;
		if (scout.exists()) {
			if(!game.isExplored(initialScoutLocationTiles.get(initialScoutPosition))){
				if(!isWorkerScouting(scout)) {
					scoutPosition = initialScoutLocations.get(initialScoutPosition);
					scout.move(scoutPosition);
					if (initialScoutPosition == 0) {
						Site startingSite = gameMaps.getSite(gameMaps.getStartingSite()); 							
						startingSite.unassignWorkerFromSite(game.getUnit(scout.getID()));
					}
				}
			}else {
				initialScoutPosition = initialScoutPosition + 1; 
				if (initialScoutPosition == initialScoutLocationTiles.size() - 1) {
					updateStage();
					int siteID = gameMaps.getStartingSite(); 
					Site startingSite = gameMaps.getSite(siteID); 
					startingSite.assignWorkerToSite(scout.getID());
					removeScouts(scout.getID()); 
				}		
			}
		}
		
		

		
		return initialScoutPosition; 
	}
	
	public void pickInitialScout(Game game, GameStatus gameStatus, GameMaps gameMaps, 
			BuildOrder buildOrder) {
		//Unit scout = null; 
		Site startingSite = gameMaps.getSite(gameMaps.getStartingSite()); 
		int workerID = Worker.findWorker(gameStatus, buildOrder, startingSite); 		
		gameStatus.addScout(workerID);
		//startingSite.unassignWorkerFromSite(game.getUnit(workerID));
		listOfScouts.add(workerID); 
		System.out.println(workerID + " assigned scout"); 
		System.out.println(workerID + " Is Scout " + gameStatus.isScout(workerID));
	}
	
	private void pushInitialScout(Game game, Unit scout, int currentSpot) {
		Position position = initialScoutLocations.get(currentSpot); 
		if (!game.isExplored(new TilePosition(position))) {
			if (!scout.isMoving()) {
				scout.move(initialScoutLocations.get(currentSpot)); 
			}else {
				if(scout.isGatheringGas() || scout.isGatheringMinerals()) {
					scout.move(initialScoutLocations.get(currentSpot));
				}
			}
		}		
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
 
	}
	
	private Unit selectInitialScout(Game game, GameStatus gameStatus, GameMaps gameMaps, 
			BuildOrder buildOrder) {
		Unit scout = null; 
		if (gameStatus.getScout(0)>-1) {
			scout = game.getUnit(gameStatus.getScout(0));
			if (!listOfScouts.contains(gameStatus.getScout(0))) {
				addScouts(scout.getID());
			}
		}
		
		if (scout == null || !scout.exists()) {
			int siteID = gameMaps.getStartingSite();
			Site startingSite = gameMaps.getSite(siteID); 
			int workerID = Worker.findWorker(gameStatus, buildOrder, startingSite); 
			scout = game.getUnit(workerID);
			startingSite.unassignWorkerFromSite(scout);
		}
		
		return scout; 
	}
	
	private void setInitialScoutStatus(boolean status) {
		initialScoutStatus = status; 
		 
	}
	
	public void setScoutingStatus(boolean newStatus) {
		scoutingStatus = newStatus; 
	}
	
	public void unitDiscovered(Game game, GameMaps gameMaps, Unit unit) {
		
		if(unit.getPlayer().isEnemy(game.self())) {
			
			if (gameMaps.outsideMap(unit.getTilePosition())) {
				if (unit.getType().isBuilding()) {
					if (scoutingStatus==true) {
						listOfScouts.size();
						Unit scout = game.getUnit(listOfScouts.get(0));
						int siteID = gameMaps.findNearestSite(scout); 
						Site site = gameMaps.getSite(siteID); 
						site.assignOutOfBoundsEnemyBuilding(unit); 
						System.out.println(unit.getType() + " is out of bounds"); 
					}			 
				}
			}else {
				System.out.println(unit.getType() + " X: " + unit.getTilePosition().getX()
						+ " Y: " + unit.getTilePosition().getY());
			}
			
		}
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
	
	public void updateStage() {
		if (stage == "initial") {
			stage = "early"; 			
		}else if (stage == "early") {
			stage = "middle";
		}else if (stage == "middle") {
			stage = "late"; 
		}
		System.out.println("Scout Stage: " + stage); 
	}
	
}
