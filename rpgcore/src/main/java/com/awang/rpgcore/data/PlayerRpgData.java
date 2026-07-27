package com.awang.rpgcore.data;

import com.awang.rpgcore.profession.RpgClass;

public class PlayerRpgData {
    private int level;
    private int xp;
    private int totalXp;
    private RpgClass rpgClass;

    public PlayerRpgData() {
        this(1, 0, 0, RpgClass.NONE);
    }

    public PlayerRpgData(int level, int xp, int totalXp) {
        this(level, xp, totalXp, RpgClass.NONE);
    }

    public PlayerRpgData(int level, int xp, int totalXp, RpgClass rpgClass) {
        setLevel(level);
        setXp(xp);
        setTotalXp(totalXp);
        setRpgClass(rpgClass);
    }

    public int level() {
        return level;
    }

    public int xp() {
        return xp;
    }

    public int totalXp() {
        return totalXp;
    }

    public RpgClass rpgClass() {
        return rpgClass;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
    }

    public void setTotalXp(int totalXp) {
        this.totalXp = Math.max(0, totalXp);
    }

    public void setRpgClass(RpgClass rpgClass) {
        this.rpgClass = rpgClass == null ? RpgClass.NONE : rpgClass;
    }

    public PlayerRpgData copy() {
        return new PlayerRpgData(level, xp, totalXp, rpgClass);
    }
}
