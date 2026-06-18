import React from 'react'
import styles from './Panel.module.css'
import tableStyles from './TripTable.module.css'

export default function ReservationsTable({ reservations, trips }) {
  function getTripLabel(tripId) {
    const t = trips.find(t => t.id === tripId)
    return t ? `${t.attraction_name} · ${t.departure_time}` : `Trip #${tripId}`
  }

  return (
    <div className={styles.panel}>
      <div className={styles.header}>
        <span className={styles.title}>
          Reservations
          <span className={styles.count}>{reservations.length}</span>
        </span>
      </div>

      {reservations.length === 0 ? (
        <p className={tableStyles.empty}>No reservations made yet.</p>
      ) : (
        <div className={tableStyles.wrap}>
          <table className={tableStyles.table}>
            <thead>
              <tr>
                <th>Customer</th>
                <th>Phone</th>
                <th>Trip</th>
                <th>Tickets</th>
              </tr>
            </thead>
            <tbody>
              {reservations.map((r, i) => (
                <tr key={i}>
                  <td>{r.customer_name}</td>
                  <td>{r.phone_number}</td>
                  <td>{getTripLabel(r.trip_id)}</td>
                  <td>
                    <span className={tableStyles.badge}>{r.number_of_tickets}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
