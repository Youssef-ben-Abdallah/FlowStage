(() => {
    const normalize = text => text.normalize("NFD").replace(/\p{M}/gu,"").toLowerCase();
    const fmt = new Intl.DateTimeFormat("fr-FR", {day:"numeric",month:"short",year:"numeric"});
    function summarize(s) {
        const now = new Date();
        const today = Date.UTC(now.getFullYear(),now.getMonth(),now.getDate());
        const active = ["EN_ATTENTE","EN_COURS"].includes(s.statut);
        const milestone = active && s.prochaineEtape && s.prochaineEtape <= s.fin;
        const due = milestone ? s.prochaineEtape : s.fin;
        const days = (Date.parse(due + "T00:00:00Z") - today) / 86400000;
        return {...s, due, active, days, milestone, late: active && days < 0,
            soon: active && days >= 0 && days <= 7, missing: active && !s.encadrant};
    }

    function exportRows(rows) {
        function cell(value) {
            let s = String(value ?? "").replace(/[\r\n\t]/g," ");
            if (/^\s*[=+@-]/.test(s)) s = "'" + s;
            return '"' + s.replace(/"/g,'""') + '"';
        }
        const data = [["Stage","Étudiant","Entreprise","Encadrant","Statut","Avancement (%)","Fin","Étape en attente","Étapes validées","Total étapes"],
            ...rows.map(s => [s.titre,s.etudiant,s.entreprise,s.encadrant,s.statut,s.avancement,s.fin,s.prochaineEtape,s.validees,s.etapes])];
        const csv = data.map(row => row.map(cell).join(";")).join("\r\n");
        const link = document.createElement("a");
        link.href = URL.createObjectURL(new Blob(["\ufeff",csv],{type:"text/csv;charset=utf-8"}));
        link.download = "suivi-stages.csv";
        link.click();
        setTimeout(() => URL.revokeObjectURL(link.href),30000);
    }

    async function mountBoard(host, load, open) {
        host.textContent = "Chargement des échéances…";
        let items;
        try {
            items = (await load()).map(summarize);
        } catch {
            host.innerHTML = '<button class="board-control">Suivi indisponible · Réessayer</button>';
            host.firstChild.onclick = () => mountBoard(host,load,open);
            return;
        }
        host.innerHTML = `
          <div class="board-panel tw-min-w-0">
            <header class="board-head">
                <h2>Suivi des échéances</h2>
                <button class="board-control" data-export>Exporter CSV</button>
            </header>
            <div class="board-search">
                <input class="board-control" type="search" aria-label="Rechercher un dossier" placeholder="Stage, nom, entreprise…">
                <select class="board-control" aria-label="Trier les dossiers">
                    <option value="due">Échéance proche</option>
                    <option value="progress">Avancement croissant</option>
                    <option value="name">Étudiant A – Z</option>
                </select>
            </div>
            <div data-filters></div>
            <div data-results></div>
            <footer>
                <output aria-live="polite"></output>
                <button class="board-control" data-prev aria-label="Page précédente">←</button>
                <button class="board-control" data-next aria-label="Page suivante">→</button>
            </footer>
          </div>
          <aside class="summary">
            <h2>Progression</h2>
            <span>Moyenne de la sélection</span>
            <div class="ring"><strong></strong></div>
            <span data-steps></span>
          </aside>`;
        host.querySelector("[data-export]").prepend(Portal.icon("download"));
        const q = selector => host.querySelector(selector);
        const filters = {all:"Tous",late:"En retard",soon:"Sous 7 jours",missing:"Sans encadrant"};
        let selected = "all", page = 0;
        const buttons = Object.entries(filters).map(([key,label]) => {
            const button = document.createElement("button");
            button.className = "signal";
            button.innerHTML = '<strong></strong><span></span>';
            button.lastChild.textContent = label;
            button.onclick = () => {selected = key; reset()};
            q("[data-filters]").append(button);
            return {key,button};
        });

        function render() {
            const term = normalize(q("input").value.trim());
            const matches = items.filter(s => normalize([s.titre,s.etudiant,s.encadrant,s.entreprise].join(" ")).includes(term));
            const accepts = (s,key) => key === "all" || s[key];
            for (const {key,button} of buttons) {
                button.firstChild.textContent = matches.filter(s => accepts(s,key)).length;
                button.setAttribute("aria-pressed", String(key === selected));
            }
            const order = q("select").value;
            const result = matches.filter(s => accepts(s,selected)).sort((a,b) => {
                if (order === "name") return a.etudiant.localeCompare(b.etudiant,"fr");
                if (order === "progress") return a.avancement - b.avancement;
                return Number(b.active) - Number(a.active) || a.days - b.days;
            });
            const total = field => result.reduce((sum,s) => sum + s[field],0);
            const avg = Math.round(10 * total("avancement") / (result.length || 1)) / 10;
            q(".ring").style.background = "conic-gradient(#ffbe77 " + avg + "%, #36635b 0)";
            q(".ring strong").textContent = result.length ? avg.toLocaleString("fr-FR") + " %" : "—";
            q("[data-steps]").textContent = total("validees") + " / " + total("etapes") + " étapes validées";
            const start = page * 4;
            q("output").textContent = result.length ? (start+1) + "–" + Math.min(start+4,result.length) + " sur " + result.length : "Aucun dossier pour cette sélection";
            q("[data-prev]").hidden = page === 0;
            q("[data-next]").hidden = start + 4 >= result.length;
            q("[data-export]").disabled = !result.length;
            q("[data-export]").onclick = () => exportRows(result);
            q("[data-results]").replaceChildren();
            for (const s of result.slice(start,start+4)) {
                const row = document.createElement("button");
                row.className = "dossier";
                row.innerHTML = `<span class="avatar"></span>
                  <div class="dossier-name"><strong></strong><span></span></div>
                  <div class="completion"><div data-progress></div><div class="track"><div></div></div></div>
                  <div class="due"><b></b><div data-date></div></div><span class="chev">›</span>`;
                row.querySelector(".avatar").textContent = Portal.initials(s.etudiant);
                row.querySelector("strong").textContent = s.etudiant + " · " + s.entreprise;
                row.querySelector(".dossier-name span").textContent = s.titre;
                row.querySelector("[data-progress]").textContent = s.avancement + " %";
                row.querySelector(".track div").style.width = s.avancement + "%";
                row.querySelector("b").textContent = s.late ? "Retard de " + (-s.days) + " j" : s.soon ? (s.days ? "Dans " + s.days + " j" : "Aujourd’hui") : Portal.statuses[s.statut];
                row.querySelector("b").classList.toggle("late",s.late);
                row.querySelector("[data-date]").textContent = (s.milestone ? "Étape · " : "Fin · ") + fmt.format(new Date(s.due+"T12:00:00"));
                row.onclick = () => open(s.id);
                q("[data-results]").append(row);
            }
        }
        function reset() {page = 0; render()}
        q("input").oninput = reset;
        q("select").onchange = reset;
        q("[data-prev]").onclick = () => {page--; render()};
        q("[data-next]").onclick = () => {page++; render()};
        render();
    }
    window.mountBoard = mountBoard;
    document.querySelectorAll("[data-board]").forEach(host => mountBoard(host, async () => {
        const response = await fetch("/espace/pilotage", {headers:{Accept:"application/json"}});
        if (response.redirected || response.status === 401) return location.assign("/login");
        if (!response.ok) throw new Error();
        return response.json();
    }, id => location.assign("/" + host.dataset.board + "/stages/" + id)));
})();
