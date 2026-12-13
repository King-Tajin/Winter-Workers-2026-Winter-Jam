package com.king_tajin.winter_workers.client;

import com.king_tajin.winter_workers.WinterWorkers;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

public class StatueEarMuffsModel extends Model<Unit> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(WinterWorkers.MODID, "statue_ear_muffs"), "main");

    public StatueEarMuffsModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        WinterWorkerModel.addEarMuffs(meshDefinition.getRoot());
        return LayerDefinition.create(meshDefinition, 64, 64);
    }
}
