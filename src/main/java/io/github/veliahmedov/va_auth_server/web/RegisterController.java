package io.github.veliahmedov.va_auth_server.web;

import io.github.veliahmedov.va_auth_server.exception.RegistrationException;
import io.github.veliahmedov.va_auth_server.user.RegisterRequest;
import io.github.veliahmedov.va_auth_server.user.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/register")
public class RegisterController {
    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }
    // Model = DTO/record; attribute = @requestBody
    @GetMapping
    String form(Model model) {
        // add to model under name form
        model.addAttribute("form", RegisterRequest.empty());
        return "register";
    }
    // submitted form field are bound to registerRequest (so what we write there is bound to registerRequest as value)
    // BindingResult stores validation orders (password validation (min =8) fails, spring add error to BindingResult )
    @PostMapping
    String submit(@Valid @ModelAttribute("form") RegisterRequest request, BindingResult result) {
        if (result.hasErrors()) return "register";  // if there is error, stay in register
        try {
            userService.register(request);         // account created and redirected to log in
            return "redirect:/login?registered";   //?registered parameter is to show success message
        } catch (RegistrationException e) {
            bindErrors(e, result);
            return "register";
        }
    }

    //helper method to translate service error to form errors to show in HTML
    private void bindErrors(RegistrationException e, BindingResult result){
        e.getErrors().forEach((field, message) -> {
            // attach global error that isn't tied to one field
            if (field == null || field.isBlank()) {
                result.reject("registration", message);
            }else  {
                // attach error to field we specified like username
                result.rejectValue(field,"registration", message);
            }
        });

    }

}
