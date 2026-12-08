package com.java_unbound.mixin.renderers.attachables;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Shadow private ItemStack mainHandItem;
    @Shadow private ItemStack offHandItem;
    @Shadow private float mainHandHeight;
    @Shadow private float oMainHandHeight;
    @Shadow private float offHandHeight;
    @Shadow private float oOffHandHeight;

    private static final float PixelOverlap = 0.0005F;

    private static Identifier CachedTexture = null;
    private static BufferedImage CachedImage = null;

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void CancelVanillaHands(float FrameInterp, PoseStack PoseStack, SubmitNodeCollector SubmitNodeCollector, LocalPlayer Player, int LightCoords, CallbackInfo CallbackInfo) {
        boolean HasItem = !Player.getMainHandItem().isEmpty() || !Player.getOffhandItem().isEmpty();

        if (!HasItem) {
            return;
        }

        Identifier ItemTexture = Identifier.withDefaultNamespace("attachables/textures/items/wood_axe.png");

        PoseStack.pushPose();

        PoseStack.translate(0.4F, 0.0F, -0.5F);
        PoseStack.scale(0.25F, 0.25F, 0.25F);

        PoseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        PoseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));

        SubmitNodeCollector.submitCustomGeometry(PoseStack, RenderTypes.entityCutout(ItemTexture), (Pose, Consumer) -> RenderExtrudedTexture(Pose, Consumer, LightCoords, ItemTexture, 0.05F));

        PoseStack.popPose();
        CallbackInfo.cancel();
    }

    private static BufferedImage GetImage(Identifier Texture) {
        if (Texture.equals(CachedTexture)) {
            return CachedImage;
        }

        CachedTexture = Texture;
        CachedImage = null;

        try (InputStream Stream = Minecraft.getInstance().getResourceManager().getResource(Texture).orElseThrow().open()) {
            CachedImage = ImageIO.read(Stream);
        } catch (Exception Exception) {
            System.err.println("Failed to load texture " + Texture);
            Exception.printStackTrace();
        }

        return CachedImage;
    }

    private static void RenderExtrudedTexture(PoseStack.Pose Pose, VertexConsumer Consumer, int LightCoords, Identifier Texture, float Depth) {
        BufferedImage Image = GetImage(Texture);
        if (Image == null) return;

        int Width = Image.getWidth();
        int Height = Image.getHeight();

        float PixelWidth = 1.0F / Width;
        float PixelHeight = 1.0F / Height;

        float FrontZ = -Depth / 2.0F;
        float BackZ = Depth / 2.0F;

        for (int Y = 0; Y < Height; Y++) {
            for (int X = 0; X < Width; X++) {
                if (!IsOpaque(Image, X, Y)) continue;

                float X0 = X * PixelWidth - 0.5F - PixelOverlap;
                float X1 = (X + 1) * PixelWidth - 0.5F + PixelOverlap;

                float Y1 = 0.5F - Y * PixelHeight + PixelOverlap;
                float Y0 = 0.5F - (Y + 1) * PixelHeight - PixelOverlap;

                float U = (X + 0.5F) / Width;
                float V = (Y + 0.5F) / Height;

                RenderQuad(Pose, Consumer, LightCoords, X0, Y0, FrontZ,  X0, Y1, FrontZ,  X1, Y1, FrontZ,  X1, Y0, FrontZ, 0, 0, -1, U, V);
                RenderQuad(Pose, Consumer, LightCoords, X1, Y0, BackZ,  X1, Y1, BackZ,  X0, Y1, BackZ,  X0, Y0, BackZ, 0, 0, 1, U, V);

                if (!IsOpaque(Image, X - 1, Y)) {
                    RenderQuad(Pose, Consumer, LightCoords, X0, Y0, FrontZ,  X0, Y1, FrontZ,  X0, Y1, BackZ,  X0, Y0, BackZ, -1, 0, 0, U, V);
                }

                if (!IsOpaque(Image, X + 1, Y)) {
                    RenderQuad(Pose, Consumer, LightCoords, X1, Y0, BackZ,  X1, Y1, BackZ,  X1, Y1, FrontZ,  X1, Y0, FrontZ, 1, 0, 0, U, V);
                }

                if (!IsOpaque(Image, X, Y - 1)) {
                    RenderQuad(Pose, Consumer, LightCoords, X0, Y1, FrontZ,  X0, Y1, BackZ,  X1, Y1, BackZ,  X1, Y1, FrontZ, 0, 1, 0, U, V);
                }

                if (!IsOpaque(Image, X, Y + 1)) {
                    RenderQuad(Pose, Consumer, LightCoords, X0, Y0, BackZ,  X0, Y0, FrontZ,  X1, Y0, FrontZ,  X1, Y0, BackZ, 0, -1, 0, U, V);
                }
            }
        }
    }

    private static boolean IsOpaque(BufferedImage Image, int X, int Y) {
        if (X < 0 || Y < 0 || X >= Image.getWidth() || Y >= Image.getHeight()) return false;
        return ((Image.getRGB(X, Y) >>> 24) & 255) >= 128;
    }

    private static void RenderQuad(PoseStack.Pose Pose, VertexConsumer Consumer, int LightCoords, float X0, float Y0, float Z0, float X1, float Y1, float Z1, float X2, float Y2, float Z2, float X3, float Y3, float Z3, float Nx, float Ny, float Nz, float U, float V) {
        Matrix4f Matrix = Pose.pose();

        float[][] Positions = {{X0, Y0, Z0}, {X1, Y1, Z1}, {X2, Y2, Z2}, {X3, Y3, Z3}};

        for (float[] Position : Positions) {
            Consumer.addVertex(Matrix, Position[0], Position[1], Position[2]).setColor(255, 255, 255, 255).setUv(U, V).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoords).setNormal(Pose, Nx, Ny, Nz);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void NoEquipAnimation(CallbackInfo CallbackInfo) {
        LocalPlayer Player = Minecraft.getInstance().player;

        if (Player == null) {
            return;
        }

        this.mainHandItem = Player.getMainHandItem();
        this.offHandItem = Player.getOffhandItem();
        this.mainHandHeight = 1.0F;
        this.oMainHandHeight = 1.0F;
        this.offHandHeight = 1.0F;
        this.oOffHandHeight = 1.0F;
    }
}