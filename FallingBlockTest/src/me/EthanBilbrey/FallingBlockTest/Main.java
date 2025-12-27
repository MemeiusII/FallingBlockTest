package me.EthanBilbrey.FallingBlockTest;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin implements Listener
{
	public static Set<BlockEntity> attackingBlocks;
	public static int num = 0;
	
	private static Main plugin;
	@Override
	public void onEnable() 
	{
		plugin = this;
		attackingBlocks = new HashSet<>();
		getServer().getPluginManager().registerEvents(new BlockEntity(), this);
		getServer().getPluginManager().registerEvents(this, this);
	}
	@Override
	public void onDisable() 
	{
		
	}
	public static Main getPlugin() 
	{
		return plugin;
	}
	
	@EventHandler
	public static void onPlayerInteract(PlayerInteractEvent e) 
	{
		
		
		if(e.getAction().equals(Action.LEFT_CLICK_BLOCK)) 
		{
			num++;
			attackingBlocks.add(new BlockEntity(e.getPlayer(), e.getClickedBlock().getLocation(), e.getClickedBlock().getType(), "Ginger " + String.valueOf(num)));
			e.getClickedBlock().setType(Material.AIR);
		}
		else if(e.getAction().equals(Action.LEFT_CLICK_AIR)) 
		{
			Iterator<BlockEntity> iterator = attackingBlocks.iterator();
			while(iterator.hasNext())
			{
				BlockEntity block = (BlockEntity) iterator.next();
				//if player is facing block and is less than 10 blocks away, register a hit on the block
				Location attackLocation = e.getPlayer().getLocation().add(e.getPlayer().getLocation().getDirection().normalize().multiply(2));
				Location blockLocation = block.getLocation();
				
				String log = "block: " + block.getName() + "\n"; 
				log += "distanceSquared: " + blockLocation.distanceSquared(attackLocation) + "\n";
				log += "blockHealth: " + block.getHealth() + "\n";
				log += "taskId: " + block.getTaskId() + "\n";
				Bukkit.getServer().getLogger().log(Level.INFO, log);
				
				if(blockLocation.distanceSquared(attackLocation) < 10.0D && block.getHealth() > 0.0) 
				{
					e.getPlayer().sendMessage("IM HIT!");
					block.setNewTarget(e.getPlayer());
					boolean isDead = block.takeDamage(1.0);
					if(isDead) 
					{
						iterator.remove();
						attackingBlocks.remove(block);
					}
					break;
				}
			}
		}
	}
}
