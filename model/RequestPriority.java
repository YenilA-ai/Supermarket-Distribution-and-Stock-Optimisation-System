
package model;

public enum RequestPriority {

    HIGH(3),
    MEDIUM(2),
    LOW(1);

    private final int level;

    RequestPriority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }
}
