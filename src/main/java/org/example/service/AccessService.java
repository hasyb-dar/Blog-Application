package org.example.service;

import org.example.entity.Post;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("access")
public class AccessService {

    public boolean isLoggedIn(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }

    public boolean isAdmin(Authentication auth) {
        return isLoggedIn(auth) && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    public boolean canModify(Post post, Authentication auth) {
        if (!isLoggedIn(auth)) return false;
        if (isAdmin(auth)) return true;
        return post.getOwner() != null && post.getOwner().getEmail().equals(auth.getName());///calling only with cause null pointer exception
    }

    public void check(Post post, Authentication auth) {
        if (!canModify(post, auth)) {
            throw new AccessDeniedException("You can only change your own posts or delete them");
        }
    }
}