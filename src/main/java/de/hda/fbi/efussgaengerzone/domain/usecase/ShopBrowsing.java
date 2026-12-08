package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static java.util.stream.Collectors.toSet;

@Service
public class ShopBrowsing {

    private static final Logger LOG = LoggerFactory.getLogger(ShopBrowsing.class);
    private final ShopRepository shopRepository;

    public ShopBrowsing(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    public Shop getShopByOwner(String ownerEmail) {
        LOG.info("Looking up shop for owner {}", ownerEmail);
        Set<Shop> shops = shopRepository.findPredicate(shop -> shop.ownerEmail().equals(ownerEmail));
        if (shops.isEmpty()) {
            LOG.info("Shop not found for owner {}", ownerEmail);
            throw new ShopNotFoundException(ownerEmail);
        }
        LOG.info("Found {} shops for owner {}. Returning first one.", shops.size(), ownerEmail);
        return shops.stream().findFirst().orElseThrow();
    }

    public Set<Shop> findAll() {
        LOG.info("Finding all shops.");
        Set<Shop> allShops = shopRepository.findAll();
        LOG.debug("Found {} total shops.", allShops.size());
        return allShops;
    }

    public Set<Shop> findShopsByQuery(Set<String> words, Set<Tag> tags) {
        LOG.info("finding all shops with words {} and tags {}", words, tags);

        if (words.isEmpty() && tags.isEmpty()) {
            LOG.error("no words or tags provided for shop search");
            throw new IllegalArgumentException("no words or tags provided for shop search");
        }

        LOG.debug("Converting search words to lowercase: {}", words);
        var wordsLower = words.stream()
                .map(String::toLowerCase)
                .collect(toSet());

        Set<Shop> foundShops =  shopRepository.findPredicate(shop -> shopNameContainsWord(shop, wordsLower) || shopHasTags(shop, tags));
        LOG.info("Found {} shops matching the query.", foundShops.size());
        LOG.debug("Matching shops: {}", foundShops);
        return foundShops;
    }

    private boolean shopNameContainsWord(Shop shop, Set<String> words) {
        boolean contains = words.stream()
                .anyMatch(word -> shop.name().toLowerCase().contains(word));
        LOG.debug("Shop '{}' name contains words: {}", shop.name(), contains);
        return contains;
    }

    private boolean shopHasTags(Shop shop, Set<Tag> tags) {
        boolean hasTags = tags.stream()
                .anyMatch(tag -> shop.tags().contains(tag));
        LOG.debug("Shop '{}' has tags: {}", shop.name(), hasTags);
        return hasTags;
    }

    public Optional<Shop> findShopById(UUID uuid) {
        LOG.info("Looking up shop for id {}", uuid);
        Optional<Shop> shop = shopRepository.findById(uuid);
        if (shop.isPresent()) {
            LOG.info("Shop found for ID: {}.", uuid);
            LOG.debug("Found shop details: {}", shop.get());
        } else {
            LOG.info("Shop not found for ID: {}.", uuid);
        }
        return shop;
    }

}
