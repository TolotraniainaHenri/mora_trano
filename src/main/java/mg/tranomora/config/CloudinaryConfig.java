package mg.tranomora.config;

import com.cloudinary.Cloudinary;

public class CloudinaryConfig {

    private static final Cloudinary cloudinary = initialiser();

    private static Cloudinary initialiser() {

        String url = System.getenv("CLOUDINARY_URL");

        if (url == null || url.isBlank()) {
            throw new IllegalStateException(
                "La variable CLOUDINARY_URL est introuvable dans Tomcat."
            );
        }

        System.out.println("CLOUDINARY_URL détectée.");

        return new Cloudinary(url);
    }

    public static Cloudinary getCloudinary() {
        return cloudinary;
    }
}