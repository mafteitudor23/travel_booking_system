import logging
from travel_system.backend.models.trip import Trip
from travel_system.backend.orm_session import get_session

class TripRepository:

    def get_all_trips(self):
        logging.info("Fetching all trips")
        session = get_session()
        try:
            return session.query(Trip).all()
        finally:
            session.close()

    def add_trip(self, trip: Trip):
        logging.info(f"Adding trip {trip.attraction_name}")
        session = get_session()
        try:
            session.add(trip)
            session.commit()
        finally:
            session.close()

    def update_seats(self, trip_id, seats_booked):
        logging.info(f"Updating seats for trip {trip_id}")
        session = get_session()
        try:
            trip = session.query(Trip).filter(Trip.id == trip_id).first()
            if trip:
                trip.available_seats -= seats_booked
                session.commit()
        finally:
            session.close()

    def get_by_id(self, trip_id):
        session = get_session()
        try:
            return session.query(Trip).filter(Trip.id == trip_id).first()
        finally:
            session.close()

    def update_trip(self, trip_id, attraction_name, transport_company_name,
                    departure_time, price, available_seats):
        session = get_session()
        try:
            trip = session.query(Trip).filter(Trip.id == trip_id).first()
            if trip:
                trip.attraction_name = attraction_name
                trip.transport_company_name = transport_company_name
                trip.departure_time = departure_time
                trip.price = price
                trip.available_seats = available_seats
                session.commit()
                # convert to dict BEFORE closing session
                return {
                    "id": trip.id,
                    "attraction_name": trip.attraction_name,
                    "transport_company_name": trip.transport_company_name,
                    "departure_time": trip.departure_time,
                    "price": trip.price,
                    "available_seats": trip.available_seats,
                }
            return None
        finally:
            session.close()

    def delete_trip(self, trip_id):
        session = get_session()
        try:
            # First delete all reservations for this trip
            from travel_system.backend.models.reservation import Reservation
            session.query(Reservation).filter(Reservation.trip_id == trip_id).delete()
            # Then delete the trip
            trip = session.query(Trip).filter(Trip.id == trip_id).first()
            if trip:
                session.delete(trip)
            session.commit()
        finally:
            session.close()

    def add_trip_and_return(self, trip):
        session = get_session()
        try:
            session.add(trip)
            session.commit()
            session.refresh(trip)
            return trip
        finally:
            session.close()
