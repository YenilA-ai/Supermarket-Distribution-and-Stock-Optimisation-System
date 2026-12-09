
package model;

public class DistributionCentre {

    private final String centreId;
    private String centreName;
    private String location;

    public DistributionCentre(String centreId, String centreName,
                              String location) {

        if (centreId == null || centreId.isBlank()) {
            throw new IllegalArgumentException("Centre ID cannot be empty.");
        }

        if (centreName == null || centreName.isBlank()) {
            throw new IllegalArgumentException("Centre name cannot be empty.");
        }

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Centre location cannot be empty.");
        }

        this.centreId = centreId;
        this.centreName = centreName;
        this.location = location;
    }

    public String getCentreId() {
        return centreId;
    }

    public String getCentreName() {
        return centreName;
    }

    public String getLocation() {
        return location;
    }

    public void setCentreName(String centreName) {

        if (centreName == null || centreName.isBlank()) {
            throw new IllegalArgumentException("Centre name cannot be empty.");
        }

        this.centreName = centreName;
    }

    public void setLocation(String location) {

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Centre location cannot be empty.");
        }

        this.location = location;
    }

    @Override
    public String toString() {
        return "Centre ID: " + centreId
                + "\nCentre Name: " + centreName
                + "\nLocation: " + location;
    }
}
