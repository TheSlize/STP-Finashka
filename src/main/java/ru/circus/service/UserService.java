package ru.circus.service;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.circus.dto.ProfileForm;
import ru.circus.dto.RegistrationForm;
import ru.circus.model.AppUser;
import ru.circus.model.Role;
import ru.circus.repository.BookingRepository;
import ru.circus.repository.UserRepository;

import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository repository;
    private final BookingRepository bookingRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionRegistry sessionRegistry;

    public UserService(UserRepository repository, BookingRepository bookingRepository,
                       PasswordEncoder passwordEncoder, SessionRegistry sessionRegistry) {
        this.repository = repository;
        this.bookingRepository = bookingRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        AppUser user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь " + username + " не найден"));
        return toDetails(user);
    }

    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Пользователь " + username + " не найден"));
    }

    @Transactional(readOnly = true)
    public AppUser findVisitor(Long id) {
        return repository.findByIdAndRole(id, Role.VISITOR)
                .orElseThrow(() -> new NotFoundException("Зритель с ID " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public List<AppUser> findVisitors() {
        return repository.findByRoleOrderByFullName(Role.VISITOR);
    }

    @Transactional(readOnly = true)
    public List<AppUser> searchVisitors(VisitorCriteria c) {
        Specification<AppUser> spec = Specification.allOf(
                Specs.equal("role", Role.VISITOR),
                Specs.contains("fullName", c.getFullName()),
                Specs.contains("phone", c.getPhone()),
                Specs.from("birthDate", c.getBornFrom()),
                Specs.to("birthDate", c.getBornTo()));
        return repository.findAll(spec, c.toSort());
    }

    @Transactional(readOnly = true)
    public List<AppUser> search(UserCriteria c) {
        Specification<AppUser> spec = Specification.allOf(
                Specs.contains("username", c.getUsername()),
                Specs.contains("fullName", c.getFullName()),
                Specs.equal("role", c.getRole()));
        return repository.findAll(spec, c.toSort());
    }

    @Transactional(readOnly = true)
    public boolean exists(String username) {
        return repository.existsByUsername(username);
    }

    @Transactional
    public void register(RegistrationForm form) {
        AppUser user = new AppUser(form.getUsername(), passwordEncoder.encode(form.getPassword()), Role.VISITOR);
        fill(user, form);
        repository.save(user);
    }

    @Transactional
    public void updateProfile(String username, ProfileForm form) {
        fill(findByUsername(username), form);
    }

    @Transactional
    public void updateVisitor(Long id, ProfileForm form) {
        fill(findVisitor(id), form);
    }

    @Transactional
    public void deleteVisitor(Long id) {
        AppUser visitor = findVisitor(id);
        if (bookingRepository.existsByVisitor_Id(id)) {
            throw new OperationException("У зрителя есть брони, поэтому удалить его нельзя.");
        }
        repository.delete(visitor);
        expireSessions(visitor);
    }

    @Transactional
    public AppUser changeRole(Long id, Role role, String currentUsername) {
        AppUser user = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с ID " + id + " не найден"));
        if (user.getUsername().equals(currentUsername)) {
            throw new OperationException("Нельзя изменить собственную роль. Это может сделать другой администратор.");
        }
        if (user.getRole() != role) {
            user.setRole(role);
            expireSessions(user);
        }
        return user;
    }

    private void expireSessions(AppUser user) {
        sessionRegistry.getAllSessions(toDetails(user), false).forEach(SessionInformation::expireNow);
    }

    private static UserDetails toDetails(AppUser user) {
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    private static void fill(AppUser user, ProfileForm form) {
        user.setFullName(form.getFullName().trim());
        user.setBirthDate(form.getBirthDate());
        user.setPhone(trimToNull(form.getPhone()));
        user.setEmail(trimToNull(form.getEmail()));
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
