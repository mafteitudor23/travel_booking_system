import logging
from travel_system.backend.models.reservation import Reservation
from travel_system.backend.orm_session import get_session

class ReservationRepository:

    def add_reservation(self, reservation: Reservation):
        logging.info(f"Adding reservation for trip {reservation.trip_id}")
        session = get_session()
        try:
            session.add(reservation)
            session.commit()
        finally:
            session.close()

    def get_all_reservations(self):
        logging.info("Fetching all reservations")
        session = get_session()
        try:
            return session.query(Reservation).all()
        finally:
            session.close()
