package javaBot;

import war.*; 
import economy.BuildOrder;
import economy.MacroEconomyNew;
import intelligence.Reconnaissance;

import bwapi.*;
import bwta.*; 
import java.util.*;

public class Strategy {
	private String diplomaticGoal = "defend";
	private List<Player> enemyList;
	private String gameStage = "early"; 
	private boolean produceMilitary; 
	private String initialBuildOrder = "src/buildOrderList/1_test.txt";
	private List<TilePosition> listOfAllyBases = new LinkedList<>(); 
	private List<TilePosition> listOfOwnBases = new LinkedList<>(); 
	private List<TilePosition> listOfEnemyBases = new LinkedList<>();
	
	private int playerID = -1; 
	private int numOfEnemies = 0; 
	private Military military = new  Military();  
    private BuildOrder buildOrder = new BuildOrder(); 
	private MacroEconomyNew macroEconomyNew = new MacroEconomyNew();
	
	private boolean buildWorkers = true; 
	//private boolean scoutingStatus = false;
	private boolean expand = false; 
	private boolean attacking = false; 
	private int enemySiteID = -1; 
	private Reconnaissance reconnaissance = new Reconnaissance(); 
	
	public void addAllyBases(TilePosition tilePosition) {
		listOfAllyBases.add(tilePosition);
	}
	
	public void addBases(TilePosition tilePosition) {
		listOfOwnBases.add(tilePosition);
	}

	public void addEnemyBases(TilePosition tilePosition) {
		listOfEnemyBases.add(tilePosition);
	}
	
	private void analyzeMapName(String mapFileName) {
		String baseFilePath = "src/buildOrderList/";
		String filename;
		switch (mapFileName) {
			case "addOnTest2.scm":
				filename = "2_addOnTest.txt";
				initialBuildOrder = baseFilePath.concat(filename);
				break;
				
			case "TheHuntersTest.scm":
				filename = "1_test.txt";
				initialBuildOrder = baseFilePath.concat(filename);
				break;
			
			case "destroyTest1.scm":
				filename = "3_destroyTest.txt";
				initialBuildOrder = baseFilePath.concat(filename);
				break;	
			
			case "destroyTest2.scm":
				filename = "3_destroyTest.txt";
				initialBuildOrder = baseFilePath.concat(filename);
				break;		
			
			case "expandTest1.scm":
				filename = "4_expandTest.txt";
				initialBuildOrder = baseFilePath.concat(filename);
				break;		
				
			default : filename = "6_bioBall.txt"; //1_test
				initialBuildOrder = baseFilePath.concat(filename);
				break;
		}
			
		
	}
	
	private void assessEnemies(List<Player> enemies) {
		numOfEnemies = enemies.size(); 
		
		for (Player enemy : enemies) {
			enemy.getRace();
			
		}
	}
	
	public void execute(Game game, GameStatus gameStatus, GameMaps gameMaps) {
        macroEconomyNew.maintain(game, gameStatus, gameMaps, buildOrder, expand, gameStage); 
        reconnaissance.maintain(game, gameStatus, gameMaps, buildOrder);
        if (produceMilitary==true) {
        	if (military.getDesiredUnitTypeCount(UnitType.Terran_Marine) < 8) {
        		military.setDesiredUnitTypeCount(UnitType.Terran_Marine, 8);
        	}
        	/*
        	if (military.getDesiredUnitTypeCount(UnitType.Terran_Medic) < 8) {
        		military.setDesiredUnitTypeCount(UnitType.Terran_Marine, 8);
        	}
        	*/
        }
        
        if (attacking==false) {
	        if (military.getUnitTypeCount(UnitType.Terran_Marine)>=24){
	        	enemySiteID = gameMaps.findNearestEnemySite();
	        	if (enemySiteID > -1) {
	        		military.attack(game, gameMaps, gameStatus, enemySiteID);
	        		attacking = true; 
	        		//System.out.println("Site: " + enemySiteID + " X: " + gameMaps.getSite(enemySiteID).getLocation().getX()
	        		//		+ "Y : " + gameMaps.getSite(enemySiteID).getLocation().getY());
	        	}
	        }
        }
        
        if (enemySiteID > -1) {
	        if(gameMaps.getSite(enemySiteID).getOwnerID()!=game.enemies().get(0).getID()) {
	        	int nextSite = gameMaps.findNearestEnemySite();
	        	if (enemySiteID != nextSite && (nextSite>-1)) {
	        		enemySiteID = nextSite; 
	        		attacking = false; 
	        	}
	        	
	        }
        }
        
        if(military.getUnitTypeCount(UnitType.Terran_Marine) < 24) {
        	attacking = false; 
        }
        
        if(military.getUnitTypeCount(UnitType.Terran_Marine) >= 36) {
        	attacking = true; 
        }
        military.maintainUnitProduction(buildOrder);
        
	}
	
	public BuildOrder getBuildOrder() {
		return buildOrder; 
	}
	
	public boolean getBuildWorkersStatus() {
		return buildWorkers; 
	}
	
	public String getDiplomaticGoal() {		
		return diplomaticGoal; 
	}
	
	public boolean getExpandStatus() {		
		return expand; 
	}
	
	
	public String getGameStage() {		
		return gameStage; 
	}
	
	public String getInitialBuildOrder() {
		//String filePath = "src/buildOrderList/1_test.txt";
		//String filePath = "src/buildOrderList/2_addOnTest.txt";
		return initialBuildOrder; 
	}

	public List<TilePosition> getListOfAllyBases(){
		return listOfAllyBases;
	}

	public List<TilePosition> getListOfBases(){
		return listOfOwnBases;
	}

	public List<TilePosition> getListOfEnemyBases(){
		return listOfEnemyBases;
	}
	
	public MacroEconomyNew getMacroEconomy() {
		return macroEconomyNew; 
	}
	
	public Military getMilitary() {
		return military; 
	}
	
	public Reconnaissance getReconnaissance() {
		return reconnaissance; 
	}
	
	public boolean getScoutStatus() {		
		return reconnaissance.getScoutingStatus(); 
	}
	
	public void initialize(Game game, GameMaps gameMaps) {
		List<Player> playerList = game.getPlayers();
		playerID = game.self().getID(); 
		int numPlayers = playerList.size();
		enemyList = game.enemies();
		numOfEnemies = enemyList.size(); 
		List<TilePosition> startLocations = game.getStartLocations();
		game.getGameType();
		
		String mapFileName = game.mapFileName(); 
		System.out.println(mapFileName);
		analyzeMapName(mapFileName);
		
		reconnaissance.initialize(game, gameMaps);
		military.initialize(game);
    	buildOrder.initialize(getInitialBuildOrder(), gameMaps.getStartingSite());
    	macroEconomyNew.initialize(gameMaps);
	}
	
	public void monitor(Game game, GameMaps gameMaps, GameStatus gameStatus) {
		
		Site site; 
		for (int i = 0; i < gameMaps.getNumberOfSites(); i++) {
			site = gameMaps.getSite(i);
			if (site.getOwnerID()==playerID) {
				
			}
		}
		
	}
	
	public void removeBases(TilePosition tilePosition) {
		listOfOwnBases.remove(tilePosition);
	}
	
	public void removeAllyBases(TilePosition tilePosition) {
		listOfAllyBases.remove(tilePosition);
	}
	
	public void removeEnemyBases(TilePosition tilePosition) {
		listOfEnemyBases.remove(tilePosition);
	}
	
	public static void selectBuildOrder() {
		
	}
	
	public static void c() {
		
	}
	
	public void setBuildWorkersStatus(boolean status) {
		buildWorkers = status; 
	}
	
	public void setDiplomaticGoalToAttack() {		
		diplomaticGoal = "attack"; 
	}

	public void setDiplomaticGoalToDefend() {		
		diplomaticGoal = "defend"; 
	}

	
	public void switchExpandStatus() {		
		if (expand == false) {
			expand = true; 
		}else {
			expand = false; 
		}
		
	}
	
	public void setScoutStatus(boolean newStatus) {		
		reconnaissance.setScoutingStatus(newStatus); 
	}
	
	public void update(Game game, GameStatus gameStatus, GameMaps gameMaps, Unit unit) {
		if (unit != null) {
			if (unit.getPlayer()==game.self()) {
				military.update(unit);
			}
	    	macroEconomyNew.update(game, gameMaps, gameStatus, buildOrder, unit);
	
			if (gameStage == "early") {
				if(unit.getType()==UnitType.Terran_Factory || game.self().supplyUsed()>=60) {
					updateGameStage();
				}
			}
			
			if (produceMilitary == false) {
				if(unit.getType()==UnitType.Terran_Barracks) {
					produceMilitary = true; ;
				}
			}
		}
		
	}
	
	private void updateGameStage() {
		switch(gameStage) {
		case "early":
			gameStage = "middle";
			System.out.println("Game Stage Changed to : " + gameStage);
			break; 
		case "middle":
			gameStage = "late";
			System.out.println("Game Stage Changed to : " + gameStage);
			break; 
		default:
			break; 	
		}
	}

	
}
