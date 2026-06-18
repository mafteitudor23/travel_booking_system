from sqlalchemy import Column, Integer, String, ForeignKey
from travel_system.backend.models.trip import Base

class Reservation(Base):
    __tablename__ = 'reservations'

    id                 = Column(Integer, primary_key=True)
    trip_id            = Column(Integer, ForeignKey('trips.id'))
    customer_name      = Column(String)
    phone_number       = Column(String)
    number_of_tickets  = Column(Integer)

    def __init__(self, id=None, trip_id=None, customer_name=None,
                 phone_number=None, number_of_tickets=None):
        self.id                = id
        self.trip_id           = trip_id
        self.customer_name     = customer_name
        self.phone_number      = phone_number
        self.number_of_tickets = number_of_tickets
