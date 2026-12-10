// How Rare? page. Plain JavaScript with fetch. The server does all scoring and timing.
// The countdown below is only a display. The server clock decides the speed bonus.

const COUNTDOWN_SECONDS = 10;
const BAR_FILL_MS = 1200;

const MODE_HELP = {
    CLASSIC: "Base points only.",
    STREAK: "Two Rare or Legendary answers in a row: the second one scores 1.5 times.",
    SPEED: "Answer within 10 seconds for 20 extra points.",
    COMBO: "Streak bonus and speed bonus together."
};

let gameId = null;
let mode = null;
let lastResult = null;
let countdownTimer = null;
let tierTimer = null;
// When the current question arrived. The server starts its 10 seconds when it sends
// the question, which for questions 2 to 5 is inside the previous answer's result.
let questionArrivedAt = 0;

const el = (id) => document.getElementById(id);

// Talking to the server

async function callApi(method, path, body) {
    const options = { method, headers: {} };
    if (body !== undefined) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }
    const response = await fetch(path, options);
    const data = await response.json().catch(() => null);
    if (!response.ok) {
        // Errors come back as ProblemDetail JSON with a "detail" field.
        throw new Error(data && data.detail ? data.detail : `Request failed with status ${response.status}.`);
    }
    return data;
}

function showError(message) {
    el("error").textContent = message;
    el("error").hidden = false;
}

function clearError() {
    el("error").hidden = true;
}

function showView(name) {
    for (const view of ["setup", "question", "result", "end"]) {
        el(`${view}-view`).hidden = view !== name;
    }
}

// Setup view

async function loadOptions() {
    try {
        const options = await callApi("GET", "/api/options");
        fillSelect(el("category"), options.categories, (c) => c);
        fillSelect(el("mode"), options.modes, (m) => m.charAt(0) + m.slice(1).toLowerCase());
        updateModeHelp();
    } catch (error) {
        showError(error.message);
    }
}

function fillSelect(select, values, label) {
    select.replaceChildren();
    for (const value of values) {
        const option = document.createElement("option");
        option.value = value;
        option.textContent = label(value);
        select.append(option);
    }
}

function updateModeHelp() {
    el("mode-help").textContent = MODE_HELP[el("mode").value] || "";
}

async function startGame() {
    clearError();
    el("start-button").disabled = true;
    try {
        const created = await callApi("POST", "/api/games", { category: el("category").value, mode: el("mode").value });
        gameId = created.gameId;
        mode = el("mode").value;
        const started = await callApi("POST", `/api/games/${gameId}/start`);
        questionArrivedAt = Date.now();
        showQuestion(started.question);
    } catch (error) {
        showError(error.message);
    } finally {
        el("start-button").disabled = false;
    }
}

// Question view

function showQuestion(question) {
    el("question-number").textContent = `Question ${question.number} of ${question.total}`;
    el("question-text").textContent = question.text;
    el("answer").value = "";
    el("submit-button").disabled = false;
    showView("question");
    el("answer").focus();
    startCountdown();
}

function startCountdown() {
    stopCountdown();
    const countdown = el("countdown");
    if (mode !== "SPEED" && mode !== "COMBO") {
        countdown.hidden = true;
        return;
    }
    const endsAt = questionArrivedAt + COUNTDOWN_SECONDS * 1000;
    const tick = () => {
        const left = Math.ceil((endsAt - Date.now()) / 1000);
        if (left > 0) {
            countdown.textContent = `${left} s`;
            countdown.classList.remove("late");
        } else {
            countdown.textContent = "No speed bonus now";
            countdown.classList.add("late");
            stopCountdown();
        }
    };
    countdown.hidden = false;
    tick();
    countdownTimer = setInterval(tick, 200);
}

function stopCountdown() {
    clearInterval(countdownTimer);
    countdownTimer = null;
}

async function submitAnswer(event) {
    event.preventDefault();
    clearError();
    el("submit-button").disabled = true;
    try {
        const result = await callApi("POST", `/api/games/${gameId}/answers`, { answer: el("answer").value });
        questionArrivedAt = Date.now();
        stopCountdown();
        showResult(result);
    } catch (error) {
        showError(error.message);
        el("submit-button").disabled = false;
    }
}

// Result view

function showResult(result) {
    lastResult = result;
    const tier = el("tier");
    const fill = el("bar-fill");

    clearTimeout(tierTimer);
    tier.className = "tier";
    tier.textContent = "";
    fill.style.width = "0";
    el("points-list").replaceChildren();

    if (result.valid) {
        el("result-answer").textContent = `You said "${result.typed}". It counts as ${result.matchedAnswer}.`;
        el("rarity").hidden = false;
        el("rarity-text").textContent = `${result.rarityPercent.toFixed(1)}% of players gave this answer.`;
        addPointsLine(`${tierLabel(result.tier)}: ${result.basePoints} points`);
        for (const bonus of result.bonuses) {
            addPointsLine(`${bonusLabel(bonus.name)}: +${bonus.points} points`);
        }
    } else {
        el("result-answer").textContent = `You said "${result.typed}".`;
        el("rarity").hidden = true;
        addPointsLine("Not a valid answer: 0 points");
    }
    el("running-total").textContent = `This answer: ${result.points} points. Total: ${result.totalScore}.`;
    el("next-button").textContent = result.nextQuestion ? "Next question" : "See final score";
    const timed = (mode === "SPEED" || mode === "COMBO") && result.nextQuestion;
    el("timer-note").hidden = !timed;
    showView("result");

    // Fuller bar means rarer answer, so the fill is 100 minus the rarity percent.
    // Wait one frame so the browser draws the empty bar before the fill animates.
    requestAnimationFrame(() => requestAnimationFrame(() => {
        if (result.valid) {
            fill.style.width = `${100 - result.rarityPercent}%`;
        }
    }));
    tierTimer = setTimeout(() => {
        tier.textContent = result.valid ? tierLabel(result.tier) : "Not a valid answer";
        tier.classList.add(result.valid ? `tier-${result.tier}` : "tier-NONE", "shown");
    }, result.valid ? BAR_FILL_MS : 0);
}

function addPointsLine(text) {
    const item = document.createElement("li");
    item.textContent = text;
    el("points-list").append(item);
}

function tierLabel(tier) {
    return tier ? tier.charAt(0) + tier.slice(1).toLowerCase() : "No tier";
}

function bonusLabel(name) {
    return name === "STREAK" ? "Streak bonus" : "Speed bonus";
}

async function next() {
    clearError();
    if (lastResult.nextQuestion) {
        showQuestion(lastResult.nextQuestion);
        return;
    }
    try {
        showEnd(await callApi("GET", `/api/games/${gameId}`));
    } catch (error) {
        showError(error.message);
    }
}

// End view

function showEnd(summary) {
    el("final-score").textContent = `Total score: ${summary.totalScore}`;
    const rows = el("answer-rows");
    rows.replaceChildren();
    for (const answer of summary.answers) {
        const row = document.createElement("tr");
        const shown = answer.valid ? answer.matchedAnswer : `${answer.typed} (not valid)`;
        for (const value of [answer.number, answer.questionText, shown, tierLabel(answer.tier), answer.points]) {
            const cell = document.createElement("td");
            cell.textContent = value;
            row.append(cell);
        }
        rows.append(row);
    }
    showView("end");
}

function playAgain() {
    gameId = null;
    lastResult = null;
    clearError();
    showView("setup");
}

// Wiring

el("mode").addEventListener("change", updateModeHelp);
el("start-button").addEventListener("click", startGame);
el("answer-form").addEventListener("submit", submitAnswer);
el("next-button").addEventListener("click", next);
el("play-again-button").addEventListener("click", playAgain);

loadOptions();
