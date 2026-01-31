package in.programing.architecture_website;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import in.programing.architecture_website.about.About;
import in.programing.architecture_website.about.AboutService;
import in.programing.architecture_website.achievement.AchievementService;
import in.programing.architecture_website.companydetails.CompanyDetailsService;
import in.programing.architecture_website.contact.ContactService;
import in.programing.architecture_website.contactform.ContactForm;
import in.programing.architecture_website.contactform.ContactFormService;
import in.programing.architecture_website.partner.PartnerService;
import in.programing.architecture_website.project.Project;
import in.programing.architecture_website.project.ProjectService;
import in.programing.architecture_website.team.Team;
import in.programing.architecture_website.team.TeamService;

@Controller
public class HomeController {

	@Autowired
    private TeamService teamService;
	
	 @Autowired
	 private ProjectService projectService;
	 
	 @Autowired
	  private PartnerService partnerService;
	 
	  @Autowired
	    private ContactService contactService;
	 
	@Autowired
    private ContactFormService contactFormService;
	
	  @Autowired
	  private CompanyDetailsService companyDetailsService;

   
	private static final String UPLOAD_DIR = "static/contact-forms/";

  
	@Autowired
    private AchievementService achievementService;
	
	 @Autowired
	    private AboutService aboutService;
	
	 @GetMapping("/home")
	    public String showHomePage(Model model) {	
		 model.addAttribute("projects", projectService.getAllProjects());
		 model.addAttribute("partners", partnerService.getAllPartners());
		  model.addAttribute("contacts", contactService.getAllContacts());
	        return "home";
	    }
	 
	 @GetMapping("/projects")
	 public String showProjectsPage(
	     @RequestParam(required = false) String filter, 
	     Model model) {
	     
	     List<Project> filteredProjects;
	     if (filter != null && !filter.isEmpty()) {
	         // Filter projects by name (case-insensitive)
	         filteredProjects = projectService.getProjectsByName(filter);
	     } else {
	         // Get all projects if no filter
	         filteredProjects = projectService.getAllProjects();
	     }
	     
	     // Get all distinct project names for filter menu
	     List<String> allProjectNames = projectService.getAllProjects().stream()
	         .map(Project::getName)
	         .distinct()
	         .collect(Collectors.toList());
	     
	     model.addAttribute("projects", filteredProjects);
	     model.addAttribute("allProjectNames", allProjectNames);
	     model.addAttribute("currentFilter", filter);
	     model.addAttribute("contacts", contactService.getAllContacts());
	     
	     return "projects";
	 }

	 @GetMapping("/projects{name}")
	 public String viewProjectByName(@PathVariable String name, Model model) {
	     Optional<Project> projectOptional = projectService.getProjectByName(name);
	     
	     if (projectOptional.isPresent()) {
	         model.addAttribute("project", projectOptional.get());
	     } else {
	         model.addAttribute("project", null);
	     }
	     
	     // For consistency, use the same filtering approach as the main projects page
	     return showProjectsPage(name, model);
	 }
	 
	 
	 @GetMapping("/about")
	    public String showAboutPage(Model model) {
	        model.addAttribute("companyDetailsList", companyDetailsService.getAllCompanyDetails());
	        List<About> aboutList = aboutService.getAllAbout();
	        model.addAttribute("aboutList", aboutList);
	        
	      
	        if (!aboutList.isEmpty()) {
	            model.addAttribute("activeTab", aboutList.get(0).getName().toLowerCase());
	            model.addAttribute("activeAbout", aboutList.get(0));
	            model.addAttribute("contacts", contactService.getAllContacts());
	        }
	        return "about";
	    }

	    @GetMapping("/about{name}")
	    public String showAboutByName(@PathVariable String name, Model model) {
	        model.addAttribute("companyDetailsList", companyDetailsService.getAllCompanyDetails());
	        List<About> aboutList = aboutService.getAllAbout();
	        model.addAttribute("aboutList", aboutList);
	        model.addAttribute("contacts", contactService.getAllContacts());
	        
	       
	        Optional<About> activeAbout = aboutList.stream()
	            .filter(about -> about.getName().equalsIgnoreCase(name))
	            .findFirst();
	        
	        if (activeAbout.isPresent()) {
	            model.addAttribute("activeTab", name.toLowerCase());
	            model.addAttribute("activeAbout", activeAbout.get());
	        } else {
	          
	            model.addAttribute("activeTab", aboutList.get(0).getName().toLowerCase());
	            model.addAttribute("activeAbout", aboutList.get(0));
	        }
	        
	        return "about";
	    }
	    
	    

	 
	 @GetMapping("/contacts")
	    public String showContact() {		
	        return "contacts";
	    }
	 
	 @GetMapping("/architecturalservices")
	    public String showArchitecturalServices(Model model) {	
		 model.addAttribute("projects", projectService.getAllProjects());
		  model.addAttribute("contacts", contactService.getAllContacts());
	        return "architectural_services";
	    }
	 
	 @GetMapping("/InteriorDesignServices")
	    public String showInteriorDesignServices(Model model) {	
		 model.addAttribute("projects", projectService.getAllProjects());
		  model.addAttribute("contacts", contactService.getAllContacts());
	        return "InteriorDesignServices";
	    }
	 
	 @GetMapping("/ourachievements")
	 public String showAchievementsPage(Model model) {
	        model.addAttribute("achievements", achievementService.getAllAchievements());
	        model.addAttribute("contacts", contactService.getAllContacts());
	        return "ourachievements";
	    }
	 @GetMapping("/ourteam")
	    public String showOurTeam(Model model) {	
		 List<Team> teams = teamService.getAllTeams();
	        model.addAttribute("teams", teams);
	        model.addAttribute("contacts", contactService.getAllContacts());
	        return "ourteam";
	    }
	    @GetMapping("/contactform")
		 public String showContactForms(Model model) {
	    	  model.addAttribute("contactForm", new ContactForm());
	          model.addAttribute("captcha", generateSimpleCaptcha());
	          model.addAttribute("countries", Arrays.asList("USA", "UK", "India", "Canada", "Australia"));
	          model.addAttribute("contacts", contactService.getAllContacts());
		     return "contactform";
		 }

		 
		 @PostMapping("/contactform")
		  public String submitContactForms(@ModelAttribute("contactForm") ContactForm contactForm,
	              @RequestParam("files") MultipartFile[] files,
	              RedirectAttributes redirectAttributes) {

	
	if (!contactForm.getCaptcha().equals(contactForm.getCaptchaInput())) {
	redirectAttributes.addFlashAttribute("error", "Invalid CAPTCHA code");
	return "redirect:/contactform";
	}

	
	try {
	List<String> imageFilenames = processFileUploads(files);
	contactForm.setImageFilenameList(imageFilenames);
	contactFormService.saveContactForm(contactForm);
	redirectAttributes.addFlashAttribute("success", "Contact form submitted successfully!");
	} catch (IOException e) {
	redirectAttributes.addFlashAttribute("error", "File upload failed: " + e.getMessage());
	return "redirect:/contactform";
	}

	return "redirect:/contactform";
	}
		 
		
		    private List<String> processFileUploads(MultipartFile[] files) throws IOException {
		        List<String> filenames = new ArrayList<>();
		        Path uploadPath = Paths.get(UPLOAD_DIR);
		        
		        if (!Files.exists(uploadPath)) {
		            Files.createDirectories(uploadPath);
		        }

		        for (MultipartFile file : files) {
		            if (!file.isEmpty()) {
		                String originalFilename = file.getOriginalFilename();
		                String fileExtension = originalFilename != null ? 
		                    originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
		                String filename = UUID.randomUUID().toString() + fileExtension;
		                
		                Path filePath = uploadPath.resolve(filename);
		                Files.copy(file.getInputStream(), filePath);
		                filenames.add(filename); 
		            }
		        }
		        return filenames;
		    }

		    private String generateSimpleCaptcha() {
		        return String.valueOf((int)(Math.random() * 90000) + 10000);
		    }
	 
		  
}