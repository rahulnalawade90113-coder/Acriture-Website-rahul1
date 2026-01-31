package in.programing.architecture_website.project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProjectService {
    private static final String UPLOAD_DIR = "static/projects/";

    @Autowired
    private ProjectRepository projectRepository;

    public Project saveProject(String title, String name, MultipartFile file, String location, String area) {
        String imagePath = saveImage(file);
        Project project = new Project(title, name, imagePath, location, area);
        return projectRepository.save(project);
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    public Optional<Project> getProjectByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }
        return projectRepository.findByNameIgnoreCase(name);
    }

    public List<Project> getProjectsByName(String filter) {
        if (filter == null || filter.trim().isEmpty()) {
            return projectRepository.findAll();
        }
        return projectRepository.findByNameContainingIgnoreCase(filter);
    }

    public void deleteProject(Long id) {
        Optional<Project> projectOpt = projectRepository.findById(id);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            deleteImage(project.getImage());
            projectRepository.deleteById(id);
        }
    }

    private String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : 
                ".jpg";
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
            throw new RuntimeException("Failed to save project image", e);
        }
    }

    private void deleteImage(String fileName) {
        if (fileName != null && !fileName.isEmpty()) {
            try {
                Path imagePath = Paths.get(UPLOAD_DIR, fileName);
                Files.deleteIfExists(imagePath);
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete project image", e);
            }
        }
    }
}