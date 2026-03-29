package Items;

import ChunkManager.ChunkManager;
import Entities.Entity;

public class Axe extends Item{
	
	
	public Axe() {
		

		
	}
	public Axe(int x, int y) {
		
		this.posX = x;
		this.posY = y;

	}
	
	public void use(Entity e, ChunkManager c) {
		
		e.setInteractionTexture(textureId.get(this.getClass().getName()));
		
		if(c.getLayer2()[c.getPlayerPosRow()][c.getPlayerPosCol()] != null) {
			c.getLayer2()[c.getPlayerPosRow()][c.getPlayerPosCol()].useAxe(c);
		}
	
		
	}

	
	

}
