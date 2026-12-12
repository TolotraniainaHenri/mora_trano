package mg.tranomora.config;

import java.io.InputStream;
import java.util.Map;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

public class CloudinaryService {
       public static Map uploadPhoto(InputStream fichier, String 
    		   monFichier)
       				throws Exception {
    	   
    	   Cloudinary cloudinary = CloudinaryConfig.getCloudinary();
    	   Map resultat = cloudinary.uploader().upload(fichier, 
    			   
    			   
    			   ObjectUtils.asMap("ressource_type","image",
    					   "folder","mora_trano/maisons",
    					   "public_id",monFichier
    					   ,"overwrite", true
    					   ));
    	   return resultat;
    	   
       }
}
