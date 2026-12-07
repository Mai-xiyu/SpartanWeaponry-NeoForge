package org.xiyu.spartanweaponryunofficial.compat.shouldersurfing;

import com.github.exopandora.shouldersurfing.api.plugin.IShoulderSurfingPlugin;
import com.github.exopandora.shouldersurfing.api.event.IEventBus;
import com.github.exopandora.shouldersurfing.api.client.event.ComputePlayerAimStateEvent;
import org.xiyu.spartanweaponryunofficial.api.tags.ModItemTags;

public class ShoulderSurfingPlugin implements IShoulderSurfingPlugin {
    @Override
    public void register(IEventBus eventBus) {
        eventBus.register((ComputePlayerAimStateEvent event) -> {
            if (event.getEntity().getMainHandItem().is(ModItemTags.HAS_CUSTOM_CROSSHAIR)
                    || event.getEntity().getOffhandItem().is(ModItemTags.HAS_CUSTOM_CROSSHAIR)) {
                event.setResult(true);
            }
        });
    }
}
