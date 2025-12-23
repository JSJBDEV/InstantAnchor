package ace.actually.instantanchor;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class InstantAnchor implements ModInitializer {

    public static final InstantAnchorBlock INSTANT_ANCHOR_BLOCK = new InstantAnchorBlock(BlockBehaviour.Properties.copy(Blocks.GLASS));
    public static final ResourceLocation INSTANT_ANCHOR = ResourceLocation.tryBuild("instantanchor","instantanchor");
    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.BLOCK,INSTANT_ANCHOR,INSTANT_ANCHOR_BLOCK);
        Registry.register(BuiltInRegistries.ITEM,INSTANT_ANCHOR,new BlockItem(INSTANT_ANCHOR_BLOCK,new Item.Properties()));
    }
}
