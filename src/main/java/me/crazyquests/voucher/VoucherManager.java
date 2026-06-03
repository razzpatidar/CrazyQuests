package me.crazyquests.voucher;

import dev.oum.oumlib.inventory.ItemBuilder;
import dev.oum.oumlib.text.Text;
import dev.oum.oumlib.util.Pdc;
import me.crazyquests.CrazyQuests;
import me.crazyquests.voucher.event.VoucherOpenEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

public final class VoucherManager {

    private static final String PLUGIN_TAG = "crazyquests";

    private final RewardDispatcher rewardDispatcher;

    public VoucherManager(RewardDispatcher rewardDispatcher) {
        this.rewardDispatcher = rewardDispatcher;
    }

    public @NonNull ItemStack createVoucher(@NonNull VoucherRarity rarity) {
        String color = switch (rarity) {
            case COMMON -> "<gray>";
            case UNCOMMON -> "<green>";
            case RARE -> "<blue>";
            case EPIC -> "<dark_purple>";
            case LEGENDARY -> "<gold>";
        };
        String name = rarity.getDisplayName();

        String nameFormat = CrazyQuests.get().getVoucherConfig().voucherItemNameFormat()
                .replace("{rarity_color}", color)
                .replace("{rarity_name}", name);

        List<String> loreFormat = CrazyQuests.get().getVoucherConfig().voucherItemLoreFormat().stream()
                .map(line -> line.replace("{rarity_color}", color).replace("{rarity_name}", name))
                .toList();

        ItemBuilder builder = ItemBuilder.of(rarity.getMaterial())
                .name(nameFormat)
                .lore(loreFormat.toArray(new String[0]));

        if (rarity.isGlow()) {
            builder.glow();
        }

        return builder
                .pdc("plugin_id", PLUGIN_TAG)
                .pdc("voucher_rarity", rarity.name())
                .build();
    }

    public boolean isVoucher(ItemStack item) {
        if (item == null || item.isEmpty()) return false;
        return PLUGIN_TAG.equals(Pdc.get(item, "plugin_id"));
    }

    public @Nullable VoucherRarity getRarity(@NonNull ItemStack item) {
        String raw = Pdc.get(item, "voucher_rarity");
        if (raw == null) return null;
        try {
            return VoucherRarity.valueOf(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void giveVoucher(@NonNull Player player, VoucherRarity rarity) {
        ItemStack voucher = createVoucher(rarity);
        player.getInventory().addItem(voucher).values()
                .forEach(overflow -> player.getWorld().dropItem(player.getLocation(), overflow));
    }

    public void openVoucher(Player player, ItemStack voucher) {
        if (!isVoucher(voucher)) return;
        VoucherRarity rarity = getRarity(voucher);
        if (rarity == null) return;

        VoucherOpenEvent event = new VoucherOpenEvent(player, rarity, voucher);
        CrazyQuests.get().getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        voucher.subtract(1);

        playAnimation(player, rarity);

        if (CrazyQuests.get().getVoucherConfig().broadcastOpen()) {
            String bMsg = getRarity(rarity, CrazyQuests.get().getMessagesConfig().voucherBroadcast()
                    .replace("{prefix}", CrazyQuests.get().getMessagesConfig().prefix())
                    .replace("{player}", player.getName()));
            Text.broadcast(bMsg);
        }

        rewardDispatcher.dispatch(player, rarity);
    }

    private @NonNull String getRarity(@NonNull VoucherRarity rarity, String plugin) {
        String color = switch (rarity) {
            case COMMON -> "<gray>";
            case UNCOMMON -> "<green>";
            case RARE -> "<blue>";
            case EPIC -> "<dark_purple>";
            case LEGENDARY -> "<gold>";
        };
        String name = rarity.getDisplayName();
        return plugin
                .replace("{rarity_color}", color)
                .replace("{rarity_name}", name);
    }

    private void playAnimation(Player player, @NonNull VoucherRarity rarity) {
        String soundStr = switch (rarity) {
            case COMMON -> CrazyQuests.get().getVoucherConfig().commonSound();
            case UNCOMMON -> CrazyQuests.get().getVoucherConfig().uncommonSound();
            case RARE -> CrazyQuests.get().getVoucherConfig().rareSound();
            case EPIC -> CrazyQuests.get().getVoucherConfig().epicSound();
            case LEGENDARY -> CrazyQuests.get().getVoucherConfig().legendarySound();
        };

        Sound sound = null;
        try {
            String keyStr = soundStr.toLowerCase().replace('_', '.');
            if (keyStr.contains(":")) {
                sound = Registry.SOUNDS.get(Objects.requireNonNull(NamespacedKey.fromString(keyStr)));
            } else {
                sound = Registry.SOUNDS.get(NamespacedKey.minecraft(keyStr));
            }
        } catch (Exception ignored) {
        }

        if (sound == null) {
            sound = switch (rarity) {
                case COMMON -> Registry.SOUNDS.get(NamespacedKey.minecraft("entity.experience_orb.pickup"));
                case UNCOMMON -> Registry.SOUNDS.get(NamespacedKey.minecraft("entity.player.levelup"));
                case RARE -> Registry.SOUNDS.get(NamespacedKey.minecraft("block.enchantment_table.use"));
                case EPIC -> Registry.SOUNDS.get(NamespacedKey.minecraft("entity.ender_dragon.flap"));
                case LEGENDARY -> Registry.SOUNDS.get(NamespacedKey.minecraft("ui.toast.challenge_complete"));
            };
        }

        if (sound != null) {
            player.playSound(player.getLocation(), sound, 1f, 1f);
        }

        try {
            Particle particleType = Particle.valueOf(CrazyQuests.get().getVoucherConfig().particleType().toUpperCase());
            player.getWorld().spawnParticle(particleType, player.getLocation().add(0, 1, 0), CrazyQuests.get().getVoucherConfig().particleCount());
        } catch (Exception ignored) {
        }

        String color = switch (rarity) {
            case COMMON -> "<gray>";
            case UNCOMMON -> "<green>";
            case RARE -> "<blue>";
            case EPIC -> "<dark_purple>";
            case LEGENDARY -> "<gold>";
        };
        String name = rarity.getDisplayName();

        String titleText = CrazyQuests.get().getVoucherConfig().openTitleFormat()
                .replace("{rarity_color}", color)
                .replace("{rarity_name}", name);
        String subtitleText = CrazyQuests.get().getVoucherConfig().openSubtitleFormat()
                .replace("{rarity_color}", color)
                .replace("{rarity_name}", name);

        int fadeIn = CrazyQuests.get().getVoucherConfig().openFadeInTicks();
        int stay = CrazyQuests.get().getVoucherConfig().openStayTicks();
        int fadeOut = CrazyQuests.get().getVoucherConfig().openFadeOutTicks();

        Text.title(
                player,
                titleText,
                subtitleText,
                Duration.ofMillis(fadeIn * 50L),
                Duration.ofMillis(stay * 50L),
                Duration.ofMillis(fadeOut * 50L)
        );
    }
}