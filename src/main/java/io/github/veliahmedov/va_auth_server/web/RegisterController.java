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

    @GetMapping
    String form(Model model) {
        model.addAttribute("form", RegisterRequest.empty());
        return "register";
    }

    @PostMapping
    String submit(@Valid @ModelAttribute("form") RegisterRequest request, BindingResult result) {
        if (result.hasErrors()) return "register";
        try {
            userService.register(request);
            return "redirect:/login?registered";
        } catch (RegistrationException e) {
            bindErrors(e, result);
            return "register";
        }
    }

    //helper method
    private void bindErrors(RegistrationException e, BindingResult result){
        e.getErrors().forEach((field, message) -> {
            if (field == null || field.isBlank()) {
                result.reject("registration", message);
            }else  {
                result.rejectValue(field,"registration", message);
            }
        });

    }

}
