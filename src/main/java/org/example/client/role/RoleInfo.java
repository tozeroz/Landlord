package org.example.client.role;

import org.example.client.gui.RoleCardPanel;

//存储每个角色信息和状态
public class RoleInfo {
    private final String name;
    private final RoleCardPanel panel;
    private RoleState state;

    public RoleInfo(String name, RoleCardPanel panel, RoleState state){
        this.name = name;
        this.panel = panel;
        this.state = state;
    }

    public String getName(){
        return name;
    }
    public RoleCardPanel getPanel() { return panel; }
    public RoleState getState() { return state; }
    public void setState(RoleState newState) { this.state = newState; }
}
