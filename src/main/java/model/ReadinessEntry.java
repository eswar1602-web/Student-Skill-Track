package model;

import java.time.LocalDateTime;

public class ReadinessEntry {
    private final int roleId;
    private final String roleName;
    private final int percentage;
    private final LocalDateTime recordedAt;
    public ReadinessEntry(int roleId,String roleName,int percentage,LocalDateTime recordedAt){this.roleId=roleId;this.roleName=roleName;this.percentage=percentage;this.recordedAt=recordedAt;}
    public int getRoleId(){return roleId;}
    public String getRoleName(){return roleName;}
    public int getPercentage(){return percentage;}
    public LocalDateTime getRecordedAt(){return recordedAt;}
}
