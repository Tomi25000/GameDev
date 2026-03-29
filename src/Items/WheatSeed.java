package Items;

import ChunkManager.ChunkManager;
import Entities.Entity;

public class WheatSeed extends Item{
	
	
	public WheatSeed() {
		

		
	}
	public WheatSeed(int x, int y) {
		
		this.posX = x;
		this.posY = y;

	}
	
	public void use(Entity e, ChunkManager c) {
		
		if(c.getLayer1()[c.getPlayerPosRow()][c.getPlayerPosCol()] != null){
			c.getLayer1()[c.getPlayerPosRow()][c.getPlayerPosCol()].plantWheatSeed(c);
	
		}
	
		
	}
	

	
	

}
