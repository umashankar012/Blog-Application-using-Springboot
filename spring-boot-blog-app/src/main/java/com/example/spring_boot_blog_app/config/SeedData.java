package com.example.spring_boot_blog_app.config;

import com.example.spring_boot_blog_app.models.Account;
import com.example.spring_boot_blog_app.models.Authority;
import com.example.spring_boot_blog_app.models.Post;
import com.example.spring_boot_blog_app.repositories.AuthorityRepository;
import com.example.spring_boot_blog_app.services.AccountService;
import com.example.spring_boot_blog_app.services.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class SeedData implements CommandLineRunner {

    @Autowired
    private PostService postService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AuthorityRepository authorityRepository;

    @Override
    public void run(String... args) throws Exception {

        List<Post> posts = postService.getAll();

        // Only create seed data if no posts exist (empty database)
        if (posts.isEmpty()) {
            System.out.println("🌱 Starting seed data creation...");

            // Create authorities only if they don't exist
            Authority user = authorityRepository.findByName("ROLE_USER");
            if (user == null) {
                System.out.println("Creating ROLE_USER authority");
                user = new Authority();
                user.setName("ROLE_USER");
                user = authorityRepository.save(user);
            }

            Authority admin = authorityRepository.findByName("ROLE_ADMIN");
            if (admin == null) {
                System.out.println("Creating ROLE_ADMIN authority");
                admin = new Authority();
                admin.setName("ROLE_ADMIN");
                admin = authorityRepository.save(admin);
            }

            System.out.println("✅ Authorities ready: " + user.getName() + ", " + admin.getName());

            // Check if accounts already exist
            Account existingUser = accountService.findByEmail("user.user@domain.com");
            Account existingAdmin = accountService.findByEmail("admin.admin@domain.com");

            Account account1 = null;
            Account account2 = null;

            if (existingUser == null) {
                // Create user account
                account1 = Account
                        .builder()
                        .firstName("user_first")
                        .lastName("user_last")
                        .email("user.user@domain.com")
                        .password("password")
                        .build();

                Set<Authority> authorities1 = new HashSet<>();
                authorities1.add(user);
                account1.setAuthorities(authorities1);

                System.out.println("👤 Creating user account with authorities: " + account1.getAuthorities());
                account1 = accountService.save(account1);
                System.out.println("✅ User account saved successfully!");
            } else {
                account1 = existingUser;
                System.out.println("👤 User account already exists");
            }

            if (existingAdmin == null) {
                // Create admin account
                account2 = Account
                        .builder()
                        .firstName("admin_first")
                        .lastName("admin_last")
                        .email("admin.admin@domain.com")
                        .password("password")
                        .build();

                Set<Authority> authorities2 = new HashSet<>();
                authorities2.add(admin);
                authorities2.add(user); // Admin should also have user role
                account2.setAuthorities(authorities2);

                System.out.println("👤 Creating admin account with authorities: " + account2.getAuthorities());
                account2 = accountService.save(account2);
                System.out.println("✅ Admin account saved successfully!");
            } else {
                account2 = existingAdmin;
                System.out.println("👤 Admin account already exists");
            }

            // Create posts only if accounts were created/exist
            if (account1 != null && account2 != null) {
                System.out.println("📝 Creating sample posts...");

                Post post1 = Post
                        .builder()
                        .title("What is Lorem Ipsum?")
                        .body("Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.")
                        .account(account1)
                        .build();

                Post post2 = Post
                        .builder()
                        .title("Something else Ipsum")
                        .body("Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Magna eget est lorem ipsum dolor sit amet consectetur adipiscing. Tempus quam pellentesque nec nam aliquam sem et tortor. Pellentesque sit amet porttitor eget. Sed augue lacus viverra vitae congue eu consequat. Ultrices vitae auctor eu augue. Mattis rhoncus urna neque viverra. Consectetur lorem donec massa sapien faucibus et molestie ac feugiat. Sociis natoque penatibus et magnis dis parturient montes nascetur. Cursus turpis massa tincidunt dui ut ornare lectus. Odio pellentesque diam volutpat commodo sed egestas egestas fringilla. Id cursus metus aliquam eleifend mi. Nibh nisl condimentum id venenatis a condimentum.")
                        .account(account2)
                        .build();

                postService.save(post1);
                postService.save(post2);

                System.out.println("✅ Sample posts created successfully!");
            }

            System.out.println("🎉 Seed data creation completed!");
        } else {
            System.out.println("ℹ️ Seed data already exists. Skipping initialization.");
        }
    }
}