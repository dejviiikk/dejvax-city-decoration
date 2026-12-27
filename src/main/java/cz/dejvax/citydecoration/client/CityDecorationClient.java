package cz.dejvax.citydecoration.client;

import cz.dejvax.citydecoration.CityDecoration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

public final class CityDecorationClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        BlockEntityRendererRegistry.register(CityDecoration.BOARD_ENTITY, TransportBoardRenderer::new);
    }
}
