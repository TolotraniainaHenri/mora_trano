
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

    const centreCarte = [-18.8792, 47.5079];

    const map = L.map("map").setView(centreCarte, 12);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: "&copy; OpenStreetMap contributors",
        maxZoom: 19
    }).addTo(map);


    /* =====================================
       3. CREATION DU MARQUEUR CLASSIQUE
    ===================================== */

    function creerIcone(couleur) {

        const svg = `
            <svg
                xmlns="http://www.w3.org/2000/svg"
                width="25"
                height="41"
                viewBox="0 0 25 41">

                <path
                    d="M12.5 0
                       C5.596 0 0 5.596 0 12.5
                       C0 21.875 12.5 41 12.5 41
                       S25 21.875 25 12.5
                       C25 5.596 19.404 0 12.5 0 Z"
                    fill="${couleur}"
                    stroke="#ffffff"
                    stroke-width="1.5"/>

                <circle
                    cx="12.5"
                    cy="12.5"
                    r="5"
                    fill="#ffffff"/>

            </svg>
        `;

        return L.divIcon({
            className: "custom-marker",
            html: svg,
            iconSize: [25, 41],
            iconAnchor: [12, 41],
            popupAnchor: [1, -34]
        });
    }


    /* =====================================
       4. DONNEES DES MAISONS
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

            couleur = "#FB542B";
            classe = "available";
            libelle = "Disponible";

        } else if (statut.includes("RESERV")) {

            couleur = "#16A36A";
            classe = "reserved";
            libelle = "Réservée";
        }

        // Véritable marqueur en forme de punaise
        const icone = creerIcone(couleur);

        const marker = L.marker([lat, lng], {
            icon: icone
        }).addTo(map);


        /* =====================================
           POPUP SECURISEE
        ===================================== */

        const contenu = document.createElement("div");

        const titre = document.createElement("div");
        titre.className = "map-popup-title";
        titre.textContent = maison.titre || "Maison";

        const localisation = document.createElement("div");
        localisation.className = "map-popup-location";

        localisation.textContent = [
            maison.quartier,
            maison.ville
        ].filter(Boolean).join(", ");

        const prix = document.createElement("div");
        prix.className = "map-popup-price";

        prix.textContent =
            "Prix : " +
            (maison.prix || "Non renseigné") +
            " " +
            (maison.devise || "");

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
       5. AJUSTEMENT AUTOMATIQUE DE LA CARTE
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
       6. RECHERCHE DES MAISONS
    ===================================== */

    const formulaire = document.querySelector(".search-form");

    if (formulaire) {

        const localisationInput = document.getElementById("localisation");
        const typeInput = document.getElementById("typeMaison");
        const prixInput = document.getElementById("prixMaximum");

        function rechercherMaisons(event) {

            if (event) {
                event.preventDefault();
            }

            const localisation = localisationInput.value
                .trim()
                .toLowerCase();

            const type = typeInput.value
                .trim()
                .toLowerCase();

            const prixMax = prixInput.value.trim() === ""
                ? Infinity
                : parseFloat(prixInput.value);

            if (prixMax !== Infinity && !Number.isFinite(prixMax)) {
                return;
            }

            const cartes = document.querySelectorAll(".house-card");
            const maisonsFiltrees = [];


            /* Filtrage des marqueurs */

            marqueurs.forEach(function (item) {

                const maison = item.maison;

                const ville = (maison.ville || "").toLowerCase();
                const quartier = (maison.quartier || "").toLowerCase();

                const prix = parseFloat(maison.prix);

                const correspondLocalisation =
                    !localisation ||
                    ville.includes(localisation) ||
                    quartier.includes(localisation);

                const typeMaison = (maison.type || "").toLowerCase();

                const correspondType =
                    !type ||
                    typeMaison === type;

                const correspondPrix =
                    prixMax === Infinity ||
                    (Number.isFinite(prix) && prix <= prixMax);

                const correspond =
                    correspondLocalisation &&
                    correspondType &&
                    correspondPrix;

                if (correspond) {

                    maisonsFiltrees.push(item);

                    if (!map.hasLayer(item.marker)) {
                        item.marker.addTo(map);
                    }

                } else {

                    if (map.hasLayer(item.marker)) {
                        map.removeLayer(item.marker);
                    }
                }

            });


            /* Filtrage des cartes */

            cartes.forEach(function (carte) {

                const texte = carte.textContent.toLowerCase();

                const correspondLocalisation =
                    !localisation ||
                    texte.includes(localisation);

                const titreElement = carte.querySelector("h3");

                const titre = titreElement
                    ? titreElement.textContent.toLowerCase()
                    : "";

                const correspondType =
                    !type ||
                    titre.includes(type);

                const prixElement = carte.querySelector(
                    ".house-footer strong"
                );

                const prixTexte = prixElement
                    ? prixElement.textContent
                        .replace(/[^\d.,]/g, "")
                        .replace(",", ".")
                    : "";

                const prix = parseFloat(prixTexte);

                const correspondPrix =
                    prixMax === Infinity ||
                    (Number.isFinite(prix) && prix <= prixMax);

                const correspond =
                    correspondLocalisation &&
                    correspondType &&
                    correspondPrix;

                carte.style.display = correspond ? "" : "none";

            });


            /* Ajustement de la carte */

            if (maisonsFiltrees.length > 0) {

                const groupe = L.featureGroup(
                    maisonsFiltrees.map(item => item.marker)
                );

                map.fitBounds(groupe.getBounds(), {
                    padding: [30, 30],
                    maxZoom: 14
                });

            } else {

                map.setView(centreCarte, 12);
            }
        }


        formulaire.addEventListener("submit", rechercherMaisons);

    }

});