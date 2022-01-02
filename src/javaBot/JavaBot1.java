package javaBot;

import bwapi.*;
import bwem.Neutral;
import bwta.BWTA;
import bwta.BaseLocation;

import botMath.*; 
//import bwapi.DefaultBWListener;
//import bwapi.Game;
//import bwapi.Player;

public class JavaBot1 extends DefaultBWListener {
    BWClient bwClient;
    private Game game;
    private Neutral neutral; 
    private Player self;
    
    private GameStatus gameStatus = new GameStatus(); 
    private GameMaps gameMaps = new GameMaps(); 
//s    private MacroEconomy macroEconomy = new MacroEconomy(); 
//    private MacroEconomyNew macroEconomyNew = new MacroEconomyNew(); 
    
    //private Reconnaissance reconnaissance  = new Reconnaissance (); 
    private Strategy strategy = new Strategy(); 
    
    private Unit scout = null;
    private boolean pickedScout = false; 
    private boolean cycledFirstCommandCenter = false;  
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
    	strategy.initialize(game, gameMaps);
    	strategy.addBases(self.getStartLocation());

    	gameMaps.initialize(game);
    	
    	
    	//minerals.initializePatches(game);
//s    	macroEconomy.initialize(game, gameMaps, gameStatus); 
    	//gameStatus.initializeHashMap();
    	
    	// reserve first Command Center Space
   	 
    	//for (int i = 0; i < self.getUnits().size(); i++) {
    		//System.out.println("Unit: " + self.getUnits().get(i).getType());	
    	//	gameMaps.update(game, self.getUnits().get(i));    		
    	//}
    	
    	System.out.println("Self ID: " + game.self().getID()); 
    	System.out.println("Neutral ID: " + game.neutral().getID()); 
    	
    	System.out.println("Creep Colony Height: " + UnitType.Zerg_Creep_Colony.tileHeight());	
    	System.out.println("Creep Colony Width: " + UnitType.Zerg_Creep_Colony.tileWidth());	
    }

    @Override
    public void onFrame() {
    	//gameStatus.updateListsOfUnits(self);
        game.drawTextScreen(20,10, "Clock: " + game.elapsedTime());
    	game.drawTextScreen(20, 20, self.getName() + " has " + self.minerals() + " minerals");
        game.drawTextScreen(20, 30, "APM: " + game.getAPM());
//        macroEconomy.maintainEconomy(game, self, gameStatus, buildOrder, strategy);
//        macroEconomy.executeBuildOrder(game, self, gameStatus, buildOrder, gameMaps, strategy);
        gameMaps.visualize(game, gameStatus, strategy);
        
		//System.out.println("Number in Training: " + workersInTraining);
		//System.out.println("New Training Requests: " + newTrainingRequests);
        
        if (strategy.getScoutStatus() && 
        		!strategy.getReconnaissance().getInitialScoutStatus()) {
    		strategy.getReconnaissance().initialScout(game, gameStatus, gameMaps, strategy.getBuildOrder());
    		int unitID = strategy.getReconnaissance().getScout(0);
    		scout = game.getUnit(unitID);
    	}
        
        if (scout!=null) {
        	game.drawCircleMap(scout.getX(), scout.getY(), 8, Color.Orange);
        }
        strategy.execute(game, gameStatus, gameMaps);        
    }

    void run() {
        bwClient = new BWClient(this);
        bwClient.startGame();
    }
    
    @Override
    public void onUnitComplete(Unit unit) {
    	System.out.println("Unit Complete: " + unit.getID() + " " + unit.getType());
    	gameMaps.update(game, unit);
    	strategy.update(game, gameStatus, gameMaps, unit);
    	 
    	if (unit.getPlayer()==self) {

	    	gameStatus.update(unit);
	    	strategy.getBuildOrder().removeFromQueue(self, unit, gameStatus);
	    		    	
	    	
	    	if (unit.getType()==UnitType.Terran_Command_Center) {
	    		strategy.addBases(unit.getTilePosition());
	    		cycledFirstCommandCenter = true; 
	    		
	    		
		    	
	    	}
	    	if (pickedScout==false) {
	    		
		    	if (gameStatus.getWorkerNumbers()>0 && 
		    			gameMaps.getSite(gameMaps.getStartingSite()).numberOfOwnBuildings()>0) {
		    		strategy.getReconnaissance()
		    		.pickInitialScout(game, gameStatus, gameMaps, strategy.getBuildOrder());
		    		pickedScout = true; 
		    	}
	    	}
	    	
	    	if (gameStatus.getWorkerNumbers()>10){
	    		if (strategy.getScoutStatus()==false){
	    			strategy.setScoutStatus(true);
	    		}
	    	}
	    	
	    	if (gameStatus.getWorkerNumbers()>14){
	    		if (strategy.getExpandStatus()==false){
	    			strategy.setExpandStatus(true);
	    		}
	    			    		
	    	}
	    	
    	}
    	


    }
    
    @Override
    public void onUnitDestroy(Unit unit) {
    	gameMaps.update(game, unit);
    	strategy.update(game, gameStatus, gameMaps, unit);
    	
    	if (unit.getPlayer()==self) {
    		gameStatus.update(unit);
    		
    		
	    	if (unit.getType()==UnitType.Terran_Command_Center) {
	    		strategy.removeBases(unit.getTilePosition());
	    	}
	    	strategy.getReconnaissance().removeScouts(unit.getID());
	    	
    	}else {
    		strategy.getReconnaissance().updateEnemyUnits(self, unit);
    	}
//    	macroEconomy.update(game, gameStatus, unit);
    }
    
    @Override
    public void onUnitDiscover(Unit unit) {
    	strategy.getReconnaissance().updateEnemyUnits(self, unit); 
    }
    
    
    public static void main(String[] args) {  
    	new JavaBot1().run();
    }
}
