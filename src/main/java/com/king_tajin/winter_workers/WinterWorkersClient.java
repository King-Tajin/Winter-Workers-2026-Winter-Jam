package com.king_tajin.winter_workers;

import com.king_tajin.winter_workers.client.EarMuffsLayer;
import com.king_tajin.winter_workers.client.StatueEarMuffsModel;
import com.king_tajin.winter_workers.client.WinterWorkerModel;
import com.king_tajin.winter_workers.client.WorkerRenderData;

import net.minecraft.client.renderer.entity.CopperGolemRenderer;
import net.minecraft.client.renderer.entity.state.CopperGolemRenderState;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.CopperGolem;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@Mod(value = WinterWorkers.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = WinterWorkers.MODID, value = Dist.CLIENT)
public class WinterWorkersClient {
    public WinterWorkersClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WinterWorkerModel.LAYER, WinterWorkerModel::createBodyLayer);
        event.registerLayerDefinition(StatueEarMuffsModel.LAYER, StatueEarMuffsModel::createLayer);
    }

    @SubscribeEvent
    static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        CopperGolemRenderer renderer = event.getRenderer(EntityTypes.COPPER_GOLEM);

        if (renderer != null) {
            renderer.addLayer(new EarMuffsLayer(renderer));
        }
    }

    @SubscribeEvent
    static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(CopperGolemRenderer.class, (CopperGolem entity, CopperGolemRenderState state) ->
                state.setRenderData(WorkerRenderData.WORKER, entity.getData(ModAttachments.WORKER) ? true : null));
    }
}
