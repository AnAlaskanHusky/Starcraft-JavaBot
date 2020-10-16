package javaBot;
import bwapi.*;
import java.util.*;

public class Strategy {
	private String initialBuildOrder = "src/buildOrderList/1_test.txt";
	private String gameStage = "early"; 
	private List<Player> enemyList;
	int numOfEnemies = 0; 
	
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
	
	public String getInitialBuildOrder() {
		//String filePath = "src/buildOrderList/1_test.txt";
		//String filePath = "src/buildOrderList/2_addOnTest.txt";
		return initialBuildOrder; 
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
	

	
	public static void selectBuildOrder() {
		
	}
	
	public static void c() {
		
	}
}
