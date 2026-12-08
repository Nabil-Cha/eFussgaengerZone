package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.appointment.Appointment;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentFilter;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.OpeningHours;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.chrono.ChronoLocalDate;
import java.util.*;

@Service
public class AppointmentScheduling {

    private static final Logger LOG = LoggerFactory.getLogger(AppointmentScheduling.class);

    private final AppointmentRepository appointmentRepository;
    private final ShopRepository shopRepository;

    public AppointmentScheduling(AppointmentRepository appointmentRepository, ShopRepository shopRepository) {
        this.appointmentRepository = appointmentRepository;
        this.shopRepository = shopRepository;
    }

    public void makeAppointment(UUID shopid, Appointment appointment) {
        Shop shop = shopRepository.findById(shopid)
                .orElseThrow(() -> new ShopNotFoundException("Shop with ID " + shopid + " not found."));

        if (shop.active() == null || !shop.active()) {
            throw new IllegalStateException("Shop with ID " + shopid + " is not active and cannot accept appointments.");
        }

        if (!shop.supportedVideoMessengers().contains(appointment.chosenMessenger())) {
            throw new IllegalStateException("Shop does not support the chosen video messenger: " + appointment.chosenMessenger() + ".");
        }

        // Validate appointment time against shop hours
        OpeningHours openingHours = shop.weeklyOpeningHours().getOpeningHoursForDay(appointment.dateTime().getDayOfWeek());
        if (openingHours == null || openingHours.openingTime() == null || openingHours.closingTime() == null) {
            throw new IllegalArgumentException("Shop is closed on " + appointment.dateTime().getDayOfWeek() + " or its hours are not properly set.");
        }

        // Validate that the appointment duration matches minsPerCustomer
        Duration slotDuration = Duration.ofMinutes(shop.minsPerCustomer() != null ? shop.minsPerCustomer() : 0);
        if (!appointment.duration().equals(slotDuration)) {
            throw new IllegalArgumentException("Appointment duration must exactly match the shop's 'minsPerCustomer' setting (" + slotDuration.toMinutes() + " minutes).");
        }

        // Check for overlaps with existing appointments for the same shop (intervals overlap check)
        LocalDateTime dateTimeEndOfNewAppointment = appointment.dateTime().plus(appointment.duration());
        Collection<Appointment> existingAppointments = appointmentRepository.findForShopId(shopid);

        for (Appointment existingAppointment : existingAppointments) {
            LocalDateTime dateTimeEndOfExistingAppointment = existingAppointment.dateTime().plus(existingAppointment.duration());
            if (appointment.dateTime().isBefore(dateTimeEndOfExistingAppointment) && existingAppointment.dateTime().isBefore(dateTimeEndOfNewAppointment)) {    // isBefore also handles "touching" intervals
                throw new IllegalStateException("The requested appointment overlaps with an existing appointment.");
            }
        }

        appointmentRepository.save(shopid, appointment);
    }

    public void deleteAppointment(UUID shopId, UUID appointmentId) {

        Appointment deletedAppointment = appointmentRepository.delete(shopId, appointmentId);
        if (deletedAppointment == null) {
            throw new IllegalStateException("Appointment with ID " + appointmentId + " not found for shop " + shopId + ".");
        }
    }

    public Optional<Appointment> findNextAppointment(UUID shopId) {

        Collection<Appointment> shopAppointments = appointmentRepository.findForShopId(shopId);

        return shopAppointments.stream()
                .filter(appointment -> appointment.dateTime().isAfter(LocalDateTime.now()))
                .min(Comparator.comparing(Appointment::dateTime));
    }

    public Collection<Appointment> searchAppointments(UUID shopId, Set<AppointmentFilter> filters) {

        Collection<Appointment> shopAppointments = appointmentRepository.findForShopId(shopId);

        if (filters == null || filters.isEmpty()) {
            return shopAppointments;
        }

        return shopAppointments.stream()
                .filter(appointment -> filters.stream().allMatch(filter -> filter.test(appointment))).toList();
    }

    public List<LocalTime> availableDatesOnDay(UUID shopid, DayOfWeek dayOfWeek) throws ShopNotFoundException {
        Shop shop = shopRepository.findById(shopid)
                .orElseThrow(() -> new ShopNotFoundException("Shop with ID " + shopid + " not found."));

        OpeningHours openingHours = shop.weeklyOpeningHours().getOpeningHoursForDay(dayOfWeek);
        if (openingHours == null || openingHours.openingTime() == null || openingHours.closingTime() == null) {
            return List.of(); // Shop is closed on this day or hours not properly set
        }

        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime currentTime = openingHours.openingTime();
        Duration slotDuration = Duration.ofMinutes(shop.minsPerCustomer() != null ? shop.minsPerCustomer() : 0);

        LocalDate targetDate = LocalDate.now();
        while (targetDate.getDayOfWeek() != dayOfWeek) {
            targetDate = targetDate.plusDays(1);
        }

        final LocalDate finalTargetDate = targetDate;
        Collection<Appointment> appointmentsOnTargetDate = appointmentRepository.findForShopId(shopid).stream()
                .filter(appointment -> appointment.dateTime().toLocalDate().isEqual(ChronoLocalDate.from(finalTargetDate))).toList();

        while (!currentTime.plus(slotDuration).isAfter(openingHours.closingTime())) {
            LocalDateTime proposedSlotStart = LocalDateTime.of(targetDate, currentTime);

            // Only consider slots in the future if targetDate is today: alternative to skipping a whole week
            if (targetDate.isEqual(LocalDate.now()) && proposedSlotStart.isBefore(LocalDateTime.now())) {
                currentTime = currentTime.plus(slotDuration);
                continue;
            }

            LocalDateTime proposedSlotEnd = proposedSlotStart.plus(slotDuration);

            boolean isSlotTaken = false;
            for (Appointment existingAppointment : appointmentsOnTargetDate) {
                LocalDateTime existingAppointmentEnd = existingAppointment.dateTime().plus(existingAppointment.duration());

                if (proposedSlotStart.isBefore(existingAppointmentEnd) && proposedSlotEnd.isAfter(existingAppointment.dateTime())) {
                    isSlotTaken = true;
                    break;
                }
            }

            if (!isSlotTaken) {
                availableSlots.add(currentTime);
            }
            currentTime = currentTime.plus(slotDuration);
        }

        return availableSlots;
    }

}
