// Talks to my Spring Boot API. Same address as the page, so the login cookie is sent automatically.

let currentBallId = null;   // the ball people are predicting now
let myChoice = null;        // what I picked for that ball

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
        document.getElementById("login-screen").classList.add("hidden");
        document.getElementById("match-screen").classList.remove("hidden");
        document.getElementById("who").textContent = username;
        document.body.classList.remove("login-mode");   // swap the photo for the green outfield
        startMatch();
    } else {
        const message = document.getElementById("login-message");
        message.textContent = await response.text();
        message.className = "error";
    }
}

// Task 18: ask the server for the current ball now, and then every 2 seconds (PDD 4.3)
function startMatch() {
    loadCurrentBall();
    setInterval(loadCurrentBall, 2000);
}

// Task 18: show the open ball and the last result
async function loadCurrentBall() {
    const response = await fetch("/api/match/current");
    const data = await response.json();

    document.getElementById("match-name").textContent = data.matchName;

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

// Task 18: send my prediction for the open ball (S3)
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