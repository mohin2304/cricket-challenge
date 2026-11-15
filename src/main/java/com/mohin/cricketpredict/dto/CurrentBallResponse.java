package com.mohin.cricketpredict.dto;


// The OPEN ball has NO runs or wicket here, so nobody can see the result early (fair play, PDD 6)
public class CurrentBallResponse {

    private String matchName;

    // the id of the OPEN ball: the page sends it back with a prediction (S3)
    private Long ballId;

    // the ball people are predicting now (no result!)
    private String overBall;
    private String batter;
    private String bowler;

    // the last ball whose result was already shown
    private String lastOverBall;
    private Integer lastRuns;
    private Boolean lastWicket;

    public String getMatchName() {
        return matchName;
    }

    public void setMatchName(String matchName) {
        this.matchName = matchName;
    }

    public Long getBallId() {
        return ballId;
    }

    public void setBallId(Long ballId) {
        this.ballId = ballId;
    }

    public String getOverBall() {
        return overBall;
    }

    public void setOverBall(String overBall) {
        this.overBall = overBall;
    }

    public String getBatter() {
        return batter;
    }

    public void setBatter(String batter) {
        this.batter = batter;
    }

    public String getBowler() {
        return bowler;
    }

    public void setBowler(String bowler) {
        this.bowler = bowler;
    }

    public String getLastOverBall() {
        return lastOverBall;
    }

    public void setLastOverBall(String lastOverBall) {
        this.lastOverBall = lastOverBall;
    }

    public Integer getLastRuns() {
        return lastRuns;
    }

    public void setLastRuns(Integer lastRuns) {
        this.lastRuns = lastRuns;
    }

    public Boolean getLastWicket() {
        return lastWicket;
    }

    public void setLastWicket(Boolean lastWicket) {
        this.lastWicket = lastWicket;
    }
}