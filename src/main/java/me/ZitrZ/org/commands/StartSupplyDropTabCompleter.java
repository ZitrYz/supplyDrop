package me.ZitrZ.org.commands;

import java.io.File;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StartSupplyDropTabCompleter implements TabCompleter {

	public StartSupplyDropTabCompleter() {
		// TODO Auto-generated constructor stub
	}

	@Override
	public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
			@NotNull String label, @NotNull String @NotNull [] args) {
		
		if (command.getName().equalsIgnoreCase("startSupplyDrop")) {
			
			if (args.length == 6) {
				
				File f = new File("plugins/trialPlugin/supplyDrops.yml");
				YamlConfiguration yamlFile = YamlConfiguration.loadConfiguration(f);
				
				return yamlFile.getKeys(false).stream().toList();
			}
			
		}
		
		return null;
	}

}
