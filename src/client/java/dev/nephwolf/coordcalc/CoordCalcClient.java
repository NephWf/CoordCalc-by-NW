package dev.nephwolf.coordcalc;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class CoordCalcClient implements ClientModInitializer {
    private static KeyMapping openKey;
    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("coordcalc", "main"));
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.coordcalc.open", InputConstants.KEY_V, cat));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) if (mc.player != null) mc.setScreenAndShow(new CoordScreen());
        });
    }
}
