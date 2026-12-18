package mg.tranomora.model;
import mg.tranomora.exception.*;

public class Photo {

    private int idPhoto;
    private int idMaison;
    private String publicId;
    private String urlPhoto;
    private int ordre;
    private boolean estPrincipale;
    private String titreMaison;

    
    
    public String getTitreMaison() {
        return titreMaison;
    }

    public void setTitreMaison(String titreMaison) {
        this.titreMaison = titreMaison;
    }
    
    
    public int getIdPhoto() {
        return idPhoto;
    }

    public void setIdPhoto(int idPhoto) throws PhotoException {
    	if(idPhoto < 0) {
       throw new PhotoException(" id photo, ne doit pas negatif ");
       }else {
    	this.idPhoto = idPhoto;
    	}
    }

    public int getIdMaison() {
        return idMaison;
    }

    public void setIdMaison(int idMaison) throws PhotoException {
    	if(idMaison < 0) {
    	       throw new PhotoException(" id maison, ne doit pas negatif ");
    	       }else {
    	    	this.idMaison = idMaison;
    	    	}
    }

    public String getPublicId() {
        return publicId;
    }

    public void setPublicId(String publicId) {
        this.publicId = publicId;
    }

    public String getUrlPhoto() {
        return urlPhoto;
    }

    public void setUrlPhoto(String urlPhoto) {
        this.urlPhoto = urlPhoto;
    }

    public int getOrdre() {
        return ordre;
    }

    public void setOrdre(int ordre) throws PhotoException{
    	if(ordre < 0) {
    	       throw new PhotoException(" id ordre ne doit pas negatif ");
    	       }else {
    	    	   this.ordre = ordre;
    	    	}
        
    }

    public boolean getEstPrincipale() {
        return estPrincipale;
    }

    public void setEstPrincipale(boolean estPrincipale) {
    	
        this.estPrincipale = estPrincipale;
    }
}