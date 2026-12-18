package mg.tranomora.service;

import java.math.BigDecimal;
import java.sql.SQLException;

import mg.tranomora.dao.MaisonDAO;
import mg.tranomora.model.Maison;
import mg.tranomora.exception.MaisonException;


public class MaisonService {
	private Maison maison;
	private MaisonDAO maisonDAO;
	
	public MaisonService() {
		maison = new Maison();
		maisonDAO  = new MaisonDAO();
	}
	public boolean ajouterMaisonService(int id_proprietaire,
								            String titre,
								            String adress,
								            String ville,
								            String quartier,
								            BigDecimal prix,
								            BigDecimal frais_reservation,
								            String devise,
								            BigDecimal superficie,
								            int  nb_chambres,
								            int nb_pieces ,
								            int nb_salles_bain,
								            String description,
								            BigDecimal latitude,
								            BigDecimal longitude,
								            String status) throws MaisonException , SQLException {
		
		maison.setIdProprietaire(id_proprietaire);
		maison.setTitre(titre);
		maison.setAdresse(adress);
		maison.setVille(ville);
		maison.setQuartier(quartier);
		maison.setPrix(prix);
		maison.setFraisReservation(frais_reservation);
		maison.setDevise(devise);
		maison.setSuperficie(superficie);
		maison.setNbChambres(nb_chambres);
		maison.setNbSallesBain(nb_salles_bain);
		maison.setDescription(description);
		maison.setLatitude(latitude);
		maison.setLongitude(longitude);
		maison.setStatus(status);
		
		// On verifie le resultat
	     maison.valider();
	     
	     return maisonDAO.AjouterMaison(
	    		 maison.getIdProprietaire(),
	    		 maison.getTitre(),
	    		 maison.getAdresse(),
	    		 maison.getVille(), 
	    		 maison.getQuartier(),
	    		 maison.getPrix(), 
	    		 maison.getFraisReservation(), 
	    		 maison.getDevise(), 
	    		 maison.getSuperficie(),
	    		 maison.getNbChambres(),
	    		 maison.getNbSallesBain(),
	    		 maison.getDescription(),
	    		 maison.getLatitude(), 
	    		 maison.getLongitude(),
	    		 maison.getStatus());
		
	}
	public boolean supprimerMaisonByIdService(int id_maison) throws SQLException{
		
		if (id_maison <= 0 ) {
			throw new IllegalArgumentException("Id Maison invalide.");
		}
		return maisonDAO.supprimerMaisonById(id_maison);
	}
}
