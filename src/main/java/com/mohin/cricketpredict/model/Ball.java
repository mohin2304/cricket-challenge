package com.mohin.cricketpredict.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// One ball of a match = one row in the balls table
@Entity
@Table(name = "balls")
public class Ball {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // which match this ball belongs to
    @Column(name = "match_id")
    private Long matchId;

    // the ball's order in the match: 1, 2, 3...
    private int seq;

    // over and ball, like "3.4"
    @Column(name = "over_ball")
    private String overBall;

    private String batter;

    private String bowler;

    private int runs;

    public int getInnings() {
        return innings;
    }

    public void setInnings(int innings) {
        this.innings = innings;
    }

    // 1 = first innings, 2 = second innings (for the live score)
    private int innings;

    // true if a wicket fell on this ball
    @Column(name = "is_wicket")
    private Boolean wicket;

    // PENDING (not shown yet), OPEN (taking predictions), CLOSED (result shown)
    private String status;

    public Ball() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMatchId() {                   // FIX 1
        return matchId;
    }

    public void setMatchId(Long matchId) {       // FIX 1
        this.matchId = matchId;
    }

    public int getSeq() {
        return seq;
    }

    public void setSeq(int seq) {
        this.seq = seq;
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

    public int getRuns() {
        return runs;
    }

    public void setRuns(int runs) {
        this.runs = runs;
    }

    public Boolean getWicket() {
        return wicket;
    }

    public void setWicket(Boolean wicket) {
        this.wicket = wicket;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}