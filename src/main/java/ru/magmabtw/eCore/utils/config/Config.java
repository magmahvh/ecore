package ru.magmabtw.eCore.utils.config;

import ru.magmabtw.eCore.ECore;

public class Config {
    public static String getTranslate(ECore core, String path){
        return core.getConfig().getString(path);
    }
}
