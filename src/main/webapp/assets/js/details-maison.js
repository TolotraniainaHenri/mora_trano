/* =====================================
   GALERIE PHOTOS
===================================== */

let indexPhoto = 0;

const slides = document.querySelectorAll(".slide");
const totalPhotos = slides.length;

function afficherPhoto(index) {

    if (totalPhotos === 0) return;

    // Navigation circulaire
    if (index >= totalPhotos) {
        indexPhoto = 0;
    } else if (index < 0) {
        indexPhoto = totalPhotos - 1;
    } else {
        indexPhoto = index;
    }

    // Masquer toutes les photos
    slides.forEach(slide => {
        slide.classList.remove("active");
    });

    // Afficher la photo sélectionnée
    slides[indexPhoto].classList.add("active");

    // Actualiser le compteur
    const compteur = document.getElementById("currentPhoto");

    if (compteur) {
        compteur.textContent = indexPhoto + 1;
    }
}

function changerPhoto(direction) {
    afficherPhoto(indexPhoto + direction);
}


/* =====================================
   AGRANDISSEMENT DES PHOTOS
===================================== */

function agrandirPhoto(url) {

    const modal = document.getElementById("modalPhoto");
    const image = document.getElementById("photoAgrandie");

    if (!modal || !image) return;

    image.src = url;
    modal.style.display = "flex";
}

function fermerPhoto() {

    const modal = document.getElementById("modalPhoto");
    const image = document.getElementById("photoAgrandie");

    if (!modal || !image) return;

    modal.style.display = "none";
    image.src = "";
}

// Empêcher la fermeture lorsqu'on clique sur l'image
const photoAgrandie = document.getElementById("photoAgrandie");

if (photoAgrandie) {
    photoAgrandie.addEventListener("click", function(event) {
        event.stopPropagation();
    });
}

// Fermer avec la touche Échap et naviguer avec les flèches
document.addEventListener("keydown", function(event) {

    if (event.key === "Escape") {
        fermerPhoto();
    }

    if (event.key === "ArrowLeft") {
        changerPhoto(-1);
    }

    if (event.key === "ArrowRight") {
        changerPhoto(1);
    }
});


/* =====================================
   CARTE OPENSTREETMAP AVEC LEAFLET
===================================== */

(function() {

    const mapElement = document.getElementById("map");

    // Si aucune carte n'est présente, arrêter
    if (!mapElement) return;

    // Vérifier que Leaflet est chargé
    if (typeof L === "undefined") {
        mapElement.textContent = "Impossible de charger la carte.";
        return;
    }

    const latitude = Number(mapElement.dataset.lat);
    const longitude = Number(mapElement.dataset.lng);

    // Vérifier les coordonnées GPS
    if (
        !Number.isFinite(latitude) ||
        !Number.isFinite(longitude) ||
        latitude < -90 || latitude > 90 ||
        longitude < -180 || longitude > 180
    ) {
        mapElement.textContent = "Coordonnées GPS invalides.";
        return;
    }

    // Initialisation de la carte
    const map = L.map("map").setView(
        [latitude, longitude],
        16
    );

    // Fond OpenStreetMap
    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {

        maxZoom: 19,

        attribution: "&copy; OpenStreetMap contributors"

    }).addTo(map);

    // Marqueur
    const marker = L.marker([
        latitude,
        longitude
    ]).addTo(map);

    // Popup sécurisée
    const popup = document.createElement("div");

    const titre = document.querySelector(".page-heading h1");

    const titrePopup = document.createElement("strong");

    titrePopup.textContent = titre
        ? titre.textContent
        : "Maison";

    popup.appendChild(titrePopup);

    marker.bindPopup(popup).openPopup();

})();


/* =====================================
   VALIDATION DES DATES DE RESERVATION
===================================== */

const dateDebut = document.getElementById("dateDebut");
const dateFin = document.getElementById("dateFin");

function obtenirDateLocale() {

    const maintenant = new Date();

    const annee = maintenant.getFullYear();
    const mois = String(maintenant.getMonth() + 1).padStart(2, "0");
    const jour = String(maintenant.getDate()).padStart(2, "0");

    return `${annee}-${mois}-${jour}`;
}

if (dateDebut && dateFin) {

    const dateMinimum = obtenirDateLocale();

    // Empêcher de choisir une date passée
    dateDebut.min = dateMinimum;
    dateFin.min = dateMinimum;

    dateDebut.addEventListener("change", function() {

        dateFin.min = dateDebut.value || dateMinimum;

        if (dateFin.value && dateFin.value <= dateDebut.value) {
            dateFin.value = "";
        }

    });

    // Validation avant l'envoi du formulaire
    const formulaire = document.querySelector(".reservation-form");

    if (formulaire) {

        formulaire.addEventListener("submit", function(event) {

            if (!dateDebut.value || !dateFin.value) {
                event.preventDefault();
                alert("Veuillez renseigner les deux dates.");
                return;
            }

            if (dateDebut.value < obtenirDateLocale()) {
                event.preventDefault();
                alert("La date de début ne peut pas être dans le passé.");
                return;
            }

            if (dateFin.value <= dateDebut.value) {
                event.preventDefault();
                alert("La date de fin doit être après la date de début.");
            }

        });
    }
}