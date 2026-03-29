package Items;

import java.util.concurrent.ConcurrentLinkedQueue;

import ChunkManager.ChunkManager;
import Entities.Entity;
import Entities.Slime;

public class Sword extends Item{
	
	private int damage =  10;
	
	public Sword() {
		
		this.damage = 2;
		
	}
	
	public void use(Entity e, ChunkManager c) {
		
		e.setInteractionTexture(textureId.get(this.getClass().getName()));
		
		ConcurrentLinkedQueue<Slime> toDelete = new ConcurrentLinkedQueue<>();
		
		for(Slime s : c.getEntities()) {
			
			s.damage(damage);
			if(s.getHeart() <= 0) {
				toDelete.add(s);
				
				
			}
		}
		
		if(toDelete.size() > 0) {
			c.getEntities().removeAll(toDelete);
			c.setNeedToSend(true);
		}
	
	}

}
