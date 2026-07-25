package me.ZitrZ.org;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import me.ZitrZ.org.commands.AddSupplyDropCommand;
import me.ZitrZ.org.commands.StartSupplyDropCommand;
import me.ZitrZ.org.commands.StartSupplyDropTabCompleter;

public class Main extends JavaPlugin {
	
	public static Main plugin;
	
	public void onEnable() {
		
		saveDefaultConfig();
		
		plugin = this;
		
		getCommand("addSupplyDrop").setExecutor(new AddSupplyDropCommand());
		getCommand("startSupplyDrop").setExecutor(new StartSupplyDropCommand());
		
		getCommand("startSupplyDrop").setTabCompleter(new StartSupplyDropTabCompleter());
		
		Bukkit.getConsoleSender().sendMessage("Trial plugin successfully enabled.");
	}

}
