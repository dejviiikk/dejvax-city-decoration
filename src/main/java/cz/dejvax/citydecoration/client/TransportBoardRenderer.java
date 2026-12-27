package cz.dejvax.citydecoration.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import cz.dejvax.citydecoration.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public final class TransportBoardRenderer implements BlockEntityRenderer<TransportBoardEntity, TransportBoardRenderer.State> {
    private final Font font;
    public static final class State extends BlockEntityRenderState {
        List<String> lines = List.of(); Direction facing = Direction.NORTH; boolean electronic,head;
    }
    public TransportBoardRenderer(BlockEntityRendererProvider.Context context) { font = context.font(); }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(TransportBoardEntity board, State state, float partial, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(board, state, partial, camera, overlay);
        state.lines = board.lines();
        state.head=board.getBlockState().getValue(FurnitureBlock.SEGMENT)==((FurnitureBlock)board.getBlockState().getBlock()).height()-1;
        state.facing = board.getBlockState().getValue(FurnitureBlock.FACING);
        state.electronic = BuiltInRegistries.BLOCK.getKey(board.getBlockState().getBlock()).getPath().equals("departure_display");
    }
    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if(!state.head)return;
        int angle = switch (state.facing) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };
        pose.pushPose();
        pose.translate(.5, .47, .5);
        pose.rotateDegrees(Axis.YP, 180-angle);
        pose.translate(0, 0, .145); // Just in front of panel's north face, after rotation.
        pose.scale(.01f, -.01f, .01f);
        for (int i=0;i<state.lines.size();i++) {
            String line = state.lines.get(i);
            float scale = Math.min(1f, 68f / Math.max(1, font.width(line)));
            pose.pushPose(); pose.translate(0, -18+i*11, 0); pose.scale(scale,scale,1);
            collector.submitText(pose, -font.width(line)/2f, 0, Component.literal(line).getVisualOrderText(), false,
                Font.DisplayMode.NORMAL, state.electronic ? 0xf000f0 : state.lightCoords,
                state.electronic ? 0xffffc34d : 0xff17272c, 0, 0);
            pose.popPose();
        }
        pose.popPose();
    }
}
