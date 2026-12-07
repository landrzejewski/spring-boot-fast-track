package pl.training.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.ldap.userdetails.LdapUserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RequestMapping("api/users/me")
@RestController
public class UserRestController {

    @GetMapping
    public UserResponse getCurrentUser(@AuthenticationPrincipal final LdapUserDetails user) {
        var authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        return new UserResponse(user.getUsername(), user.getDn(), authorities);
    }

    public record UserResponse(String username, String dn, Set<String> authorities) {
    }

}
