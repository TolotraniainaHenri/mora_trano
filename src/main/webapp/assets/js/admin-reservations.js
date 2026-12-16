document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("searchInput");
    const statusFilter = document.getElementById("statusFilter");
    const paymentFilter = document.getElementById("paymentFilter");

    const rows = document.querySelectorAll(".reservation-row");
    const noResult = document.getElementById("noResult");

    // Recherche et filtrage
    function filtrerReservations() {

        const recherche = searchInput.value.toLowerCase().trim();
        const statut = statusFilter.value;
        const paiement = paymentFilter.value;

        let nombreVisible = 0;

        rows.forEach(function (row) {

            const texte = row.textContent.toLowerCase();

            const statutReservation = row.dataset.status;
            const statutPaiement = row.dataset.payment;

            const correspondRecherche =
                texte.includes(recherche);

            const correspondStatut =
                statut === "" || statutReservation === statut;

            const correspondPaiement =
                paiement === "" || statutPaiement === paiement;

            const afficher =
                correspondRecherche &&
                correspondStatut &&
                correspondPaiement;

            row.style.display = afficher ? "" : "none";

            if (afficher) {
                nombreVisible++;
            }

        });

        if (noResult) {
            noResult.style.display =
                nombreVisible === 0 ? "block" : "none";
        }
    }

    searchInput.addEventListener("input", filtrerReservations);

    statusFilter.addEventListener("change", filtrerReservations);

    paymentFilter.addEventListener("change", filtrerReservations);

});


// Confirmation du paiement
function confirmerPaiement() {

    return confirm(
        "As-tu vérifié que le client a réellement effectué le paiement ?\n\n" +
        "Cette action va confirmer le paiement et accepter la réservation."
    );

}


// Confirmation du refus
function confirmerRefus() {

    return confirm(
        "Veux-tu vraiment refuser cette réservation ?"
    );

}