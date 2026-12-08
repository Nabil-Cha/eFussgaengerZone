package de.hda.fbi.efussgaengerzone.adapter;

import de.hda.fbi.efussgaengerzone.domain.model.appointment.Appointment;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class AppointmentRepositoryImpl implements AppointmentRepository {

    private final Map<UUID, List<Appointment>> appointmentsByShop = new HashMap<>();

    @Override
    public Collection<Appointment> findForShopId(UUID shopId) {
        return new ArrayList<>(appointmentsByShop.getOrDefault(shopId, Collections.emptyList()));
    }

    @Override
    public Appointment save(UUID shopId, Appointment newAppointment) {
        appointmentsByShop.computeIfAbsent(shopId, k -> new ArrayList<>())
                .add(newAppointment);   // not absent, added to the List corresponding to shopId
        return newAppointment;
    }

    @Override
    public Appointment delete(UUID shopId, UUID appointmentId) {
        List<Appointment> shopAppointments = appointmentsByShop.get(shopId);
        if (shopAppointments == null) {
            return null;
        }

        // Remove the appointment
        Appointment appointmentToRemove = null;
        Iterator<Appointment> iter = shopAppointments.iterator();
        while (iter.hasNext()) {
            Appointment appointment = iter.next();
            if (appointment.id().equals(appointmentId)) {
                appointmentToRemove = appointment;
                iter.remove();
                break;
            }
        }

        return appointmentToRemove;
    }
}
