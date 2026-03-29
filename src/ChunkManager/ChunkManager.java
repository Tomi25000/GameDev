package ChunkManager;

import java.io.File;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import AssetManager.MapDataManager;
import Controls.Controls;
import Entities.Entity;
import Entities.Player;
import Entities.Slime;
import Items.Item;
import Package.PackageRegister;
import Server.Client;
import WorldAssets.WorldAssets;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.socket.DatagramPacket;

public class ChunkManager {
	
	private int LastChunkRow;
	private int LastChunkCol;
	
	private int ActualChunkRow;
	private int ActualChunkCol;
	
	private int ChunkWidth;
	private int ChunkHeight;
	
	private static Map<String, Map<String, WorldAssets[][]>> layers = new ConcurrentHashMap<>();
	
	private static Map<String, WorldAssets[][]> l1 = new ConcurrentHashMap<>();
	private static Map<String, WorldAssets[][]> l2 = new ConcurrentHashMap<>();
	
	private static Map<String, ConcurrentLinkedQueue<Item>> items = new ConcurrentHashMap<>();
	private static Map<String, ConcurrentLinkedQueue<Player>> players = new ConcurrentHashMap<>();
	private static Map<String, ConcurrentLinkedQueue<Slime>> entites = new ConcurrentHashMap<>();
	
	private int rowsOnRender;
	private int colsOnRender;
	
	private int defaultPreLoadedChunks = 5;
	private int defaultLoadedChunks = 3;
	

	private int positionOnPreRow = 0;
	private int positionOnPreCol = 0;
	
	private float deltaSum;
	private boolean needToSend = false;
	
	
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    String layerName;
    
    private Player p;
    
    private Client c;
    
    static {
    	
    	layers.put("layer1", l1);
    	layers.put("layer2", l2);
    	
    }
    
	public ChunkManager(Player p, Client c) {
		
	
		this.p = p;
		this.c = c;
		
		this.rowsOnRender = 9;
		this.colsOnRender = 16;
		
		this.ChunkWidth = 1024;
		this.ChunkHeight = 576;
		
		this.ActualChunkCol = (int) Math.floor(p.getPositionX() / this.ChunkWidth);
		this.ActualChunkRow = (int) Math.floor(p.getPositionY() / this.ChunkHeight);
	
		
		loadData();
		
		sendChunk(c.getChannel(),  c.getAddress(),  c.getSequence());
		


	}
	
	public void update(Controls control, float deltaTime) {

		this.deltaSum += deltaTime;
		
		if(deltaSum > 10) {
			
			if(entites.get(this.ActualChunkCol + "_" + this.ActualChunkRow) != null) {
				
				entites.get(this.ActualChunkCol + "_" + this.ActualChunkRow).add(new Slime(0, 0));
				
				
			}
			
			this.deltaSum = 0;
			
		}
	
		
		this.ActualChunkCol = (int) Math.floor(p.getPositionX() / this.ChunkWidth);
		this.ActualChunkRow = (int) Math.floor(p.getPositionY() / this.ChunkHeight);
		
		
		int tempRow = Math.abs( Math.abs(this.ActualChunkCol) - Math.abs(this.LastChunkCol)); 
		int tempCol = Math.abs( Math.abs(this.ActualChunkRow) - Math.abs(this.LastChunkRow));
		
		if(tempRow == 1 || tempCol == 1) {
			
	
			
        	if(this.ActualChunkRow > this.LastChunkRow) {
        		
        		this.positionOnPreRow += 1;
        	}
        	else if(this.ActualChunkRow < this.LastChunkRow) {
        		
        		this.positionOnPreRow -= 1;
        		
        	}
        	
        	if(this.ActualChunkCol > this.LastChunkCol) {
        		
        		this.positionOnPreCol  += 1;
        	}
        	else if(this.ActualChunkCol < this.LastChunkCol){
        		
        		this.positionOnPreCol -= 1;
        		
        	}
			
			this.LastChunkCol = this.ActualChunkCol;
			this.LastChunkRow = this.ActualChunkRow;
			

		
    		this.needToSend = true;
        	
        	executor.submit(() -> {
        		
        		saveChunk();
        		loadData();
            	
        		
        	});
		
        	
  
		}
	
		if(entites.get(this.ActualChunkCol + "_" + this.ActualChunkRow) != null) {
			
			for(Slime s : entites.get(this.ActualChunkCol + "_" + this.ActualChunkRow)) {
				
				s.update(players.get(this.ActualChunkCol + "_" + this.ActualChunkRow));
				
			}
		}
		
		
		for(Map.Entry<String, Map<String, WorldAssets[][]>> entry : layers.entrySet()) {
			
			WorldAssets[][] asset = entry.getValue().get(this.ActualChunkCol + "_" + this.ActualChunkRow);
			
			for(int i = 0; i < this.rowsOnRender; i++) {
				
				for(int j = 0; j < this.colsOnRender; j++) {
					
					if(asset[i][j] != null) {
						
						asset[i][j].update(deltaTime, this);
						
						if(asset[i][j] != null && asset[i][j].isUpdated()) {

				    		this.needToSend = true;

				           	executor.submit(() -> {
				        		
				            	saveChunk();
				        		
				        	});
							
						}
						
						if(asset[i][j] == null) {
				    		this.needToSend = true;

				           	executor.submit(() -> {
				        		
				            	saveChunk();
				        		
				        	});
						}
						
						
					}
		
		
				}	
				
			}

			
			
		}
		
		
		


		
		this.p.UpdateInventory(this, control, c, deltaTime);
    	
    	
    	ConcurrentLinkedQueue<Item> item = items.get(this.ActualChunkCol + "_" + this.ActualChunkRow);
    	List<Item> toDelete = new ArrayList<>();
    	
  
		
    	for(Item it : item) {
    	
    		if(Math.abs(p.getCalcualtedPositionX() - it.getPosX()) <= 16 &&  Math.abs(p.getCalcualtedPositionY() - it.getPosY()) <= 16 ) {
    			
    			if(p.addItem(it)) {
    				
    				toDelete.add(it);

    			}
    			
    		}
    		
    		
    	}
    	if(toDelete.size() > 0) {
    	
    		item.removeAll(toDelete);
    		this.needToSend = true;
    
    		
    	}
    


    	if(this.needToSend == true) {
    		
    		sendChunk(c.getChannel(),  c.getAddress(),  c.getSequence());
           	executor.submit(() -> {
        		
            	saveChunk();
        		
        	});
    		this.needToSend = false;
    		
    	}
		
		//System.out.println("LastChunkRow: " + LastChunkRow + " LastCol: " + LastChunkCol + "\n");
	}
	
	public void saveChunk() {
		
	
      	MapDataManager m = new MapDataManager();
      	
      	for(Map.Entry<String, Map<String, WorldAssets[][]>> layer : layers.entrySet()) {
      		
      		String path = "map" + File.separator + layer.getKey() + File.separator + "map";
			path += (this.ActualChunkCol + "_" + this.ActualChunkRow);
			path += ".txt";
			
	
      		m.saveMap(path, layer.getValue().get(this.ActualChunkCol + "_" + this.ActualChunkRow));
      		
      	}
      
	}
	

	public void loadData() {
		
		if(players.get(this.ActualChunkCol + "_" + this.ActualChunkRow) == null) {
			
			players.put(this.ActualChunkCol + "_" + this.ActualChunkRow, new ConcurrentLinkedQueue<>());
			
		}
		players.get(this.ActualChunkCol + "_" + this.ActualChunkRow).add(p);
		
		if(entites.get(this.ActualChunkCol + "_" + this.ActualChunkRow) == null) {
			
			entites.put(this.ActualChunkCol + "_" + this.ActualChunkRow, new ConcurrentLinkedQueue<>());
			
		}
		
		
		WorldAssets[][] preLoadAssetsTemp = new WorldAssets[this.rowsOnRender][this.colsOnRender];
		
		for(Map.Entry<String, Map<String, WorldAssets[][]>> entry : layers.entrySet()) {
			
			for(int i = 0; i < this.defaultPreLoadedChunks; i++) {
				

				for(int j = 0; j < this.defaultPreLoadedChunks; j++) {
					
			    	if(items.get((this.ActualChunkCol + j - 2) + "_" + (this.ActualChunkRow + i - 2)) == null) {
			    		
			    		items.put((this.ActualChunkCol + j - 2) + "_" + (this.ActualChunkRow + i - 2),  new ConcurrentLinkedQueue<>());
			    		
			    	}

					if(!entry.getValue().containsKey((this.ActualChunkCol + j - 2) + "_" + (this.ActualChunkRow + i - 2))){
						
						preLoadAssetsTemp = new WorldAssets[this.rowsOnRender][this.colsOnRender];
						
						MapDataManager map = new MapDataManager();

						String path = "map" + File.separator + entry.getKey() + File.separator + "map";
		
						path += (this.ActualChunkCol + j - 2);
						path += "_";
						path += (this.ActualChunkRow + i - 2);
						path += ".txt";
						
				

						map.loadMap(path);;
						List<WorldAssets> array = map.getData();

						int sum = 0;
						
						for(int y = 0; y < this.rowsOnRender; y++) {
							
							for(int z = 0; z < this.colsOnRender; z++) {
						
								if(array.size() == 0) {
									preLoadAssetsTemp[y][z] = null;
								}
								else if(array.get(sum) == null) {
									
									preLoadAssetsTemp[y][z] = null;
									
								}
								else {
									preLoadAssetsTemp[y][z] = array.get(sum);
									preLoadAssetsTemp[y][z].setRowCol(y, z);

								}
						
								sum++;
			
							}
						}
					
				
						entry.getValue().put((this.ActualChunkCol + j - 2) + "_" + (this.ActualChunkRow + i - 2), preLoadAssetsTemp);
						
					}
					
				}
				
				
			}
			
			
		}
		
		
		
	
	}
	
	
	
	public void sendChunk(Channel channel, InetSocketAddress client, int seq) {
		
		for(Map.Entry<String, Map<String, WorldAssets[][]>> entry : layers.entrySet()) {
			
			for(int i = 0; i < this.defaultLoadedChunks; i++) {
				
				for(int j = 0; j < this.defaultLoadedChunks; j++) {
						
						if(entry.getValue().containsKey((this.ActualChunkCol + j - 1) + "_" + (this.ActualChunkRow + i - 1))) {
							
							WorldAssets[][] loaded = entry.getValue().get((this.ActualChunkCol + j - 1) + "_" + (this.ActualChunkRow + i - 1));
							
							ConcurrentLinkedQueue<Item> item = null;
							
							if(items.get(this.ActualChunkCol + "_" + this.ActualChunkRow) != null) {
								
								item = items.get(this.ActualChunkCol + "_" + this.ActualChunkRow);
								
							}
							
							
							ByteBuf temp = channel.alloc().buffer();
					        
							temp.writeInt(seq);
							temp.writeInt(entry.getKey().hashCode());
							
							temp.writeInt(i); //chunk y
							temp.writeInt(j); // chunk x
							temp.writeInt(this.ActualChunkCol); //chunk y
							temp.writeInt(this.ActualChunkRow); // chunk x
							
							for(int z = 0; z < this.rowsOnRender; z++) {
								
								for(int y = 0; y < this.colsOnRender; y++) {
									
									if(loaded[z][y] != null) {
										
										loaded[z][y].getBytes(temp);
										
									}
									else {
										
										temp.writeInt(0);
										
										temp.writeShort(0);
										
									}
									
									
								}
							}
							
							if(item != null) {
								temp.writeShort(item.size());
								for(Item it : item) {
									
									it.getBytes(temp);
									
								}
								
							}
							else {
								temp.writeShort(0);
							}
					
					
							
							ByteBuf data = channel.alloc().buffer();
							
							data.writeShort((short)temp.readableBytes());
							
							data.writeBytes(temp);
							
							channel.writeAndFlush(new DatagramPacket(data, client));
							
							temp.release();
							
						}
						
				
						
					}
					
					
			}
			
		}
		

	}			
	
	public void  setNeedToSend(boolean i) {
		
		this.needToSend = i;
		
	}
	public int getDefChunks() {
		
		return this.defaultLoadedChunks;
	}
	
	public int getLastChunkRow() {
		
		return this.ActualChunkRow;
		
	}
	
	public int getLastChunkCol() {
		
		return this.ActualChunkCol;
		
	}
	
	public Player getPlayer() {
		
		return this.p;
		
	}
	
	public static void sendSlime(Channel channel, InetSocketAddress client, int seq) {
		
	
		ByteBuf temp = channel.alloc().buffer();
        
		temp.writeInt(seq);
		temp.writeInt(PackageRegister.getId(Slime.class));

		

		boolean empty = true;
		for(Map.Entry<String, ConcurrentLinkedQueue<Slime>> entry : entites.entrySet()) {
			
			for(Slime m : entry.getValue()) {
				
				m.getPosBytes(temp);
				empty = false;
			}
		}
		
		if(empty) {
			
			temp.release();
			return;
		}

		ByteBuf data = channel.alloc().buffer();
		
		data.writeShort((short)temp.readableBytes());
		
		data.writeBytes(temp);
		
		channel.writeAndFlush(new DatagramPacket(data, client));
		
		temp.release();
	
		
	}
	
	public WorldAssets[][] getLayer1(){
		
		if(l1.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow)) != null) {
			
			return l1.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow));
			
		}
		return null;

		
	}
	
	public WorldAssets[][] getLayer2(){
		
		if(l2.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow)) != null) {
			
			return l2.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow));
			
		}
		return null;
		
	}
	
	public ConcurrentLinkedQueue<Slime> getEntities(){
		
		if(entites.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow)) != null) {
			
			return entites.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow));
			
		}
		return null;
		
	}
	
	public ConcurrentLinkedQueue<Item> getItems(){
		
		if(items.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow)) != null) {
			
			return items.get((this.ActualChunkCol) + "_" + (this.ActualChunkRow));
			
		}
		return null;
		
	}
	
	public int getPlayerPosRow() {
		
		return (int)this.p.getCalcualtedPositionY() / 64;
		
	}
	
	public int getPlayerPosCol() {
		
		return (int)this.p.getCalcualtedPositionX() / 64;
		
	}
}
