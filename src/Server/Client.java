package Server;

import java.io.File;
import java.net.InetSocketAddress;

import ChunkManager.ChunkManager;
import Controls.Controls;
import Entities.Player;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;

public class Client {
	
	private InetSocketAddress clientAddress;
	
	transient private long lastInputStamp = System.currentTimeMillis();
	transient private long actualInputStamp = System.currentTimeMillis();
	
	transient private long lastUpdate = System.currentTimeMillis();
	transient private long lastSeen = System.currentTimeMillis();
	
	private int lastSentSequence;
	private int lastArrivedSequence;
	
	private Controls control = new Controls();
	
	ChunkManager chunk;
	ChunkManager layer2;
	
	private Channel channel;
	
	Player p = new Player(0, 0);
	
	public Client(InetSocketAddress clientAddres, String name, Channel channel) {
		

		this.clientAddress = clientAddres;
		this.channel = channel;
		
	    chunk = new ChunkManager(p, this);
	
	}
	
	public Channel getChannel() {
		
		return this.channel;
		
		
	}
	public void updateControl(ByteBuf data) {
		
		this.control.update(data);

		
		
	}
	
	public void update(float deltTime, Channel ch) {
	
		this.p.update(control, deltTime);
		
		this.chunk.update(control, deltTime);
		
	//	this.layer2.update(control, deltTime, ch, clientAddress, lastSentSequence, this);

	}
	
	public void updateSequence() {
		
		lastSentSequence++;
		
		
	}
	
	public int getSequence() {
		
		int temp =  lastSentSequence;
		
		lastSentSequence++;
		
		return temp;

		
	}
	
	public int setArrivedSequence() {
		
		return this.lastArrivedSequence;
		
	}
	
	public int getArrivedSequence() {
		
		return this.lastArrivedSequence;
		
	}
	
	
	public InetSocketAddress getAddress() {
		
		return this.clientAddress;
		
	}
	
	public void setlastSeen(long i) {
		
		this.lastSeen = i;
		
	}
	
	
	public long getLastSeen() {
		
		return this.lastSeen;
		
	}
	
	
	public long getLastUpdat() {
		
		
		return this.lastUpdate;
	}
	
	public void setLastUpdat(long i) {
		
		
		this.lastUpdate = i;
	}
	
	public void setStamp(long time) {
		
		this.lastInputStamp = this.actualInputStamp;
		this.actualInputStamp = time;
		
		
	}
	
	public  Player getPlayer() {
		
		return this.p;
		
	}
	public void resetAfterSentData() {
		
		this.p.resetInteractTexture();
		
	}

}
