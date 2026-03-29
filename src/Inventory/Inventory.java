package Inventory;

import java.io.File;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.reflect.TypeToken;

import AssetManager.JsonLoader;
import ChunkManager.ChunkManager;
import Controls.Controls;
import Entities.Entity;
import Entities.Player;
import Entities.Slime;
import Items.Item;
import Server.Client;
import WorldAssets.WorldAssets;
import io.netty.channel.Channel;

public class Inventory {
	
	private class Data {
		
		private int width;
		private int heigth;
		
		public int getWidth() { return width; }
		public int getHeigth() { return heigth; }
		
	}
	
	protected int[][] numberOfItemInOneSlot;
	protected Item[][] inventory;
	protected Item dropedItem;
	
	protected int selectedRow;
	protected int selectedCol;
	
	protected static Map<String, Data> SIZE_DATA;

	protected int width = SIZE_DATA.get(this.getClass().getName()).getWidth();
	protected int heigth= SIZE_DATA.get(this.getClass().getName()).getHeigth();
	
	public static void  Init() {

		Type type = new TypeToken<Map<String, Data>>(){}.getType();
		
		SIZE_DATA = JsonLoader.loadMapWithTwoAtributes("Datas" + File.separator + "Inventory" + File.separator + "Data.json", type);
		
		OpenAble.Init();
	
	}
	
	public Inventory() {
		
		this.selectedRow = 0;
		this.selectedCol = heigth - 1;
		
		
		this.numberOfItemInOneSlot = new int[heigth][width];
		this.inventory = new Item[heigth][width];
		
	
		
		
	}
	

	
	public Item getDroppedItem() {
		
		return null;
	}
	
	public boolean addItem(Item item) {
			
		for(int i = 0; i < this.heigth; i++) {
			
			for(int j = 0; j < this.width; j++) {
				
				if(this.inventory[i][j] == null) {
					
					this.inventory[i][j] = item;
					return true;
				}
				
			}
			
		}
		
		return false;
	}
	
	public void useItem(Controls control, ChunkManager chunk, Entity e) {
		
		if(control.isLeftMouseClicked()) {
			
			if(this.inventory[this.selectedRow][this.selectedCol] != null) {
				
				this.inventory[this.selectedRow][this.selectedCol].use(e, chunk);
			}

			
		}

		
	}
	

	
	public void sendData(Channel channel, InetSocketAddress clientaddress, Client client) {}

	public boolean update() {

		return false;
	}
		
	
}