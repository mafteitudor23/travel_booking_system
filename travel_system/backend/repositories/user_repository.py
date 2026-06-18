import logging
from travel_system.backend.models.user import User
from travel_system.backend.database import get_connection

class UserRepository:
    def find_by_username(self, username):
        logging.info(f"Finding user {username}")
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute("SELECT id, username, password FROM users WHERE username = %s", (username,))
        row = cursor.fetchone()
        conn.close()
        if row:
            return User(*row)
        return None

    def validate_login(self, username, password):
        user = self.find_by_username(username)
        if user and user.password == password:
            logging.info(f"User {username} logged in successfully")
            return True
        logging.warning(f"Failed login attempt for {username}")
        return False

    def add_user(self, user: User):
        logging.info(f"Adding user {user.username}")
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute(
            "INSERT INTO users (username, password) VALUES (%s, %s)",
            (user.username, user.password)
        )
        conn.commit()
        conn.close()
