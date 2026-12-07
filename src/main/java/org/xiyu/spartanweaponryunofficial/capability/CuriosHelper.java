package org.xiyu.spartanweaponryunofficial.capability;

import java.util.List;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import top.theillusivec4.curios.api.CuriosCapability;

public final class CuriosHelper {
    public static final boolean LOADED = ModList.get().isLoaded("curios");

    public static final class Common {
        public static void registerCapabilities(RegisterCapabilitiesEvent event, List<Item> quivers) {
            event.registerItem(CuriosCapability.ITEM,
                    (stack, context) -> new CurioHandler((QuiverBaseItem) stack.getItem(), stack),
                    quivers.toArray(Item[]::new));
        }
    }
}
