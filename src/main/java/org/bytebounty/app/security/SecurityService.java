package org.bytebounty.app.security;

import java.util.Collection;
import java.util.Optional;

import org.bytebounty.app.model.Comment;
import org.bytebounty.app.model.Post;
import org.bytebounty.app.service.AccountService;
import org.bytebounty.app.service.CommentService;
import org.bytebounty.app.service.PostService;
import org.bytebounty.app.service.PrivilegeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("securityService")
public class SecurityService {
    
    @Autowired
    PostService postService;
    
    Authentication authentication;

    @Autowired
    CommentService commentService;
 
    @Autowired
    AccountService accountService;

    @Autowired
    PrivilegeService privilegeService;

    @Autowired
    @Lazy
    private RoleHierarchy roleHierarchy;

    public boolean isWriter(Long id) {
        this.authentication = SecurityContextHolder.getContext().getAuthentication();
        Optional<Post> optionalPost = postService.findById(id);
        if (!optionalPost.isPresent()) {
            return false;
        }
        Post post = optionalPost.get();
        String user = post.getAccount().getEmail();
        return authentication.getName().equals(user);
    }

    // check if the user has any of the privileges of the argument of the method
    public boolean hasPrivilege(String... privileges) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) return false;

        Collection<? extends GrantedAuthority> authorities =
            roleHierarchy.getReachableGrantedAuthorities(authentication.getAuthorities());

        for (String privilege : privileges) {
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority(privilege);
            if (authorities.contains(authority)) return true;
        }
        return false;
        
    }

    public boolean isCommenter(Long commentId) {

        // get authenticated user
        this.authentication = SecurityContextHolder.getContext().getAuthentication();

        // get the comment
        Optional<Comment> optionalComment = commentService.findById(commentId);
        if (!optionalComment.isPresent()) {
            return false;
        }        
        Comment comment = optionalComment.get();

        // get the user that is trying to comment
        String user = comment.getPostAccount().getEmail();

        // verifying if who make the comment is the same as the logged user
        return authentication.getName().equals(user);

    }

}