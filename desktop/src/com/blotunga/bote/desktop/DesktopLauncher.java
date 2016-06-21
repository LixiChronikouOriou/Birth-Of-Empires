package com.blotunga.bote.desktop;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.blotunga.bote.BotE;

public class DesktopLauncher {
    public static void main(String[] arg) {
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.title = "Birth of the Empires";
        config.width = 1440;//1440;//1280;//480;
        config.height = 810;//900;//720;//320;
        boolean windowed = false;
        for (int i = 0; i < arg.length; i++) {
            if (arg[i].startsWith("--res=")) {
                String[] resStr = arg[i].substring(6, arg[i].length()).split("x");
                config.width = Integer.parseInt(resStr[0]);
                config.height = Integer.parseInt(resStr[1]);
                windowed = true;
            }
        }
        config.fullscreen = !windowed;
        config.resizable = false;
        config.samples = 6;
        config.addIcon("graphics/ui/iconl.png", Files.FileType.Internal);
        config.addIcon("graphics/ui/iconm.png", Files.FileType.Internal);
        config.addIcon("graphics/ui/icons.png", Files.FileType.Internal);
        new LwjglApplication(new BotE(arg, new DesktopPlatformApiIntegration()), config);
    }
}