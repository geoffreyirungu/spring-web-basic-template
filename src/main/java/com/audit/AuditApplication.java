package com.audit;

import java.util.List;
import java.util.Set;

import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.audit.model.entity.user_management.Permission;
import com.audit.model.entity.user_management.User;
import com.audit.model.repo.PermissionRepository;
import com.audit.model.repo.UserRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@SpringBootApplication
public class AuditApplication implements CommandLineRunner{

	private final PermissionRepository permissionRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder encoder;
	private final EntityManager entityManager;

	public static void main(String[] args) {
		SpringApplication.run(AuditApplication.class, args);
	}

	@Transactional
	@Override
	public void run(String... args) throws Exception {
		Permission permission1 = new Permission();
		permission1.setResource("user");
		permission1.setAction("create");

		Permission permission2 = new Permission();
		permission2.setResource("user");
		permission2.setAction("read");

		permissionRepository.saveAll(List.of(permission1,permission2));

		
		Permission permission3 = permissionRepository.findByResourceAndAction("user","create")
									.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Permission not found."
                    ));

		Permission permission4 = permissionRepository.findByResourceAndAction("user","read")
									.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Permission not found."
                    ));

		User user1 = new User();
		user1.setEmail("obi");
		user1.setFirstName("Obi");
		user1.setLastName("Wan-Kenobi");
		user1.setPassword(encoder.encode("password"));
		user1.setPermissions(Set.of(permission3,permission4));

		User user2 = new User();
		user2.setEmail("ethan");
		user2.setFirstName("Ethan");
		user2.setLastName("Hunt");
		user2.setPassword(encoder.encode("password"));
		user2.setPermissions(Set.of(permission3,permission4));

		User user3 = new User();
		user3.setEmail("gkairu@safaricom.co.ke");
		user3.setFirstName("Geoffrey");
		user3.setLastName("Kairu");
		user3.setPassword(encoder.encode("password"));
		user3.setPermissions(Set.of(permission3,permission4));

		List<User> savedUsers = userRepository.saveAll(List.of(user1,user2,user3));
		AuditReader reader = AuditReaderFactory.get(entityManager);

		User firstUser = savedUsers.get(0);

		log.info("Getting audit data for user: {}",firstUser);

		User firstUserRev = reader.find(User.class, firstUser.getId(), 1);

		log.info("First User at revision 1: {}",firstUserRev);

		List<Number> revisions = reader.getRevisions(User.class, 1L);

		log.info("Revisions: {}",revisions);

	}

}
