package com.awang.rpgcore.data;

public class PlayerRpgData {
    private int level;
    private int xp;
    private int totalXp;

    public PlayerRpgData() {
        this(1, 0, 0);
    }

    public PlayerRpgData(int level, int xp, int totalXp) {
        setLevel(level);
        setXp(xp);
        setTotalXp(totalXp);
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

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
    }

    public void setTotalXp(int totalXp) {
        this.totalXp = Math.max(0, totalXp);
    }

    public PlayerRpgData copy() {
        return new PlayerRpgData(level, xp, totalXp);
    }
}
