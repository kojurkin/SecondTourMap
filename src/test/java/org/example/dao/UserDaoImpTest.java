package org.example.dao;

import org.example.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
public class UserDaoImpTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private static SessionFactory testSessionFactory;
    private UserDao userDao;

    @BeforeAll
    static void initTestSessionFactory() {
        postgres.start();

        Configuration cfg = new Configuration()
                .setProperty("hibernate.connection.url", postgres.getJdbcUrl())
                .setProperty("hibernate.connection.username", postgres.getUsername())
                .setProperty("hibernate.connection.password", postgres.getPassword())
                .setProperty("hibernate.connection.driver_class", "org.postgresql.Driver")
                .setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .setProperty("hibernate.show_sql", "true")
                .addAnnotatedClass(User.class);

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(cfg.getProperties())
                .build();

        testSessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(User.class)
                .buildMetadata()
                .buildSessionFactory();
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImp(testSessionFactory);
    }

    @AfterEach
    void tearDown() {
        try (Session session = testSessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.createQuery("DELETE FROM User").executeUpdate();
            tx.commit();
        }
    }

    @AfterAll
    static void cleanup() {
        if (testSessionFactory != null) {
            testSessionFactory.close();
        }
        postgres.stop();
    }

    @Test
    void testCreateUser() {
        User user = new User();
        user.setName("Игорь");
        user.setEmail("igor@mail.mail");
        user.setAge(30);
        user.setCreatedAt(LocalDateTime.now());

        userDao.create(user);

        Optional<User> savedUser = userDao.findById(user.getId());
        assertTrue(savedUser.isPresent());
        assertEquals("Игорь", savedUser.get().getName());
        assertEquals("igor@mail.mail", savedUser.get().getEmail());
    }

    @Test
    void testFindById_ExistingUser() {
        User user = new User();
        user.setName("Иван");
        user.setEmail("ivan@mail.mail");
        user.setAge(25);
        user.setCreatedAt(LocalDateTime.now());
        userDao.create(user);

        Optional<User> found = userDao.findById(user.getId());
        assertTrue(found.isPresent());
        assertEquals("Иван", found.get().getName());
    }

    @Test
    void testFindById_NonExistingUser() {
        Optional<User> found = userDao.findById(999L);
        assertFalse(found.isPresent());
    }

    @Test
    void testFindAll() {
        User user1 = new User();
        user1.setName("Григорий");
        user1.setEmail("grisha@mail.mail");
        user1.setAge(35);
        user1.setCreatedAt(LocalDateTime.now());
        userDao.create(user1);

        User user2 = new User();
        user2.setName("Алексей");
        user2.setEmail("alex@mail.mail");
        user2.setAge(28);
        user2.setCreatedAt(LocalDateTime.now());
        userDao.create(user2);

        List<User> users = userDao.findAll();
        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> u.getName().equals("Григорий")));
        assertTrue(users.stream().anyMatch(u -> u.getName().equals("Алексей")));
    }

    @Test
    void testUpdateUser() {
        User user = new User();
        user.setName("Сергей");
        user.setEmail("sergey@mail.mail");
        user.setAge(40);
        user.setCreatedAt(LocalDateTime.now());
        userDao.create(user);

        user.setName("Сергей Петров");
        userDao.update(user);

        Optional<User> updated = userDao.findById(user.getId());
        assertTrue(updated.isPresent());
        assertEquals("Сергей Петров", updated.get().getName());
    }

    @Test
    void testDeleteUser() {
        User user = new User();
        user.setName("Дмитрий");
        user.setEmail("dmitry@mail.mail");
        user.setAge(50);
        user.setCreatedAt(LocalDateTime.now());
        userDao.create(user);

        userDao.delete(user.getId());

        Optional<User> deleted = userDao.findById(user.getId());
        assertFalse(deleted.isPresent());
    }

    @Test
    void testCreateUser_DuplicateEmail_ThrowsException() {
        User user1 = new User();
        user1.setName("Андрей");
        user1.setEmail("andrey@mail.mail");
        user1.setAge(22);
        user1.setCreatedAt(LocalDateTime.now());
        userDao.create(user1);

        User user2 = new User();
        user2.setName("Роман");
        user2.setEmail("andrey@mail.mail");
        user2.setAge(24);
        user2.setCreatedAt(LocalDateTime.now());

        assertThrows(Exception.class, () -> userDao.create(user2));
        List<User> allUsers = userDao.findAll();
        assertEquals(1, allUsers.size());
    }
}