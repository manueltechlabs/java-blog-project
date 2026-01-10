package org.bytebounty.app.config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.bytebounty.app.model.Account;
import org.bytebounty.app.model.Category;
import org.bytebounty.app.model.Password;
import org.bytebounty.app.model.Post;
import org.bytebounty.app.model.Privilege;
import org.bytebounty.app.model.Role;
import org.bytebounty.app.model.Tag;
import org.bytebounty.app.service.AccountService;
import org.bytebounty.app.service.CategoryService;
import org.bytebounty.app.service.CommentService;
import org.bytebounty.app.service.PasswordService;
import org.bytebounty.app.service.PostService;
import org.bytebounty.app.service.PrivilegeService;
import org.bytebounty.app.service.RoleService;
import org.bytebounty.app.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedData implements CommandLineRunner {

    @Autowired
    AccountService accountService;

    @Autowired
    CategoryService categoryService;

    @Autowired
    TagService tagService;

    @Autowired
    PostService postService;

    @Autowired
    CommentService postCommentService;

    @Autowired
    PrivilegeService privilegeService;

    @Autowired
    RoleService roleService;

    @Autowired
    PasswordService passwordService;

    

    @Override
    public void run(String... args) throws Exception {

        //
        // Roles and privileges set up
        //

        // Adming privileges
        Privilege editUsersPrivilege = createPrivilegeIfNotFound("EDIT_USERS");
        Privilege deleteUsersPrivilege = createPrivilegeIfNotFound("DELETE_USERS");
        
        Set<Privilege> adminPrivileges= new HashSet<>();
        adminPrivileges.add(editUsersPrivilege);
        adminPrivileges.add(deleteUsersPrivilege);
        Role roleAdmin = createRoleIfNotFound("ROLE_ADMIN", adminPrivileges);


        // Editor privileges
        Privilege deleteOthersPosts = createPrivilegeIfNotFound("DELETE_OTHERS_POSTS");
        Privilege deletePrivatePosts = createPrivilegeIfNotFound("DELETE_PRIVATE_POSTS");
        Privilege editOthersPosts = createPrivilegeIfNotFound("EDIT_OTHERS_POSTS");
        Privilege editPrivatePosts = createPrivilegeIfNotFound("EDIT_PRIVATE_POSTS");
        Privilege readPrivatePosts = createPrivilegeIfNotFound("READ_PRIVATE_POSTS");
        Privilege manageCategories = createPrivilegeIfNotFound("MANAGE_CATEGORIES");
        Privilege moderateComments = createPrivilegeIfNotFound("MODERATE_COMMENTS");
        Privilege unfilteredHtml = createPrivilegeIfNotFound("UNFILTERED_HTML");
        Set<Privilege> editorPrivileges = new HashSet<>();
        editorPrivileges.add(deleteOthersPosts);
        editorPrivileges.add(deletePrivatePosts);
        editorPrivileges.add(editOthersPosts);
        editorPrivileges.add(editPrivatePosts);
        editorPrivileges.add(readPrivatePosts);
        editorPrivileges.add(manageCategories);
        editorPrivileges.add(moderateComments);
        editorPrivileges.add(unfilteredHtml);
        Role roleEditor = createRoleIfNotFound("ROLE_EDITOR", editorPrivileges);

        // autor privileges
        Privilege deletePosts = createPrivilegeIfNotFound("DELETE_POSTS");
        Privilege deletePublishedPosts = createPrivilegeIfNotFound("DELETE_PUBLISHED_POSTS");
        Privilege editPosts = createPrivilegeIfNotFound("EDIT_POSTS");
        Privilege editPublishedPosts = createPrivilegeIfNotFound("EDIT_PUBLISHED_POSTS");
        Privilege publishPosts = createPrivilegeIfNotFound("PUBLISH_POSTS");
        Privilege uploadFiles = createPrivilegeIfNotFound("UPLOAD_FILES");
        Set<Privilege> authorPrivileges = new HashSet<>();
        authorPrivileges.add(deletePosts);
        authorPrivileges.add(deletePublishedPosts);
        authorPrivileges.add(editPosts);
        authorPrivileges.add(editPublishedPosts);
        authorPrivileges.add(publishPosts);
        authorPrivileges.add(uploadFiles);
        Role roleAuthor = createRoleIfNotFound("ROLE_AUTHOR", authorPrivileges);

        // suscriber role privileges
        Privilege read = createPrivilegeIfNotFound("READ");
        Set<Privilege> subscriverPrivileges = new HashSet<>();
        subscriverPrivileges.add(read);
        Role roleSubscriver = createRoleIfNotFound("ROLE_SUBSCRIBER", subscriverPrivileges);

        //
        // Create accounts
        //


        Password password01 = new Password(new char[]{'1', '2', '3'});
           

        Account account01 = new Account();
        account01.setFirstName("Manuel");
        account01.setLastName("Hernandez Zemljic");
        account01.setEmail("mhernandez80@gmail.com");        
        account01.setProfilePicture("/img/userImg/default.svg");
        account01.setRoles(new HashSet<Role>(Arrays.asList(roleAdmin)));
        
        account01 = createAccountIfNotFound(account01, password01);

        // Create account Author
        Password password02 = new Password(new char[]{'1', '2', '3'});
        Account authorAccount = new Account();
        authorAccount.setFirstName("Author");
        authorAccount.setLastName("Account");
        authorAccount.setEmail("author@gmail.com");
        //authorAccount.setRoles(new HashSet<Role>(Arrays.asList(roleAuthor, roleSubscriver)));
        authorAccount.setRoles(new HashSet<Role>(Arrays.asList(roleAuthor)));
        authorAccount = createAccountIfNotFound(authorAccount, password02);




        // Create a post

        Category category01 = new Category();
        Category category03 = new Category();

        category01.setCategoryName("Bio Hacking");
        category01.setCategoryDescription("category01 description");
        category01.setSlug("category01");
        category01.setThumbnail("/img/categories/zzEByFmRs5web2.jpg");
        category01.setImageCredit("ewpoigh");

        category03.setCategoryName("Java");
        category03.setCategoryDescription("category03 description");
        category03.setSlug("category03");
        category03.setThumbnail("/img/categories/zzEByFmRs5web2.jpg");
        category03.setImageCredit("ingage credit");

        categoryService.save(category01);
        categoryService.save(category03);

        Set<Category> categories01 = new HashSet<>();

        categories01.add(category01);
        categories01.add(category03);

        Tag tag01 = new Tag();
        Tag tag02 = new Tag();
        Tag tag03 = new Tag();

        tag01.setTagName("Java");
        tag02.setTagName("Sprin Boot");
        tag03.setTagName("AI");

        tag01.setTagDescription("Tan 01 description");
        tag02.setTagDescription("Tan 02 description");
        tag03.setTagDescription("Tan 03 description");
     
        tag01.setSlug("tag01Slug");
        tag02.setSlug("tag02Slug");
        tag03.setSlug("tag03Slug");

        tag01.setThumbnail("/img/categories/zzEByFmRs5web2.jpg");
        tag02.setThumbnail("/img/categories/zzEByFmRs5web2.jpg");
        tag03.setThumbnail("/img/categories/zzEByFmRs5web2.jpg");

        tag01.setImageCredit("tag01 Image Credit");
        tag02.setImageCredit("tag02 Image Credit");
        tag03.setImageCredit("tag03 Image Credit");

        tagService.save(tag01);
        tagService.save(tag02);
        tagService.save(tag03);

        Set<Tag> tags01 = new HashSet<>();
        tags01.add(tag01);
        tags01.add(tag02);
        tags01.add(tag03);

        Post post01 = new Post();
        String path = "/img/thumbnails/";        
        String content = """
            Clita duo sadipscing amet ea ut kasd amet dolore, sed erat at dolore vero tempor et sit amet, amet amet elitr et consetetur ea duo. Gubergren tempor rebum clita at sit diam. Ea sadipscing voluptua et sit diam diam sed, gubergren magna ipsum lorem clita dolores nonumy dolor. Gubergren duo invidunt elitr amet labore dolores justo sanctus nonumy. Accusam diam tempor at ea clita dolores dolor et ipsum, dolor voluptua consetetur gubergren sit, no consetetur kasd vero invidunt clita dolore elitr eos, accusam amet et labore sed sadipscing accusam labore dolores. Eirmod no lorem sed dolor nonumy consetetur tempor sed.
Est dolor lorem et ea
Image

Diam dolor est labore duo invidunt ipsum clita et, sed et lorem voluptua tempor invidunt at est sanctus sanctus. Clita dolores sit kasd diam takimata justo diam lorem sed. Magna amet sed rebum eos. Clita no magna no dolor erat diam tempor rebum consetetur, sanctus labore sed nonumy diam lorem amet eirmod. No at tempor sea diam kasd, takimata ea nonumy elitr sadipscing gubergren erat. Gubergren at lorem invidunt sadipscing rebum sit amet ut ut, voluptua diam dolores at sadipscing stet. Clita dolor amet dolor ipsum vero ea ea eos. Invidunt sed diam dolores takimata dolor dolore dolore sit. Sit ipsum erat amet lorem et, magna sea at sed et eos. Accusam eirmod kasd lorem clita sanctus ut consetetur et. Et duo tempor sea kasd clita ipsum et. Takimata kasd diam justo est eos erat aliquyam et ut. Ea sed sadipscing no justo et eos labore, gubergren ipsum magna dolor lorem dolore, elitr aliquyam takimata sea kasd dolores diam, amet et est accusam labore eirmod vero et voluptua. Amet labore clita duo et no. Rebum voluptua magna eos magna, justo gubergren labore sit voluptua eos. Dolores et no stet magna et gubergren amet dolor sit, lorem dolore est vero et.
        """;
        post01.setAccount(authorAccount);
        post01.setTitle("Lorem ipsum dolor sit amet 01");
        post01.setTags(tags01);
        post01.setCategories(categories01);
        post01.setSlug("slug01");
        post01.setMetaSummary("Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed eu suscipit orci velit id libero");
        post01.setPublished(true);
        post01.setEnableComments(true);
        post01.setEnableNewComments(true);
        post01.setFeaturedImage(path + "zzEByFmRs5web2.jpg");
        post01.setContent(content);
        post01.setImageCredit("image credit 01");
        postService.save(post01);

        

    }

    //@Transactional
    private Privilege createPrivilegeIfNotFound(String name) {
        Privilege privilege = privilegeService.findByName(name);
        if (privilege == null) {
            privilege = new Privilege(name);
            privilegeService.save(privilege);
        }
        return privilege;
    }

    //@Transactional
    Role createRoleIfNotFound(String name, Set<Privilege> privileges) {
        
        Role role = roleService.findByName(name);
        if (role == null) {
            role = new Role();
            role.setName(name);
            role.setPrivileges(privileges);
            roleService.save(role);
        }
        return role;
    }

        //@Transactional
        Account createAccountIfNotFound(Account account, Password password) {

            Optional<Account> optionalAccount = accountService.findOneByEmail(account.getEmail());
            if (!optionalAccount.isPresent()) {
                passwordService.save(password);                
                account.setPassword(password);
                accountService.save(account);                
            } else {
                account = optionalAccount.get();
            }
            return account;
        }
}