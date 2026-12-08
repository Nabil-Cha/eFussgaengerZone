package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.owner.Owner;
import de.hda.fbi.efussgaengerzone.domain.model.owner.OwnerRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.usecase.abstractions.SecurePasswordValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OwnerRegistration {

    private static final Logger LOG = LoggerFactory.getLogger(OwnerRegistration.class);
    private final OwnerRepository ownerRepository;
    private final ShopOrganization shopOrganization;
    private final ShopBrowsing shopBrowsing;
    private final SecurePasswordValidator passwordValidator;

    public OwnerRegistration(OwnerRepository ownerRepository, ShopOrganization shopOrganization, ShopBrowsing shopBrowsing, SecurePasswordValidator passwordValidator) {
        this.ownerRepository = ownerRepository;
        this.shopOrganization = shopOrganization;
        this.shopBrowsing = shopBrowsing;
        this.passwordValidator = passwordValidator;
    }

    public Owner findByEmail(String email) {
        LOG.info("Looking up owner {}", email);
        Owner owner = ownerRepository.find(email);
        if (owner != null) {
            LOG.info("Owner found: {}", email);
        } else {
            LOG.info("Owner not found for email: {}", email);
        }
        return owner;
    }

    public Owner register(Owner owner) throws InsecurePasswordException {

        if (owner.email() == null || owner.email().isEmpty()) {
            LOG.warn("Registration of owner failed: Missing email address for new owner.");
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }

        if (ownerRepository.find(owner.email()) != null) {
            LOG.warn("Registration of owner failed: Owner with email {} already exists", owner.email());
            throw new OwnerAlreadyExistsException(owner.email());
        }

        if (!passwordValidator.isPasswordSecure(owner.password())) {
            LOG.warn("Registration of owner failed: insecure password for {}", owner.email());
            throw new InsecurePasswordException("Unsicheres Passwort");
        }

        try {
            ownerRepository.save(owner);
            LOG.info("Owner registered successfully with email: {}.", owner.email());
        } catch (Exception e) {
            LOG.error("Failed to save owner {}: {}", owner.email(), e.getMessage(), e);
        }
        return owner;

    }

    public boolean login(String username, String password) {
        LOG.debug("Login user {}", username);
        Set<Owner> owners = ownerRepository.findPredicate(
                owner -> owner.email().equals(username) && owner.password().equals(password));

        if (owners.isEmpty()) {
            LOG.info("Login failed for user {}", username);
        } else {
            LOG.info("Login successful for user {}", username);
        }

        return !owners.isEmpty();
    }

    public void updateOwner(String oldEmail, String newEmail, String newName) {
        if (newEmail == null || newEmail.isEmpty()) {
            throw new IllegalArgumentException("New email can't be null or empty.");
        }

        if (newName == null || newName.isEmpty()) {
            throw new IllegalArgumentException("New name cannot be null or empty.");
        }

        Shop shop = shopBrowsing.getShopByOwner(oldEmail);

        Owner owner = ownerRepository.find(oldEmail);
        owner = new Owner(
                newName,
                newEmail,   // change email of owner here as well, otherwise conflict later
                owner.password()
        );
        ownerRepository.save(owner);

        shopOrganization.updateShopEmail(shop.id(), newEmail);
    }
}
