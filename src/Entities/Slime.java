package Entities;

import java.util.concurrent.ConcurrentLinkedQueue;

import io.netty.buffer.ByteBuf;


public class Slime extends Entity{

	public Slime(int x, int y) {
		super(x, y);
		this.speed = 1;
		this.heart = 20;
	}
	
	public void update(ConcurrentLinkedQueue<Player> players) {
		
		Player closest = null;
        double closestDist = Double.MAX_VALUE;
        
        for (Player p : players) {
        	
            double dx = p.getPositionX() - this.entity_position_x;
            double dy = p.getPositionY() - this.entity_position_y;
            double distSq = dx * dx + dy * dy;  

            if (distSq < closestDist) {
                closestDist = distSq;
                closest = p;
            }
        }
        if(closest == null) {
        	return;
        }

        double dx = closest.getPositionX() - this.entity_position_x;
        double dy = closest.getPositionY() - this.entity_position_y;

        double length = Math.sqrt(dx * dx + dy * dy);
        
        if(length < 8) {
        	
        	closest.damage(1);
        	
        }
        if (length == 0) {
            return; 
        	
        }


        dx /= length;
        dy /= length;

        this.entity_position_x = this.entity_position_x + dx * speed;
        this.entity_position_y = this.entity_position_y + dy * speed;
	}
	

	

}
