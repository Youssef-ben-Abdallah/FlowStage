(() => {
    document.querySelector(".secret button")?.addEventListener("click", event => {
        const button = event.currentTarget;
        const input = button.previousElementSibling;
        const visible = input.type === "password";
        input.type = visible ? "text" : "password";
        button.textContent = visible ? "Masquer" : "Afficher";
        button.setAttribute("aria-pressed", String(visible));
    });

    document.querySelectorAll("[data-submit]").forEach(select =>
        select.addEventListener("change", () => select.form.requestSubmit()));
    const normalize = text => text.normalize("NFD").replace(/\p{M}/gu, "").toLowerCase();
    function enhanceTables() {
        document.querySelectorAll("table:not([data-filtered])").forEach(table => {
            const rows = Array.from(table.tBodies[0]?.rows || []);
            if (rows.length < 3 || !table.tHead || table.closest(".card")?.querySelector(".filter-bar,.toolbar")) return;
            table.dataset.filtered = "true";
            const tools = document.createElement("div");
            tools.className = "tools";
            const search = document.createElement("input");
            search.type = "search";
            search.placeholder = "Filtrer cette page…";
            search.setAttribute("aria-label", "Filtrer les lignes affichées");
            const count = document.createElement("output");
            count.setAttribute("aria-live", "polite");
            const print = document.createElement("button");
            print.type = "button";
            print.className = "btn btn-secondary btn-sm";
            print.textContent = "Imprimer";
            print.onclick = () => window.print();
            tools.append(search, count, print);
            table.before(tools);
            const index = rows.map(row => {
                const clone = row.cloneNode(true);
                clone.querySelectorAll("button,form").forEach(el => el.remove());
                return normalize(clone.textContent);
            });
            function filter() {
                const term = normalize(search.value.trim());
                rows.forEach((row, i) => row.hidden = !index[i].includes(term));
                const visible = rows.filter(row => !row.hidden).length;
                count.textContent = visible ? visible + " / " + rows.length : "Aucun résultat";
            }
            search.addEventListener("input", filter);
            filter();
        });
    }
    enhanceTables();
    const content = document.querySelector("#content-area");
    if (content) new MutationObserver(enhanceTables).observe(content, {childList:true, subtree:true});
})();

// The application stores local wall times, without a time zone.
(() => {
    const escapeText = value => (value || "").replace(/\\/g, "\\\\")
        .replace(/\r\n?|\n/g, "\\n").replace(/[;,]/g, "\\$&");
    const encoder = new TextEncoder();
    function fold(line) {
        let bytes = 0, result = "";
        for (const character of line) {
            const length = encoder.encode(character).length;
            if (bytes + length > 75) {
                result += "\r\n ";
                bytes = 1;
            }
            result += character;
            bytes += length;
        }
        return result;
    }
    document.addEventListener("click", event => {
        const button = event.target.closest("[data-meeting]");
        if (!button) return;
        const {meeting, date, topic, place} = button.dataset;
        if (!/^\d+$/.test(meeting) || !/^\d{4}-\d\d-\d\dT\d\d:\d\d/.test(date)) return;
        const start = date.slice(0, 16).replace(/[-:]/g, "") + "00";
        const now = new Date().toISOString().replace(/[-:]/g, "").split(".")[0] + "Z";
        const calendar = [
            "BEGIN:VCALENDAR", "VERSION:2.0", "PRODID:-//IIT//Stages//FR", "BEGIN:VEVENT",
            "UID:reunion-" + meeting + "@stages.iit", "DTSTAMP:" + now, "DTSTART:" + start,
            "SUMMARY:" + escapeText(topic), "LOCATION:" + escapeText(place),
            "END:VEVENT", "END:VCALENDAR", ""
        ].map(fold).join("\r\n");
        const link = document.createElement("a");
        link.href = URL.createObjectURL(new Blob([calendar], {type:"text/calendar;charset=utf-8"}));
        link.download = "reunion-" + meeting + ".ics";
        link.click();
        setTimeout(() => URL.revokeObjectURL(link.href), 30000);
    });
})();

document.querySelectorAll("[data-demo]").forEach(button => {
    button.onclick = () => {
        const form = document.querySelector("#login-form");
        form.elements.username.value = button.dataset.demo;
        form.elements.password.value = button.dataset.key;
        form.requestSubmit();
    };
});
