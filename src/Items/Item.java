package Items;



import java.io.File;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.google.gson.reflect.TypeToken;

import AssetManager.JsonLoader;
import ChunkManager.ChunkManager;
import Entities.Entity;
import Entities.Player;
import Entities.Slime;
import Package.PackageRegister;
import WorldAssets.WorldAssets;
import io.netty.buffer.ByteBuf;

abstract public class Item {
	
	protected int posX;
	protected int posY;
	
	
	protected static Map<String, Integer> textureId;
	
	public static void Init() {
		
		Type type = new TypeToken<Map<String, Integer>>(){}.getType();
		
		textureId = JsonLoader.loadMapWithTwoAtributes("Datas" + File.separator + "Items" + File.separator + "Ids.json", type);
	}

	
	public Item() {
		

	}
	
	public Item(int x, int y) {
		
		this.posX = x;
		this.posY = y;

	}
	
	public void use(Entity e, ChunkManager c) {
		
		
		
	}
	
	
	public void getBytes(ByteBuf b) {
		
		b.writeInt(PackageRegister.getId(this.getClass()));
		b.writeInt(this.posX);
		b.writeInt(this.posY);
			
		
	}
	

	
	
	public void update() {

	}
	
	public int getPosX() {
		
		return this.posX;
		
	}
	
	public int getPosY() {
		
		return this.posY;
		
	}
}
