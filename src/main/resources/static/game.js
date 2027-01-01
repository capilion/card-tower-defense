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
const soundToggleBtn = document.getElementById("soundToggleBtn");
const shopCardsEl = document.getElementById("shopCards");
const rewardModalEl = document.getElementById("rewardModal");
const rewardCardsEl = document.getElementById("rewardCards");

// ============================================================
// 1. タワー用PNGスプライト管理
//    Blenderで作った透過PNGを src/main/resources/static/images/ に
//    同名で上書き保存するだけで、JSを変えずに見た目を差し替えられます！
// ============================================================
const TOWER_SPRITE_PATHS = {
    BASIC: "/images/tower-basic.png",
    SNIPER: "/images/tower-sniper.png",
    CANNON: "/images/tower-cannon.png",
    FROST: "/images/tower-frost.png",
};

const TOWER_FALLBACK_COLORS = {
    BASIC: "#3498db",
    SNIPER: "#2ecc71",
    CANNON: "#e74c3c",
    FROST: "#38bdf8",
};

const TOWER_BADGE_COLORS = {
    SNIPER: "#facc15",
    CANNON: "#fb923c",
    FROST: "#38bdf8",
};

const towerSprites = {};
for (const [type, src] of Object.entries(TOWER_SPRITE_PATHS)) {
    const img = new Image();
    img.src = src;
    towerSprites[type] = img;
}

// 表示するメインPNGの優先順位（後から取った強い進化を優先表示）
function pickPrimaryTowerType(unlockedTypes) {
    if (!unlockedTypes || unlockedTypes.length === 0) {
        return "BASIC";
    }
    if (unlockedTypes.includes("CANNON")) return "CANNON";
    if (unlockedTypes.includes("FROST")) return "FROST";
    if (unlockedTypes.includes("SNIPER")) return "SNIPER";
    return "BASIC";
}

// ============================================================
// 2. 効果音システム（外部ソフト不要のブラウザ標準Web Audio API）
//    ※ 将来 static/sounds/place.mp3 等を置けばファイル再生にも拡張可能
// ============================================================
let soundEnabled = true;
let audioCtx = null;

function playTone(freq, durationSec, type = "sine", volume = 0.08, delaySec = 0) {
    if (!soundEnabled) return;
    const AudioContextClass = window.AudioContext || window.webkitAudioContext;
    if (!AudioContextClass) return;
    if (!audioCtx) {
        audioCtx = new AudioContextClass();
    }
    if (audioCtx.state === "suspended") {
        audioCtx.resume();
    }

    const startTime = audioCtx.currentTime + delaySec;
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, startTime);
    gain.gain.setValueAtTime(volume, startTime);
    gain.gain.exponentialRampToValueAtTime(0.001, startTime + durationSec);

    osc.connect(gain);
    gain.connect(audioCtx.destination);
    osc.start(startTime);
    osc.stop(startTime + durationSec);
}

const sfx = {
    place: () => {
        playTone(220, 0.07, "triangle", 0.1);
        playTone(330, 0.09, "triangle", 0.08, 0.04);
    },
    buy: () => {
        playTone(587, 0.08, "sine", 0.09);
        playTone(880, 0.14, "sine", 0.09, 0.06);
    },
    evolve: () => {
        playTone(523, 0.1, "triangle", 0.1, 0.0);
        playTone(659, 0.1, "triangle", 0.1, 0.08);
        playTone(784, 0.12, "triangle", 0.1, 0.16);
        playTone(1046, 0.22, "triangle", 0.11, 0.24);
    },
    wave: () => {
        playTone(262, 0.14, "sawtooth", 0.06, 0.0);
        playTone(392, 0.2, "sawtooth", 0.06, 0.1);
    },
    error: () => {
        playTone(150, 0.14, "square", 0.06);
    },
};

// ============================================================
// 3. API通信 ＆ UI状態管理
// ============================================================
const STATUS_LABELS = {
    PREPARING: "準備中",
    IN_WAVE: "ウェーブ進行中",
    REWARD_SELECTION: "報酬選択中",
    VICTORY: "勝利！",
    GAME_OVER: "ゲームオーバー",
};

let lastShopSignature = "";
let lastRewardSignature = "";

function showMessage(text, isInfo = false) {
    messageEl.textContent = text;
    messageEl.classList.toggle("info", isInfo);
}

async function callApi(url, method = "GET", body = null) {
    const options = { method };
    if (body != null) {
        options.headers = { "Content-Type": "application/json" };
        options.body = JSON.stringify(body);
    }
    const response = await fetch(url, options);
    const data = await response.json();

    if (!response.ok) {
        showMessage(data.message || "エラーが発生しました", false);
        if (method !== "GET") {
            sfx.error();
        }
        return null;
    }

    updateHud(data);
    renderShop(data);
    renderRewardModal(data);
    draw(data);
    return data;
}

function updateHud(state) {
    statusText.textContent = STATUS_LABELS[state.status] || state.status;
    baseHpEl.textContent = `${state.baseHp} / ${state.maxBaseHp}`;
    goldEl.textContent = state.gold;
    waveEl.textContent = `${state.currentWave} / ${state.maxWave}`;
    towerCostEl.textContent = state.towerCost;

    startWaveBtn.disabled = state.status !== "PREPARING";
}

function renderShop(state) {
    const isEnded = state.status === "VICTORY" || state.status === "GAME_OVER";
    const cards = state.shopCards || [];
    const signature = JSON.stringify({
        gold: state.gold,
        isEnded,
        ids: cards.map((c) => c.id),
    });
    if (signature === lastShopSignature) {
        return;
    }
    lastShopSignature = signature;

    shopCardsEl.innerHTML = "";
    for (const card of cards) {
        const btn = document.createElement("button");
        btn.className = "card-btn";
        btn.disabled = isEnded || state.gold < card.cost;
        btn.innerHTML = `
            <div class="card-header">
                <span class="card-title">${card.name}</span>
                <span class="card-cost">${card.cost}G</span>
            </div>
            <div class="card-desc">${card.description}</div>
        `;
        btn.addEventListener("click", async () => {
            const updated = await callApi("/api/game/shop/buy", "POST", { cardId: card.id });
            if (updated) {
                sfx.buy();
                showMessage(`「${card.name}」を購入しました！`, true);
            }
        });
        shopCardsEl.appendChild(btn);
    }
}

function renderRewardModal(state) {
    const rewards = state.pendingRewardCards || [];
    const shouldShow = state.status === "REWARD_SELECTION" && rewards.length > 0;
    const signature = JSON.stringify({
        shouldShow,
        ids: rewards.map((c) => c.id),
    });
    if (signature === lastRewardSignature) {
        return;
    }
    lastRewardSignature = signature;

    rewardModalEl.classList.toggle("hidden", !shouldShow);
    if (!shouldShow) {
        rewardCardsEl.innerHTML = "";
        return;
    }

    rewardCardsEl.innerHTML = "";
    for (const card of rewards) {
        const btn = document.createElement("button");
        btn.className = "reward-card";
        btn.innerHTML = `
            <span class="reward-tag">進化報酬（無料）</span>
            <div class="card-title">${card.name}</div>
            <div class="card-desc">${card.description}</div>
        `;
        btn.addEventListener("click", async () => {
            const updated = await callApi("/api/game/rewards/select", "POST", { cardId: card.id });
            if (updated) {
                sfx.evolve();
                showMessage(`進化カード「${card.name}」を獲得！全タワーが進化しました！`, true);
            }
        });
        rewardCardsEl.appendChild(btn);
    }
}

// ============================================================
// 4. 操作イベント登録
// ============================================================
startWaveBtn.addEventListener("click", async () => {
    const updated = await callApi("/api/game/wave", "POST");
    if (updated) {
        sfx.wave();
        showMessage(`Wave ${updated.currentWave} 開始！`, true);
    }
});

resetBtn.addEventListener("click", async () => {
    const updated = await callApi("/api/game/reset", "POST");
    if (updated) {
        showMessage("ゲームをリセットしました", true);
    }
});

soundToggleBtn.addEventListener("click", () => {
    soundEnabled = !soundEnabled;
    soundToggleBtn.textContent = soundEnabled ? "効果音: ON" : "効果音: OFF";
    if (soundEnabled) {
        sfx.buy();
    }
});

canvas.addEventListener("click", async (event) => {
    const rect = canvas.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const y = event.clientY - rect.top;
    const updated = await callApi("/api/game/towers", "POST", { x, y });
    if (updated) {
        sfx.place();
        showMessage("", true);
    }
});

// ============================================================
// 5. Canvas描画（PNGスプライト＋進化バッジ＋スロウ演出）
// ============================================================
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
        ctx.lineCap = "round";
        ctx.stroke();

        // ゴール地点（拠点）を黄色の四角で描く
        const goal = state.route[state.route.length - 1];
        ctx.fillStyle = "#f1c40f";
        ctx.fillRect(goal.x - 20, goal.y - 22, 20, 44);
    }

    // 3. タワーを描く（射程円 ＋ PNGスプライト ＋ 進化バッジ）
    const spriteSize = 48;
    for (const tower of state.towers) {
        const primaryType = pickPrimaryTowerType(tower.unlockedTypes);

        // 射程範囲の薄い円
        ctx.beginPath();
        ctx.arc(tower.x, tower.y, tower.range, 0, Math.PI * 2);
        ctx.fillStyle = "rgba(100, 180, 255, 0.12)";
        ctx.fill();
        ctx.strokeStyle = "rgba(100, 180, 255, 0.4)";
        ctx.lineWidth = 1;
        ctx.stroke();

        // PNGスプライト描画（狙っている敵の方向へ回転・読み込み前はフォールバック円）
        const sprite = towerSprites[primaryType];
        if (sprite && sprite.complete && sprite.naturalWidth > 0) {
            ctx.save();
            ctx.translate(tower.x, tower.y);
            // 画像の上方向（12時方向）を砲身の正面として回転させる
            ctx.rotate((tower.facingAngleRadians ?? -Math.PI / 2) + Math.PI / 2);
            ctx.drawImage(
                sprite,
                -spriteSize / 2,
                -spriteSize / 2,
                spriteSize,
                spriteSize
            );
            ctx.restore();
        } else {
            ctx.beginPath();
            ctx.arc(tower.x, tower.y, 18, 0, Math.PI * 2);
            ctx.fillStyle = TOWER_FALLBACK_COLORS[primaryType] || "#3498db";
            ctx.fill();
        }

        // 重ね掛け進化している場合に分かりやすく下にドットバッジを表示
        const unlocked = tower.unlockedTypes || [];
        if (unlocked.length > 0) {
            const dotGap = 10;
            const startX = tower.x - ((unlocked.length - 1) * dotGap) / 2;
            unlocked.forEach((type, idx) => {
                ctx.beginPath();
                ctx.arc(startX + idx * dotGap, tower.y + spriteSize / 2 + 4, 4, 0, Math.PI * 2);
                ctx.fillStyle = TOWER_BADGE_COLORS[type] || "#ffffff";
                ctx.fill();
                ctx.strokeStyle = "#0f172a";
                ctx.lineWidth = 1.5;
                ctx.stroke();
            });
        }
    }

    // 4. 敵とHPバーを描く（スロウ中は氷色リング＋青み表示）
    for (const enemy of state.enemies) {
        if (enemy.slowed) {
            ctx.beginPath();
            ctx.arc(enemy.x, enemy.y, 16, 0, Math.PI * 2);
            ctx.fillStyle = "rgba(56, 189, 248, 0.35)";
            ctx.fill();
        }

        ctx.beginPath();
        ctx.arc(enemy.x, enemy.y, 12, 0, Math.PI * 2);
        ctx.fillStyle = enemy.slowed ? "#38bdf8" : "#e74c3c";
        ctx.fill();

        // 頭上のHPバー
        const barWidth = 28;
        const hpRatio = Math.max(0, enemy.currentHp / enemy.maxHp);
        ctx.fillStyle = "#550000";
        ctx.fillRect(enemy.x - barWidth / 2, enemy.y - 22, barWidth, 5);
        ctx.fillStyle = "#2ecc71";
        ctx.fillRect(enemy.x - barWidth / 2, enemy.y - 22, barWidth * hpRatio, 5);
    }

    // 5. 勝敗が決まったら画面中央に文字を出す
    if (state.status === "VICTORY" || state.status === "GAME_OVER") {
        ctx.fillStyle = "rgba(0, 0, 0, 0.55)";
        ctx.fillRect(0, 0, canvas.width, canvas.height);

        ctx.fillStyle = state.status === "VICTORY" ? "#2ecc71" : "#e74c3c";
        ctx.font = "bold 48px sans-serif";
        ctx.textAlign = "center";
        ctx.fillText(state.status, canvas.width / 2, canvas.height / 2);
    }
}

callApi("/api/game/state");
setInterval(() => callApi("/api/game/state"), 50);
