const canvas = document.getElementById("gameCanvas");
const ctx = canvas.getContext("2d");
const statusText = document.getElementById("statusText");
const baseHpEl = document.getElementById("baseHp");
const goldEl = document.getElementById("gold");
const waveEl = document.getElementById("wave");
const towerCostEl = document.getElementById("towerCost");
const messageEl = document.getElementById("message");
const startWaveBtn = document.getElementById("startWaveBtn");
const resetBtn = document.getElementById("resetBtn");

async function callApi(url, method = "GET", body = null) {
    const options = { method };
    if (body != null) {
        options.headers = { "Content-Type": "application/json" };
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    const data = await response.json();

    if (!response.ok) {
        messageEl.textContent = data.message || "エラーが発生しました";
        return null;
    }

    if (method !== "GET") {
        messageEl.textContent = "";
    }
    updateHud(data);
    draw(data);
    return data;
}

function updateHud(state) {
    statusText.textContent = state.status;
    baseHpEl.textContent = state.baseHp;
    goldEl.textContent = state.gold;
    waveEl.textContent = `${state.currentWave} / ${state.maxWave}`;
    towerCostEl.textContent = state.towerCost;

    startWaveBtn.disabled = state.status != "PREPARING";
}

startWaveBtn.addEventListener("click", () => {
    callApi("/api/game/wave", "POST");
});
resetBtn.addEventListener("click", () => {
    callApi("/api/game/reset", "POST");
})
canvas.addEventListener("click", (event) => {
    const rect = canvas.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const y = event.clientY - rect.top;
    callApi("/api/game/towers", "POST", { x, y });
});

function draw(state) {
    // 1. 前のフレームの絵を全部消す
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    // 2. 敵が通る道（ルート）を描く
    if (state.route.length > 0) {
        ctx.beginPath();
        ctx.moveTo(state.route[0].x, state.route[0].y);
        for (let i = 1; i < state.route.length; i++) {
            ctx.lineTo(state.route[i].x, state.route[i].y);
        }
        ctx.strokeStyle = "#8b6f47";
        ctx.lineWidth = 36;
        ctx.lineJoin = "round";
        ctx.stroke();

        // ゴール地点（拠点）を黄色の四角で描く
        const goal = state.route[state.route.length - 1];
        ctx.fillStyle = "#f1c40f";
        ctx.fillRect(goal.x - 20, goal.y - 20, 20, 40);
    }

    // 3. タワーを描く（射程円 ＋ 本体）
    for (const tower of state.towers) {
        // 射程範囲の薄い円
        ctx.beginPath();
        ctx.arc(tower.x, tower.y, tower.range, 0, Math.PI * 2);
        ctx.fillStyle = "rgba(100, 180, 255, 0.15)";
        ctx.fill();
        ctx.strokeStyle = "rgba(100, 180, 255, 0.5)";
        ctx.lineWidth = 1;
        ctx.stroke();

        // タワー本体（青い円）
        ctx.beginPath();
        ctx.arc(tower.x, tower.y, 16, 0, Math.PI * 2);
        ctx.fillStyle = "#3498db";
        ctx.fill();
    }

    // 4. 敵とHPバーを描く
    for (const enemy of state.enemies) {
        // 敵本体（赤い円）
        ctx.beginPath();
        ctx.arc(enemy.x, enemy.y, 12, 0, Math.PI * 2);
        ctx.fillStyle = "#e74c3c";
        ctx.fill();

        // 頭上のHPバー（背景の赤 ＋ 残りHPの緑）
        const barWidth = 28;
        const hpRatio = enemy.currentHp / enemy.maxHp;
        ctx.fillStyle = "#550000";
        ctx.fillRect(enemy.x - barWidth / 2, enemy.y - 22, barWidth, 5);
        ctx.fillStyle = "#2ecc71";
        ctx.fillRect(enemy.x - barWidth / 2, enemy.y - 22, barWidth * hpRatio, 5);
    }

    // 5. 勝敗が決まったら画面中央に文字を出す
    if (state.status === "VICTORY" || state.status === "GAME_OVER") {
        ctx.fillStyle = "rgba(0, 0, 0, 0.5)";
        ctx.fillRect(0, 0, canvas.width, canvas.height);

        ctx.fillStyle = state.status === "VICTORY" ? "#2ecc71" : "#e74c3c";
        ctx.font = "bold 48px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText(state.status, canvas.width / 2, canvas.height / 2);
    }
}
callApi("/api/game/state");
setInterval(() => callApi("/api/game/state"), 50);