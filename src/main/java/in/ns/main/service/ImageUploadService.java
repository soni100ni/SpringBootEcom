package in.ns.main.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImageUploadService {

	private final Cloudinary cloudinary;

	// Upload multiple images and return their URLs
	public List<String> uploadImages(MultipartFile[] files) throws IOException {
		List<String> urls = new ArrayList<>();

		for (MultipartFile file : files) {
			Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
					ObjectUtils.asMap("folder", "products"));
			urls.add((String) uploadResult.get("secure_url"));
		}

		return urls;
	}
}
