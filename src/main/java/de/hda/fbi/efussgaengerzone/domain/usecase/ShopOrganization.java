package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class ShopOrganization {

    private static final Logger LOG = org.slf4j.LoggerFactory.getLogger(ShopOrganization.class);

    final ShopRepository shopRepository;

    public ShopOrganization(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    public void createShop(Shop shop) {
        LOG.debug("Creating shop {}", shop);
        try {
            shopRepository.save(shop);
            LOG.info("Successfully created shop with ID: {}", shop.id());

        } catch (Exception e) {
            LOG.error("Failed to create shop {}: {}", shop, e.getMessage(), e);
        }
    }

    public void updateShopEmail(UUID shopId, String newMail) {
        Shop shop = shopRepository.findById(shopId).orElse(null);

        if (shop == null) {
            throw new ShopNotFoundException("Can't update email of shop with ID: " + shopId);
        }
        if (newMail == null || newMail.isEmpty()) {
            throw new IllegalArgumentException("Can't update email of shop with ID: " + shopId);
        }

        shop = new Shop(
                shop.id(),
                shop.name(),
                shop.description(),
                shop.supportedVideoMessengers(),
                shop.weeklyOpeningHours(),
                shop.tags(),
                shop.active(),
                shop.minsPerCustomer(),
                newMail
        );

        shopRepository.save(shop);  // this works in java: HashMap "upsert"
    }

    public void changeShop(Shop shop) {
        LOG.debug("Attempting to change shop: {}", shop);
        Optional<Shop> existingShop = shopRepository.findById(shop.id());

        if (existingShop.isEmpty()) {
            LOG.error("Change failed: Shop with ID {} not found.", shop.id());
            throw new ShopNotFoundException(shop.id());
        }

        try {
            shopRepository.save(shop);  // save creates the shop or updates an existing one
            LOG.info("Shop with ID {} changed successfully.", shop.id());

        } catch (Exception e) {
            LOG.error("Failed to change shop {}: {}", shop, e.getMessage(), e);
        }
    }

}

