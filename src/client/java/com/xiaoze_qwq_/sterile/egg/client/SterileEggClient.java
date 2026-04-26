package com.xiaoze_qwq_.sterile.egg.client;

import com.xiaoze_qwq_.sterile.egg.SterileEgg;
import com.xiaoze_qwq_.sterile.egg.screen.SterilizerScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class SterileEggClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(SterileEgg.STERILIZER_SCREEN_HANDLER, SterilizerScreen::new);
    }
}