package com.freakyhydra.coda.ranks;

import java.util.ArrayList;
import java.util.List;

public class RankData {
    private String id;
    private String displayName;
    private String prefix;
    private String suffix;
    private String color;
    private int weight;
    private List<String> parents;
    private List<String> permissions;

    public RankData() {
        this.parents = new ArrayList<>();
        this.permissions = new ArrayList<>();
    }

    public RankData(String id, String displayName, String prefix, String suffix, String color, int weight, List<String> parents, List<String> permissions) {
        this();
        this.id = id;
        this.displayName = displayName;
        this.prefix = prefix;
        this.suffix = suffix;
        this.color = color;
        this.weight = weight;
        if (parents != null) this.parents = new ArrayList<>(parents);
        if (permissions != null) this.permissions = new ArrayList<>(permissions);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPrefix() { return prefix; }
    public void setPrefix(String prefix) { this.prefix = prefix; }
    public String getSuffix() { return suffix; }
    public void setSuffix(String suffix) { this.suffix = suffix; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; }
    public List<String> getParents() { return parents; }
    public void setParents(List<String> parents) { this.parents = new ArrayList<>(parents); }
    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = new ArrayList<>(permissions); }
}