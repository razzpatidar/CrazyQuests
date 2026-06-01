package me.crazyquests.voucher.event;

import me.crazyquests.voucher.VoucherRarity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

public final class VoucherOpenEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final VoucherRarity rarity;
    private final ItemStack voucher;
    private boolean cancelled;

    public VoucherOpenEvent(Player player, VoucherRarity rarity, ItemStack voucher) {
        this.player = player;
        this.rarity = rarity;
        this.voucher = voucher;
    }

    public Player getPlayer() {
        return player;
    }

    public VoucherRarity getRarity() {
        return rarity;
    }

    public ItemStack getVoucher() {
        return voucher;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public @NonNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}