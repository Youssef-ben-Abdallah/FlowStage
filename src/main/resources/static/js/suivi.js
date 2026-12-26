(() => {
    const token = document.querySelector('meta[name=csrf]')?.content;
    function action(form, data) {
        const match = new URL(form.action).pathname.match(/^\/(?:enseignant|etudiant|admin)\/stages\/(\d+)\/(.+)$/);
        if (!match) return;
        const [, id, route] = match;
        const base = "/espace/stages/" + id + "/";
        if (route === "affecter") return ["PATCH", base+"affecter-enseignant/"+Number(data.enseignantId)];
        if (/^etapes\/\d+\/valider$/.test(route)) return ["PATCH","/espace/"+route+"?validee="+data.validee];
        if (/^reunions\/\d+\/edit$/.test(route)) return ["PUT","/espace/"+route.slice(0,-5),data];
        if (route === "avancement") return ["PATCH",base+route,{...data,pourcentage:Number(data.pourcentage)}];
        if (["reunions","observations","etapes","livrables"].includes(route)) return ["POST",base+route,data];
    }
    function submit(event) {
        const form = event.target;
        const values = Object.fromEntries(new FormData(form));
        delete values._csrf;
        const request = action(form, values);
        if (!request || !token) return false;
        event.preventDefault();
        if (form.ariaBusy === "true") return true;
        const [method,url,data] = request;
        form.ariaBusy = "true";
        const button = event.submitter;
        if (button) button.disabled = true;
        form.querySelector(".api-error")?.remove();
        fetch(url,{method,headers:{"X-CSRF-TOKEN":token, "Content-Type":"application/json",Accept:"application/json"},
            body:JSON.stringify(data)})
            .then(async response => {
                if (response.redirected || response.status === 401) return location.assign("/login");
                const result = await response.json().catch(()=>null);
                if (!response.ok) throw Error(Object.values(result?.details || {}).join(" ") || result?.message || "Action refusée. Vérifiez les champs et votre accès.");
                sessionStorage.setItem("suivi-ok","Modifications enregistrées");
                location.reload();
            }).catch(error => {
                form.ariaBusy = "false";
                if (button) button.disabled = false;
                const alert = document.createElement("p");
                alert.className = "api-error alert alert-danger";
                alert.role = "alert";
                alert.textContent = error.message;
                form.prepend(alert);
                alert.scrollIntoView({block:"nearest"});
            });
        return true;
    }
    window.submitSuivi = submit;
    document.querySelectorAll('form[action$="/valider"]').forEach(form=>form.addEventListener("submit",submit));
    const message = sessionStorage.getItem("suivi-ok");
    if (message) {
        sessionStorage.removeItem("suivi-ok");
        const notice = document.createElement("div");
        notice.className="alert alert-success saved";
        notice.role="status";
        notice.textContent=message;
        document.body.append(notice);
        setTimeout(()=>notice.remove(),3500);
    }
})();
