package org.groomi.groomidevbackend.database.customers;

import org.groomi.groomidevbackend.auth.token_generator.JwtService;
import org.groomi.groomidevbackend.dashboard.UserDashboardRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessGroupsRepository;
import org.groomi.groomidevbackend.database.business.repository.BusinessMembersRepository;
import org.groomi.groomidevbackend.database.business.repository.UserType;
import org.groomi.groomidevbackend.database.customers.dto.create_customer.CreateCustomerRequest;
import org.groomi.groomidevbackend.database.customers.dto.create_customer.CreateCustomerResponse;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.GetAllCustomersRequest;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.GetAllCustomersResponse;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.ReadPetOwnerRequest;
import org.groomi.groomidevbackend.database.customers.dto.read_customer.ReadPetOwnerResponse;
import org.groomi.groomidevbackend.database.customers.dto.update_customer.UpdatePetOwnerRequest;
import org.groomi.groomidevbackend.database.customers.dto.update_customer.UpdatePetOwnerResponse;
import org.groomi.groomidevbackend.database.customers.repository.Customer;
import org.groomi.groomidevbackend.database.customers.repository.CustomerRepository;
import org.groomi.groomidevbackend.metadata.customers.dto.delete_pet_owner.DeletePetOwnerRequest;
import org.groomi.groomidevbackend.metadata.customers.dto.delete_pet_owner.DeletePetOwnerResponse;
import org.groomi.groomidevbackend.metadata.customers.exception_handlers.PetOwnerDoesNotExistException;
import org.groomi.groomidevbackend.metadata.customers.exception_handlers.UnauthorizedGroomerAction_OWNERS;
import org.groomi.groomidevbackend.notifications.NotificationService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {

    private final UserDashboardRepository userDashboardRepository;
    private final BusinessGroupsRepository businessGroupsRepository;
    private final BusinessMembersRepository businessMembersRepository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;
    private final JwtService jwtService;

    public CustomerService(
            CustomerRepository customerRepository,
            JwtService jwtService,
            UserDashboardRepository userDashboardRepository,
            BusinessGroupsRepository businessGroupsRepository,
            BusinessMembersRepository businessMembersRepository, NotificationService notificationService
    ) {
        this.customerRepository = customerRepository;
        this.jwtService = jwtService;
        this.userDashboardRepository = userDashboardRepository;
        this.businessGroupsRepository = businessGroupsRepository;
        this.businessMembersRepository = businessMembersRepository;
        this.notificationService = notificationService;
    }

    public GetAllCustomersResponse getCustomerList(GetAllCustomersRequest request) {
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());

        var membership = businessMembersRepository.findByUserId(groomerId);
        if (membership.isEmpty()) {
            throw new RuntimeException("Something went wrong here. Please log in and try again");
        }
        var member = membership.get();
        var businessGroup = businessGroupsRepository.findById(
                member.getBusinessGroupId()
        ).orElseThrow();
        List<Customer> customers =
                customerRepository.findAllByBusinessGroupId(businessGroup.getId());
        System.out.println("Business Group: " + businessGroup.getId());
        System.out.println("Customers Found: " + customers.size());
        List<ReadPetOwnerResponse> customerResponses = customers.stream()
                .map(customer -> new ReadPetOwnerResponse(
                        customer.getId(),
                        customer.getFirstName(),
                        customer.getLastName(),
                        customer.getEmail(),
                        customer.getPhoneNumber(),
                        customer.getPhotoUrl())).toList();
        return new GetAllCustomersResponse(customerResponses);
    }

    public ReadPetOwnerResponse readPetOwner(ReadPetOwnerRequest request) {
        UUID groomerId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(groomerId);
        if (membership.isEmpty()) {
            throw new RuntimeException("Something went wrong here. Please log in and try again");
        }
        var member = membership.get();
        var businessGroup = businessGroupsRepository.findById(
                member.getBusinessGroupId()
        ).orElseThrow();
        Customer customerData = customerRepository.findById(request.getOwnerId())
                .orElseThrow(PetOwnerDoesNotExistException::new);
        boolean belongsToGroup =
                customerRepository.existsByBusinessGroupIdAndId(
                        businessGroup.getId(),
                        customerData.getId()
                );
        if (!belongsToGroup) {
            throw new RuntimeException("Customer does not belong to this business group.");
        }
        return new ReadPetOwnerResponse(customerData.getId(), customerData.getFirstName(), customerData.getLastName(), customerData.getPhoneNumber()
                , customerData.getEmail(), customerData.getPhotoUrl());
    }

    public CreateCustomerResponse createPetOwner(CreateCustomerRequest request) {
        UUID userId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(userId);
        if (membership.isEmpty()) {
            throw new UnauthorizedGroomerAction_OWNERS("Something went wrong. Login and Try Again.");
        }
        var member = membership.get();
        if (member.getUserType() == UserType.EMPLOYEE) {
            throw new UnauthorizedGroomerAction_OWNERS("you do not have permission to add a customer");
        }
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setCreatedAt(Instant.now());
        customer.setPhotoUrl(request.getPhotoUrl());
        customer.setUpdatedAt(Instant.now());
        customer.setBusinessGroupId(member.getBusinessGroupId());
        customerRepository.save(customer);
        return new CreateCustomerResponse("Successfully created new pet owner.");
    }

    public DeletePetOwnerResponse deletePetOwner(DeletePetOwnerRequest request) {
        UUID userId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(userId);
        if (membership.isEmpty()) {
            throw new RuntimeException("Something went wrong here. Please log in and try again");
        }
        var member = membership.get();
        if (member.getUserType() == UserType.EMPLOYEE) {
            throw new UnauthorizedGroomerAction_OWNERS("you do not have permission to delete a customer");
        }
        var businessGroup = businessGroupsRepository.findById(
                member.getBusinessGroupId()
        ).orElseThrow();
        Customer customerData = customerRepository.findById(request.getOwnerId())
                .orElseThrow(PetOwnerDoesNotExistException::new);
        boolean belongsToGroup =
                customerRepository.existsByBusinessGroupIdAndId(
                        businessGroup.getId(),
                        customerData.getId()
                );
        if (!belongsToGroup) {
            throw new RuntimeException("Customer does not belong to this business group.");
        }
        customerRepository.delete(customerData);
        return new DeletePetOwnerResponse("owner has successfully been deleted.");
    }

    public UpdatePetOwnerResponse updatePetOwner(UpdatePetOwnerRequest request) {
        UUID userId = jwtService.extractUserId(request.getGroomerToken());
        var membership = businessMembersRepository.findByUserId(userId);
        if (membership.isEmpty()) {
            throw new RuntimeException("Something went wrong here. Please log in and try again");
        }
        var member = membership.get();
        if (member.getUserType() == UserType.EMPLOYEE) {
            throw new UnauthorizedGroomerAction_OWNERS("you do not have permission to update a customer");
        }
        var businessGroup = businessGroupsRepository.findById(
                member.getBusinessGroupId()
        ).orElseThrow();
        Customer customerData = customerRepository.findById(request.getOwnerId())
                .orElseThrow(PetOwnerDoesNotExistException::new);
        boolean belongsToGroup =
                customerRepository.existsByBusinessGroupIdAndId(
                        businessGroup.getId(),
                        customerData.getId()
                );
        if (!belongsToGroup) {
            throw new RuntimeException("Customer does not belong to this business group.");
        }
        customerData.setFirstName(request.getCustomer().getFirstName().isEmpty() ? customerData.getFirstName() : request.getCustomer().getFirstName());
        customerData.setLastName(request.getCustomer().getLastName().isEmpty() ? customerData.getLastName() : request.getCustomer().getLastName());
        customerData.setEmail(request.getCustomer().getEmail().isEmpty() ? customerData.getEmail() : request.getCustomer().getEmail());
        customerData.setPhoneNumber(request.getCustomer().getPhoneNumber().isEmpty() ? customerData.getPhoneNumber() : request.getCustomer().getPhoneNumber());
        customerData.setPhotoUrl(request.getCustomer().getPhotoUrl().isEmpty() ? customerData.getPhotoUrl() : request.getCustomer().getPhotoUrl());
        customerData.setUpdatedAt(Instant.now());
        customerRepository.save(customerData);
        return new UpdatePetOwnerResponse("Pet owner updated successfully");
    }
}

