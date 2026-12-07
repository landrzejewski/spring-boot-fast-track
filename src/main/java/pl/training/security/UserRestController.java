package pl.training.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RequestMapping("api/users/me")
@RestController
public class UserRestController {

    @GetMapping
    public UserResponse getCurrentUser(final Authentication authentication) {
        var authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        return new UserResponse(authentication.getName(), authentication.getClass().getSimpleName(), authorities);
    }

    public record UserResponse(String name, String authenticationType, Set<String> authorities) {
    }

}
