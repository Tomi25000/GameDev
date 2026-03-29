package Items;

import ChunkManager.ChunkManager;
import Entities.Entity;

public class Can extends Item{
	
	
	public Can() {
		

		
	}
	public Can(int x, int y) {
		
		this.posX = x;
		this.posY = y;

	}
	
	public void use(Entity e, ChunkManager c) {
		
		if(c.getLayer2()[c.getPlayerPosRow()][c.getPlayerPosCol()] != null) {
			c.getLayer2()[c.getPlayerPosRow()][c.getPlayerPosCol()].useCan(c);
		}
	
		
	}
	

	
	

}