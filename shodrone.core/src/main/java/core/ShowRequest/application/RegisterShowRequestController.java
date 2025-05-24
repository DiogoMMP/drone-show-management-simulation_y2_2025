package core.ShowRequest.application;

import core.CRMCollaborator.domain.Entities.CRMCollaborator;
import core.CRMCollaborator.repositories.CRMCollaboratorRepository;
import core.Customer.domain.Entities.Customer;
import core.Customer.repositories.CustomerRepository;
import core.Persistence.PersistenceContext;
import core.ShowRequest.domain.Entities.ShowRequest;
import core.ShowRequest.repositories.ShowRequestRepository;
import core.User.domain.Entities.ShodroneUser;
import core.User.repositories.ShodroneUserRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

@UseCaseController
public class RegisterShowRequestController {
    private final ShowRequestRepository showRequestRepository = PersistenceContext.repositories().showRequest();
    private final CustomerRepository customerRepository = PersistenceContext.repositories().customers();
    private final ShodroneUserRepository userRepository = PersistenceContext.repositories().shodroneUsers();
    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final CRMCollaboratorRepository crmCollaboratorRepository = PersistenceContext.repositories().crmCollaborators();

    public void registerShowRequest(ShowRequest showRequest) {
        try {
            showRequestRepository.save(showRequest);
        } catch (IntegrityViolationException e) {
            throw new IllegalArgumentException("Error saving the show request: " + e.getMessage());
        }
    }

    public Iterable<Customer> listCustomers() { return  customerRepository.findAllCreatedCustomers(); }

    public CRMCollaborator getCrmCollaborator() {
        CRMCollaborator collaborator;
        SystemUser user = authz.session().get().authenticatedUser();
        ShodroneUser shodroneUser = userRepository.findByUsername(user.username());
        if (shodroneUser == null) {
            throw new IllegalArgumentException("No user found for the authenticated user.");
        }
        collaborator = crmCollaboratorRepository.findByEmail(shodroneUser.email());
        if (collaborator == null) {
            throw new IllegalArgumentException("No CRM Collaborator found for the authenticated user.");
        }
        return collaborator;
    }
}
