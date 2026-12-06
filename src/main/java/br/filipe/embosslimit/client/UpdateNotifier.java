package br.filipe.embosslimit.client;

import br.filipe.embosslimit.EmbossLimitMod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;
import net.minecraftforge.common.ForgeVersion;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = EmbossLimitMod.MOD_ID, value = Side.CLIENT)
public final class UpdateNotifier {
    private static final String CURSEFORGE_URL =
        "https://www.curseforge.com/minecraft/mc-mods/tinkers-extra-modifiers";

    private static boolean checkedThisSession = false;

    private UpdateNotifier() { }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (checkedThisSession || event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            return;
        }

        ModContainer container = Loader.instance().getIndexedModList().get(EmbossLimitMod.MOD_ID);
        if (container == null) {
            checkedThisSession = true;
            return;
        }

        ForgeVersion.CheckResult result = ForgeVersion.getResult(container);
        if (result.status == ForgeVersion.Status.PENDING) {
            return;
        }

        checkedThisSession = true;
        if (result.status != ForgeVersion.Status.OUTDATED
                && result.status != ForgeVersion.Status.BETA_OUTDATED) {
            return;
        }

        String latest = result.target != null ? result.target.toString() : "?";
        ITextComponent header = new TextComponentTranslation(
            "msg.embosslimit.update_available",
            container.getVersion(),
            latest
        );
        header.getStyle().setColor(TextFormatting.GOLD);

        String url = result.url != null && !result.url.isEmpty() ? result.url : CURSEFORGE_URL;
        ITextComponent link = new TextComponentTranslation("msg.embosslimit.update_click");
        link.getStyle().setColor(TextFormatting.AQUA);
        link.getStyle().setUnderlined(true);
        link.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url));
        link.getStyle().setHoverEvent(new HoverEvent(
            HoverEvent.Action.SHOW_TEXT,
            new TextComponentString(url)
        ));

        mc.player.sendMessage(header.appendText(" ").appendSibling(link));
    }
}
