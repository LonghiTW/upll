package com.upll;

import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class UpllPlugin extends JavaPlugin implements Listener, CommandExecutor {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("upll") != null) {
            getCommand("upll").setExecutor(this);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§c此指令只能由玩家執行。");
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage("§c用法: /upll <座標> [高度]");
            return false;
        }
        executeUpll((Player) sender, args);
        return true;
    }

    @EventHandler
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        if (message.equalsIgnoreCase("//upll") || message.toLowerCase().startsWith("//upll ")) {
            event.setCancelled(true);
            Player player = event.getPlayer();
            String tail = message.length() > 7 ? message.substring(7).trim() : "";
            String[] args = tail.isEmpty() ? new String[0] : tail.split("\\s+");
            if (args.length < 1) {
                player.sendMessage("§c用法: //upll <座標> [高度]");
                return;
            }
            executeUpll(player, args);
        }
    }

    private void executeUpll(Player player, String[] args) {
        String coordinate;
        String height = null;

        if (args.length > 1 && isInteger(args[args.length - 1])) {
            height = args[args.length - 1];
            coordinate = String.join(" ", Arrays.copyOf(args, args.length - 1));
        } else {
            coordinate = String.join(" ", args);
        }

        String tpllCommand = "tpll " + coordinate + (height != null ? " " + height : "");
        player.performCommand(tpllCommand);

        // 使用 performCommand("/up 1") 來執行 FAWE 的 //up 1 命令，
        // 並且延遲一刻讓 tpll 先完成。
        Bukkit.getScheduler().runTaskLater(this, () -> player.performCommand("/up 1"), 1L);
    }

    private boolean isInteger(String value) {
        return value != null && value.matches("-?\\d+");
    }
}
