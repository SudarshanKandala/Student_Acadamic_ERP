package com.academic.erp.security;

import com.academic.erp.entity.FacultyEntity;
import com.academic.erp.repository.FacultyRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacultyUserDetailsService implements UserDetailsService {
    private final FacultyRepository facultyRepository;

    public FacultyUserDetailsService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String employeeId) throws UsernameNotFoundException {
        FacultyEntity faculty = facultyRepository.findByEmployeeIdIgnoreCase(employeeId.trim())
            .orElseThrow(() -> new UsernameNotFoundException("Faculty account not found"));
        return User.withUsername(faculty.getEmployeeId())
            .password(faculty.getPasswordHash())
            .roles("NORMAL_USER")
            .disabled(!faculty.isActive())
            .build();
    }
}
