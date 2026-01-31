package in.programing.architecture_website.companydetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class CompanyDetailsService {
    private static final String UPLOAD_DIR = "static/company/";

    @Autowired
    private CompanyDetailsRepository companyDetailsRepository;

    public CompanyDetails saveCompanyDetails(String title, String shortDescription, 
                                          String longDescription, MultipartFile file,
                                          MultipartFile file1, MultipartFile file2,
                                          Integer year, Integer projectsCompleted, 
                                          Integer clientsServed) {
        String imagePath = saveImage(file);
        String imagePath1 = saveImage(file1);
        String imagePath2 = saveImage(file2);
        
        CompanyDetails details = new CompanyDetails(title, shortDescription, longDescription, 
                                                  imagePath, imagePath1, imagePath2,
                                                  year, projectsCompleted, clientsServed);
        return companyDetailsRepository.save(details);
    }

    public CompanyDetails updateCompanyDetails(Long id, String title, String shortDescription, 
                                            String longDescription, MultipartFile file,
                                            MultipartFile file1, MultipartFile file2,
                                            Integer year, Integer projectsCompleted, 
                                            Integer clientsServed) {
        CompanyDetails existing = getCompanyDetailsById(id);
        if (existing == null) {
            return null;
        }

        if (file != null && !file.isEmpty()) {
            String newImage = saveImage(file);
            if (newImage != null) {
                deleteImage(existing.getImageFilename());
                existing.setImageFilename(newImage);
            }
        }
        
        if (file1 != null && !file1.isEmpty()) {
            String newImage1 = saveImage(file1);
            if (newImage1 != null) {
                deleteImage(existing.getImageFilename1());
                existing.setImageFilename1(newImage1);
            }
        }
        
        if (file2 != null && !file2.isEmpty()) {
            String newImage2 = saveImage(file2);
            if (newImage2 != null) {
                deleteImage(existing.getImageFilename2());
                existing.setImageFilename2(newImage2);
            }
        }

        existing.setTitle(title);
        existing.setShortDescription(shortDescription);
        existing.setLongDescription(longDescription);
        existing.setYear(year);
        existing.setProjectsCompleted(projectsCompleted);
        existing.setClientsServed(clientsServed);

        return companyDetailsRepository.save(existing);
    }

    public List<CompanyDetails> getAllCompanyDetails() {
        return companyDetailsRepository.findAllByOrderByIdDesc();
    }

    public CompanyDetails getCompanyDetailsById(Long id) {
        return companyDetailsRepository.findById(id).orElse(null);
    }

    public void deleteCompanyDetails(Long id) {
        CompanyDetails details = getCompanyDetailsById(id);
        if (details != null) {
            deleteImage(details.getImageFilename());
            deleteImage(details.getImageFilename1());
            deleteImage(details.getImageFilename2());
            companyDetailsRepository.deleteById(id);
        }
    }

    private String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID() + extension;
            
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Files.copy(file.getInputStream(), 
                      uploadPath.resolve(uniqueFileName),
                      StandardCopyOption.REPLACE_EXISTING);
            
            return uniqueFileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage(), e);
        }
    }

    private void deleteImage(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return;
        }
        
        try {
            Path imagePath = Paths.get(UPLOAD_DIR, fileName);
            Files.deleteIfExists(imagePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete image: " + fileName, e);
        }
    }
}