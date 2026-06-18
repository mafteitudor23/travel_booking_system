const API = 'http://localhost:8080'

export const TripService = {

  async getAllTrips() {
    const res = await fetch(`${API}/trips`)
    if (!res.ok) throw new Error('Failed to fetch trips')
    return res.json()
  },

  async searchTrips(attraction, fromTime, toTime) {
    const all = await this.getAllTrips()
    const name = attraction.trim().toLowerCase()
    return all.filter(t => {
      const matchName = !name || t.attraction_name.toLowerCase().includes(name)
      const matchTime = t.departure_time >= fromTime && t.departure_time <= toTime
      return matchName && matchTime
    })
  },

  async bookTickets(tripId, customerName, phone, count) {
    if (!customerName.trim()) throw new Error('Customer name is required.')
    if (!phone.trim())        throw new Error('Phone number is required.')
    if (count < 1)            throw new Error('Number of tickets must be at least 1.')

    const res = await fetch(`${API}/reservations`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        trip_id:           tripId,
        customer_name:     customerName,
        phone_number:      phone,
        number_of_tickets: count
      })
    })
    if (!res.ok) {
      const err = await res.json()
      throw new Error(err.detail || 'Booking failed')
    }
    return res.json()
  },

  async getReservations() {
    const res = await fetch(`${API}/reservations`)
    if (!res.ok) throw new Error('Failed to fetch reservations')
    return res.json()
  },

  async createTrip(data) {
    const res = await fetch(`${API}/trips`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    })
    if (!res.ok) throw new Error('Failed to create trip')
    return res.json()
  },

  async updateTrip(id, data) {
    const res = await fetch(`${API}/trips/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    })
    if (!res.ok) throw new Error('Failed to update trip')
    return res.json()
  },

  async deleteTrip(id) {
    const res = await fetch(`${API}/trips/${id}`, { method: 'DELETE' })
    if (!res.ok) throw new Error('Failed to delete trip')
  },
}
