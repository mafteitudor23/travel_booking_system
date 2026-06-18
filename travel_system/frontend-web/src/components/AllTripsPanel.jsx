import React from 'react'
import TripTable from './TripTable'
import styles from './Panel.module.css'


export default function AllTripsPanel({ trips, selectedId, onSelect }) {
  return (
    <div className={styles.panel} style={{ gridColumn: '1 / -1' }}>
      <div className={styles.header}>
        <span className={styles.title}>
          All Trips
          <span className={styles.count}>{trips.length}</span>
        </span>
        <span className={styles.hint}>Click a row to select it for a reservation</span>
      </div>
      <TripTable
        trips={trips}
        onSelect={onSelect}
        selectedId={selectedId}
        columns={['attraction_name', 'transport_company_name', 'departure_time', 'price', 'available_seats']}
      />
    </div>
  )
}
