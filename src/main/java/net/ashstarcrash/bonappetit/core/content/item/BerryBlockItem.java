package net.ashstarcrash.bonappetit.core.content.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class BerryItem extends BlockItem {
    public BerryItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }
}