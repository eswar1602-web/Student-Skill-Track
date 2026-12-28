package model;

/** A learning resource for one skill (a row of resources). */
public class Resource {
    private final int id;
    private final int skillId;
    private final String title;
    private final String url;
    private final String type;

    public Resource(int id, int skillId, String title, String url, String type) { this.id = id; this.skillId = skillId; this.title = title; this.url = url; this.type = type; }
    public int getId() { return id; }
    public int getSkillId() { return skillId; }
    public String getTitle() { return title; }
    public String getUrl() { return url; }
    public String getType() { return type; }
}
