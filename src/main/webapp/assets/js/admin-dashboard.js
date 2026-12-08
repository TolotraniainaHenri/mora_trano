
document.addEventListener("DOMContentLoaded", function () {

    const mapElement = document.getElementById("map");

    if (!mapElement || typeof L === "undefined") {
        console.error("Carte ou Leaflet introuvable.");
        return;
    }

    const map = L.map("map").setView(
        [-18.8792, 47.5079],
        12
    );

    L.tileLayer(
        "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png",
        {
            maxZoom: 19,
            attribution: '&copy; OpenStreetMap'
        }
    ).addTo(map);

    const maisons = document.querySelectorAll(
        "#maisons-data .map-house"
    );

    const markers = [];

    maisons.forEach(function (maison) {

        const lat = parseFloat(maison.dataset.lat);
        const lng = parseFloat(maison.dataset.lng);

        const titre = maison.dataset.title || "Maison sans titre";
        const ville = maison.dataset.ville || "";
        const quartier = maison.dataset.quartier || "";
        const status = maison.dataset.status || "Inconnu";

        if (
            !Number.isFinite(lat) ||
            !Number.isFinite(lng) ||
            lat < -90 || lat > 90 ||
            lng < -180 || lng > 180
        ) {
            return;
        }

        const statutNormalise = status.trim().toUpperCase();

        let couleur = "#888888";
        let classe = "other";

        if (statutNormalise === "DISPONIBLE") {
            couleur = "#fb542b";
            classe = "available";
        } else if (statutNormalise.includes("RESERV")) {
            couleur = "#16a36a";
            classe = "reserved";
        }

        // Marqueur
        const marker = L.circleMarker([lat, lng], {
            radius: 9,
            color: "#ffffff",
            weight: 2,
            fillColor: couleur,
            fillOpacity: 1
        }).addTo(map);

        // Popup original Leaflet
        const popup = document.createElement("div");

        const title = document.createElement("div");
        title.className = "map-popup-title";
        title.textContent = titre;

        const location = document.createElement("div");
        location.className = "map-popup-location";

        const localisation = [quartier, ville]
            .filter(Boolean)
            .join(", ");

        location.textContent = localisation || "Localisation inconnue";

        const badge = document.createElement("span");
        badge.className = "map-popup-status " + classe;
        badge.textContent = status;

        popup.appendChild(title);
        popup.appendChild(location);
        popup.appendChild(badge);

        marker.bindPopup(popup, {
            closeButton: true,
            autoClose: true,
            closeOnClick: true
        });

        markers.push(marker);
    });

    // Ajustement de la carte
    if (markers.length > 0) {
        map.fitBounds(
            L.featureGroup(markers).getBounds(),
            { padding: [35, 35], maxZoom: 15 }
        );
    }

    setTimeout(function () {
        map.invalidateSize();
    }, 200);

    console.log("Maisons chargées :", markers.length);
});
