from travel_system.backend.repositories.trip_repository import TripRepository
from travel_system.backend.models.trip import Trip

def main():
    trip_repo = TripRepository()

    trip = Trip(None, "Castle", "BusCo", "10:00", 50, 20)
    trip_repo.add_trip(trip)

    trips = trip_repo.get_all_trips()
    for t in trips:
        print(t.attraction_name, t.available_seats)

if __name__ == "__main__":
    main()
