package mg.tranomora.config;

import com.cloudinary.Cloudinary;

public class CloudinaryConfig {

    private static final Cloudinary cloudinary = new Cloudinary();

    public static Cloudinary getCloudinary() {
        return cloudinary;
    }
}