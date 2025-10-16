package com.epam.rd.autocode.spring.project.init;

import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Value("${admin.name}")
    private String adminName;

    @Value("${admin.phone}")
    private String adminPhone;

    @Override
    public void run(String... args) throws Exception {
        // === USERS ===
        List<User> users = List.of(
                initAdmin(),
                new User(null, "adam@email.com", passwordEncoder.encode("qwer1234"), "Adam", true, "111-111-1111",
                        new BigDecimal("1"), null, UserRole.EMPLOYEE),
                new User(null, "123456@gmail.com", passwordEncoder.encode("123456"), "John Doe", true, "555-123-4567",
                        new BigDecimal("1200"), null, UserRole.CLIENT),
                new User(null, "jane.smith@email.com", passwordEncoder.encode("abc456"), "Jane Smith", true, "555-987-6543",
                        new BigDecimal("1300"), null, UserRole.CLIENT),
                new User(null, "bob.jones@email.com", passwordEncoder.encode("qwerty789"), "Bob Jones", true, "555-321-6789",
                        new BigDecimal("1100"), null, UserRole.CLIENT),
                new User(null, "alice.white@email.com", passwordEncoder.encode("secret567"), "Alice White", true, "555-876-5432",
                        new BigDecimal("1500"), null, UserRole.CLIENT),
                new User(null, "mike.wilson@email.com", passwordEncoder.encode("mypassword"), "Mike Wilson", true, "555-234-5678",
                        new BigDecimal("1700"), null, UserRole.CLIENT),
                new User(null, "sara.brown@email.com", passwordEncoder.encode("letmein123"), "Sara Brown", true, "555-876-5433",
                        new BigDecimal("2000"), null, UserRole.CLIENT),
                new User(null, "tom.jenkins@email.com", passwordEncoder.encode("pass4321"), "Tom Jenkins", true, "555-345-6789",
                        new BigDecimal("3000"), null, UserRole.CLIENT),
                new User(null, "lisa.taylor@email.com", passwordEncoder.encode("securepwd"), "Lisa Taylor", true, "555-789-0123",
                        new BigDecimal("5000"), null, UserRole.CLIENT),
                new User(null, "david.wright@email.com", passwordEncoder.encode("access123"), "David Wright", false, "555-456-7890",
                        new BigDecimal("2300"), null, UserRole.CLIENT),
                new User(null, "emily.harris@email.com", passwordEncoder.encode("1234abcd"), "Emily Harris", false, "555-098-7654",
                        new BigDecimal("1500"), null, UserRole.CLIENT));
        userRepository.saveAll(users);

        // === BOOKS ===
        List<Book> books = List.of(
                new Book(null, "The Hidden Treasure", "Adventure", AgeGroup.ADULT,
                        new BigDecimal("24.99"), LocalDate.of(2018, 5, 15),
                        "Emily White", 400, "Mysterious journey",
                        "An enthralling adventure of discovery", Language.ENGLISH),

                new Book(null, "Echoes of Eternity", "Fantasy", AgeGroup.TEEN,
                        new BigDecimal("16.50"), LocalDate.of(2011, 1, 15),
                        "Daniel Black", 350, "Magical realms",
                        "A spellbinding tale of magic and destiny", Language.FRENCH),

                new Book(null, "Whispers in the Shadows", "Mystery", AgeGroup.ADULT,
                        new BigDecimal("29.95"), LocalDate.of(2018, 8, 11),
                        "Sophia Green", 450, "Intriguing suspense",
                        "A gripping mystery that keeps you guessing", Language.ENGLISH),

                new Book(null, "The Starlight Sonata", "Romance", AgeGroup.ADULT,
                        new BigDecimal("21.75"), LocalDate.of(2011, 5, 15),
                        "Michael Rose", 320, "Heartwarming love story",
                        "A beautiful journey of love and passion", Language.GERMAN),

                new Book(null, "Beyond the Horizon", "Science Fiction", AgeGroup.CHILD,
                        new BigDecimal("18.99"), LocalDate.of(2004, 5, 15),
                        "Alex Carter", 280, "Interstellar adventure",
                        "An epic sci-fi adventure beyond the stars", Language.ENGLISH),

                new Book(null, "Dancing with Shadows", "Thriller", AgeGroup.ADULT,
                        new BigDecimal("26.50"), LocalDate.of(2015, 5, 15),
                        "Olivia Smith", 380, "Suspenseful twists",
                        "A thrilling tale of danger and intrigue", Language.UKRAINIAN),

                new Book(null, "Voices in the Wind", "Historical Fiction", AgeGroup.ADULT,
                        new BigDecimal("32.00"), LocalDate.of(2017, 5, 15),
                        "William Turner", 500, "Rich historical setting",
                        "A compelling journey through time", Language.ENGLISH),

                new Book(null, "Serenade of Souls", "Fantasy", AgeGroup.TEEN,
                        new BigDecimal("15.99"), LocalDate.of(2013, 5, 15),
                        "Isabella Reed", 330, "Enchanting realms",
                        "A magical fantasy filled with wonder", Language.UKRAINIAN),

                new Book(null, "Silent Whispers", "Mystery", AgeGroup.ADULT,
                        new BigDecimal("27.50"), LocalDate.of(2021, 5, 15),
                        "Benjamin Hall", 420, "Intricate detective work",
                        "A mystery that keeps you on the edge", Language.JAPANESE),

                new Book(null, "Whirlwind Romance", "Romance", AgeGroup.UNKNOWN,
                        new BigDecimal("23.25"), LocalDate.of(2022, 5, 15),
                        "Emma Turner", 360, "Passionate love affair",
                        "A romance that sweeps you off your feet", Language.ENGLISH)

        );
        bookRepository.saveAll(books);

        System.out.println("✅ Demo data initialized!");
    }

    public User initAdmin() {
            User admin  = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setName(adminName);
            admin.setEnabled(true);
            admin.setPhone(adminPhone);
            admin.setBalance(BigDecimal.ZERO);
            admin.setCart(List.of());
            admin.setRole(UserRole.ADMIN);
            return admin;
    }
}
