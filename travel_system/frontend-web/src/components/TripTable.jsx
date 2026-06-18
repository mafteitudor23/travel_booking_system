import React from 'react'
import styles from './TripTable.module.css'

const ALL_COLUMNS = ['attraction_name', 'transport_company_name', 'departure_time', 'price', 'available_seats']

export default function TripTable({ trips, onSelect, selectedId, columns = ALL_COLUMNS }) {
  if (trips.length === 0) {
    return <p className={styles.empty}>No trips found.</p>
  }

  return (
    <div className={styles.wrap}>
      <table className={styles.table}>
        <thead>
          <tr>
            {columns.includes('attraction_name')        && <th>Attraction</th>}
            {columns.includes('transport_company_name') && <th>Company</th>}
            {columns.includes('departure_time')         && <th>Departure</th>}
            {columns.includes('price')                  && <th>Price</th>}
            {columns.includes('available_seats')        && <th>Seats</th>}
          </tr>
        </thead>
        <tbody>
          {trips.map(trip => {
            const soldOut  = trip.available_seats === 0
            const selected = trip.id === selectedId
            const rowClass = [
              soldOut  ? styles.soldOut  : '',
              selected ? styles.selected : '',
              onSelect ? styles.clickable : '',
            ].join(' ')

            return (
              <tr key={trip.id} className={rowClass} onClick={() => onSelect?.(trip)}>
                {columns.includes('attraction_name')        && <td>{trip.attraction_name}</td>}
                {columns.includes('transport_company_name') && <td>{trip.transport_company_name}</td>}
                {columns.includes('departure_time')         && <td>{trip.departure_time}</td>}
                {columns.includes('price')                  && <td>{trip.price} RON</td>}
                {columns.includes('available_seats')        && (
                  <td>
                    <span className={`${styles.badge} ${soldOut ? styles.badgeSoldOut : ''}`}>
                      {soldOut ? 'FULL' : trip.available_seats}
                    </span>
                  </td>
                )}
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}
