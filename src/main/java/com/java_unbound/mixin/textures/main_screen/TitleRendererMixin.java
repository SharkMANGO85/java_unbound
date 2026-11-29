package com.java_unbound.mixin.textures.main_screen;

import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.resources.ResourceUtilities;
import com.java_unbound.shared.resources.textures.main_screen.TitleLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

@Mixin(LogoRenderer.class)
public class TitleRendererMixin {
    @Final
    @Shadow
    private boolean keepLogoThroughFade;

    @Unique
    private static int CachedWidth = -1;

    @Unique
    private static int CachedHeight = -1;

    @Unique
    private static boolean SizeFailed = false;

    @Unique
    private static boolean ResolveSize() {
        if (CachedWidth > 0) return true;
        if (SizeFailed) return false;

        Identifier LOGO_IDENTIFIER = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/title/minecraft.png");

        try {
            var Resource = Minecraft.getInstance().getResourceManager().getResource(LOGO_IDENTIFIER);
            if (Resource.isEmpty()) {
                JavaUnbound.LOGGER.error("Logo resource not found: {}", LOGO_IDENTIFIER);

                SizeFailed = true;

                return false;
            }

            try (InputStream Stream = Resource.get().open()) {
                BufferedImage Image = ImageIO.read(Stream);

                if (Image == null) {
                    JavaUnbound.LOGGER.error("Could not decode logo image!");
                    SizeFailed = true;
                    return false;
                }

                CachedWidth = Image.getWidth();
                CachedHeight = Image.getHeight();

                return true;
            }
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("Failed to read logo size", Exception);

            SizeFailed = true;

            return false;
        }
    }


    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IFI)V", at = @At("HEAD"), cancellable = true)
    private void ExtractRenderState(final GuiGraphicsExtractor Graphics, final int Width, final float Alpha, final int HeightOffset, final CallbackInfo CallbackInfo) {
        if (!JavaUnbound.TITLE_VISIBLE) {
            CallbackInfo.cancel();
            return;
        }

        String TexturePath = ResourceUtilities.GetTexturePath("textures/gui/title/minecraft.png", "textures/ui/title.png");

        if (TexturePath == null) return;
        if (!ResolveSize()) return;

        Identifier LogoIdentifier = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/title/minecraft.png");

        float TextureWidth = CachedWidth;
        float TextureHeight = CachedHeight;
        float AspectRatio = TextureWidth / TextureHeight;

        float ScreenWidth = Width;
        float ScreenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();

        float MaxWidth = ScreenWidth * 0.85f;
        float MaxHeight = ScreenHeight * 0.30f;

        float LogoWidth = MaxWidth;
        float LogoHeight = LogoWidth / AspectRatio;

        if (LogoHeight > MaxHeight) {
            LogoHeight = MaxHeight;
            LogoWidth = LogoHeight * AspectRatio;
        }

        float LogoScale = JavaUnbound.TITLE_SCALE;
        LogoWidth *= LogoScale;
        LogoHeight *= LogoScale;

        float FinalMaxWidth = ScreenWidth * 0.90f;
        float FinalMaxHeight = ScreenHeight * 0.35f;

        float ClampScale = Math.min(1.0f, Math.min(FinalMaxWidth / LogoWidth, FinalMaxHeight / LogoHeight));

        LogoWidth *= ClampScale;
        LogoHeight *= ClampScale;

        int LogoX = Math.round((ScreenWidth - LogoWidth) / 2.0f);
        int Color = ARGB.white(this.keepLogoThroughFade ? 1.0f : Alpha);

        Graphics.blit(RenderPipelines.GUI_TEXTURED, LogoIdentifier, LogoX, HeightOffset, 0.0F, 0.0f, Math.round(LogoWidth), Math.round(LogoHeight), CachedWidth, CachedHeight, CachedWidth, CachedHeight, Color);

        CallbackInfo.cancel();
    }

}