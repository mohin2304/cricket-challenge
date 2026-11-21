// Talks to my Spring Boot API. Same address as the page, so the login cookie is sent automatically.

let currentBallId = null;   // the ball people are predicting now
let myChoice = null;        // what I picked for that ball
let myName = null;          // who is logged in, to highlight my row on the leaderboard

// Task 17: log in (S1)
async function login() {
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    const response = await fetch("/api/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username: username, password: password })
    });

    if (response.ok) {
        myName = username;
        document.getElementById("login-screen").classList.add("hidden");
        document.getElementById("match-screen").classList.remove("hidden");
        document.getElementById("bottom-nav").classList.remove("hidden");   // show the bottom menu
        document.getElementById("who").textContent = username;
        document.body.classList.remove("login-mode");   // swap my photo for the stadium
        startMatch();
    } else {
        const message = document.getElementById("login-message");
        message.textContent = await response.text();
        message.className = "error";
    }
}

// ask the server now, and then every 2 seconds (PDD 4.3)
function startMatch() {
    refresh();
    setInterval(refresh, 2000);
}

// one refresh = the current ball (with the live score) AND the leaderboard
function refresh() {
    loadCurrentBall();
    loadLeaderboard();
}

// the bottom menu: show the Predict tab or the Leaderboard tab
function showTab(tab) {
    if (tab === "predict") {
        document.getElementById("predict-view").classList.remove("hidden");
        document.getElementById("board-view").classList.add("hidden");
        document.getElementById("tab-predict").classList.add("active");
        document.getElementById("tab-board").classList.remove("active");
    } else {
        document.getElementById("predict-view").classList.add("hidden");
        document.getElementById("board-view").classList.remove("hidden");
        document.getElementById("tab-predict").classList.remove("active");
        document.getElementById("tab-board").classList.add("active");
    }
}

// show the live score, the open ball and the last result
async function loadCurrentBall() {
    const response = await fetch("/api/match/current");
    const data = await response.json();

    // the live score: badges (first 3 letters), runs/wickets and overs for each team
    document.getElementById("badge1").textContent = data.team1.substring(0, 3).toUpperCase();
    document.getElementById("badge2").textContent = data.team2.substring(0, 3).toUpperCase();
    document.getElementById("score1").textContent = data.team1Score;
    document.getElementById("overs1").textContent = "(" + data.team1Overs + ")";
    document.getElementById("score2").textContent = data.team2Score;
    document.getElementById("overs2").textContent = "(" + data.team2Overs + ")";
    document.getElementById("match-name").textContent = data.matchName;

    // which team is batting: say the innings, and make that team's score stand out
    if (data.innings === 1) {
        document.getElementById("innings").textContent = "1st innings";
        document.getElementById("side1").classList.add("batting");
        document.getElementById("side2").classList.remove("batting");
    } else {
        document.getElementById("innings").textContent = "2nd innings";
        document.getElementById("side1").classList.remove("batting");
        document.getElementById("side2").classList.add("batting");
    }

    // the open ball: over, bowler and batter (the server never sends its result)
    if (data.ballId != null) {
        document.getElementById("over").textContent = "Over " + data.overBall;
        document.getElementById("players").textContent = data.bowler + " to " + data.batter;
    } else {
        document.getElementById("over").textContent = "Waiting for the next ball…";
        document.getElementById("players").textContent = "";
    }

    // a new ball has opened: my old choice was for the last ball, so clear it
    if (data.ballId !== currentBallId) {
        currentBallId = data.ballId;
        myChoice = null;
        showChoice();
    }

    // the last ball's result
    if (data.lastOverBall != null) {
        document.getElementById("last-ball").textContent =
            "Over " + data.lastOverBall + ": " + describe(data.lastRuns, data.lastWicket);
    }
}

// show the leaderboard (S5), my row highlighted, and my rank on the Predict tab
async function loadLeaderboard() {
    // 1. FETCH: the server sends the ranked list, e.g. [{rank: 1, username: "tester3", points: 6}, ...]
    const response = await fetch("/api/leaderboard");
    const board = await response.json();

    // 2. BUILD: one table row per player
    let rows = "";
    for (const entry of board) {
        let rowClass = "";
        if (entry.username === myName) {
            rowClass = "me";
            document.getElementById("my-points").textContent = entry.points;
            document.getElementById("my-rank").textContent =
                "You: rank " + entry.rank + " of " + board.length + " · " + entry.points + " pts";
        }
        rows = rows + "<tr class='" + rowClass + "'>"
                    + "<td>" + entry.rank + "</td>"
                    + "<td>" + entry.username + "</td>"
                    + "<td>" + entry.points + "</td>"
                    + "</tr>";
    }

    // 3. SHOW: put all the rows into the table body
    document.getElementById("board").innerHTML = rows;
}

// turn runs and wicket into words (same rules as PDD 4.2)
function describe(runs, wicket) {
    if (wicket) {
        return "WICKET!";
    }
    if (runs === 0) {
        return "Dot ball";
    }
    if (runs >= 4) {
        return runs + " - BOUNDARY!";
    }
    return runs + (runs === 1 ? " run" : " runs");
}

// send my prediction for the open ball (S3)
async function predict(choice) {
    const message = document.getElementById("predict-message");

    if (currentBallId == null) {
        message.textContent = "No ball is open yet";
        message.className = "error";
        return;
    }

    const response = await fetch("/api/predictions", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ ballId: currentBallId, choice: choice })
    });

    if (response.ok) {
        myChoice = choice;
        showChoice();
    } else {
        // for example "Too late: predictions for this ball are closed"
        message.textContent = await response.text();
        message.className = "error";
    }
}

// colour the button I picked, and say what I picked
function showChoice() {
    for (const button of document.querySelectorAll(".choices button")) {
        if (button.dataset.choice === myChoice) {
            button.classList.add("picked");
        } else {
            button.classList.remove("picked");
        }
    }
    const message = document.getElementById("predict-message");
    if (myChoice != null) {
        message.textContent = "You picked " + myChoice + ". You can change it until the ball is released.";
        message.className = "success";
    } else {
        message.textContent = "";
    }
}
