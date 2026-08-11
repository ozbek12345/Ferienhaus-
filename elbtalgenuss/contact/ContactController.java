package de.elbtalgenuss.contact;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.ResponseEntity;

import java.time.format.DateTimeFormatter;

@Controller
public class ContactController {

    private List<ContactForm> submissions = new ArrayList<>();

    // Handle form submission with JSON response
    @PostMapping("/submitForm")
    @ResponseBody
    public ResponseEntity<?> handleFormSubmission(@RequestParam("name") String name,
                                                  @RequestParam("email") String email,
                                                  @RequestParam("message") String message) {
        ContactForm contactForm = new ContactForm(name, email, message);
        submissions.add(contactForm); // Add the message to the list

        // Format LocalDateTime to String
        String formattedDate = contactForm.getSubmissionTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // Pass formattedDate to the ContactForm
        contactForm.setFormattedSubmissionDate(formattedDate);

        // Return a success message
        return ResponseEntity.ok().body(new SuccessResponse("Ihre Nachricht wurde erfolgreich gesendet!"));
    }

    // Admin-only access to view messages
    @GetMapping("/messages")
	@PreAuthorize("hasRole('ADMIN')")
	public String getMessages(Model model) {
        model.addAttribute("submissions", submissions); // Pass messages to the admin view
        return "messages";
    }

    // Access to contact-us.html
    @GetMapping("/contact-us")
    public String contactus() {
        return "contact-us";
    }
}
