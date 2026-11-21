package com.mohin.cricketpredict.dto;


// The OPEN ball has NO runs or wicket here, so nobody can see the result early (fair play, PDD 6)
public class CurrentBallResponse {

    private String matchName;
    // the live score (Part A of the live-first design)
    private String team1;        // "Upton Park CC" (batted first)
    private String team2;        // "Dockland CC"
    private String team1Score;   // "16/2"
    private String team1Overs;   // "4.6"
    private String team2Score;   // "39/1"
    private String team2Overs;   // "4.6"

    public int getInnings() {
        return innings;
    }

    public void setInnings(int innings) {
        this.innings = innings;
    }

    public String getTeam2Overs() {
        return team2Overs;
    }

    public void setTeam2Overs(String team2Overs) {
        this.team2Overs = team2Overs;
    }

    public String getTeam2Score() {
        return team2Score;
    }

    public void setTeam2Score(String team2Score) {
        this.team2Score = team2Score;
    }

    public String getTeam1Overs() {
        return team1Overs;
    }

    public void setTeam1Overs(String team1Overs) {
        this.team1Overs = team1Overs;
    }

    public String getTeam1Score() {
        return team1Score;
    }

    public void setTeam1Score(String team1Score) {
        this.team1Score = team1Score;
    }

    public String getTeam2() {
        return team2;
    }

    public void setTeam2(String team2) {
        this.team2 = team2;
    }

    public String getTeam1() {
        return team1;
    }

    public void setTeam1(String team1) {
        this.team1 = team1;
    }

    private int innings;         // which innings is being played now: 1 or 2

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