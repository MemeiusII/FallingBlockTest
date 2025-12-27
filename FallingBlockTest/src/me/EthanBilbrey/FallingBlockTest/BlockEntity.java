package me.EthanBilbrey.FallingBlockTest;


import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;


public class BlockEntity implements Listener
{
	private FallingBlock fblock;
	private Material material;
	private String name;
	private int taskId;
	private boolean isAlive;
	private int ticks;
	private Double health;
	private Player player;
	 
	public BlockEntity() 
	{
		// default
	}
	
	public BlockEntity(Player p, Location loc, Material mat, String name) 
	{
		spawnBlock(p, loc, mat, name);
		p.sendMessage("Block " + name + " has been created");
	}
	
	@EventHandler
	public void onPlayerLeave(PlayerQuitEvent e) 
	{
		if(e.getPlayer().equals(player)) 
		{
			this.isAlive = false;
			if(this.fblock != null) 
			{
				fblock.remove();
				Bukkit.getScheduler().cancelTask(this.taskId);
			}
			
		}
	}
	@EventHandler
	public void onPlayerDeath(PlayerDeathEvent e) 
	{
		if(e.getEntity().equals(this.player)); 
		{
			findNewTarget();
		}
	}
	//if falling block changes to a block, get rid of block and spawn new falling block
	@EventHandler
	public void onBlockChange(EntityChangeBlockEvent e) 
	{
		if(e.getEntity().equals(this.fblock)) 
		{
			e.setCancelled(true);
			this.fblock.remove();
			if(this.isAlive)
			{
				respawnBlock(this.material);
			}
		}
	}
	
	@SuppressWarnings("deprecation")
	public void spawnBlock(Player p, Location blockLocation, Material mat, String n) 
	{
		this.player = p;
		World world = player.getLocation().getWorld();
		this.name = n;
		
		this.fblock = world.spawnFallingBlock(blockLocation, mat, (byte) 0);
		this.fblock.setGravity(false);
		this.fblock.setHurtEntities(false);
		this.fblock.setDropItem(false);
		this.fblock.setCustomName(n);
		
		this.isAlive = true;
		this.material = mat;
		this.health = Double.valueOf(Math.min(Math.max(material.getHardness() * 20.0F, 2.0F), 500.0F));
		this.ticks = 0;
		
		move();
	}
	@SuppressWarnings("deprecation")
	public void respawnBlock(Material mat) 
	{
		if(this.fblock != null) 
		{
			this.material = mat;
			World world = player.getWorld();
			this.fblock = world.spawnFallingBlock(fblock.getLocation(), material, (byte) 0);
			this.fblock.setGravity(false);
			this.fblock.setHurtEntities(false);
			this.fblock.setDropItem(false);
		}
	}
	public void move() 
	{
		if(this.fblock != null) 
		{
			this.taskId = Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(Main.getPlugin(), () -> {
				
				
				Double distance = Math.sqrt(
						((this.player.getLocation().getX() - this.fblock.getLocation().getX()) * (this.player.getLocation().getX() - this.fblock.getLocation().getX())) +
						((this.player.getLocation().getY() - this.fblock.getLocation().getY()) * (this.player.getLocation().getY() - this.fblock.getLocation().getY())) +
						((this.player.getLocation().getZ() - this.fblock.getLocation().getZ()) * (this.player.getLocation().getZ() - this.fblock.getLocation().getZ())));
				if(distance > 2.5) 
				{
					//block used to get stuck if spawned lower than player, this fixes it in every case
					if(this.fblock.getLocation().getY() < this.player.getLocation().getY()) 
					{
						this.fblock.setVelocity(this.player.getEyeLocation().toVector().subtract(this.fblock.getLocation().toVector()).multiply(0.03));
					}
					else if(this.fblock.getLocation().getY() > this.player.getLocation().getY()) 
					{
						this.fblock.setVelocity(this.player.getEyeLocation().toVector().subtract(this.fblock.getLocation().toVector()).multiply(0.03));
					}
					else if(distance < 2.5 && !this.player.isDead())
					{
						Vector direction = this.player.getEyeLocation().toVector().subtract(this.fblock.getLocation().toVector()).multiply(0.03);
						this.fblock.setVelocity(direction);
					}
				}
				else 
				{
					Vector stop = new Vector(0, 0, 0);
					this.fblock.setVelocity(stop);
					attack(5.0, ticks);
				}

				this.ticks++;
				entitySpace();
				if(this.ticks == 100) 
				{
					this.ticks = 0;
				}
				else if(this.ticks % 30 == 0) 
				{
					this.player.sendMessage(name + " reset");
					resetBlock();
				}
			}, 0L, 5L);
		}
	}
	//sometimes falling block disappears so i reset it every 5 seconds in move()
	public void resetBlock() 
	{
		this.fblock.remove();
		respawnBlock(this.material);
	}
	public boolean takeDamage(Double damage) 
	{
		this.health -= damage;
		this.fblock.getWorld().playSound(this.fblock.getLocation(), Sound.ENTITY_GENERIC_HURT, 1.0f, 1.0f);
		this.player.sendMessage(name + " was hit");
		if(health <= 0.0) 
		{
			this.player.sendMessage(this.name + " died");
			this.fblock.getWorld().playSound(this.fblock.getLocation(), Sound.ENTITY_GENERIC_DEATH, 1.0f, 1.0f);
			die();
			return true;
		}
		return false;
	}
	public void die() 
	{
		this.isAlive = false;
		Bukkit.getServer().getScheduler().cancelTask(this.taskId);
		this.fblock.getWorld().playEffect(this.fblock.getLocation(), Effect.SMOKE, 2);
		this.fblock.getWorld().dropItem(this.fblock.getLocation(), new ItemStack(this.fblock.getBlockData().getMaterial()));
		this.fblock.remove();
		
	}
	public void attack(Double damage, int tick) 
	{
		
		if(tick % 5 == 0 && !this.player.isDead()) 
		{
				this.player.damage(damage, this.fblock);
				if(this.player.getHealth() <= 0) 
				{
					String blockName = this.material.name();
					blockName = blockName.replace('_', ' ');
					blockName = blockName.toLowerCase();
					Bukkit.broadcastMessage(this.player.getDisplayName() + " was killed by " + blockName);
				}
		}
	}
	//if falling blocks are too close, move them away from each other
	public void entitySpace() 
	{
		List<Entity> nearbyEntites = this.fblock.getNearbyEntities(0.5, 0.5, 0.5);
		for(Entity entity : nearbyEntites) 
		{
			if(entity instanceof FallingBlock) 
			{
				this.fblock.setVelocity(this.fblock.getLocation().toVector().subtract(entity.getLocation().toVector()).multiply(0.03));
			}
		}
	}
	public void findNewTarget() 
	{
		try 
		{
			List<Entity> nearbyEntities = this.fblock.getNearbyEntities(10.0, 10.0, 10.0);
			if(nearbyEntities != null) 
			{
				for(Entity entity : nearbyEntities) 
				{
					if(entity instanceof Player) 
					{
						setNewTarget((Player) entity);
						break;
					}
				}
			}
		}
		catch(NullPointerException e) 
		{
			//do nothing
		}
	}
	//Change the player that the falling block is going after
	public void setNewTarget(Player player) 
	{
		this.player = player;
	}
	public Location getLocation() 
	{
		return this.fblock.getLocation();
	}
	public Double getHealth() 
	{
		return this.health;
	}
	public String getName() 
	{
		return this.fblock.getCustomName();
	}
	public int getTaskId() 
	{
		return this.taskId;
	}
}
