package javaBot;
import bwapi.*;
import bwta.*; 
import java.util.*;

public class Strategy {
	private String diplomaticGoal = "defend";
	private List<Player> enemyList;
	private String gameStage = "early"; 
	private String initialBuildOrder = "src/buildOrderList/1_test.txt";
	private List<TilePosition> listOfAllyBases = new LinkedList<>(); 
	private List<TilePosition> listOfBases = new LinkedList<>(); 
	private List<TilePosition> listOfEnemyBases = new LinkedList<>();
	
	private int numOfEnemies = 0; 
	
	private boolean buildWorkers = true; 
	private boolean scout = false;
	private boolean expand = false; 
	private Reconnaissance reconnaissance = new Reconnaissance(); 
	
	public void addAllyBases(TilePosition tilePosition) {
		listOfAllyBases.add(tilePosition);
	}
	
	public void addBases(TilePosition tilePosition) {
		listOfBases.add(tilePosition);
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
				
			default : filename = "1_test.txt";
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
		return listOfBases;
	}

	public List<TilePosition> getListOfEnemyBases(){
		return listOfEnemyBases;
	}
	
	public Reconnaissance getReconnaissance() {
		return reconnaissance; 
	}
	
	public boolean getScoutStatus() {		
		return scout; 
	}
	
	public void initialize(Game game) {
		List<Player> playerList = game.getPlayers();
		int numPlayers = playerList.size();
		enemyList = game.enemies();
		List<TilePosition> startLocations = game.getStartLocations();
		game.getGameType();
		
		String mapFileName = game.mapFileName(); 
		System.out.println(mapFileName);
		analyzeMapName(mapFileName);
		
	}
	

	public void removeBases(TilePosition tilePosition) {
		listOfBases.remove(tilePosition);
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

	
	public void setExpandStatus(boolean newStatus) {		
		expand = newStatus; 
	}
	
	public void setScoutStatus(boolean newStatus) {		
		scout = newStatus; 
	}
	
}
