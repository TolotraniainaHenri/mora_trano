
document.addEventListener("DOMContentLoaded", function () {

    /* =====================================
       1. ANIMATION DES COMPTEURS
    ===================================== */

    function animerCompteur(element) {

        const cible = parseInt(element.dataset.count, 10) || 0;
        const duree = 1200;
        const debut = performance.now();

        function actualiser(temps) {

            const progression = Math.min((temps - debut) / duree, 1);
            const valeur = Math.floor(progression * cible);

            element.textContent = valeur;

            if (progression < 1) {
                requestAnimationFrame(actualiser);
            } else {
                element.textContent = cible;
            }
        }

        requestAnimationFrame(actualiser);
    }

    document.querySelectorAll(".stat-number").forEach(animerCompteur);


    /* =====================================
       2. INITIALISATION DE LA CARTE
    ===================================== */

    const mapElement = document.getElementById("map");

    if (!mapElement || typeof L === "undefined") {
        return;
    }

    const map = L.map("map").setView([-18.8792, 47.5079], 12);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: "&copy; OpenStreetMap contributors"
    }).addTo(map);


    /* =====================================
       3. DONNEES DES MAISONS
    ===================================== */

    const maisons = window.maisons || [];
    const marqueurs = [];

    maisons.forEach(function (maison) {

        const lat = parseFloat(maison.latitude);
        const lng = parseFloat(maison.longitude);

        if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
            return;
        }

        const statut = (maison.status || "").toUpperCase();

        let couleur = "#888888";
        let classe = "other";
        let libelle = maison.status || "Autre";

        if (statut === "DISPONIBLE") {
            couleur = "#fb542b";
            classe = "available";
            libelle = "Disponible";
        } else if (statut.includes("RESERV")) {
            couleur = "#16a36a";
            classe = "reserved";
            libelle = "Réservée";
        }

        /* Marqueur classique avec couleur personnalisée */
        const icone = L.divIcon({
            className: "custom-marker",
            html: `
                <div style="
                    background-color:${couleur};
                    width:25px;
                    height:41px;
                    border:2px solid white;
                    border-radius:50% 50% 50% 0;
                    transform:rotate(-45deg);
                    box-shadow:0 2px 5px rgba(0,0,0,.35);
                    position:relative;
                ">
                    <div style="
                        position:absolute;
                        width:9px;
                        height:9px;
                        background:white;
                        border-radius:50%;
                        top:8px;
                        left:6px;
                    "></div>
                </div>
            `,
            iconSize: [25, 41],
            iconAnchor: [12, 41],
            popupAnchor: [1, -34]
        });

        const marker = L.marker([lat, lng], {
            icon: icone
        }).addTo(map);

        /* Popup sécurisé */
        const contenu = document.createElement("div");

        const titre = document.createElement("div");
        titre.className = "map-popup-title";
        titre.textContent = maison.titre || "Maison";

        const localisation = document.createElement("div");
        localisation.className = "map-popup-location";
        localisation.textContent =
            [maison.quartier, maison.ville].filter(Boolean).join(", ");

        const prix = document.createElement("div");
        prix.textContent =
            "Prix : " + (maison.prix || "Non renseigné") +
            " " + (maison.devise || "");

        const status = document.createElement("div");
        status.className = "map-popup-status " + classe;
        status.textContent = "Statut : " + libelle;

        contenu.appendChild(titre);
        contenu.appendChild(localisation);
        contenu.appendChild(prix);
        contenu.appendChild(status);

        marker.bindPopup(contenu);

        /* Données pour la recherche */
        marqueurs.push({
            marker: marker,
            maison: maison,
            latitude: lat,
            longitude: lng
        });

    });


    /* =====================================
       4. AJUSTEMENT AUTOMATIQUE DE LA CARTE
    ===================================== */

    if (marqueurs.length > 0) {

        const groupe = L.featureGroup(
            marqueurs.map(item => item.marker)
        );

        map.fitBounds(groupe.getBounds(), {
            padding: [30, 30],
            maxZoom: 14
        });
    }


    /* =====================================
       5. RECHERCHE DES MAISONS
    ===================================== */

    const formulaire = document.querySelector(".search-form");

    if (formulaire) {

        const champs = formulaire.querySelectorAll("input, select");
        const localisationInput = champs[0];
        const typeInput = champs[1];
        const prixInput = champs[2];
        const bouton = formulaire.querySelector("button");

        function rechercherMaisons() {

            const localisation = localisationInput.value
                .trim().toLowerCase();

            const type = typeInput.value
                .trim().toLowerCase();

            const prixMax = parseFloat(prixInput.value);

            const cartes = document.querySelectorAll(".house-card");
            const maisonsFiltrees = [];

            marqueurs.forEach(function (item) {

                const maison = item.maison;

                const ville = (maison.ville || "").toLowerCase();
                const quartier = (maison.quartier || "").toLowerCase();

                const prix = parseFloat(maison.prix);

                const correspondLocalisation =
                    !localisation ||
                    ville.includes(localisation) ||
                    quartier.includes(localisation);

                const correspondType =
                    !type ||
                    type === "tous les types" ||
                    (maison.type || "").toLowerCase() === type;

                const correspondPrix =
                    !Number.isFinite(prixMax) ||
                    prix <= prixMax;

                const correspond =
                    correspondLocalisation &&
                    correspondType &&
                    correspondPrix;

                if (correspond) {
                    maisonsFiltrees.push(item);
                    item.marker.addTo(map);
                } else {
                    map.removeLayer(item.marker);
                }
            });

            /* Filtrage des cartes */
            cartes.forEach(function (carte) {

                const texte = carte.textContent.toLowerCase();

                const correspondLocalisation =
                    !localisation || texte.includes(localisation);

                const maisonTitre = carte.querySelector("h3");
                const titre = maisonTitre
                    ? maisonTitre.textContent.toLowerCase()
                    : "";

                const correspondType =
                    !type ||
                    type === "tous les types" ||
                    titre.includes(type);

                const prixElement = carte.querySelector(".house-footer strong");
                const prixTexte = prixElement
                    ? prixElement.textContent.replace(/[^\d.,]/g, "").replace(",", ".")
                    : "";

                const prix = parseFloat(prixTexte);

                const correspondPrix =
                    !Number.isFinite(prixMax) ||
                    (Number.isFinite(prix) && prix <= prixMax);

                carte.style.display =
                    correspondLocalisation &&
                    correspondType &&
                    correspondPrix
                        ? ""
                        : "none";
            });

            if (maisonsFiltrees.length > 0) {

                const groupe = L.featureGroup(
                    maisonsFiltrees.map(item => item.marker)
                );

                map.fitBounds(groupe.getBounds(), {
                    padding: [30, 30],
                    maxZoom: 14
                });

            } else {
                map.setView([-18.8792, 47.5079], 12);
            }
        }

        bouton.addEventListener("click", function (event) {
            event.preventDefault();
            rechercherMaisons();
        });

        formulaire.addEventListener("submit", function (event) {
            event.preventDefault();
            rechercherMaisons();
        });
    }

});