package me.ZitrZ.org.commands;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import me.ZitrZ.org.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class StartSupplyDropCommand implements CommandExecutor {
	
	//Command format: /startSupplyDrop <x> <z> <dx> <dz> <time> <supply_chest_id>
	
	public StartSupplyDropCommand() {
		// TODO Auto-generated constructor stub
	}

	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
			@NotNull String[] args) {
		
		if (command.getName().equalsIgnoreCase("startSupplyDrop")) {
			
			if (!(sender instanceof Player)) {
				sender.sendMessage("§cThis command is for players only!");
				return false;
			}
			
			Player p = (Player) sender;
			
			if (!p.isOp()) {
				p.sendMessage("§cYou dont have permissions to use that command!");
				return false;
			}
			
			if (args.length < 6 || !isN(args[0]) || !isN(args[1]) || !isN(args[2]) || !isN(args[3]) || !isN(args[4])) {
				p.sendMessage("§cProper usage of command: /startSupplyDrop <x> <z> <dx> <dz> <time (s)> <supply_chest_id>");
				return false;
			}
			
			File f = new File("plugins/trialPlugin/supplyDrops.yml");
			YamlConfiguration yamlFile = YamlConfiguration.loadConfiguration(f);
			
			if (yamlFile.get(args[5]) == null) {
				p.sendMessage("§cThere is no supply drop with that id!");
				return false;
			}
			
			int x = Integer.parseInt(args[0]);
			int dx = Integer.parseInt(args[2]);
			int z = Integer.parseInt(args[1]);
			int dz = Integer.parseInt(args[3]);
			
			List<?> itemsEntry = yamlFile.getList(args[5]);
			List<ItemStack> items = new ArrayList<>();

			for (Object entry : itemsEntry) {
				if (entry instanceof ItemStack) {
					items.add((ItemStack) entry);
				}
			}
			
			createChestWithItems(getRandomGroundBlock(p.getWorld(), x, z, dx, dz).getLocation(), items, Integer.parseInt(args[4]));
			
			return true;
		}
		
		return false;
	}
	
	private void createChestWithItems(Location location, List<ItemStack> items, int time) {
	    Block block = location.getBlock();
	    block.setType(Material.CHEST);

	    Chest chest = (Chest) block.getState();
	    chest.customName(Component.text("Supply drop").color(NamedTextColor.GREEN));
	    
			
	    chest.update();
				
	    Inventory inv = chest.getInventory();
	    
	    List<Integer> slots = new ArrayList<>();
	    for (int i = 0; i < inv.getSize(); i++) {
	        slots.add(i);
	    }
	    Collections.shuffle(slots);

	    int max = Math.min(items.size(), slots.size());
	    for (int i = 0; i < max; i++) {
	        ItemStack item = items.get(i);
	        if (item != null && !item.getType().isAir()) {
	            inv.setItem(slots.get(i), item.clone());
	        }
	    }
	    
	    Location effectLocation = location.clone().add(new Vector(0.5, 0.5, 0.5));
	    Location armorLocation = location.clone().add(new Vector(0.5, 1, 0.5));
	    
	    int hours   = time / 3600;
	    int minutes = time % 3600 / 60;
	    int secondsF = time % 60;
	    
	    String timeF = (hours > 0 ? hours + "h " : "") + (minutes > 0 ? minutes + "m " : "") + secondsF + "s";
	    
	    String startText = Main.plugin.getConfig().getString("message_start_supply")
	    		.replace("{x}", location.getBlockX() + "")
	    		.replace("{y}", location.getBlockY() + "")
	    		.replace("{z}", location.getBlockZ() + "")
	    		.replace("{world}", location.getWorld().getName())
	    		.replace("{time}", timeF);
	    
	    Bukkit.broadcast(Component.text(startText));
	    
	    new BukkitRunnable() {
			
	    	int seconds = time * 20;
	    	
			@Override
			public void run() {
				if (seconds % 20 == 0) {
				    ArmorStand text = (ArmorStand) location.getWorld().spawnEntity(armorLocation, EntityType.ARMOR_STAND);
				    int hours   = seconds / (20 * 3600);
				    int minutes = (seconds % (20 * 3600)) / (20 * 60);
				    int secondsF = (seconds % (20 * 60)) / 20;
				    
				    String finalTime = (hours > 0 ? "§c" + hours + "h " : "") + (minutes > 0 ? "§c" + minutes + "m " : "") + "§c" + secondsF + "s";
				    
				    text.customName(Component.text(finalTime).decorate(TextDecoration.BOLD));
	
				    text.setGravity(false);
				    text.setInvulnerable(true);
				    text.setVisible(false);
				    text.setCustomNameVisible(true);
				    text.setMarker(true);
				    
				    new BukkitRunnable() {
						@Override
						public void run() {
							if (!text.isDead()) {
								text.remove();
							}
							
						}
					}.runTaskLater(Main.plugin, 20);
				}
				
				if (seconds % 10 == 0) {
					location.getWorld().spawnParticle(Particle.FLAME, effectLocation, 8, 0.2, 0.2, 0.2, 0.05);
					location.getWorld().spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, effectLocation, 1, 0, 0.5, 0, 0.0025);
					
				}
				seconds -= 1;
				if (seconds == 0) {
					String endText = Main.plugin.getConfig().getString("massgae_end_supply");
				    Bukkit.broadcast(Component.text(endText));
				    
					location.getBlock().setType(Material.AIR);
					cancel();
				}
			}
		}.runTaskTimer(Main.plugin, 0, 1);
		
	}
	
	private Block getRandomGroundBlock(World world, int x, int z, int dx, int dz) {
	    int minX = Math.min(x, dx);
	    int maxX = Math.max(x, dx);
	    int minZ = Math.min(z, dz);
	    int maxZ = Math.max(z, dz);

	    int randomX = ThreadLocalRandom.current().nextInt(minX, maxX + 1);
	    int randomZ = ThreadLocalRandom.current().nextInt(minZ, maxZ + 1);

	    int y = world.getHighestBlockYAt(randomX, randomZ);

	    return world.getBlockAt(randomX, y + 1, randomZ);
	}
	
	private boolean isN(String s) {
		try {
			Integer.parseInt(s);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}
	
}
