from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from travel_system.backend.config import load_config
from travel_system.backend.models.trip import Base

config = load_config()

# Create the SQLAlchemy engine using the same db_url from config.properties
engine = create_engine(config['db_url'])

# This creates all tables if they don't exist yet (safe to run always)
Base.metadata.create_all(engine)

# SessionFactory — call get_session() to get a database session
SessionFactory = sessionmaker(bind=engine)

def get_session():
    return SessionFactory()
