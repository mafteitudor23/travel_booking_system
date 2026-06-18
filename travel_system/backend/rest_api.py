import sys
import os

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../../..')))

from fastapi import FastAPI, HTTPException, WebSocket, WebSocketDisconnect, BackgroundTasks
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from travel_system.backend.repositories.trip_repository import TripRepository
from travel_system.backend.repositories.reservation_repository import ReservationRepository
from travel_system.backend.models.trip import Trip
from travel_system.backend.models.reservation import Reservation
from travel_system.backend.orm_session import get_session

app = FastAPI()

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

trip_repo = TripRepository()
reservation_repo = ReservationRepository()


# ── WEBSOCKET NOTIFICATION MANAGER ──────────────────────────────────
class NotificationManager:
    def __init__(self):
        self.active_connections: list[WebSocket] = []

    async def connect(self, websocket: WebSocket):
        await websocket.accept()
        self.active_connections.append(websocket)

    def disconnect(self, websocket: WebSocket):
        if websocket in self.active_connections:
            self.active_connections.remove(websocket)

    async def broadcast(self, message: str):
        dead = []
        for connection in self.active_connections:
            try:
                await connection.send_text(message)
            except Exception:
                dead.append(connection)
        for conn in dead:
            self.disconnect(conn)

manager = NotificationManager()


@app.websocket("/ws")
async def websocket_endpoint(websocket: WebSocket):
    await manager.connect(websocket)
    try:
        while True:
            await websocket.receive_text()
    except WebSocketDisconnect:
        manager.disconnect(websocket)


# ── MODELS ───────────────────────────────────────────────────────────
class TripRequest(BaseModel):
    attraction_name: str
    transport_company_name: str
    departure_time: str
    price: float
    available_seats: int


class ReservationRequest(BaseModel):
    trip_id: int
    customer_name: str
    phone_number: str
    number_of_tickets: int


# ── HELPERS ──────────────────────────────────────────────────────────
def trip_to_dict(trip):
    return {
        "id":                     trip.id,
        "attraction_name":        trip.attraction_name,
        "transport_company_name": trip.transport_company_name,
        "departure_time":         trip.departure_time,
        "price":                  trip.price,
        "available_seats":        trip.available_seats,
    }


def reservation_to_dict(r):
    return {
        "id":                r.id,
        "trip_id":           r.trip_id,
        "customer_name":     r.customer_name,
        "phone_number":      r.phone_number,
        "number_of_tickets": r.number_of_tickets,
    }


# ── TRIP ENDPOINTS ───────────────────────────────────────────────────
@app.get("/trips")
def get_all_trips():
    trips = trip_repo.get_all_trips()
    return [trip_to_dict(t) for t in trips]


@app.get("/trips/{trip_id}")
def get_trip(trip_id: int):
    trip = trip_repo.get_by_id(trip_id)
    if not trip:
        raise HTTPException(status_code=404, detail="Trip not found")
    return trip_to_dict(trip)


@app.post("/trips", status_code=201)
async def create_trip(data: TripRequest, background_tasks: BackgroundTasks):
    new_trip = Trip(
        id=None,
        attraction_name=data.attraction_name,
        transport_company_name=data.transport_company_name,
        departure_time=data.departure_time,
        price=data.price,
        available_seats=data.available_seats,
    )
    created = trip_repo.add_trip_and_return(new_trip)
    background_tasks.add_task(manager.broadcast, "TRIPS_UPDATED")
    return trip_to_dict(created)


@app.put("/trips/{trip_id}")
async def put_trip(trip_id: int, data: TripRequest, background_tasks: BackgroundTasks):
    existing = trip_repo.get_by_id(trip_id)
    if not existing:
        raise HTTPException(status_code=404, detail="Trip not found")
    updated = trip_repo.update_trip(
        trip_id,
        data.attraction_name,
        data.transport_company_name,
        data.departure_time,
        data.price,
        data.available_seats,
    )
    background_tasks.add_task(manager.broadcast, "TRIPS_UPDATED")
    return updated


@app.delete("/trips/{trip_id}", status_code=204)
async def delete_trip(trip_id: int, background_tasks: BackgroundTasks):
    existing = trip_repo.get_by_id(trip_id)
    if not existing:
        raise HTTPException(status_code=404, detail="Trip not found")
    trip_repo.delete_trip(trip_id)
    background_tasks.add_task(manager.broadcast, "TRIPS_UPDATED")


# ── RESERVATION ENDPOINTS ────────────────────────────────────────────
@app.get("/reservations")
def get_all_reservations():
    reservations = reservation_repo.get_all_reservations()
    return [reservation_to_dict(r) for r in reservations]


@app.post("/reservations", status_code=201)
async def create_reservation(data: ReservationRequest, background_tasks: BackgroundTasks):
    trip = trip_repo.get_by_id(data.trip_id)
    if not trip:
        raise HTTPException(status_code=404, detail="Trip not found")
    if trip.available_seats < data.number_of_tickets:
        raise HTTPException(status_code=400, detail=f"Only {trip.available_seats} seat(s) available")

    session = get_session()
    try:
        reservation = Reservation(
            id=None,
            trip_id=data.trip_id,
            customer_name=data.customer_name,
            phone_number=data.phone_number,
            number_of_tickets=data.number_of_tickets,
        )
        session.add(reservation)
        session.commit()
        session.refresh(reservation)
        result = reservation_to_dict(reservation)
    finally:
        session.close()

    trip_repo.update_seats(data.trip_id, data.number_of_tickets)
    background_tasks.add_task(manager.broadcast, "TRIPS_UPDATED")
    return result
