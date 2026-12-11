package com.imechanic.back_project.customer.service.impl;

import com.imechanic.back_project.auth.controller.response.RegisterResponse;
import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.service.AccountService;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.common.util.Texts;
import com.imechanic.back_project.common.web.PageResponse;
import com.imechanic.back_project.common.web.Pagination;
import com.imechanic.back_project.customer.controller.request.CustomerCreateRequest;
import com.imechanic.back_project.customer.controller.request.CustomerInvitationRequest;
import com.imechanic.back_project.customer.controller.request.CustomerRegisterRequest;
import com.imechanic.back_project.customer.controller.request.CustomerUpdateRequest;
import com.imechanic.back_project.customer.controller.response.CustomerCreatedResponse;
import com.imechanic.back_project.customer.controller.response.CustomerResponse;
import com.imechanic.back_project.customer.entity.Customer;
import com.imechanic.back_project.customer.entity.WorkshopCustomer;
import com.imechanic.back_project.customer.mapper.CustomerMapper;
import com.imechanic.back_project.customer.repository.CustomerRepository;
import com.imechanic.back_project.customer.repository.WorkshopCustomerRepository;
import com.imechanic.back_project.customer.service.CustomerService;
import com.imechanic.back_project.workshop.entity.Workshop;
import com.imechanic.back_project.workshop.service.WorkshopService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final WorkshopCustomerRepository linkRepository;
    private final AccountService accountService;
    private final WorkshopService workshopService;
    private final CustomerMapper mapper;

    // ---------------------------------------------------------------- registro y perfil propio

    @Override
    @Transactional
    public RegisterResponse register(CustomerRegisterRequest request) {
        String document = normalizeDocument(request.documentNumber());
        Optional<Customer> byDocument = document == null ? Optional.empty()
                : customerRepository.findByDocumentNumber(document);

        UserAccount account = accountService.registerWithPassword(request.email(), request.password(), Role.CUSTOMER);
        Customer customer = customerRepository.findByUserId(account.getId()).orElse(null);
        if (customer == null) {
            if (byDocument.isPresent()) {
                // Reclamar un cliente existente solo por su documento permitiría ver vehículos e historial
                // ajenos: el vínculo se hace con la invitación que el taller envía al correo del cliente
                throw new BusinessRuleException("Ese documento ya está registrado. Pide al taller que te atendió "
                        + "que te envíe la invitación a tu correo.");
            }
            customer = customerRepository.save(Customer.create(account, request.firstName().trim(),
                    request.lastName().trim(), document, Texts.trimToNull(request.phone())));
        }
        // Si el taller ya lo había registrado, sus datos se conservan: el registro aún no está confirmado
        // y no debe poder cambiarlos. Tras confirmar, el cliente los edita desde su perfil.
        accountService.sendConfirmation(account, customer.getFullName());
        return RegisterResponse.pendingConfirmation(account.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getProfile(Long customerId) {
        return mapper.toResponse(getEntity(customerId));
    }

    @Override
    @Transactional
    public CustomerResponse updateProfile(Long customerId, CustomerUpdateRequest request) {
        Customer customer = getEntity(customerId);
        apply(customer, request);
        return mapper.toResponse(customer);
    }

    // ---------------------------------------------------------------- clientes del taller

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> search(Long workshopId, String query, int page, int size) {
        return PageResponse.of(linkRepository.search(workshopId, Texts.likePattern(query),
                Pagination.of(page, size, Sort.unsorted())), mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse get(Long workshopId, Long customerId) {
        return mapper.toResponse(getForWorkshop(workshopId, customerId));
    }

    @Override
    @Transactional
    public CustomerCreatedResponse createOrLink(Long workshopId, CustomerCreateRequest request) {
        String email = Texts.normalizeEmail(Texts.trimToNull(request.email()));
        String document = normalizeDocument(request.documentNumber());
        Workshop workshop = workshopService.getEntity(workshopId);

        Customer existing = findExisting(email, document);
        if (existing != null) {
            if (linkRepository.existsByWorkshopIdAndCustomerId(workshopId, existing.getId())) {
                throw new BusinessRuleException("Este cliente ya está registrado en tu taller.");
            }
            linkRepository.save(WorkshopCustomer.of(workshop, existing));
            if (existing.getUser() == null && email != null) {
                attachInvitation(existing, email, workshop, request.shouldInvite());
            }
            return new CustomerCreatedResponse(mapper.toResponse(existing), true);
        }

        Customer customer = customerRepository.save(Customer.create(null, request.firstName().trim(),
                request.lastName().trim(), document, Texts.trimToNull(request.phone())));
        linkRepository.save(WorkshopCustomer.of(workshop, customer));
        if (email != null) {
            attachInvitation(customer, email, workshop, request.shouldInvite());
        }
        return new CustomerCreatedResponse(mapper.toResponse(customer), false);
    }

    @Override
    @Transactional
    public CustomerResponse update(Long workshopId, Long customerId, CustomerUpdateRequest request) {
        Customer customer = getForWorkshop(workshopId, customerId);
        if (customer.isSelfManaged()) {
            throw new BusinessRuleException("El cliente administra sus datos desde su cuenta.");
        }
        apply(customer, request);
        return mapper.toResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponse invite(Long workshopId, Long customerId, CustomerInvitationRequest request) {
        Customer customer = getForWorkshop(workshopId, customerId);
        Workshop workshop = workshopService.getEntity(workshopId);
        String email = Texts.normalizeEmail(Texts.trimToNull(request.email()));
        UserAccount account = customer.getUser();

        if (account == null) {
            if (email == null) {
                throw new InvalidRequestException("Ingresa el correo del cliente.");
            }
            attachInvitation(customer, email, workshop, true);
        } else if (!account.isInvitationPending()) {
            throw new BusinessRuleException("El cliente ya creó su contraseña: puede iniciar sesión o recuperarla.");
        } else if (email != null) {
            accountService.changeInvitationEmail(account, email, customer.getFullName(), workshop.getName());
        } else {
            accountService.resendInvitation(account, customer.getFullName(), workshop.getName());
        }
        return mapper.toResponse(customer);
    }

    // ---------------------------------------------------------------- para otros módulos

    @Override
    @Transactional(readOnly = true)
    public Customer getForWorkshop(Long workshopId, Long customerId) {
        return linkRepository.findCustomer(workshopId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getEntity(Long customerId) {
        return customerRepository.findWithUserById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLinked(Long workshopId, Long customerId) {
        return linkRepository.existsByWorkshopIdAndCustomerId(workshopId, customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countForWorkshop(Long workshopId) {
        return linkRepository.countByWorkshopId(workshopId);
    }

    @Override
    @Transactional
    public void link(Long workshopId, Customer customer) {
        if (!linkRepository.existsByWorkshopIdAndCustomerId(workshopId, customer.getId())) {
            linkRepository.save(WorkshopCustomer.of(workshopService.getEntity(workshopId), customer));
        }
    }

    // ---------------------------------------------------------------- auxiliares

    /** Cliente de la plataforma con ese correo o documento; error si apuntan a clientes distintos. */
    private Customer findExisting(String email, String document) {
        Customer byEmail = null;
        if (email != null) {
            Optional<UserAccount> account = accountService.findByEmail(email);
            if (account.isPresent()) {
                if (account.get().getRole() != Role.CUSTOMER) {
                    throw new BusinessRuleException("Ese correo pertenece a una cuenta del personal de un taller.");
                }
                byEmail = customerRepository.findByUserId(account.get().getId())
                        .orElseThrow(() -> new IllegalStateException("Cuenta de cliente sin perfil"));
            }
        }
        Customer byDocument = document == null ? null : customerRepository.findByDocumentNumber(document).orElse(null);
        if (byEmail != null && byDocument != null && !byEmail.getId().equals(byDocument.getId())) {
            throw new BusinessRuleException("El correo y el documento pertenecen a clientes distintos.");
        }
        if (byEmail == null && byDocument != null && byDocument.getUser() != null && email != null) {
            throw new BusinessRuleException("Ese documento ya está registrado con otro correo.");
        }
        return byEmail != null ? byEmail : byDocument;
    }

    /** Crea la cuenta del cliente (sin contraseña) y, si se pide, le envía la invitación. */
    private void attachInvitation(Customer customer, String email, Workshop workshop, boolean send) {
        UserAccount account = accountService.invite(email, Role.CUSTOMER);
        customer.attachAccount(account);
        if (send) {
            accountService.sendInvitation(account, customer.getFullName(), workshop.getName());
        }
    }

    private void apply(Customer customer, CustomerUpdateRequest request) {
        String document = normalizeDocument(request.documentNumber());
        if (document != null && customerRepository.existsByDocumentNumberAndIdNot(document, customer.getId())) {
            throw new BusinessRuleException("Ese documento ya pertenece a otro cliente.");
        }
        customer.update(request.firstName().trim(), request.lastName().trim(), document,
                Texts.trimToNull(request.phone()));
    }

    private static String normalizeDocument(String document) {
        String trimmed = Texts.trimToNull(document);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
    }
}
