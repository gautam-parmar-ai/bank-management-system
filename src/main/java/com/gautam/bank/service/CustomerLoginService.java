package com.gautam.bank.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gautam.bank.dto.LinkedLoginResponse;
import com.gautam.bank.exception.BusinessRuleException;
import com.gautam.bank.exception.DuplicateResourceException;
import com.gautam.bank.exception.ResourceNotFoundException;
import com.gautam.bank.model.AppUser;
import com.gautam.bank.model.Customer;
import com.gautam.bank.model.UserRole;
import com.gautam.bank.repository.AppUserRepository;
import com.gautam.bank.repository.CustomerRepository;

/** Lets staff decide which login may see which customer's accounts. */
@Service
public class CustomerLoginService {

    private final AppUserRepository appUserRepository;
    private final CustomerRepository customerRepository;
    private final AuditService auditService;

    public CustomerLoginService(
            AppUserRepository appUserRepository,
            CustomerRepository customerRepository,
            AuditService auditService) {

        this.appUserRepository = appUserRepository;
        this.customerRepository = customerRepository;
        this.auditService = auditService;
    }

    public LinkedLoginResponse getLinkedLogin(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        String username = appUserRepository.findByCustomer_Id(customerId)
                .map(AppUser::getUsername)
                .orElse(null);

        return new LinkedLoginResponse(username);
    }

    @Transactional
    public void linkLogin(Long customerId, String username) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));

        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + username));

        if (appUser.getRole() != UserRole.CUSTOMER) {
            throw new BusinessRuleException(
                    "Only customer logins can be linked to a customer");
        }

        if (appUser.getCustomer() != null) {
            throw new DuplicateResourceException(
                    "This login is already linked to a customer");
        }

        Optional<AppUser> existingLogin = appUserRepository.findByCustomer_Id(customerId);

        if (existingLogin.isPresent()) {
            throw new DuplicateResourceException(
                    "This customer already has a linked login");
        }

        appUser.setCustomer(customer);
        appUserRepository.save(appUser);

        auditService.logAction(
                "CUSTOMER_LOGIN_LINKED",
                "Linked login " + username + " to customer ID: " + customerId
        );
    }

    @Transactional
    public void unlinkLogin(Long customerId) {

        AppUser appUser = appUserRepository.findByCustomer_Id(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No login is linked to customer ID: " + customerId));

        appUser.setCustomer(null);
        appUserRepository.save(appUser);

        auditService.logAction(
                "CUSTOMER_LOGIN_UNLINKED",
                "Unlinked login " + appUser.getUsername()
                        + " from customer ID: " + customerId
        );
    }
}
