package com.mohin.cricketpredict.dto;

// What the page sends: {"ballId": 3, "choice": "BOUNDARY"}
// The userId is NOT here: it comes from the login session, so nobody can predict for someone else
public class PredictionRequest {

    private Long ballId;
    private String choice;

    public Long getBallId() {
        return ballId;
    }

    public void setBallId(Long ballId) {
        this.ballId = ballId;
    }

    public String getChoice() {
        return choice;
    }

    public void setChoice(String choice) {
        this.choice = choice;
    }
}