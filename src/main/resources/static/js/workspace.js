// Shared interactions for server-rendered pages and the REST client.
(() => {
    const icons = {
        dashboard:"M3 3h7v10H3zM14 3h7v6h-7zM3 17h7v4H3zM14 13h7v8h-7z",
        stages:"M3 7h18v14H3zM8 7V4h8v3M3 12q9 4 18 0M12 12v3",
        etudiants:"M2 9l10-5 10 5-10 5zM6 11v6q6 5 12 0v-6M22 9v7",
        enseignants:"M3 20v-2a5 5 0 015-5h2a5 5 0 015 5v2M13 7a4 4 0 11-8 0 4 4 0 018 0M17 4q6 3 0 7M18 14q4 1 4 6",
        entreprises:"M3 21h18M5 21V4l10-2v19M15 9h5v12M8 8h.5M11 8h.5M8 12h.5M11 12h.5M9 21v-5h2v5",
        reunions:"M3 5h18v16H3zM7 3v4M17 3v4M3 10h18M7 14h1M12 14h1M7 17h1",
        progress:"M3 20V4M3 20h18M7 15l5-6 4 3 5-7M16 5h5v5",
        exit:"M10 3H4v18h6M9 12h12M16 7l5 5-5 5",
        switch:"M5 8h15l-4-4M19 16H4l4 4",
        menu:"M3 6h18M3 12h18M3 18h18",
        download:"M12 3v12M7 10l5 5 5-5M4 15v5h16v-5",
        edit:"M4 16L17 3l4 4L8 20l-5 1zM14 6l4 4",
        trash:"M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M10 10v7M14 10v7"
    };
    function icon(name) {
        const svg = document.createElementNS("http://www.w3.org/2000/svg","svg");
        svg.setAttribute("viewBox","0 0 24 24");
        svg.setAttribute("aria-hidden","true");
        svg.setAttribute("class","glyph");
        const path = document.createElementNS(svg.namespaceURI,"path");
        path.setAttribute("d",icons[name] || icons.stages);
        svg.append(path);
        return svg;
    }
    const statuses = {EN_ATTENTE:"En attente",EN_COURS:"En cours",VALIDE:"Validé",TERMINE:"Terminé",ANNULE:"Annulé",
        PLANIFIEE:"Planifiée",REALISEE:"Réalisée",ANNULEE:"Annulée"};
    function enhance(root) {
        root.querySelectorAll(".nav-item, .nav-link").forEach(el => {
            if (el.classList.contains("active")) el.setAttribute("aria-current","page");
            if (!el.querySelector("svg")) el.prepend(icon((el.dataset.view || el.pathname).split(/[\/-]/).pop()));
        });
        root.querySelectorAll(".kpi-card").forEach((el,i) => {
            const value = el.querySelector(".kpi-value");
            if (value.textContent.endsWith("%")) value.textContent = value.textContent.replace(".",",").replace(/\s*%$/," %");
            if (!el.querySelector("svg")) el.prepend(icon(["stages","etudiants","enseignants","progress"][i]));
        });
        root.querySelectorAll(".badge,select option,.bar-meta span:first-child").forEach(el => {
            const key = el.textContent.trim();
            if (!Object.hasOwn(statuses,key)) return;
            if (el.tagName === "OPTION" && !el.hasAttribute("value")) el.value = key;
            el.textContent = statuses[key];
        });
        root.querySelectorAll(".table-wrap table").forEach(table => {
            const headings = Array.from(table.tHead?.rows[0]?.cells || [], cell => cell.textContent);
            table.querySelectorAll("tbody tr").forEach(row => {
                Array.from(row.cells).forEach((cell,i) => { if (cell.colSpan === 1) cell.dataset.label = headings[i] || "" });
            });
        });
        root.querySelectorAll("td .btn-danger, td [data-edit],td a[href*='/edit/']").forEach(btn => {
            if (btn.querySelector("svg")) return;
            btn.title = btn.textContent.trim();
            btn.setAttribute("aria-label",btn.title);
            btn.classList.add("compact");
            btn.replaceChildren(icon(btn.classList.contains("btn-danger") ? "trash" : "edit"));
        });
        root.querySelectorAll("input[placeholder],.filter-bar select, .toolbar select").forEach(el => {
            if (!el.hasAttribute("aria-label") && !el.closest(".form-group"))
                el.setAttribute("aria-label",el.placeholder || el.options?.[0]?.text || el.name);
        });
    }
    const menu = document.querySelector(".menu-toggle");
    if (menu) {
        menu.classList.add("enhanced");
        const today = document.querySelector(".today");
        today.textContent = new Date().toLocaleDateString("fr-FR",{weekday:"long",day:"numeric",month:"long",year:"numeric"});
        today.prepend(icon("reunions"));
        menu.prepend(icon("menu"));
        const rail = document.querySelector("#rail");
        const logout = rail.querySelector("button[title]");
        logout?.replaceChildren(icon("exit"));
        rail.querySelector(".other")?.prepend(icon("switch"));
        const avatar = rail.querySelector(".avatar");
        if (avatar) avatar.textContent = initials(rail.querySelector(".user-name").textContent);
        const toggle = open => {
            menu.setAttribute("aria-expanded",open);
            rail.classList.toggle("expanded",open);
            if (open) rail.querySelector(".active, .nav-link, .nav-item")?.focus();
        };
        menu.onclick = () => toggle(!rail.classList.contains("expanded"));
        document.addEventListener("click", e => {
            if (!menu.contains(e.target) && (!rail.contains(e.target) || e.target.closest("button,a"))) toggle(false);
        });
        document.addEventListener("keydown", e => {
            if (e.key === "Escape" && rail.classList.contains("expanded")) {toggle(false); menu.focus()}
        });
        rail.addEventListener("focusout", e => {
            if (e.relatedTarget && !rail.contains(e.relatedTarget) && e.relatedTarget !== menu) toggle(false);
        });
    }
    function initials(name) {
        return name.trim().split(/\s+/).slice(0,2).map(n => n[0]).join("").toUpperCase();
    }
    let uid = 0;
    function fields(root) {
        root.querySelectorAll(".form-group").forEach(group => {
            const label = group.querySelector("label");
            const input = group.querySelector("input,select,textarea");
            if (!input || !label) return;
            if (!input.id) input.id = "field-" + (++uid);
            label.htmlFor = input.id;
        });
        const limits = {contenu:[3,1000], recommandations:[0,1000], commentaire:[0,500],
            urlOuLien:[1,500], ordreDuJour:[3,300], lieuOuLien:[0,200], compteRendu:[0,1000]};
        root.querySelectorAll("form").forEach(form => {
            const rules = {...limits};
            if (form.elements.ordre) Object.assign(rules,{titre:[2,120],description:[0,500]});
            if (form.elements.urlOuLien) Object.assign(rules,{titre:[2,150],description:[0,500]});
            if (form.elements.dateDebut) Object.assign(rules,{titre:[3,150],description:[0,1000]});
            for (const [name,[min,max]] of Object.entries(rules)) {
                const input = form.elements.namedItem(name);
                if (!input) continue;
                input.minLength = min;
                input.maxLength = max;
                if (input.required) input.oninput = () => input.setCustomValidity(
                    input.value.trim() ? "" : "Ce champ est obligatoire.");
                if (name === "urlOuLien") {
                    input.pattern = "[Hh][Tt][Tt][Pp][Ss]?://.+";
                    input.title = "Lien HTTP ou HTTPS";
                }
            }
        });
        const begin = root.querySelector("[name=dateDebut]");
        const end = root.querySelector("[name=dateFin]");
        if (begin && end) {
            const sync = () => end.min = begin.value;
            begin.addEventListener("input",sync);
            sync();
        }
        const login = root.querySelector("[name=username]");
        const pass = root.querySelector("input[autocomplete=new-password]");
        if (login && pass) {
            const sync = () => { pass.required = !!login.value.trim(); login.required = !!pass.value };
            login.addEventListener("input",sync);
            pass.addEventListener("input",sync);
            sync();
        }
    }
    function show(title,content) {
        const dialog = document.createElement("dialog");
        dialog.className = "sheet";
        dialog.setAttribute("aria-labelledby","dialog-title");
        dialog.innerHTML = '<header><h2 id="dialog-title"></h2><button type="button" aria-label="Fermer">×</button></header><div class="sheet-body"></div>';
        dialog.querySelector("h2").textContent = title;
        const body = dialog.lastElementChild;
        if (typeof content === "string") body.innerHTML = content;
        else body.append(content);
        fields(body);
        enhance(body);
        dialog.querySelector("header button").onclick = () => dialog.close();
        dialog.addEventListener("close", () => dialog.remove(), {once:true});
        dialog.addEventListener("cancel", e => { if (dialog.ariaBusy === "true") e.preventDefault() });
        dialog.addEventListener("click", e => {
            if (e.target !== dialog || dialog.ariaBusy === "true") return;
            const rect = dialog.getBoundingClientRect();
            if (e.clientX < rect.left || e.clientX > rect.right || e.clientY < rect.top || e.clientY > rect.bottom) dialog.close();
        });
        document.body.append(dialog);
        dialog.showModal();
        body.querySelector("input:not([type=hidden]),select,textarea,[data-cancel]")?.focus();
        return dialog;
    }
    function confirmDelete(button, question) {
        return new Promise(resolve => {
            const d = show("Confirmer la suppression",'<p></p><strong></strong><div class="modal-actions"><button class="btn btn-secondary" data-cancel>Annuler</button><button class="btn btn-danger">Supprimer</button></div>');
            d.classList.add("confirm");
            const row = button.closest("tr,.item-card");
            d.querySelector("p").textContent = question;
            d.querySelector("strong").textContent = row?.querySelector(".cell-title, .item-card-title, strong,td:first-child")?.textContent.trim().slice(0,120) || "";
            d.querySelector("[data-cancel]").onclick = () => d.close();
            d.querySelector(".btn-danger").onclick = () => d.close("yes");
            d.addEventListener("close", () => resolve(d.returnValue === "yes"), {once:true});
        });
    }
    function formDialog(title, form) {
        const d = show(title,form);
        const back = form.querySelector("a");
        if (back) {
            back.href = "#";
            back.onclick = e => {e.preventDefault(); d.close()};
        } else {
            const save = form.querySelector("[type=submit]");
            const actions = document.createElement("div");
            actions.className = "modal-actions";
            const cancel = document.createElement("button");
            cancel.type = "button";
            cancel.className = "btn btn-secondary";
            cancel.textContent = "Annuler";
            cancel.onclick = () => d.close();
            actions.append(cancel,save);
            form.append(actions);
        }
        form.addEventListener("submit", event => {
            if (window.submitSuivi?.(event, d)) return;
            form.querySelector("[type=submit]").disabled = true;
        });
    }
    function replaceForm(node, form, label, title, cls) {
        const button = document.createElement("button");
        button.className = "btn " + cls;
        button.type = "button";
        button.textContent = label;
        button.setAttribute("aria-haspopup","dialog");
        button.onclick = () => formDialog(title,form.cloneNode(true));
        node.replaceWith(button);
    }
    window.Portal = {show,confirmDelete,enhance,icon,initials,statuses};
    enhance(document);
    fields(document);
    if (!window.HTMLDialogElement) return;
    document.querySelectorAll(".remove-item").forEach(form => form.onsubmit = async event => {
        event.preventDefault();
        const message = form.action.includes("/stages/delete/") ? "Supprimer ce stage et tout son suivi ? Cette opération est irréversible." : "Cette opération est irréversible. Voulez-vous continuer ?";
        if (await confirmDelete(form,message)) form.submit();
    });
    document.querySelectorAll(".meeting-edit").forEach(el =>
        replaceForm(el,el.querySelector("form"),"Modifier","Modifier la réunion","btn-secondary btn-sm"));
    document.querySelectorAll("[data-assign]").forEach(form => {
        const select = form.querySelector("select");
        select.setAttribute("aria-label","Enseignant encadrant");
        const name = select.value ? select.selectedOptions[0].textContent : "Affecter";
        const title = form.closest("tr").querySelector(".cell-title").textContent;
        form.className = "";
        replaceForm(form,form,name,"Affecter un encadrant · " + title,"btn-secondary btn-sm assign");
    });
    document.querySelectorAll("form[data-dialog]").forEach(form => {
        form.removeAttribute("style");
        form.querySelector("h3")?.remove();
        const header = form.closest(".card").querySelector(".card-header");
        header.append(form);
        replaceForm(form,form,"+ " + form.dataset.dialog,form.dataset.dialog,"btn-primary btn-sm");
    });
    document.querySelectorAll(".student-actions .card").forEach(card => {
        const title = card.querySelector("h2").textContent;
        replaceForm(card,card.querySelector("form"),title,title,"btn-primary");
    });
    document.querySelectorAll('a[href^="/admin/"][href$="/form"],a[href^="/admin/"][href*="/edit/"]').forEach(link => {
        link.setAttribute("aria-haspopup","dialog");
        link.addEventListener("click",async e => {
            if (e.ctrlKey || e.metaKey || e.shiftKey || e.altKey) return;
            e.preventDefault();
            if (link.ariaBusy === "true") return;
            link.ariaBusy = "true";
            try {
                const res = await fetch(link.href);
                if (res.redirected) return location.assign(res.url);
                const page = new DOMParser().parseFromString(await res.text(),"text/html");
                const form = page.querySelector(".form-card form");
                if (!res.ok || !form) return location.assign(link.href);
                if (!document.querySelector("dialog[open]")) formDialog(page.querySelector(".form-card h2").textContent, form);
            } catch { location.assign(link.href) }
            finally { link.ariaBusy = "false" }
        });
    });
})();
