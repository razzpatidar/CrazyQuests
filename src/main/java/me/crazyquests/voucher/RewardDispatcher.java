package me.crazyquests.voucher;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.objects.CEBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.Category;
import com.badbones69.crazyenchantments.paper.api.utils.NumberUtils;
import me.crazyquests.CrazyQuestsPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public final class RewardDispatcher {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private static final Random RNG = new Random();

    private final CrazyQuestsPlugin plugin;
    private final boolean ceAvailable;

    public RewardDispatcher(@NonNull CrazyQuestsPlugin plugin) {
        this.plugin = plugin;
        this.ceAvailable = plugin.getServer().getPluginManager().isPluginEnabled("CrazyEnchantments");
    }

    public void dispatch(Player player, VoucherRarity rarity) {
        if (!ceAvailable) {
            fallback(player, rarity);
            return;
        }

        try {
            CrazyManager cm = JavaPlugin.getPlugin(CrazyEnchantments.class).getStarter().getCrazyManager();
            List<CEnchantment> pool = buildPool(cm.getRegisteredEnchantments(), rarity);

            if (pool.isEmpty()) {
                fallback(player, rarity);
                return;
            }

            CEnchantment enchant = pool.get(RNG.nextInt(pool.size()));
            int level = pickLevel(enchant, rarity);

            ItemStack held = player.getInventory().getItemInMainHand();
            if (!plugin.getVoucherConfig().giveAsBook() && held != null && !held.getType().isAir()) {
                ItemStack result = cm.addEnchantment(held, enchant, level);
                player.getInventory().setItemInMainHand(result);
                String msg = plugin.getMessagesConfig().enchantmentApplied()
                        .replace("{prefix}", plugin.getMessagesConfig().prefix())
                        .replace("{enchantment}", enchant.getCustomName())
                        .replace("{level}", NumberUtils.convertLevelString(level));
                player.sendMessage(MM.deserialize(msg));
            } else {
                ItemStack built = new CEBook(enchant, level, 1).buildBook();
                player.getInventory().addItem(built).values()
                        .forEach(overflow -> player.getWorld().dropItem(player.getLocation(), overflow));
                String msg = plugin.getMessagesConfig().enchantmentReceived()
                        .replace("{prefix}", plugin.getMessagesConfig().prefix())
                        .replace("{enchantment}", enchant.getCustomName())
                        .replace("{level}", NumberUtils.convertLevelString(level));
                player.sendMessage(MM.deserialize(msg));
            }

        } catch (Exception ex) {
            plugin.getLogger().warning("RewardDispatcher failed for " + player.getName() + ": " + ex.getMessage());
            fallback(player, rarity);
        }
    }

    private List<CEnchantment> buildPool(@NonNull List<CEnchantment> all, VoucherRarity rarity) {
        int threshold = switch (rarity) {
            case COMMON -> plugin.getVoucherConfig().commonCeThreshold();
            case UNCOMMON -> plugin.getVoucherConfig().uncommonCeThreshold();
            case RARE -> plugin.getVoucherConfig().rareCeThreshold();
            case EPIC -> plugin.getVoucherConfig().epicCeThreshold();
            case LEGENDARY -> plugin.getVoucherConfig().legendaryCeThreshold();
        };

        return all.stream()
                .filter(CEnchantment::isActivated)
                .filter(e -> !e.getCategories().isEmpty())
                .filter(e -> {
                    int highest = e.getCategories().stream()
                            .mapToInt(Category::getRarity)
                            .max()
                            .orElse(0);
                    if (rarity == VoucherRarity.LEGENDARY) {
                        return highest >= threshold;
                    } else {
                        return highest == threshold;
                    }
                })
                .collect(Collectors.toList());
    }

    private int pickLevel(@NonNull CEnchantment enchant, @NonNull VoucherRarity rarity) {
        int min = switch (rarity) {
            case COMMON -> plugin.getVoucherConfig().commonMinLevel();
            case UNCOMMON -> plugin.getVoucherConfig().uncommonMinLevel();
            case RARE -> plugin.getVoucherConfig().rareMinLevel();
            case EPIC -> plugin.getVoucherConfig().epicMinLevel();
            case LEGENDARY -> plugin.getVoucherConfig().legendaryMinLevel();
        };
        int max = switch (rarity) {
            case COMMON -> plugin.getVoucherConfig().commonMaxLevel();
            case UNCOMMON -> plugin.getVoucherConfig().uncommonMaxLevel();
            case RARE -> plugin.getVoucherConfig().rareMaxLevel();
            case EPIC -> plugin.getVoucherConfig().epicMaxLevel();
            case LEGENDARY -> plugin.getVoucherConfig().legendaryMaxLevel();
        };

        if (min == -1 || max == -1) {
            return enchant.getMaxLevel();
        }

        int range = max - min + 1;
        int picked = (range <= 1) ? min : min + RNG.nextInt(range);
        return Math.min(picked, enchant.getMaxLevel());
    }

    private void fallback(Player player, @NonNull VoucherRarity rarity) {
        int levels = switch (rarity) {
            case COMMON -> plugin.getVoucherConfig().commonFallbackXp();
            case UNCOMMON -> plugin.getVoucherConfig().uncommonFallbackXp();
            case RARE -> plugin.getVoucherConfig().rareFallbackXp();
            case EPIC -> plugin.getVoucherConfig().epicFallbackXp();
            case LEGENDARY -> plugin.getVoucherConfig().legendaryFallbackXp();
        };
        player.giveExpLevels(levels);
        String msg = plugin.getMessagesConfig().fallbackXpGiven()
                .replace("{prefix}", plugin.getMessagesConfig().prefix())
                .replace("{levels}", String.valueOf(levels));
        player.sendMessage(MM.deserialize(msg));
    }
}