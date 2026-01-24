package ru.magmabtw.eCore.modules;

import lombok.Getter;
import lombok.Setter;
import ru.magmabtw.eCore.ECore;

import java.util.ArrayList;
import java.util.List;

public class BaseModule {
    @Getter
    private ECore core;
    @Getter
    private final List<BaseListener> listeners = new ArrayList<>();

    public BaseModule(ECore core) {
        this.core = core;
    }

    public void onEnable() {}
    public void onDisable() {}
}
