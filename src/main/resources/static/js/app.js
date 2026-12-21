
const API = "/api";

async function request(url, options = {}) {
    const response = await fetch(API + url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        }
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        throw new Error(data.message || "Произошла ошибка.");
    }

    return data;
}

function showNotice(message, isError = false) {
    const notice = document.getElementById("notice");

    if (!notice) return;

    notice.textContent = message;
    notice.className = isError
        ? "notice error"
        : "notice success";

    notice.hidden = false;
}

function formData(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function numberFields(data, fields) {
    fields.forEach(field => {
        data[field] = Number(data[field]);
    });

    return data;
}

// ==================== СТРАНИЦА ИГРОКОВ ====================

async function initPlayersPage() {
    const list = document.getElementById("players-list");
    const count = document.getElementById("players-count");
    const empty = document.getElementById("empty-state");
    const createForm = document.getElementById("create-player-form");

    async function loadPlayers() {
        try {
            const players = await request("/players");

            list.replaceChildren();
            count.textContent = players.length + " игроков";
            empty.hidden = players.length !== 0;

            players.forEach(player => {
                const card = document.createElement("article");
                card.className = "player-card";

                const info = document.createElement("div");
                info.className = "player-info";

                const avatar = document.createElement("div");
                avatar.className = "player-avatar";
                avatar.textContent = player.name.charAt(0).toUpperCase();

                const details = document.createElement("div");

                const name = document.createElement("h3");
                name.textContent = player.name;

                const id = document.createElement("span");
                id.textContent = "PLAYER ID / " + player.id;

                details.append(name, id);
                info.append(avatar, details);

                const actions = document.createElement("div");
                actions.className = "player-actions";

                const selectButton = document.createElement("button");
                selectButton.className = "button primary";
                selectButton.textContent = "Открыть игру";

                selectButton.addEventListener("click", async () => {
                    try {
                        await request(`/players/${player.id}/select`, {
                            method: "POST"
                        });

                        window.location.href = "/game";
                    } catch (error) {
                        showNotice(error.message, true);
                    }
                });

                const menu = document.createElement("details");
                menu.className = "action-menu";

                const summary = document.createElement("summary");
                summary.className = "button secondary";
                summary.textContent = "Управление";

                const content = document.createElement("div");
                content.className = "action-content";

                const renameForm = document.createElement("form");

                const renameLabel = document.createElement("label");
                renameLabel.textContent = "Новое имя";

                const renameInput = document.createElement("input");
                renameInput.type = "text";
                renameInput.maxLength = 80;
                renameInput.value = player.name;
                renameInput.required = true;

                const renameButton = document.createElement("button");
                renameButton.type = "submit";
                renameButton.className = "button secondary";
                renameButton.textContent = "Переименовать";

                renameForm.append(
                    renameLabel,
                    renameInput,
                    renameButton
                );

                renameForm.addEventListener("submit", async event => {
                    event.preventDefault();

                    try {
                        const result = await request(
                            `/players/${player.id}`,
                            {
                                method: "PUT",
                                body: JSON.stringify({
                                    name: renameInput.value
                                })
                            }
                        );

                        showNotice(result.message);
                        await loadPlayers();
                    } catch (error) {
                        showNotice(error.message, true);
                    }
                });

                const deleteButton = document.createElement("button");
                deleteButton.type = "button";
                deleteButton.className = "button danger";
                deleteButton.textContent = "Удалить игрока";

                deleteButton.addEventListener("click", async () => {
                    if (!confirm(
                        "Удалить игрока и его игровую доску?"
                    )) {
                        return;
                    }

                    try {
                        const result = await request(
                            `/players/${player.id}`,
                            { method: "DELETE" }
                        );

                        showNotice(result.message);
                        await loadPlayers();
                    } catch (error) {
                        showNotice(error.message, true);
                    }
                });

                content.append(renameForm, deleteButton);
                menu.append(summary, content);

                actions.append(selectButton, menu);
                card.append(info, actions);

                list.append(card);
            });
        } catch (error) {
            showNotice(error.message, true);
        }
    }

    createForm.addEventListener("submit", async event => {
        event.preventDefault();

        const form = event.currentTarget;
        const input = document.getElementById("player-name");

        try {
            const result = await request("/players", {
                method: "POST",
                body: JSON.stringify({
                    name: input.value
                })
            });

            input.value = "";
            showNotice(result.message);
            await loadPlayers();
        } catch (error) {
            showNotice(error.message, true);
        }
    });

    await loadPlayers();
}

// ==================== ИГРОВАЯ СТРАНИЦА ====================

async function initGamePage() {
    const board = document.getElementById("battle-board");
    const unitsList = document.getElementById("units-list");
    const wallsList = document.getElementById("walls-list");

    let gameState = null;

    async function loadGame() {
        try {
            gameState = await request("/game");

            document.getElementById("player-name").textContent =
                gameState.player.name;

            renderBoard();
            renderUnits();
            renderWalls();
            updateUnitSelects();

        } catch (error) {
            if (error.message === "Сначала выберите игрока.") {
                window.location.href = "/";
                return;
            }

            showNotice(error.message, true);
        }
    }

    function renderBoard() {
        board.replaceChildren();

        const corner = document.createElement("div");
        corner.className = "board-corner";
        corner.textContent = "Y / X";
        board.append(corner);

        for (let x = 0; x < gameState.width; x++) {
            const axis = document.createElement("div");
            axis.className = "axis-cell";
            axis.textContent = x;
            board.append(axis);
        }

        gameState.cells.forEach((row, y) => {
            const yAxis = document.createElement("div");
            yAxis.className = "axis-cell";
            yAxis.textContent = y;
            board.append(yAxis);

            row.forEach(cell => {
                const element = document.createElement("div");

                element.className = "board-cell " + cell.cssClass;
                element.textContent = cell.value;
                element.title =
                    `Координаты: ${cell.x}, ${cell.y}`;

                board.append(element);
            });
        });
    }

    function renderUnits() {
        unitsList.replaceChildren();

        if (gameState.units.length === 0) {
            const empty = document.createElement("p");
            empty.className = "muted";
            empty.textContent = "На поле пока нет юнитов.";
            unitsList.append(empty);
            return;
        }

        gameState.units.forEach(unit => {
            const card = document.createElement("article");
            card.className = "object-card";

            const info = document.createElement("div");

            const title = document.createElement("strong");
            title.textContent = `U${unit.id} — ${unit.name}`;

            const coordinates = document.createElement("p");
            coordinates.textContent =
                `Координаты: ${unit.x}, ${unit.y}`;

            const health = document.createElement("p");
            health.textContent =
                `HP: ${unit.hp} · Скорость: ${unit.speed}`;

            const characteristics = document.createElement("p");
            characteristics.textContent =
                `Дальность: ${unit.range} · Урон: ${unit.damage}`;

            info.append(
                title,
                coordinates,
                health,
                characteristics
            );

            const deleteButton = document.createElement("button");
            deleteButton.className = "button danger";
            deleteButton.type = "button";
            deleteButton.textContent = "Удалить";

            deleteButton.addEventListener("click", async () => {
                try {
                    const result = await request(
                        `/game/units/${unit.id}`,
                        { method: "DELETE" }
                    );

                    showNotice(result.message);
                    await loadGame();
                } catch (error) {
                    showNotice(error.message, true);
                }
            });

            card.append(info, deleteButton);
            unitsList.append(card);
        });
    }

    function renderWalls() {
        wallsList.replaceChildren();

        if (gameState.walls.length === 0) {
            const empty = document.createElement("p");
            empty.className = "muted";
            empty.textContent = "На поле пока нет препятствий.";
            wallsList.append(empty);
            return;
        }

        gameState.walls.forEach(wall => {
            const card = document.createElement("article");
            card.className = "object-card";

            const info = document.createElement("div");

            const title = document.createElement("strong");
            title.textContent = `B${wall.id} — ${wall.name}`;

            const coordinates = document.createElement("p");
            coordinates.textContent =
                `Координаты: ${wall.x}, ${wall.y}`;

            const form = document.createElement("p");
            form.textContent = `Форма: ${wall.form}`;

            info.append(title, coordinates, form);

            const deleteButton = document.createElement("button");
            deleteButton.className = "button danger";
            deleteButton.type = "button";
            deleteButton.textContent = "Удалить";

            deleteButton.addEventListener("click", async () => {
                try {
                    const result = await request(
                        `/game/walls/${wall.id}`,
                        { method: "DELETE" }
                    );

                    showNotice(result.message);
                    await loadGame();
                } catch (error) {
                    showNotice(error.message, true);
                }
            });

            card.append(info, deleteButton);
            wallsList.append(card);
        });
    }

    function updateUnitSelects() {
        const selects = [
            document.getElementById("move-unit-select"),
            document.getElementById("shoot-unit-select")
        ];

        selects.forEach(select => {
            select.replaceChildren();

            gameState.units.forEach(unit => {
                const option = document.createElement("option");
                option.value = unit.id;
                option.textContent = `U${unit.id} — ${unit.name}`;
                select.append(option);
            });

            select.disabled = gameState.units.length === 0;
        });
    }

    // ==================== ДОБАВЛЕНИЕ ЮНИТА ====================

    document.getElementById("add-unit-form")
        .addEventListener("submit", async event => {
            event.preventDefault();

            const form = event.currentTarget;

            const data = numberFields(
                formData(form),
                ["x", "y", "form", "hp", "speed", "range", "damage"]
            );

            try {
                const result = await request("/game/units", {
                    method: "POST",
                    body: JSON.stringify(data)
                });

                showNotice(result.message);
                form.reset();
                await loadGame();
            } catch (error) {
                showNotice(error.message, true);
            }
        });

    // ==================== ДОБАВЛЕНИЕ ПРЕПЯТСТВИЯ ====================

    document.getElementById("add-wall-form")
        .addEventListener("submit", async event => {
            event.preventDefault();

            const form = event.currentTarget;

            const data = numberFields(
                formData(form),
                ["x", "y", "form"]
            );

            try {
                const result = await request("/game/walls", {
                    method: "POST",
                    body: JSON.stringify(data)
                });

                showNotice(result.message);
                form.reset();
                await loadGame();
            } catch (error) {
                showNotice(error.message, true);
            }
        });

    // ==================== ПЕРЕМЕЩЕНИЕ ЮНИТА ====================

    document.getElementById("move-unit-form")
        .addEventListener("submit", async event => {
            event.preventDefault();

            const data = formData(event.currentTarget);
            const id = Number(data.id);

            try {
                const result = await request(
                    `/game/units/${id}/move`,
                    {
                        method: "PUT",
                        body: JSON.stringify({
                            direction: Number(data.direction),
                            steps: Number(data.steps)
                        })
                    }
                );

                showNotice(result.message);
                await loadGame();
            } catch (error) {
                showNotice(error.message, true);
            }
        });

    // ==================== ВЫСТРЕЛ ====================

    document.getElementById("shoot-form")
        .addEventListener("submit", async event => {
            event.preventDefault();

            const data = formData(event.currentTarget);

            try {
                const result = await request("/game/shoot", {
                    method: "POST",
                    body: JSON.stringify({
                        id: Number(data.id),
                        direction: Number(data.direction)
                    })
                });

                showNotice(result.message);
                await loadGame();
            } catch (error) {
                showNotice(error.message, true);
            }
        });

    await loadGame();
}

// ==================== ЗАПУСК ====================

document.addEventListener("DOMContentLoaded", () => {
    const page = document.body.dataset.page;

    if (page === "players") {
        initPlayersPage();
    }

    if (page === "game") {
        initGamePage();
    }
});
