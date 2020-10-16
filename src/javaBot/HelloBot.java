package javaBot;

import bwapi.*;

class HelloBot extends DefaultBWListener {
	private BWClient bwClient;

	@Override
	public void onFrame() {
		Game game = bwClient.getGame();
		game.drawTextScreen(100, 100, "Hello World!");
	}

	//public static void main(String[] args) {
	//	HelloBot bot = new HelloBot();
	//	bot.bwClient = new BWClient(bot);
	//	bot.bwClient.startGame();
	//}
}