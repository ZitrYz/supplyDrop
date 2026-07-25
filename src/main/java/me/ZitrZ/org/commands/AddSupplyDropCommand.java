package me.ZitrZ.org.commands;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.jetbrains.annotations.NotNull;

public class AddSupplyDropCommand implements CommandExecutor {
	
	//Command format: /addSupplyDrop <id>
	
	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
			@NotNull String[] args) {
		
		if (command.getName().equalsIgnoreCase("addSupplyDrop")) {
			
			if (!(sender instanceof Player)) {
				sender.sendMessage("§cThis command is for players only!");
				return false;
			}
			
			Player p = (Player) sender;
			
			if (!sender.isOp()) {
				p.sendMessage("§cYou dont have permissions to use that command!");
				return false;
			}
			
			if (args.length < 1) {
				p.sendMessage("§cProper usage of command: /addSupplyDrop <id>");
				return false;
			}
			
			File f = new File("plugins/trialPlugin/supplyDrops.yml");
			YamlConfiguration yamlFile = YamlConfiguration.loadConfiguration(f);
			
			if (yamlFile.get(args[0]) != null) {
				p.sendMessage("§cThere is already a supply drop with that id!");
				return false;
			}
			
			List<ItemStack> items = getContainerContents(p.getInventory().getItemInMainHand());
			
			if (items.isEmpty()) {
				p.sendMessage("§cYou need to hold a chest containing supply drop loot!");
				return false;
			}
			
			yamlFile.set(args[0], items);
			
			try {
				yamlFile.save(f);
				p.sendMessage("§aSuccessfully added new supply drop with id: " + args[0] + "!");
				return true;
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
		return false;
	}
	
	private List<ItemStack> getContainerContents(ItemStack item) {
	    List<ItemStack> items = new ArrayList<>();

	    if (item == null) {
	        return items;
	    }

	    if (!(item.getItemMeta() instanceof BlockStateMeta)) {
	        return items;
	    }
	    
	    BlockStateMeta meta = (BlockStateMeta) item.getItemMeta();
	    
	    BlockState state = meta.getBlockState();

	    if (state instanceof Chest) {
	    	Chest chest = (Chest) state;
	    	
	        for (ItemStack stack : chest.getBlockInventory().getContents()) {
	            if (stack != null) {
	                items.add(stack.clone());
	            }
	        }
	    }

	    return items;
	}
	
}
