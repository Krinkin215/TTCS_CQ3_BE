package com.example.demo.service;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    //Thực hiện upload file audio
    public String uploadAudio(byte[] audioBytes, String word) throws IOException {
        Map<String, Object> options = ObjectUtils.asMap(
                "resource_type", "video",
                "folder", "vocab-audio",
                "public_id", word,
                "overwrite", true
        );

        Map<?, ?> result = cloudinary.uploader()
                .upload(audioBytes, options);

        return result.get("secure_url").toString();
    }

    //Upload từ url có sẵn khi fetch audio từ API bên ngoài
//    public String uploadAudioFromUrl(String audioUrl, String fileName) throws IOException {
//        Map<String, Object> options = ObjectUtils.asMap(
//                "resource_type", "video",
//                "folder", "vocab-audio",
//                "public_id", fileName,
//                "overwrite", true
//        );
//
//        Map<?, ?> result = cloudinary.uploader()
//                .upload(audioUrl, options);
//        return result.get("secure_url").toString();
//    }

    //Xóa audio khi thực hiện xóa vocab
    public void deleteAudio(String publicId) throws IOException {
        cloudinary.uploader().destroy(
                "vocab-audio/" + publicId,
                ObjectUtils.asMap("resource_type", "video")
        );
    }
}
