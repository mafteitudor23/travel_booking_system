from sqlalchemy import Column, Integer, String, Float
from sqlalchemy.orm import declarative_base

Base = declarative_base()

class Trip(Base):
    __tablename__ = 'trips'

    id                    = Column(Integer, primary_key=True)
    attraction_name       = Column(String)
    transport_company_name = Column(String)
    departure_time        = Column(String)
    price                 = Column(Float)
    available_seats       = Column(Integer)

    def __init__(self, id=None, attraction_name=None, transport_company_name=None,
                 departure_time=None, price=None, available_seats=None):
        self.id                     = id
        self.attraction_name        = attraction_name
        self.transport_company_name = transport_company_name
        self.departure_time         = departure_time
        self.price                  = price
        self.available_seats        = available_seats
