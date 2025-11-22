package utils;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;

public class Routine {

	public Routine() {
	}

	public String imageToWebBase64(File image) {
		try {
			byte[] fileContent = Files.readAllBytes(image.toPath());
			return ("data:image/" + image.getName().substring(image.getName().lastIndexOf(".") + 1) + ";base64,"
					+ Base64.getEncoder().encodeToString(fileContent));
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public String MD5(String md5) {
		try {
			java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
			byte[] array = md.digest(md5.getBytes());
			StringBuffer sb = new StringBuffer();
			for (int i = 0; i < array.length; ++i) {
				sb.append(Integer.toHexString((array[i] & 0xFF) | 0x100).substring(1, 3));
			}
			return sb.toString();
		} catch (java.security.NoSuchAlgorithmException e) {
		}
		return null;
	}
}
