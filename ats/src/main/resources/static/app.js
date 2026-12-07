const form = document.getElementById("call-form");
const phoneInput = document.getElementById("phone-number");
const startButton = document.getElementById("start-call");
const cancelButton = document.getElementById("cancel-call");
const statusMessage = document.getElementById("call-status");
const historyStatus = document.getElementById("history-status");
const historyRows = document.getElementById("history-rows");

//JavaScript-объект
//Слева записаны значения, которые присылает сервер, справа - надписи для пользователя
const eventNames = {
    INCOMING: "Входящий звонок",
    CANCELLED: "Отменили",
    ANSWERED: "Ответили",
    ENDED: "Завершили"
};

let historyLoading = false;//мы сейчас ждём ответ на запрос истории?
let lastHistoryJson = null;//хранит предыдущий список в виде строки для сравнения

form.addEventListener("submit", (event) => {
    event.preventDefault();
    sendCallCommand("POST");
});

cancelButton.addEventListener("click", () => {
    sendCallCommand("DELETE");
});

async function sendCallCommand(method) {
    const phoneNumber = phoneInput.value.trim();

    if (phoneNumber === "") {
        statusMessage.textContent = "Введите номер телефона.";
        return;
    }

    const isStartCall = method === "POST";
    const url = isStartCall
        ? "/calls"
        : `/calls/${encodeURIComponent(phoneNumber)}`;
    const options = { method: method };

    //добавление настроек только для POST
    if (isStartCall) {
        options.headers = {
            "Content-Type": "application/json"
        };
        options.body = JSON.stringify({ phoneNumber: phoneNumber });
    }

    startButton.disabled = true;
    cancelButton.disabled = true;
    statusMessage.textContent = "Отправляем команду…";

    try {
        const response = await fetch(url, options);

        if (response.ok) {
            statusMessage.textContent = isStartCall
                ? "Звонок добавлен в очередь."
                : "Звонок отменён.";
        } else if (response.status === 400) {
            statusMessage.textContent = isStartCall
                ? "Звонок с этим номером уже есть в очереди."
                : "Не удалось отменить звонок. Проверь, есть ли номер в очереди.";
        } else if (response.status === 502) {
            statusMessage.textContent = "АТС не смогла получить ответ от «Телефонии».";
        } else {
            statusMessage.textContent = `Ошибка запроса (HTTP ${response.status}).`;
        }
    } catch {
        statusMessage.textContent = "Не удалось выполнить запрос к АТС.";
    } finally {
        startButton.disabled = false;
        cancelButton.disabled = false;
    }
}

async function loadHistory() {
    if (historyLoading) {
        return;
    }

    historyLoading = true;
    let message;

    try {
        const response = await fetch("/history", { cache: "no-store" });

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const events = await response.json();
        const historyJson = JSON.stringify(events);

        //таблицу рисуем заново только тогда,
        //когда полученный список отличается от того, который уже показали
        if (historyJson !== lastHistoryJson) {
            renderHistory(events);
            lastHistoryJson = historyJson;
        }

        message = events.length === 0 ? "История пока пуста." : "";
    } catch {
        message = "Не удалось обновить историю.";
    } finally {
        historyLoading = false;
    }

    if (historyStatus.textContent !== message) {
        historyStatus.textContent = message;
    }
}

//берёт уже полученный список событий,
//формирует из него строки таблицы и вставляет их в <tbody>
function renderHistory(events) {
    const rows = document.createDocumentFragment();

    for (const event of events) {
        const row = document.createElement("tr");

        row.insertCell().textContent = eventNames[event.type] ?? event.type;

        const time = new Date(event.time).toLocaleString("ru-RU");
        const details = [time, `номер: ${event.phoneNumber}`];

        if (event.extensionNumber != null) {
            details.push(`аппарат: ${event.extensionNumber}`);
        }

        if (event.operatorName != null) {
            details.push(`оператор: ${event.operatorName}`);
        }

        row.insertCell().textContent = details.join(", ");
        rows.append(row);
    }

    historyRows.replaceChildren(rows);
}

loadHistory();
setInterval(loadHistory, 500);