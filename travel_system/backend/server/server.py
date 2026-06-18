import socket
import threading
import json
import sys
import os

# Fix import paths
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '../../..')))

from travel_system.backend.repositories.trip_repository import TripRepository
from travel_system.backend.repositories.reservation_repository import ReservationRepository
from travel_system.backend.models.reservation import Reservation

HOST = 'localhost'
PORT = 55555

trip_repo = TripRepository()
reservation_repo = ReservationRepository()

clients = []
clients_lock = threading.Lock()


def handle_client(conn, addr):
    print(f"[SERVER] Client connected: {addr}")

    with clients_lock:
        clients.append(conn)
        print(f"[SERVER] Active connections: {len(clients)}")

    try:
        buffer = ""

        while True:
            data = conn.recv(4096).decode('utf-8')

            if not data:
                break

            buffer += data

            while '\n' in buffer:
                line, buffer = buffer.split('\n', 1)
                line = line.strip()

                if not line:
                    continue

                request = json.loads(line)
                response = process_request(request)

                # ✅ ALWAYS send response immediately
                conn.sendall((json.dumps(response) + '\n').encode('utf-8'))

    except Exception as e:
        if "10054" not in str(e):
            print(f"[SERVER] Error with client {addr}: {e}")

    finally:
        with clients_lock:
            if conn in clients:
                clients.remove(conn)

        conn.close()
        print(f"[SERVER] Client disconnected: {addr}")

        with clients_lock:
            print(f"[SERVER] Active connections: {len(clients)}")


def broadcast_notification(notification):
    payload = (json.dumps(notification) + '\n').encode('utf-8')

    with clients_lock:
        for c in list(clients):
            try:
                c.sendall(payload)
            except Exception:
                pass


def process_request(request):
    action = request.get('action')

    if action == 'GET_TRIPS':
        trips = trip_repo.get_all_trips()
        return {'status': 'OK', 'trips': [trip_to_dict(t) for t in trips]}

    elif action == 'SEARCH_TRIPS':
        attraction = request.get('attraction', '')
        from_time = request.get('from_time', '00:00')
        to_time = request.get('to_time', '23:59')

        all_trips = trip_repo.get_all_trips()
        results = []

        for t in all_trips:
            name_ok = attraction.strip() == '' or attraction.lower() in t.attraction_name.lower()
            time_ok = from_time <= t.departure_time <= to_time

            if name_ok and time_ok:
                results.append(trip_to_dict(t))

        return {'status': 'OK', 'trips': results}

    elif action == 'BOOK_TICKETS':
        trip_id = request.get('trip_id')
        customer_name = request.get('customer_name', '').strip()
        phone = request.get('phone', '').strip()
        tickets = int(request.get('tickets', 0))

        if not customer_name:
            return {'status': 'ERROR', 'message': 'Customer name is required.'}
        if not phone:
            return {'status': 'ERROR', 'message': 'Phone number is required.'}
        if tickets < 1:
            return {'status': 'ERROR', 'message': 'Tickets must be at least 1.'}

        all_trips = trip_repo.get_all_trips()
        trip = next((t for t in all_trips if t.id == trip_id), None)

        if trip is None:
            return {'status': 'ERROR', 'message': 'Trip not found.'}

        if trip.available_seats < tickets:
            return {'status': 'ERROR', 'message': f'Only {trip.available_seats} seat(s) available.'}

        reservation = Reservation(None, trip_id, customer_name, phone, tickets)
        reservation_repo.add_reservation(reservation)
        trip_repo.update_seats(trip_id, tickets)

        print(f"[SERVER] Booking made: trip {trip_id}, tickets {tickets}")

        # ✅ RESPONSE FIRST
        response = {'status': 'OK', 'message': 'Booking confirmed.'}

        # ✅ NOTIFICATION AFTER (async)
        threading.Thread(
            target=broadcast_notification,
            args=({'type': 'NOTIFICATION', 'event': 'TRIPS_UPDATED'},),
            daemon=True
        ).start()

        return response

    elif action == 'GET_RESERVATIONS':
        reservations = reservation_repo.get_all_reservations()
        return {'status': 'OK', 'reservations': [res_to_dict(r) for r in reservations]}

    else:
        return {'status': 'ERROR', 'message': f'Unknown action: {action}'}


def trip_to_dict(trip):
    return {
        'id': trip.id,
        'attraction': trip.attraction_name,
        'company': trip.transport_company_name,
        'departure': trip.departure_time,
        'price': float(trip.price),
        'seats': trip.available_seats
    }


def res_to_dict(r):
    return {
        'id': r.id,
        'trip_id': r.trip_id,
        'customerName': r.customer_name,
        'phone': r.phone_number,
        'tickets': r.number_of_tickets
    }


def start_server():
    server_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server_socket.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)

    server_socket.bind((HOST, PORT))
    server_socket.listen()

    print(f"[SERVER] Listening on {HOST}:{PORT}")

    while True:
        conn, addr = server_socket.accept()

        thread = threading.Thread(target=handle_client, args=(conn, addr))
        thread.daemon = True
        thread.start()


if __name__ == '__main__':
    start_server()
