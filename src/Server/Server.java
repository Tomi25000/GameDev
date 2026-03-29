package Server;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.DatagramPacket;
import io.netty.channel.socket.nio.NioDatagramChannel;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import ChunkManager.ChunkManager;
import Controls.Controls;
import Entities.Entity;
import Entities.Player;
import Inventory.Inventory;
import Items.Item;
import Package.PackageRegister;

public class Server {

    private Channel ch;
    
    private  UdpHandler udp = new UdpHandler();
    
    private final int port = 25566;
    
    public Server() {
    	
    	PackageRegister.loadAllData();
    	Controls.Init();
    	Entity.Init();
    	Inventory.Init();
    	Item.Init();

    }

    public void run() throws InterruptedException {
    	
        NioEventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap b = new Bootstrap();
            b.group(group)
             .channel(NioDatagramChannel.class)
             .option(ChannelOption.SO_BROADCAST, false)
             .handler(udp);

            ch = b.bind(port).sync().channel();
            udp.setChannel(ch);
            System.out.println("UDP server running on port " + port);
            
            
            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(() -> {
            	
                
            	udp.update(ch);
                udp.sendData(ch);
    
                
            }, 0, 50, TimeUnit.MILLISECONDS);
            

            ch.closeFuture().await();
        } finally {
            group.shutdownGracefully();
        }
        
        

    }


}

class UdpHandler extends SimpleChannelInboundHandler<DatagramPacket> {
	
    private static Map<UUID, Client> onliClient = new ConcurrentHashMap<>();
    
    private static Map<UUID, Queue<ByteBuf>> playerQueue = new ConcurrentHashMap<>();
	
    private InetSocketAddress sender;
    
    private Channel ch;
    
    public UdpHandler() {
    	; 
    	
    }
    
    public void setChannel(Channel ch) {
    	
    	this.ch = ch;
    	
    }
    
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket packet) {
    	
        sender = packet.sender();
        
        ByteBuf buf = packet.content();
        
        short len = buf.readShort();
   
        if(buf.readableBytes() == len) {
        	 
        	 int arrivedSequence = buf.readInt();
        	 long uuidLeast = buf.readLong();
             long uuidMost = buf.readLong();
             
             UUID uuid = new UUID(uuidLeast, uuidMost);
        		 
             long now = System.currentTimeMillis();
   
             
             if(onliClient.containsKey(uuid) && arrivedSequence > onliClient.get(uuid).getArrivedSequence()) {
                 
            	 buf.retain();
           
            	 playerQueue.get(uuid).add(buf);
             	
             	 onliClient.get(uuid).setlastSeen(now);
             	 
             	 onliClient.get(uuid).updateSequence();
             	 
             	
             }
             else {
             	
            	playerQueue.computeIfAbsent(uuid, k -> new ConcurrentLinkedQueue<>());
            	 
             	onliClient.put(uuid, new Client(sender, "alap", this.ch));
             	
                onliClient.get(uuid).setlastSeen(now);
                
             }     


        	
        }
       

    }
    public void sendData(Channel ctx) {
    		

    	  ByteBuf temp = ctx.alloc().buffer();
    	  	
    	    temp.writeInt(PackageRegister.getId(Player.class));
    	    temp.writeInt(onliClient.size());


    	    for (Map.Entry<UUID, Client> ids : onliClient.entrySet()) {
    	        temp.writeLong(ids.getKey().getMostSignificantBits());
    	        temp.writeLong(ids.getKey().getLeastSignificantBits());
    	        ids.getValue().getPlayer().getPosBytes(temp);
    	    }

    	    for (Map.Entry<UUID, Client> ids : onliClient.entrySet()) {
    	    	//  System.out.println(ids.getKey());
    	        ByteBuf packet = ctx.alloc().buffer();
    	        ByteBuf copy = temp.copy();

    	        packet.writeShort(copy.readableBytes() + Integer.BYTES);
    	        packet.writeInt(ids.getValue().getSequence());
    	        packet.writeBytes(copy);

    	        ctx.writeAndFlush(new DatagramPacket(packet, ids.getValue().getAddress()));

    	        copy.release();
    	        
    	        ChunkManager.sendSlime(ids.getValue().getChannel(),ids.getValue().getAddress(), ids.getValue().getSequence());
    	    }

    	    temp.release();
    	    
    	    
    	
    }
    
    
    public void update(Channel ch) {
 
	    	
    	UUID delete = null;
    	
   	    for (Map.Entry<UUID, Client> uuids : onliClient.entrySet()) {
   	    	
   	    	if(System.currentTimeMillis() - uuids.getValue().getLastSeen() > 1000) {
   	    		
   	    		delete = uuids.getKey();
   	    		
   	    		System.out.println("deleted player");
   	    		
   	    		break;
   	    	}
   	    	
   	    	long now = System.currentTimeMillis();
   	    	
            float deltaTime = (now - uuids.getValue().getLastUpdat()) / 1000f; 
            
            uuids.getValue().setLastUpdat(now);
    		
            ByteBuf data;
            
            int inputCount =  playerQueue.get(uuids.getKey()).size();
            
            uuids.getValue().resetAfterSentData();
            
            while((data = playerQueue.get(uuids.getKey()).poll()) != null){
          
            	
            	uuids.getValue().updateControl(data);
            	
        		data.release();
            	
        	  	uuids.getValue().update(deltaTime / inputCount, ch);
            }

      
	    	
   	    }
   	    
   	    if(delete != null) {
   	    	
   	    	onliClient.remove(delete);
   	    	playerQueue.remove(delete);
   	    }
   
    }
    
    public static void main(String[] args) throws InterruptedException {
    	
        new Server().run();
        
    }
}



