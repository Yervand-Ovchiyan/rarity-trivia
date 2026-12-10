// How Rare? page. Plain JavaScript with fetch. The server does all scoring and timing.
// The countdown below is only a display. The server clock decides the speed bonus.

const COUNTDOWN_SECONDS = 10;
const REVEAL_MS = 1200;

const MODE_RULES = {
    CLASSIC: "Base points only.",
    STREAK: "Two Rare or Legendary answers in a row: the second scores 1.5 times.",
    SPEED: "Answer within 10 seconds for 20 extra points.",
    COMBO: "Streak and speed bonuses together."
};

// The meter has four equal zones, from Common on the left to Legendary on the right.
// Each zone covers a range of rarity percents, highest percent at its left edge.
const ZONES = [
    { tier: "COMMON", high: 100, low: 15 },
    { tier: "UNCOMMON", high: 15, low: 5 },
    { tier: "RARE", high: 5, low: 1 },
    { tier: "LEGENDARY", high: 1, low: 0 }
];

let gameId = null;
let category = null;
let mode = null;
let currentQuestion = null;
let lastResult = null;
let results = [];
let countdownTimer = null;
let revealTimer = null;
let countUpFrame = null;
// When the current question arrived. The server starts its 10 seconds when it sends
// the question, which for questions 2 to 5 is inside the previous answer's result.
let questionArrivedAt = 0;

const el = (id) => document.getElementById(id);
const reducedMotion = () => window.matchMedia("(prefers-reduced-motion: reduce)").matches;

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
    el("status").hidden = name !== "question" && name !== "result";
}

function titleCase(value) {
    return value.charAt(0) + value.slice(1).toLowerCase();
}

function updateStatus(questionNumber, questionTotal, score) {
    el("status-game").textContent = `${category}, ${titleCase(mode)} mode`;
    el("status-question").textContent = `Question ${questionNumber} of ${questionTotal}`;
    el("status-score").textContent = `Score ${score}`;
}

function runningTotal() {
    return lastResult ? lastResult.totalScore : 0;
}

// Setup

async function loadOptions() {
    try {
        const options = await callApi("GET", "/api/options");
        fillOptions(el("category-options"), "category", options.categories, (c) => c, null);
        fillOptions(el("mode-options"), "mode", options.modes, titleCase, (m) => MODE_RULES[m]);
    } catch (error) {
        showError(error.message);
    }
}

function fillOptions(container, name, values, label, rule) {
    container.replaceChildren();
    values.forEach((value, index) => {
        const input = document.createElement("input");
        input.type = "radio";
        input.name = name;
        input.value = value;
        input.checked = index === 0;

        const option = document.createElement("label");
        option.className = "option";
        const text = document.createElement("span");
        text.textContent = label(value);
        option.append(input, text);
        if (rule) {
            const ruleText = document.createElement("span");
            ruleText.className = "option-rule";
            ruleText.textContent = rule(value);
            option.append(ruleText);
        }
        container.append(option);
    });
}

function checkedValue(name) {
    const checked = document.querySelector(`input[name="${name}"]:checked`);
    return checked ? checked.value : null;
}

async function startGame(event) {
    event.preventDefault();
    clearError();
    el("start-button").disabled = true;
    try {
        category = checkedValue("category");
        mode = checkedValue("mode");
        const created = await callApi("POST", "/api/games", { category, mode });
        gameId = created.gameId;
        lastResult = null;
        results = [];
        const started = await callApi("POST", `/api/games/${gameId}/start`);
        questionArrivedAt = Date.now();
        showQuestion(started.question);
    } catch (error) {
        showError(error.message);
    } finally {
        el("start-button").disabled = false;
    }
}

// Question

function showQuestion(question) {
    currentQuestion = question;
    updateStatus(question.number, question.total, runningTotal());
    el("question-text").textContent = question.text;
    el("answer").value = "";
    el("submit-button").disabled = false;
    showView("question");
    el("answer").focus();
    startCountdown();
}

function isTimedMode() {
    return mode === "SPEED" || mode === "COMBO";
}

function startCountdown() {
    stopCountdown();
    el("countdown").hidden = !isTimedMode();
    if (!isTimedMode()) {
        return;
    }
    const endsAt = questionArrivedAt + COUNTDOWN_SECONDS * 1000;
    const tick = () => {
        const msLeft = Math.max(0, endsAt - Date.now());
        el("countdown-bar").style.width = `${(msLeft / (COUNTDOWN_SECONDS * 1000)) * 100}%`;
        if (msLeft > 0) {
            el("countdown-text").textContent = `${Math.ceil(msLeft / 1000)} s left`;
            el("countdown").classList.remove("over");
        } else {
            el("countdown-text").textContent = "No speed bonus now";
            el("countdown").classList.add("over");
            stopCountdown();
        }
    };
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
        el("answer").focus();
    }
}

// Result

function showResult(result) {
    lastResult = result;
    results.push(result);
    resetReveal();

    // The score and points wait for the reveal, so they do not give the tier away early.
    updateStatus(currentQuestion.number, currentQuestion.total, result.totalScore - result.points);
    el("result-answer").textContent = saidText(result);
    el("meter-block").hidden = !result.valid;
    el("invalid-note").hidden = result.valid;
    showPoints(result);
    el("timer-note").hidden = !(isTimedMode() && result.nextQuestion);
    el("next-button").textContent = result.nextQuestion ? "Next question" : "See final score";
    showView("result");
    // Focus Next, so Enter goes on to the next question.
    el("next-button").focus();

    if (result.valid) {
        revealRarity(result);
    } else {
        showTier("Not a valid answer", "tier-NONE");
    }
}

function resetReveal() {
    clearTimeout(revealTimer);
    cancelAnimationFrame(countUpFrame);
    el("points").classList.remove("shown");
    el("tier").className = "tier";
    el("tier").textContent = "";
    el("percent").textContent = "0.0%";
    const marker = el("marker");
    marker.classList.add("no-slide");
    marker.style.left = "0";
    document.querySelectorAll(".landed").forEach((node) => node.classList.remove("landed"));
}

/** "Counts as" only shows when the matched name differs from what was typed, ignoring case and spaces. */
function saidText(result) {
    const said = `You said "${result.typed.trim()}".`;
    if (!result.valid) {
        return said;
    }
    const plain = (text) => text.toLowerCase().replace(/\s+/g, "");
    return plain(result.typed) === plain(result.matchedAnswer) ? said : `${said} Counts as ${result.matchedAnswer}.`;
}

function showPoints(result) {
    const points = el("points");
    points.replaceChildren();
    if (result.valid) {
        points.append(span("base", `${result.basePoints} base points`));
        for (const bonus of result.bonuses) {
            points.append(span("chip", `+${bonus.points} ${titleCase(bonus.name)}`));
        }
    }
    points.append(span("answer-total", `${result.points} points`));
}

function span(className, text) {
    const node = document.createElement("span");
    node.className = className;
    node.textContent = text;
    return node;
}

/** Where the marker sits, as a percent of the meter width. Rarer answers sit further right. */
function markerPosition(percent, tier) {
    const index = ZONES.findIndex((zone) => zone.tier === tier);
    const zone = ZONES[index];
    const shareOfZone = (zone.high - percent) / (zone.high - zone.low);
    // Keep the marker a little inside its zone, so it never sits on a border.
    const inside = Math.min(Math.max(shareOfZone, 0.06), 0.94);
    return (index + inside) * (100 / ZONES.length);
}

function revealRarity(result) {
    const percent = result.rarityPercent;
    el("percent-words").textContent = percent === 0
        ? "of players. Nobody had given this answer before you."
        : "of players gave this answer";
    el("meter").setAttribute("aria-label", `${titleCase(result.tier)}: ${percent.toFixed(1)}% of players gave this answer.`);
    const marker = el("marker");
    const target = `${markerPosition(percent, result.tier)}%`;

    if (reducedMotion()) {
        marker.style.left = target;
        el("percent").textContent = `${percent.toFixed(1)}%`;
        landTier(result.tier);
        return;
    }

    // Wait two frames so the browser draws the marker at the left before it slides.
    requestAnimationFrame(() => requestAnimationFrame(() => {
        marker.classList.remove("no-slide");
        marker.style.left = target;
        countUp(percent);
    }));
    revealTimer = setTimeout(() => landTier(result.tier), REVEAL_MS);
}

/** Counts the percent up from 0 with the same ease out as the marker slide. */
function countUp(percent) {
    const startedAt = performance.now();
    const step = (now) => {
        const progress = Math.min((now - startedAt) / REVEAL_MS, 1);
        const eased = 1 - Math.pow(1 - progress, 3);
        el("percent").textContent = `${(percent * eased).toFixed(1)}%`;
        if (progress < 1) {
            countUpFrame = requestAnimationFrame(step);
        }
    };
    countUpFrame = requestAnimationFrame(step);
}

function landTier(tier) {
    document.querySelectorAll(`[data-tier="${tier}"]`).forEach((node) => node.classList.add("landed"));
    showTier(titleCase(tier), `tier-${tier}`);
}

function showTier(text, className) {
    const tier = el("tier");
    tier.textContent = text;
    tier.classList.add(className, "shown");
    el("points").classList.add("shown");
    updateStatus(currentQuestion.number, currentQuestion.total, lastResult.totalScore);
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

// End

function showEnd(summary) {
    el("final-score").textContent = summary.totalScore;
    el("end-game").textContent = `${summary.category}, ${titleCase(summary.mode)} mode.`;
    el("rarest").textContent = rarestText();
    const rows = el("answer-rows");
    rows.replaceChildren();
    for (const answer of summary.answers) {
        rows.append(answerRow(answer));
    }
    showView("end");
    el("play-again-button").focus();
}

/** The summary has no rarity percent, so this uses the results the page kept during the game. */
function rarestText() {
    const valid = results.filter((result) => result.valid);
    if (valid.length === 0) {
        return "No valid answers this game.";
    }
    const rarest = valid.reduce((best, result) => (result.rarityPercent < best.rarityPercent ? result : best));
    if (rarest.rarityPercent === 0) {
        return `Rarest answer: ${rarest.matchedAnswer}. Nobody had given it before you.`;
    }
    return `Rarest answer: ${rarest.matchedAnswer}, given by ${rarest.rarityPercent.toFixed(1)}% of players.`;
}

function answerRow(answer) {
    const row = document.createElement("tr");
    row.append(cell(answer.number), cell(answer.questionText));
    if (answer.valid) {
        row.append(cell(answer.matchedAnswer), cell(titleCase(answer.tier), `tier-${answer.tier}`));
    } else {
        row.append(cell(answer.typed, "not-valid"), cell("Not valid", "not-valid"));
    }
    row.append(cell(answer.points, "num"));
    return row;
}

function cell(value, className) {
    const td = document.createElement("td");
    td.textContent = value;
    if (className) {
        td.className = className;
    }
    return td;
}

function playAgain() {
    gameId = null;
    lastResult = null;
    results = [];
    clearError();
    showView("setup");
    el("start-button").focus();
}

// Wiring

el("setup-form").addEventListener("submit", startGame);
el("answer-form").addEventListener("submit", submitAnswer);
el("next-button").addEventListener("click", next);
el("play-again-button").addEventListener("click", playAgain);

loadOptions();
