package Inventory;


import java.io.File;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;

import com.google.gson.reflect.TypeToken;


import AssetManager.JsonLoader;
import Controls.Controls;
import Entities.Entity;
import Items.Item;
import Package.PackageRegister;
import Server.Client;
import WorldAssets.WorldAssets;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.socket.DatagramPacket;

public class OpenAble extends Inventory{

	
	private class Data{
		
		private int invSlotdefSize;
		private int paddingX;
		private int paddingY;
		
		private int x; 
		private int y; 
		
		public int getDefSize() { return invSlotdefSize; }
		public int getPaddingX() { return paddingX; }
		public int getPaddingY() { return paddingY; }
		
		public int getX() { return x; }
		public int getY() { return y; }

	}
	
	protected boolean opened = false;
	protected boolean hovering = false;
	
	protected int selectedHoveredRow;
	protected int selectedHoveredCol;
	
	protected int itemPosX;
	protected int itemPosY;
	
	protected static Map<String, Data> OPENABLE_DATA;
	
	protected int invSlotdefSize = OPENABLE_DATA.get(this.getClass().getName()).getDefSize();
	
	protected int paddingX = OPENABLE_DATA.get(this.getClass().getName()).getPaddingX();
	
	protected int paddingY = OPENABLE_DATA.get(this.getClass().getName()).getPaddingY();
	
	protected int x = OPENABLE_DATA.get(this.getClass().getName()).getX();
	protected int y = OPENABLE_DATA.get(this.getClass().getName()).getY();
	
	
	public static void  Init() {
		
		Type type = new TypeToken<Map<String, Data>>(){}.getType();
		
		OPENABLE_DATA = JsonLoader.loadMapWithTwoAtributes("Datas" + File.separator + "Inventory" + File.separator + "OpenData.json", type);
		
		type = new TypeToken<Map<String, String>>(){}.getType();
		
	}
	
	public OpenAble() {
		
		
		this.paddingX = 5 + this.invSlotdefSize; 
		this.paddingY = 5 + this.invSlotdefSize; 
		
		this.opened = false;
		this.hovering = false;
	
	}
	

	public Item getDroppedItem() {
		
		return this.dropedItem;

		
	}
	public boolean update(Controls controls) {

		if(controls.inventoryPressed()) {
			
			this.opened = !this.opened;
			System.out.println(this.selectedHoveredCol + " " + this.selectedRow);
		}
		this.dropedItem = null;
		
		this.itemPosX = (int)controls.getMousePosX();
		this.itemPosY = (int)controls.getMousePosY();
		
		if(this.opened == true) {
			
			
			for(int i = 0; i < this.heigth; i++) {
				
				for(int j = 0; j < this.width; j++) {
					
					if(i == 1) {
						
						this.paddingY = 5 + this.invSlotdefSize;  
					}
					if(j == 1) {
						
						this.paddingX = 5 + this.invSlotdefSize; 
						
					}
	
					if(controls.getMousePosX() >= j * paddingX && controls.getMousePosX() <=  j * paddingX + this.invSlotdefSize
								&& controls.getMousePosY() >= i * paddingY && controls.getMousePosY() <= i * paddingY + this.invSlotdefSize) {
							
							
						this.selectedRow = i;
						this.selectedCol = j;
							
					
		
				
						
					}
					if(controls.isLeftMouseDown() && this.hovering == false) {
						
						this.hovering = true;
						
						this.selectedHoveredRow = this.selectedRow;
						this.selectedHoveredCol = this.selectedCol;
						
					}
					else if(controls.isLeftMouseUp() && this.hovering == true) {
						
						if(this.selectedRow != -1 && this.selectedCol != -1) {
							
							if(this.inventory[this.selectedHoveredRow][this.selectedHoveredCol] != null) {
								
								Item temp = this.inventory[selectedHoveredRow][selectedHoveredCol];
								
								this.inventory[this.selectedHoveredRow][this.selectedHoveredCol] = this.inventory[this.selectedRow][this.selectedCol];
								this.inventory[this.selectedRow][this.selectedCol] = temp;
								

								
							}
							
						}else {
							
							this.dropedItem = this.inventory[this.selectedHoveredRow][this.selectedHoveredCol];
							this.inventory[this.selectedHoveredRow][this.selectedHoveredCol] = null;
							
						}

						this.hovering = false;
						
					}
					
				
					
				}
				if(controls.getMousePosX() >= this.width * paddingX || controls.getMousePosY() >= this.heigth * paddingX) {
					
					this.selectedRow = -1;
					this.selectedCol = -1;
				}
				

				
			}
		}
		
		return false;

		

		
	}
	
	public void sendData(Channel channel, InetSocketAddress clientaddress, Client client) {
	
		ByteBuf temp = channel.alloc().buffer();
		
		temp.writeInt(PackageRegister.getId(this.getClass()));
		
		temp.writeBoolean(this.opened);
		temp.writeBoolean(this.hovering);
		
		temp.writeInt(this.selectedRow);
		temp.writeInt(this.selectedCol);
		
		temp.writeInt(this.selectedHoveredRow);
		temp.writeInt(this.selectedHoveredCol);
		
		temp.writeInt(this.itemPosX);
		temp.writeInt(this.itemPosY);
		
		for(int i = 0; i < this.heigth; i++){
			
			for(int j = 0; j < this.width; j++){
				
				if(this.inventory[i][j] != null) {
					this.inventory[i][j].getBytes(temp);
				}
				else {
					temp.writeInt(-1);
					temp.writeInt(-1);
					temp.writeInt(-1);
				}
	
				
			}
			
		
		}
		
		ByteBuf data = channel.alloc().buffer();
		
		data.writeShort((short)temp.readableBytes() + Integer.BYTES);
		
		data.writeInt(client.getSequence());
		
		data.writeBytes(temp);
		
		channel.writeAndFlush(new DatagramPacket(data, clientaddress));
		
		temp.release();
		
	}
	
	
	

}
