package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.OpeningHours;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Tag;
import de.hda.fbi.efussgaengerzone.domain.model.shop.VideoMessenger;
import de.hda.fbi.efussgaengerzone.domain.model.shop.WeeklyOpeningHours;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ShopBrowsingTest {

    @Mock
    private ShopRepository repository;

    @InjectMocks
    private ShopBrowsing shopBrowsing;

    final OpeningHours nineToFive = new OpeningHours(LocalTime.of(7, 0), LocalTime.of(16, 0));
    final WeeklyOpeningHours usualWeeklyOpeningHours = new WeeklyOpeningHours(nineToFive, nineToFive, nineToFive, nineToFive, nineToFive, null);

    final private Shop wineAndCoffee = new Shop(
            UUID.randomUUID(),
            "Wine and Coffee Shop",
            "Unser Name ist Programm. Wir bieten Ihnen Weine von kleinen, aber ausgezeichneten Wein-" +
                    " gütern, von welchen wir unsere Ware direkt beziehen. Der Umweg über den Zwischenhandel " +
                    "entfällt, so dass Spitzenweine zu einem günstigen Preis angeboten werden können.",
            Set.of(VideoMessenger.ZOOM),
            usualWeeklyOpeningHours,
            Set.of(Tag.of("deluxe"), Tag.of("yolo")),
            true,
            10,
            "test@owner.de"
    );


    @Nested
    class findAll {
        @Test
        void whenNoShopsExistReturnEmptyList() {
            // Given
            given(repository.findAll()).willReturn(emptySet());

            // When
            Set<Shop> actualShops = shopBrowsing.findAll();

            // Then
            assertThat(actualShops).isEmpty();
        }

        @Test
        void whenShopsExistReturnThem() {
            // Given
            Set<Shop> expectedShops = Set.of(wineAndCoffee);
            given(repository.findAll()).willReturn(expectedShops);

            // When
            Set<Shop> actualShops = shopBrowsing.findAll();

            // Then
            assertThat(actualShops).hasSize(expectedShops.size());  // wrong
        }
    }

    @Nested
    class findShopsByQuery {    // missing coverage
        @Test
        void whenNoShopMatchesFiltersReturnEmptyResult() {
            // Given
            Set<String> words = Set.of("nonexistentword");
            Set<Tag> tags = Set.of(Tag.of("nonexistenttag"));
            given(repository.findPredicate(any())).willReturn(emptySet());

            // When
            Set<Shop> result = shopBrowsing.findShopsByQuery(words, tags);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        // test will return correct regardless of words and tags -> predicate problem?
        // solution: integration test when mock test doesn't work
        void forVariousFilterCombinationsReturnMatchingShops() {
            // Given
            Set<String> words = Set.of("wine");
            Set<Tag> tags = Set.of(Tag.of("deluxe"));
            given(repository.findPredicate(any())).willReturn(Set.of(wineAndCoffee));

            // When
            Set<Shop> result = shopBrowsing.findShopsByQuery(words, tags);

            // Then
            assertThat(result).containsExactly(wineAndCoffee);
        }
    }

    @Nested
    class findShopById {
        @Test
        void whenShopExistsReturnShop() {
            // Given
            UUID shopId = wineAndCoffee.id();
            given(repository.findById(shopId)).willReturn(Optional.of(wineAndCoffee));

            // When
            Optional<Shop> foundShop = shopBrowsing.findShopById(shopId);

            // Then
            assertThat(foundShop).isPresent();
            assertThat(foundShop.get()).isEqualTo(wineAndCoffee);
        }

        @Test
        void whenShopDoesNotExist() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            given(repository.findById(nonExistentId)).willReturn(Optional.empty());

            // When
            Optional<Shop> foundShop = shopBrowsing.findShopById(nonExistentId);

            // Then
            assertThat(foundShop).isEmpty();
        }
    }


    // im Ausgangsprojekt belassen
    @Nested
    class GetShopByOwner {
        @Test
        void whenShopExistsForOwnerEmailThenReturnIt() {
            // given
            given(repository.findPredicate(any())).willReturn(Set.of(wineAndCoffee));

            // when
            var shop = shopBrowsing.getShopByOwner(wineAndCoffee.ownerEmail());

            // then
            assertThat(shop).isEqualTo(wineAndCoffee);
        }

        @Test
        void whenShopDoesNotExistThrowError() {
            // given
            given(repository.findPredicate(any())).willReturn(emptySet());

            // when
            assertThatThrownBy(() -> shopBrowsing.getShopByOwner("unknown-email"))
                    .isInstanceOf(ShopNotFoundException.class);
        }
    }

}