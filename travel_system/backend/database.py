import psycopg2
from travel_system.backend.config import load_config

config = load_config()

def get_connection():
    conn = psycopg2.connect(config["db_url"])
    return conn
