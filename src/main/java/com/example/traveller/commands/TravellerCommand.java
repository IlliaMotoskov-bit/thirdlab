package com.example.traveller.commands;

import com.example.traveller.TravellerPlugin;
import com.example.traveller.model.BiomeEntry;
import com.example.traveller.model.PlayerProgress;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public class TravellerCommand implements CommandExecutor, TabCompleter {

    private final TravellerPlugin plugin;

    public TravellerCommand(TravellerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) { sendHelp(sender, label); return true; }

        switch (args[0].toLowerCase()) {
            case "progress", "p" -> handleProgress(sender, args);
            case "biomes", "b"   -> handleBiomes(sender, args);
            case "top", "t"      -> handleTop(sender, args);
            case "reload", "r"   -> handleReload(sender);
            default -> sendHelp(sender, label);
        }
        return true;
    }


    private void handleProgress(CommandSender sender, String[] args) {
        if (!sender.hasPermission("traveller.use")) { noPerms(sender); return; }

        Player target = resolvePlayer(sender, args, 1);
        if (target == null) return;

        PlayerProgress progress = plugin.getDataManager().getOrCreate(target);
        int visited = progress.getVisitedCount();
        int total   = plugin.getBiomeManager().getTotalCount();
        int percent = total == 0 ? 0 : (int) ((visited * 100.0) / total);

        String header = msg("progress-header").replace("{player}", target.getName());
        sender.sendMessage(header);
        sender.sendMessage(msg("progress-visited")
                .replace("{visited}", String.valueOf(visited))
                .replace("{total}",   String.valueOf(total)));
        sender.sendMessage(msg("progress-percent")
                .replace("{percent}", String.valueOf(percent)));

        sender.sendMessage(buildProgressBar(visited, total));
        sender.sendMessage(msg("progress-footer"));
    }


    private void handleBiomes(CommandSender sender, String[] args) {
        if (!sender.hasPermission("traveller.use")) { noPerms(sender); return; }

        Player target = resolvePlayer(sender, args, 1);
        if (target == null) return;

        PlayerProgress progress = plugin.getDataManager().getOrCreate(target);

        sender.sendMessage(msg("biomes-header"));
        for (BiomeEntry entry : plugin.getBiomeManager().getAllEntries()) {
            boolean visited = progress.hasVisited(entry.getBiomeKey());
            String template = visited ? msg("biome-visited") : msg("biome-not-visited");
            sender.sendMessage(template.replace("{name}", entry.getDisplayName()));
        }
        sender.sendMessage(msg("progress-footer"));
    }

    private void handleTop(CommandSender sender, String[] args) {
        if (!sender.hasPermission("traveller.use")) { noPerms(sender); return; }

        int limit = 10;
        if (args.length >= 2) {
            try { limit = Math.min(50, Math.max(1, Integer.parseInt(args[1]))); }
            catch (NumberFormatException e) {
                sender.sendMessage("Укажите число от 1 до 50.");
                return;
            }
        }

        sender.sendMessage(msg("top-header"));
        List<PlayerProgress> top = plugin.getDataManager().getTopPlayers(limit);
        if (top.isEmpty()) { sender.sendMessage("Пока нет данных."); return; }

        for (int i = 0; i < top.size(); i++) {
            PlayerProgress p = top.get(i);
            sender.sendMessage(msg("top-entry")
                    .replace("{pos}",    String.valueOf(i + 1))
                    .replace("{player}", p.getPlayerName())
                    .replace("{count}",  String.valueOf(p.getVisitedCount())));
        }
    }


    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("traveller.admin")) { noPerms(sender); return; }
        plugin.reload();
        sender.sendMessage(msg("reload-success"));
    }
    private String buildProgressBar(int visited, int total) {
        int bars = 20;
        int filled = total == 0 ? 0 : (int) ((visited * bars) / (double) total);
        StringBuilder sb = new StringBuilder("");
        for (int i = 0; i < bars; i++) {
            sb.append(i < filled ? "" : "");
        }
        sb.append("");
        return sb.toString();
    }

    private Player resolvePlayer(CommandSender sender, String[] args, int index) {
        if (args.length > index) {
            Player t = Bukkit.getPlayer(args[index]);
            if (t == null) { sender.sendMessage("Игрок " + args[index] + " не найден."); return null; }
            return t;
        }
        if (sender instanceof Player p) return p;
        sender.sendMessage("Укажите имя игрока.");
        return null;
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage("    Traveller  Команды    ");
        sender.sendMessage("e/" + label + " progress [игрок] — прогресс исследования");
        sender.sendMessage("e/" + label + " biomes [игрок] — список биомов");
        sender.sendMessage("e/" + label + " top [кол-во] — топ игроков");
        sender.sendMessage("e/" + label + " reload — перезагрузить конфиг");
    }

    private void noPerms(CommandSender sender) {
        sender.sendMessage(msg("no-permission"));
    }

    private String msg(String key) {
        return plugin.getConfig()
                .getString("messages." + key, "Сообщение не найдено: " + key)
                .replace("&", "§");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("progress", "biomes", "top", "reload", "help"), args[0]);
        }
        if (args.length == 2 && List.of("progress", "biomes").contains(args[0].toLowerCase())) {
            List<String> names = new ArrayList<>();
            Bukkit.getOnlinePlayers().forEach(p -> names.add(p.getName()));
            return filter(names, args[1]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> opts, String prefix) {
        List<String> result = new ArrayList<>();
        for (String o : opts) if (o.toLowerCase().startsWith(prefix.toLowerCase())) result.add(o);
        return result;
    }
}
