package WorldAssets;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import ChunkManager.ChunkManager;
import Hitbox.HitBox;
import Items.Item;
import Package.PackageRegister;
import io.netty.buffer.ByteBuf;


public class WorldAssets{
	
	protected static Map<Integer, Map<Integer, HitBox>> HitBoxes;
	
	protected static int IDCOUNTER = 0;
	
	protected int id;
	
	protected short state;
	
	protected float animCounter;
	
	protected int maxAnimCounter;
	
	protected float deltaTimeSum;
	
	protected static int defTileSize = 64;
	
	protected boolean updated = false;
	
	protected int maxState;
	
	protected int row;
	
	protected int col;
	
	public static void Init() {
		 

	    //Type type = new TypeToken<Map<String, Map<Integer, HitBox>>>() {}.getType();
	     
	    // HitBoxes = JsonLoader.loadMapWithThreeAtributs("Datas" + File.separator + "Mapdatas" + File.separator + "HitBoxes.json", type);
	       

	}
	
	public WorldAssets(int state) {
		
		this.state = (short)state;
		
		this.id = IDCOUNTER;
		
		IDCOUNTER++;
		
		
	}
	
	public void getBytes(ByteBuf b) {
		
		b.writeInt(PackageRegister.getId(this.getClass()));
		
		b.writeShort(this.state);
		
		
		
	}
	
	public int getState() {
		
		return this.state;
	}
	
	public void setRowCol(int i, int j) {
		
		this.row = i;
		this.col = j;
	}
	
	
	public void update(float deltaTime, ChunkManager c) {
		
;
		
		
	}
	
	public boolean isUpdated() {
		
		if(this.updated == true) {
			
			this.updated = false;
			
			return true;
			
		}
		return false;
		
	}
	
	public void useAxe(ChunkManager c) {}
	
	public void useHoe(ChunkManager c) {}
	
	public void useCan(ChunkManager c) {}
	
	public void plantWheatSeed(ChunkManager c) {}
	
	public void plantPearlSapling(ChunkManager c) {}

	
	
}



