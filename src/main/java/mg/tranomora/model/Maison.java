package mg.tranomora.model;
import mg.tranomora.exception.MaisonException;

import java.math.BigDecimal;

public class Maison {

    private int idMaison;
    private String titre;
    private String adresse;
    private String ville;
    private String quartier;
    private BigDecimal prix;
    private BigDecimal fraisReservation;
    private String devise;
    private BigDecimal superficie;
    private Integer nbChambres;
    private String description;
    private String status;
    private String urlPhoto;
    
    private int  nb_salles_bain;
    private int  nb_piece;
    
    
 // Informations du propriétaire
    private Integer idProprietaire;
    private String nomProprietaire;
    private String emailProprietaire;
    private String telProprietaire;
    
    private BigDecimal latitude;
    private BigDecimal longitude;

    
    public int getNbSallesBain(){
    	return nb_salles_bain;
    }
    public void setNbSallesBain(int nb_salles_bain){
    	this.nb_salles_bain = nb_salles_bain;
    }
    
    public int getIdMaison() {
        return idMaison;
    }

    public void setIdMaison(int idMaison) {
        this.idMaison = idMaison;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getQuartier() {
        return quartier;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public String getDevise() {
        return devise;
    }

    public void setDevise(String devise) {
        this.devise = devise;
    }

    public BigDecimal getSuperficie() {
        return superficie;
    }

    public void setSuperficie(BigDecimal superficie) {
        this.superficie = superficie;
    }

    public Integer getNbChambres() {
        return nbChambres;
    }

    public void setNbChambres(Integer nbChambres) {
        this.nbChambres = nbChambres;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUrlPhoto() {
        return urlPhoto;
    }

    public void setUrlPhoto(String urlPhoto) {
        this.urlPhoto = urlPhoto;
    }
    
    
    
    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
    
    
    public BigDecimal getFraisReservation() {
        return fraisReservation;
    }

    public void setFraisReservation(BigDecimal fraisReservation) {
        this.fraisReservation = fraisReservation;
    }
    
    
    
    
    public void valider() throws MaisonException {
    	
    	if(titre == null || titre.trim().isEmpty()) {
    		throw new MaisonException("Le titre de la maison est obligatoire.");
    	}
    	if(prix == null || prix.compareTo(BigDecimal.ZERO) <= 0) {
    		
    		throw new MaisonException("Le prix doit être supérieur à zéro.");
    	}
    	if (nbChambres != null && nbChambres < 0) {
            throw new MaisonException("Le nombre de chambres ne peut pas être négatif.");
        }

        if (superficie != null && superficie.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MaisonException("La superficie doit être supérieure à zéro.");
        }
        
        if (fraisReservation == null ||
        	    fraisReservation.compareTo(BigDecimal.ZERO) < 0) {

        	    throw new MaisonException(
        	        "Les frais de réservation ne peuvent pas être négatifs."
        	    );
        	}
    	
    }
    
    public Integer getIdProprietaire() {
        return idProprietaire;
    }

    public void setIdProprietaire(Integer idProprietaire) {
        this.idProprietaire = idProprietaire;
    }

    public String getNomProprietaire() {
        return nomProprietaire;
    }

    public void setNomProprietaire(String nomProprietaire) {
        this.nomProprietaire = nomProprietaire;
    }

    public String getEmailProprietaire() {
        return emailProprietaire;
    }

    public void setEmailProprietaire(String emailProprietaire) {
        this.emailProprietaire = emailProprietaire;
    }

    public String getTelProprietaire() {
        return telProprietaire;
    }

    public void setTelProprietaire(String telProprietaire) {
        this.telProprietaire = telProprietaire;
    }
    
}