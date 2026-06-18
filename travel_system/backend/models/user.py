from sqlalchemy import Column, Integer, String
from travel_system.backend.models.trip import Base

class User(Base):
    __tablename__ = 'users'

    id       = Column(Integer, primary_key=True)
    username = Column(String)
    password = Column(String)

    def __init__(self, id=None, username=None, password=None):
        self.id       = id
        self.username = username
        self.password = password
