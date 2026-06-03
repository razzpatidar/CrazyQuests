package me.crazyquests.voucher;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.objects.CEBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.Category;
import com.badbones69.crazyenchantments.paper.api.utils.NumberUtils;
import me.crazyquests.CrazyQuests;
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

    private final boolean ceAvailable;

    public RewardDispatcher() {
        this.ceAvailable = CrazyQuests.get().getServer().getPluginManager().isPluginEnabled("CrazyEnchantments");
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
                pool = cm.getRegisteredEnchantments().stream()
                        .filter(CEnchantment::isActivated)
                        .collect(Collectors.toList());
                if (pool.isEmpty()) {
                    fallback(player, rarity);
                    return;
                }
            }

            CEnchantment enchant = pool.get(RNG.nextInt(pool.size()));
            int level = pickLevel(enchant, rarity);

            ItemStack held = player.getInventory().getItemInMainHand();
            if (!CrazyQuests.get().getVoucherConfig().giveAsBook() && held != null && !held.getType().isAir()) {
                ItemStack result = cm.addEnchantment(held, enchant, level);
                player.getInventory().setItemInMainHand(result);
                String msg = CrazyQuests.get().getMessagesConfig().enchantmentApplied()
                        .replace("{prefix}", CrazyQuests.get().getMessagesConfig().prefix())
                        .replace("{enchantment}", enchant.getCustomName().replaceAll("(?i)&[0-9A-FK-ORX]", ""))
                        .replace("{level}", NumberUtils.convertLevelString(level));
                player.sendMessage(MM.deserialize(msg));
            } else {
                ItemStack built = new CEBook(enchant, level, 1).buildBook();
                player.getInventory().addItem(built).values()
                        .forEach(overflow -> player.getWorld().dropItem(player.getLocation(), overflow));
                String msg = CrazyQuests.get().getMessagesConfig().enchantmentReceived()
                        .replace("{prefix}", CrazyQuests.get().getMessagesConfig().prefix())
                        .replace("{enchantment}", enchant.getCustomName().replaceAll("(?i)&[0-9A-FK-ORX]", ""))
                        .replace("{level}", NumberUtils.convertLevelString(level));
                player.sendMessage(MM.deserialize(msg));
            }

        } catch (Exception ex) {
            CrazyQuests.get().getLogger().warning("RewardDispatcher failed for " + player.getName() + ": " + ex.getMessage());
            fallback(player, rarity);
        }
    }

    private List<CEnchantment> buildPool(@NonNull List<CEnchantment> all, VoucherRarity rarity) {
        int threshold = switch (rarity) {
            case COMMON -> CrazyQuests.get().getVoucherConfig().commonCeThreshold();
            case UNCOMMON -> CrazyQuests.get().getVoucherConfig().uncommonCeThreshold();
            case RARE -> CrazyQuests.get().getVoucherConfig().rareCeThreshold();
            case EPIC -> CrazyQuests.get().getVoucherConfig().epicCeThreshold();
            case LEGENDARY -> CrazyQuests.get().getVoucherConfig().legendaryCeThreshold();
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
            case COMMON -> CrazyQuests.get().getVoucherConfig().commonMinLevel();
            case UNCOMMON -> CrazyQuests.get().getVoucherConfig().uncommonMinLevel();
            case RARE -> CrazyQuests.get().getVoucherConfig().rareMinLevel();
            case EPIC -> CrazyQuests.get().getVoucherConfig().epicMinLevel();
            case LEGENDARY -> CrazyQuests.get().getVoucherConfig().legendaryMinLevel();
        };
        int max = switch (rarity) {
            case COMMON -> CrazyQuests.get().getVoucherConfig().commonMaxLevel();
            case UNCOMMON -> CrazyQuests.get().getVoucherConfig().uncommonMaxLevel();
            case RARE -> CrazyQuests.get().getVoucherConfig().rareMaxLevel();
            case EPIC -> CrazyQuests.get().getVoucherConfig().epicMaxLevel();
            case LEGENDARY -> CrazyQuests.get().getVoucherConfig().legendaryMaxLevel();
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
            case COMMON -> CrazyQuests.get().getVoucherConfig().commonFallbackXp();
            case UNCOMMON -> CrazyQuests.get().getVoucherConfig().uncommonFallbackXp();
            case RARE -> CrazyQuests.get().getVoucherConfig().rareFallbackXp();
            case EPIC -> CrazyQuests.get().getVoucherConfig().epicFallbackXp();
            case LEGENDARY -> CrazyQuests.get().getVoucherConfig().legendaryFallbackXp();
        };
        player.giveExpLevels(levels);
        String msg = CrazyQuests.get().getMessagesConfig().fallbackXpGiven()
                .replace("{prefix}", CrazyQuests.get().getMessagesConfig().prefix())
                .replace("{levels}", String.valueOf(levels));
        player.sendMessage(MM.deserialize(msg));
    }
}