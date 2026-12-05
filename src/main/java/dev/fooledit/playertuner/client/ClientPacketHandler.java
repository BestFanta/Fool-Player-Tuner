package dev.fooledit.playertuner.client;
import dev.fooledit.playertuner.network.S2CStatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    public static void handle(S2CStatePacket packet) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen instanceof TunerScreen tunerScreen) {
            tunerScreen.acceptState(packet);
        } else if (screen instanceof SkillScreen skillScreen) {
            skillScreen.acceptState(packet);
        }
    }
}



