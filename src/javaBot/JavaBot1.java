package javaBot;

import bwapi.*;
import bwem.Neutral;
import bwta.BWTA;
import bwta.BaseLocation;
//import bwapi.DefaultBWListener;
//import bwapi.Game;
//import bwapi.Player;

public class JavaBot1 extends DefaultBWListener {
    BWClient bwClient;
    private Game game;
    private Neutral neutral; 
    private Player self;
    
    private BuildOrder buildOrder = new BuildOrder(); 
    private GameStatus gameStatus = new GameStatus(); 
    private GameMaps gameMaps = new GameMaps(); 
    private Minerals minerals = new Minerals(); 
    
    private Reconnaissance reconnaissance  = new Reconnaissance (); 
    private Strategy strategy = new Strategy(); 
    
     
    private int game_speed = 10; //25;
    
    @Override
    public void onStart() {
        //BWTA.readMap(game);
        //BWTA.analyze();
    	
    	game = bwClient.getGame();
        self = game.self();

       //10;
    	game.setLocalSpeed(game_speed);
    	game.drawTextScreen(10, 10, "Game speed set to" + game_speed);
    	strategy.initialize(game);
    	strategy.addBases(self.getStartLocation());
    	minerals.initializePatches(game);
    	
    	
    	
		//String filePath = "src/buildOrderList/1_test.txt";
		//String filePath = "src/buildOrderList/2_addOnTest.txt";
    	buildOrder.initializeBuildOrder(strategy.getInitialBuildOrder());
    	gameMaps.initialize(game);
    	//gameStatus.initializeHashMap();
    	
    	// reserve first Command Center Space
   	 
    	//for (int i = 0; i < self.getUnits().size(); i++) {
    		//System.out.println("Unit: " + self.getUnits().get(i).getType());	
    	//	gameMaps.update(game, self.getUnits().get(i));    		
    	//}
    	
    	
    		
    	
    }

    @Override
    public void onFrame() {
    	//gameStatus.updateListsOfUnits(self);
        game.drawTextScreen(20,10, "Clock: " + game.elapsedTime());
    	game.drawTextScreen(20, 20, self.getName() + " has " + self.minerals() + " minerals");
        game.drawTextScreen(20, 30, "APM: " + game.getAPM());
        MacroEconomy.maintainEconomy(game, self, gameStatus, minerals, buildOrder);
        MacroEconomy.executeBuildOrder(game, self, gameStatus, buildOrder, gameMaps, strategy);
        gameMaps.visualize(game, gameStatus);
        
        if (strategy.getScoutStatus() && !reconnaissance.getInitialScoutStatus()) {
    		reconnaissance.initialScout(game,gameStatus, gameMaps); 
    	}
        
    }

    void run() {
        bwClient = new BWClient(this);
        bwClient.startGame();
    }
    
    @Override
    public void onUnitComplete(Unit unit) {
    	if (unit.getPlayer()==self) {

	    	gameStatus.updateListsOfUnits(unit);
	    	buildOrder.removeFromQueue(self, unit, gameStatus);
	    	gameMaps.update(game, unit);
	    	//int workerID = unit.getID(); 
	    	//if (unit.getType().isWorker()) {
	    	//	 minerals.assignWorker(game, workerID);
	    	//}
    	
	    	if (unit.getType()==UnitType.Terran_Command_Center) {
	    		strategy.addBases(unit.getTilePosition());
	    	}
    	
	    	if (gameStatus.getNumberOfWorkers()>10){
	    		if (strategy.getScoutStatus()==false){
	    			strategy.setScoutStatus(true);
	    		}
	    	}
	    	
	    	if (gameStatus.getNumberOfWorkers()>14){
	    		if (strategy.getExpandStatus()==false){
	    			strategy.setExpandStatus(true);
	    		}
	    			    		
	    	}

    	
    	}    	

    }
    
    @Override
    public void onUnitDestroy(Unit unit) {
    	if (unit.getPlayer()==self) {
    		gameStatus.updateListsOfUnits(unit);
    		gameMaps.update(game, unit);
    		
	    	if (unit.getType()==UnitType.Terran_Command_Center) {
	    		strategy.removeBases(unit.getTilePosition());
	    	}
	    	reconnaissance.removeScouts(unit.getID());
    	}
    }
    
    public static void main(String[] args) {
        new JavaBot1().run();
    }
}
