package Entities;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentLinkedQueue;

import ChunkManager.ChunkManager;
import Controls.Controls;
import Inventory.PlayerInv;
import Items.Axe;
import Items.Can;
import Items.Hoe;
import Items.Item;
import Items.PearlSapling;
import Items.Sword;
import Items.WheatSeed;
import Server.Client;
import WorldAssets.WorldAssets;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;

public class Player extends Entity{
	
	private double movedX;
	private double movedY;

	PlayerInv inv;

	public Player(int posX, int posY) {
		
		super(posX, posY);
		
		this.texture = 0;
		
		this.inv = new PlayerInv();;
		this.inv.addItem(new Axe());
		this.inv.addItem(new Hoe());
		this.inv.addItem(new Can());
		this.inv.addItem(new WheatSeed());
		this.inv.addItem(new PearlSapling());
		this.inv.addItem(new Sword());
		
	}
	
	public void update(Controls control, float deltaTime) {
		
	//  System.out.println(this.entity_position_x);
	    
		if(this.heart <= 0) {
			
			this.entity_position_x = 0;
			this.entity_position_y = 0;
			this.heart = 100;
		}
		super.update();
		
		this.movedX = 0;
		this.movedY = 0;
		

		double dx = 0;
		double dy = 0;
		

		if(control.moveRight() == true && control.moveDown() == true) {
			
			dy += 1;
			dx += 1;
			
		}
		else if(control.moveLeft() == true && control.moveDown() == true) {
			
			dy += 1;
			dx -= 1;
			
		}
		else if(control.moveLeft() == true && control.moveUp() == true) {
			
			dy -= 1;
			dx -= 1;

		}
		else if(control.moveRight() == true && control.moveUp() == true) {
			
			dy -= 1;
			dx += 1;

		}
		else if(control.moveUp() == true) {
			
			dy -= 1;
			
		}
		
		else if(control.moveDown() == true) {

			dy += 1;
			
		}
		else if(control.moveLeft() == true) {
			
			dx -= 1;
			
		}
		else if(control.moveRight() == true) {
			
			dx += 1;
			
		} 

	
		

		if (dx != 0 && dy != 0) {
		    dx /= Math.sqrt(2);
		    dy /= Math.sqrt(2);
		}
	
		if(this.collision == false) {


			this.movedX += dx * this.speed * deltaTime;
			this.movedY += dy * this.speed * deltaTime;
			
			
			this.entity_position_x += this.movedX;
			this.entity_position_y += this.movedY;
					
		}
		
	
	}
	
	public boolean addItem(Item it) {
		
		return this.inv.addItem(it);
		
	}
	
	public void UpdateInventory(ChunkManager chunk, Controls control, Client client, float deltaTime) {
		

		inv.update(control, this, chunk);
			
		inv.sendData(client.getChannel(), client.getAddress(), client);
		

	}
	

	
	
	public void getPosBytes(ByteBuf b) {

		b.writeLong(System.currentTimeMillis());
		b.writeDouble(getPositionX());
		b.writeDouble(getPositionY());
		b.writeShort(this.texture);
		b.writeInt(this.interactTexture);
		b.writeShort(this.id);
		b.writeInt(this.heart);
	}
	


}
