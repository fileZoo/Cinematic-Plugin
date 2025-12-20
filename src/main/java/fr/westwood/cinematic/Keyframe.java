package fr.westwood.cinematic;

public class Keyframe {
    private KeyframeLocation location;
    private int duration;
    private String ease; // linear/easeIn/easeOut/easeInOut/hold

    public KeyframeLocation getLocation() { return location; }
    public int getDuration() { return duration; }
    public String getEase() { return ease; }
}