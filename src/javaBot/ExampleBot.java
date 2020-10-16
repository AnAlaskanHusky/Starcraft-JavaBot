package javaBot;

import bwapi.*;
import bwem.Neutral;
//import bwapi.DefaultBWListener;
//import bwapi.Game;
//import bwapi.Player;

public class ExampleBot extends DefaultBWListener {
    BWClient bwClient;
    private Game game;
    private Neutral neutral; 
    private Player self;
    
    private BuildOrder buildOrder = new BuildOrder(); 
    private GameStatus gameStatus = new GameStatus(); 
    private GameMaps gameMaps = new GameMaps(); 
    private Minerals minerals = new Minerals(); 
    private Strategy strategy = new Strategy(); 
    
    int game_speed = 10; //25;
    
    @Override
    public void onStart() {
   
    	game = bwClient.getGame();
        self = game.self();

       //10;
    	game.setLocalSpeed(game_speed);
    	game.drawTextScreen(10, 10, "Game speed set to" + game_speed);
    	strategy.initialize(game);
    	minerals.initializePatches(game);
    	
		//String filePath = "src/buildOrderList/1_test.txt";
		//String filePath = "src/buildOrderList/2_addOnTest.txt";
    	buildOrder.initializeBuildOrder(strategy.getInitialBuildOrder());
    	gameMaps.initialize(game);
    	//gameStatus.initializeHashMap();
    	
    	System.out.println("Machine Shop: " + Reference.getAddonBuilding(UnitType.Terran_Machine_Shop));
    	System.out.println("Control Tower: " + Reference.getAddonBuilding(UnitType.Terran_Control_Tower));

    	System.out.println("Comsat: " + Reference.getAddonBuilding(UnitType.Terran_Comsat_Station));
    	System.out.println("Nuclear Silo: " + Reference.getAddonBuilding(UnitType.Terran_Nuclear_Silo));

    	System.out.println("Covert Ops: " + Reference.getAddonBuilding(UnitType.Terran_Covert_Ops));
    	System.out.println("Physics Lab: " + Reference.getAddonBuilding(UnitType.Terran_Physics_Lab));
    	
    	System.out.println("Marine: " + Reference.getAddonBuilding(UnitType.Terran_Marine));

    	//;
		//UnitType.Terran_Control_Tower;
		//UnitType.Terran_Comsat_Station;
		//UnitType.Terran_Nuclear_Silo;
		//UnitType.Terran_Covert_Ops;
		//UnitType.Terran_Physics_Lab;
    	
    }

    @Override
    public void onFrame() {
    	//gameStatus.updateListsOfUnits(self);
        game.drawTextScreen(20, 20, self.getName() + " has " + self.minerals() + " minerals");
        game.drawTextScreen(20, 30, "APM: " + game.getAPM());
        MacroEconomy.maintainEconomy(game, self, gameStatus, minerals, buildOrder);
        MacroEconomy.executeBuildOrder(game, self, gameStatus, buildOrder, gameMaps);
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
    	}
    	
    	/*
        if (unit.getType().isWorker()) {
            Unit closestMineral = null;
            int closestDistance = Integer.MAX_VALUE;
            for (Unit mineral : game.getMinerals()) {
                int distance = unit.getDistance(mineral);
                if (distance < closestDistance) {
                    closestMineral = mineral;
                    closestDistance = distance;
                }
            }
            // Gather the closest mineral
            unit.gather(closestMineral);
        }
        */
    }
    
    @Override
    public void onUnitDestroy(Unit unit) {
    	if (unit.getPlayer()==self) {
    		gameStatus.updateListsOfUnits(unit);
    		gameMaps.update(game, unit);
    	}
    }
    
    public static void main(String[] args) {
        new ExampleBot().run();
    }
}
