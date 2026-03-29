package Entities;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import Hitbox.HitBox;
import Inventory.Inventory;
import Items.Item;
import Package.PackageRegister;
import io.netty.buffer.ByteBuf;


public class Entity {
	
	private class Datas{
		
		private short width;
		private short height;
		
		@SuppressWarnings("unused")
		public short getWidht(){ return this.width;}
		@SuppressWarnings("unused")
		public short getHeight(){ return this.height;}
		
	}		
	
	protected double entity_position_x;

	protected double entity_position_y;
	
	protected double calculated_entity_position_x;

	protected double calculated_entity_position_y;
	
	protected double speed = 100;


	protected boolean collision = false;
	
	protected short texture;

	protected int interactTexture;
	
	protected boolean wasInteraction = false;
	
	protected static Map<String, Datas> DATAS;
	
	protected static Map<String, HitBox> HITBOXES;
	
	protected static short IDCOUNTER = 0;
	
	protected short id;
	
	protected Inventory inv;
	
	protected int heart = 100;
	

	
	public static void Init() {
		
		Type type = new TypeToken<Map<String, Integer>>(){}.getType();
		
		//HITBOXES =  JsonLoader.loadMapWithTwoAtributes("Datas" + File.separator + "Entities" + File.separator +  "Hitboxes.json"  , type);
		
		Gson gson = new GsonBuilder().setPrettyPrinting().create();

	    try (FileReader reader = new FileReader("Datas" + File.separator + "Entities" + File.separator +  "Datas.json")) {
	        	
	          type = new TypeToken<Map<String, Datas>>(){}.getType();
	            
	          DATAS = gson.fromJson(reader, type);
	            
	     } catch (IOException e) {
	        	
	    	 e.printStackTrace();
	            
	     }
	    

	}
	
	public Entity(int x, int y) {
		
		this.entity_position_x = x;
		this.entity_position_y = y;
		
		this.id = IDCOUNTER;
		
		IDCOUNTER++;
		
	}
	
	
	
	public double getPositionX() {
		
		return this.entity_position_x;
	}
	
	public double getPositionY() {
		
		return this.entity_position_y;
	}
	
	public double getCalcualtedPositionX() {
		
		return this.calculated_entity_position_x;
	}
	
	public double getCalcualtedPositionY() {
		
		return this.calculated_entity_position_y;
	}
	
	public void setInteractionTexture(int textureID) {
		 
		 this.interactTexture =  textureID;
	}
	
	public void update() {
		
		this.calculated_entity_position_x = this.entity_position_x % 1024;
		
		if(this.entity_position_x < 0) {
			
			this.calculated_entity_position_x = this.entity_position_x % 1024 + 1024;
			
		}
		
		this.calculated_entity_position_y = this.entity_position_y % 576;
		
		if(this.entity_position_y < 0) {
			
			this.calculated_entity_position_y = this.entity_position_y % 576 + 576;
			
		}

	}
	
	public void resetInteractTexture() {
		
		this.interactTexture = -1;
		
	}
	
	public boolean addItem(Item it) {
		
		return this.inv.addItem(it);
		
	}
	
	public void getPosBytes(ByteBuf b) {
		
		b.writeLong(System.currentTimeMillis());
		b.writeDouble(getPositionX());
		b.writeDouble(getPositionY());
		b.writeShort(this.texture);
		b.writeInt(this.interactTexture);
		b.writeShort(this.id);
		
	}
	
	public void damage(int i) {
		
		this.heart -= i;
		
	}
	
	public int getHeart() {
		
		return this.heart;
		
	}
		
}

	

