package ru.kata.spring.boot_security.demo.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.dao.RoleDao;
import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.HashSet;
import java.util.Set;

@Component
public class DbInitializer implements CommandLineRunner {

    private final UserDao userDao;
    private final RoleDao roleDao;
    private final PasswordEncoder passwordEncoder;

    public DbInitializer(UserDao userDao, RoleDao roleDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Инициализация базы данных ===");

        // 1. Создаем таблицы
        userDao.createUsersTable();
        System.out.println("Таблица users создана");

        // 2. Создаем роли
        Role adminRole = new Role("ROLE_ADMIN");
        Role userRole = new Role("ROLE_USER");

        roleDao.saveRole(adminRole);
        roleDao.saveRole(userRole);
        System.out.println("Роли созданы: ROLE_ADMIN, ROLE_USER");

        // 3. Создаем администратора
        User admin = new User();
        admin.setName("Admin");
        admin.setLastName("Adminov");
        admin.setAge((byte) 30);
        admin.setUsername("admin@mail.ru");
        admin.setPassword(passwordEncoder.encode("admin"));

        Set<Role> adminRoles = new HashSet<>();
        adminRoles.add(adminRole);
        adminRoles.add(userRole);
        admin.setRoles(adminRoles);

        userDao.saveUser(admin);
        System.out.println("Администратор создан: admin@mail.ru / admin");

        // 4. Создаем обычного пользователя
        User user = new User();
        user.setName("User");
        user.setLastName("Userov");
        user.setAge((byte) 25);
        user.setUsername("user@mail.ru");
        user.setPassword(passwordEncoder.encode("user"));

        Set<Role> userRoles = new HashSet<>();
        userRoles.add(userRole);
        user.setRoles(userRoles);

        userDao.saveUser(user);
        System.out.println("Пользователь создан: user@mail.ru / user");

        // 5. Создаем тестовых пользователей через Hibernate задачи
        userDao.saveUser("Ivan", "Ivanov", (byte) 20);
        userDao.saveUser("Petr", "Petrov", (byte) 25);
        userDao.saveUser("Sidor", "Sidorov", (byte) 30);
        System.out.println("Тестовые пользователи созданы");

        // 6. Показываем всех пользователей
        System.out.println("=== Все пользователи в базе ===");
        userDao.getAllUsers().forEach(u ->
                System.out.println(u.getId() + ": " + u.getUsername() + " - " + u.getRoles())
        );

        System.out.println("=== Инициализация завершена ===");
    }
}