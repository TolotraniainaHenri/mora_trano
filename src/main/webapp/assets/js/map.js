document.addEventListener("DOMContentLoaded", function () {

    const mapElement = document.getElementById("map");

    if (!mapElement || typeof L === "undefined") {
        console.error("Carte Leaflet introuvable.");
        return;
    }

    // Récupération des maisons envoyées par index.jsp
    const maisons = window.maisons || [];

    // Position initiale : Antananarivo
    const map = L.map("map").setView([-18.8792, 47.5079], 12);

    // Fond OpenStreetMap
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        attribution: "&copy; OpenStreetMap contributors",
        maxZoom: 19
    }).addTo(map);

    // Marqueur original orange : maison disponible
	const markerReserve = new L.Icon({
	    iconUrl: "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-orange.png",
	    shadowUrl: "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png",
	    iconSize: [25, 41],
	    iconAnchor: [12, 41],
	    popupAnchor: [1, -34],
	    shadowSize: [41, 41]
	});

    // Marqueur original vert : maison réservée
	const markerDisponible = new L.Icon({
	    iconUrl: "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-green.png",
	    shadowUrl: "https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png",
	    iconSize: [25, 41],
	    iconAnchor: [12, 41],
	    popupAnchor: [1, -34],
	    shadowSize: [41, 41]
	});

    const bounds = [];

    maisons.forEach(function (maison) {

        const latitude = Number(maison.latitude);
        const longitude = Number(maison.longitude);

        if (!Number.isFinite(latitude) ||
            !Number.isFinite(longitude) ||
            latitude < -90 || latitude > 90 ||
            longitude < -180 || longitude > 180) {
            return;
        }

        const disponible =
            (maison.status || "").toUpperCase() === "DISPONIBLE";

        const couleur = disponible ? "#FB542B" : "#16A36A";

        /// Sélection correcte
		const icone = disponible ? markerDisponible : markerReserve;

        const marker = L.marker([latitude, longitude], {
            icon: icone
        }).addTo(map);

        const localisation = [
            maison.quartier,
            maison.ville
        ].filter(Boolean).join(", ");

        const popup = `
            <div class="map-popup">
                <h3>${echapper(maison.titre)}</h3>

                <p>${echapper(localisation)}</p>

                <strong>
                    ${echapper(maison.prix)} ${echapper(maison.devise)}
                </strong>

                <p>
                    <span style="color:${couleur};font-weight:bold">
                        ${disponible ? "Disponible" : "Réservé"}
                    </span>
                </p>

                <a href="${echapper(window.contextPath || "")}/detail-maison?id=${encodeURIComponent(maison.id)}">
                    Voir les détails
                </a>
            </div>
        `;

        marker.bindPopup(popup);

        bounds.push([latitude, longitude]);
    });

    // Centrer la carte sur les maisons
    if (bounds.length > 0) {
        map.fitBounds(bounds, {
            padding: [30, 30],
            maxZoom: 15
        });
    }

    // Actualiser l'affichage de Leaflet
    setTimeout(function () {
        map.invalidateSize();
    }, 200);

    // Protection contre l'injection HTML
    function echapper(valeur) {
        return String(valeur ?? "").replace(/[&<>"']/g, function (caractere) {
            return {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#39;"
            }[caractere];
        });
    }

});