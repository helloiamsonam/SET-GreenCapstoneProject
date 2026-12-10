package com.setgreen.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.setgreen.model.District;
import com.setgreen.model.Role;
import com.setgreen.model.RoleName;
import com.setgreen.model.School;
import com.setgreen.model.Teams;
import com.setgreen.model.User;
import com.setgreen.repositories.DistrictRepo;
import com.setgreen.repositories.SchoolRepo;
import com.setgreen.repositories.TeamsRepo;
import com.setgreen.repositories.UserRepo;

import lombok.RequiredArgsConstructor;

/**
 * Creates the first admin account and imports teams from CSV files on startup, as configured
 * in {@code app.bootstrap.*}. Both steps are skipped when the data already exists.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppProperties properties;
    private final ResourceLoader resourceLoader;
    private final PasswordEncoder passwordEncoder;
    private final UserRepo userRepo;
    private final DistrictRepo districtRepo;
    private final SchoolRepo schoolRepo;
    private final TeamsRepo teamsRepo;

    @Override
    @Transactional
    public void run(String... args) {
        AppProperties.Bootstrap bootstrap = properties.bootstrap();
        if (bootstrap == null) {
            return;
        }
        createAdmin(bootstrap);
        if (bootstrap.teamFiles() != null) {
            bootstrap.teamFiles().stream().filter(StringUtils::hasText).forEach(this::importTeams);
        }
    }

    private void createAdmin(AppProperties.Bootstrap bootstrap) {
        if (!StringUtils.hasText(bootstrap.adminEmail()) || !StringUtils.hasText(bootstrap.adminPassword())) {
            return;
        }
        if (userRepo.existsByEmail(bootstrap.adminEmail())) {
            return;
        }
        User admin = new User();
        admin.setEmail(bootstrap.adminEmail());
        admin.setPassword(passwordEncoder.encode(bootstrap.adminPassword()));
        admin.setFirstname("System");
        admin.setLastname("Admin");
        admin.setVerified(true);
        admin.setRoles(new java.util.HashSet<>(Set.of(new Role(RoleName.ADMIN))));
        userRepo.save(admin);
        log.info("Created bootstrap admin account {}", admin.getEmail());
    }

    /** CSV columns: school name, team name, arbiter (internal) name, class, gender. */
    private void importTeams(String location) {
        Resource resource = resourceLoader.getResource(location.trim());
        if (!resource.exists()) {
            log.warn("Team file {} not found, skipping", location);
            return;
        }
        String filename = resource.getFilename() == null ? location : resource.getFilename();
        String districtName = filename.replaceFirst("(?i)\\.csv$", "").trim();
        if (districtRepo.findByName(districtName) != null) {
            return; // Already imported.
        }
        District district = new District();
        district.setDistrictName(districtName);
        district = districtRepo.save(district);

        int imported = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> cols = List.of(line.split(",")).stream().map(String::trim).toList();
                if (cols.size() < 5 || cols.get(0).isEmpty() || cols.get(1).isEmpty()) {
                    skipped++;
                    continue;
                }
                School school = schoolRepo.findByName(cols.get(0));
                if (school == null) {
                    school = new School();
                    school.setName(cols.get(0));
                    school.setDistrict(district);
                    school = schoolRepo.save(school);
                }
                Teams team = new Teams();
                team.setTmName(cols.get(1));
                team.setInternalName(cols.get(2));
                team.setTmClass(cols.get(3));
                team.setTeamGender(cols.get(4));
                team.setSchool(school);
                teamsRepo.save(team);
                imported++;
            }
        } catch (IOException e) {
            log.error("Could not read team file {}", location, e);
        }
        log.info("Imported {} teams into district {} ({} lines skipped)", imported, districtName, skipped);
    }
}
