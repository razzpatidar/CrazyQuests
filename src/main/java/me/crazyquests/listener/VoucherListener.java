package me.crazyquests.listener;

import dev.oum.oumlib.event.Events;
import me.crazyquests.voucher.VoucherManager;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class VoucherListener {

    private final VoucherManager voucherManager;

    public VoucherListener(VoucherManager voucherManager) {
        this.voucherManager = voucherManager;
        register();
    }

    private void register() {
        Events.listen(PlayerInteractEvent.class)
                .filter(e -> e.getHand() == EquipmentSlot.HAND)
                .filter(e -> e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK)
                .filter(e -> voucherManager.isVoucher(e.getItem()))
                .handler(e -> {
                    e.setCancelled(true);
                    voucherManager.openVoucher(e.getPlayer(), e.getItem());
                });
    }
}